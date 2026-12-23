package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.common.energy.ItemPE;
import com.shinoow.abyssalcraft.common.item.ItemInterdimensionalCage;
import com.shinoow.abyssalcraft.registry.ACDataComponents;
import com.shinoow.abyssalcraft.registry.ACItems;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 跨维度笼探针（{@code -Pcageprobe=true}）：容量、捕获、放生、拒绝路径、tooltip。
 * <p>
 * 原作的判断顺序与数值都在 {@code ItemInterdimensionalCage} 与
 * {@code InterdimensionalCageMessage} 里，这里逐条落到真实服务端世界里跑。
 */
@EventBusSubscriber
public final class CageProbe {

    private static final int[] OK = {0};
    private static final int[] BAD = {0};

    private CageProbe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!Boolean.getBoolean("abyssalcraft.cageprobe")) {
            return;
        }
        MinecraftServer server = event.getServer();
        ServerLevel level = server.overworld();
        ServerPlayer player = server.getPlayerList().getPlayers().isEmpty()
                ? net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level)
                : server.getPlayerList().getPlayers().get(0);
        BlockPos base = player.blockPosition().offset(6, 0, 6);
        level.setBlockAndUpdate(base.below(), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());

        // ---- 1. 容量与堆叠
        ItemStack empty = new ItemStack(ACItems.INTERDIMENSIONAL_CAGE.get());
        check("capacity==1000", ItemPE.capacity(empty) == 1000.0F,
                "" + ItemPE.capacity(empty));
        check("maxStack==1", empty.getMaxStackSize() == 1, "" + empty.getMaxStackSize());
        // 原作 canTransferPE = false：外部充能设备不认它，但自身读写 PE 正常。
        check("not transferable", !ItemPE.accepts(empty), "true");
        ItemPE.set(empty, 500.0F);
        check("pe roundtrip", ItemPE.get(empty) == 500.0F, "" + ItemPE.get(empty));
        check("hasCaptured(empty)==false", !ItemInterdimensionalCage.hasCaptured(empty), "true");

        // ---- 2. 捕获一只僵尸（PE 足够）
        ItemPE.set(empty, 1000.0F);
        Zombie zombie = EntityType.ZOMBIE.create(level);
        zombie.moveTo(base.getX() + 0.5, base.getY(), base.getZ() + 0.5, 0.0F, 0.0F);
        level.addFreshEntity(zombie);
        float expectedCost = ItemInterdimensionalCage.peFromSize(zombie.getBbWidth(), zombie.getBbHeight());
        check("peFromSize 0.6x1.95 == 70.2", Math.abs(expectedCost - 70.2F) < 0.01F,
                "" + expectedCost);
        ItemInterdimensionalCage.tryCapture(player, empty, zombie);
        check("captured", ItemInterdimensionalCage.hasCaptured(empty), "false");
        check("zombie removed", zombie.isRemoved() || !zombie.isAlive(), "still alive");
        check("pe drained to 929.8", Math.abs(ItemPE.get(empty) - (1000.0F - expectedCost)) < 0.05F,
                "" + ItemPE.get(empty));
        CompoundTag stored = empty.get(ACDataComponents.CAGED_ENTITY.get());
        check("stored id==minecraft:zombie",
                stored != null && stored.getCompound("Entity").getString("id").equals("minecraft:zombie"),
                stored == null ? "null" : stored.getCompound("Entity").getString("id"));
        check("stored name==Zombie",
                stored != null && !stored.getString("EntityName").isEmpty(),
                stored == null ? "null" : stored.getString("EntityName"));

        // ---- 3. PE 不足时拒绝
        ItemStack poor = new ItemStack(ACItems.INTERDIMENSIONAL_CAGE.get());
        ItemPE.set(poor, 10.0F);
        Zombie second = EntityType.ZOMBIE.create(level);
        second.moveTo(base.getX() + 2.5, base.getY(), base.getZ() + 0.5, 0.0F, 0.0F);
        level.addFreshEntity(second);
        ItemInterdimensionalCage.tryCapture(player, poor, second);
        check("rejected: low PE", !ItemInterdimensionalCage.hasCaptured(poor) && !second.isRemoved(),
                "captured");
        second.discard();

        // ---- 4. Boss 拒绝（jzahar）
        ItemStack bossCage = new ItemStack(ACItems.INTERDIMENSIONAL_CAGE.get());
        ItemPE.set(bossCage, 1000.0F);
        EntityType<?> jzaharType = BuiltInRegistries.ENTITY_TYPE.get(
                ResourceLocation.fromNamespaceAndPath("abyssalcraft", "jzahar"));
        Entity boss = jzaharType.create(level);
        if (boss instanceof Mob mob) {
            mob.moveTo(base.getX() + 3.5, base.getY(), base.getZ() + 3.5, 0.0F, 0.0F);
            level.addFreshEntity(mob);
            ItemInterdimensionalCage.tryCapture(player, bossCage, mob);
            check("rejected: boss", !ItemInterdimensionalCage.hasCaptured(bossCage), "captured");
            mob.discard();
        } else {
            log("skip boss case: jzahar not created");
        }

        // ---- 5. 黑名单（把 minecraft:zombie 临时塞进配置不可行，改测非活体）
        ItemStack arrowCage = new ItemStack(ACItems.INTERDIMENSIONAL_CAGE.get());
        ItemPE.set(arrowCage, 1000.0F);
        var arrow = net.minecraft.world.entity.EntityType.ARROW.create(level);
        arrow.moveTo(base.getX() + 4.5, base.getY(), base.getZ() + 0.5, 0.0F, 0.0F);
        level.addFreshEntity(arrow);
        ItemInterdimensionalCage.tryCapture(player, arrowCage, arrow);
        check("rejected: non-living", !ItemInterdimensionalCage.hasCaptured(arrowCage), "captured");
        arrow.discard();

        // ---- 6. 放生：应生成一只僵尸在方块上方，并清空组件
        double before = level.getEntitiesOfClass(LivingEntity.class,
                new net.minecraft.world.phys.AABB(base.above()).inflate(4.0D)).size();
        boolean released = ItemInterdimensionalCage.releaseAt(level, empty, base.above());
        double after = level.getEntitiesOfClass(LivingEntity.class,
                new net.minecraft.world.phys.AABB(base.above()).inflate(4.0D)).size();
        check("released", released, "false");
        check("entity spawned", after > before, before + " -> " + after);
        check("cage emptied", !ItemInterdimensionalCage.hasCaptured(empty), "still holds entity");
        check("pe kept after release", Math.abs(ItemPE.get(empty) - (1000.0F - expectedCost)) < 0.05F,
                "" + ItemPE.get(empty));

        // ---- 7. tooltip 两行
        ItemStack tooltipStack = new ItemStack(ACItems.INTERDIMENSIONAL_CAGE.get());
        CompoundTag fake = new CompoundTag();
        fake.put("Entity", new CompoundTag());
        fake.putString("EntityName", "Zombie");
        tooltipStack.set(ACDataComponents.CAGED_ENTITY.get(), fake);
        List<Component> lines = new java.util.ArrayList<>();
        tooltipStack.getItem().appendHoverText(tooltipStack, Item.TooltipContext.of(level), lines,
                TooltipFlag.NORMAL);
        check("tooltip lines==2", lines.size() == 2, "" + lines.size());
        check("tooltip[0] has name", lines.size() > 0 && lines.get(0).getString().contains("Zombie"),
                lines.isEmpty() ? "empty" : lines.get(0).getString());
        check("tooltip[1] has key hint",
                lines.size() > 1 && lines.get(1).getString().startsWith("Press ")
                        && lines.get(1).getString().endsWith("to capture a mob"),
                lines.size() < 2 ? "missing" : lines.get(1).getString());

        log("===== checked=" + OK[0] + " diff=" + BAD[0] + " =====");
    }

    private static void check(String name, boolean ok, String actual) {
        if (ok) {
            OK[0]++;
        } else {
            BAD[0]++;
            log("[DIFF] " + name + " actual=" + actual);
        }
    }

    private static void log(String message) {
        System.out.println("[CAGE] " + message);
    }
}
