package com.shinoow.abyssalcraft.common.item;

import com.shinoow.abyssalcraft.common.energy.ItemPE;
import com.shinoow.abyssalcraft.common.energy.PEItemCapacity;
import com.shinoow.abyssalcraft.common.entity.boss.EntityChagaroth;
import com.shinoow.abyssalcraft.common.entity.boss.EntityDragonBoss;
import com.shinoow.abyssalcraft.common.entity.boss.EntityJzahar;
import com.shinoow.abyssalcraft.common.entity.boss.EntitySacthoth;
import com.shinoow.abyssalcraft.config.ACConfig;
import com.shinoow.abyssalcraft.registry.ACDataComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * 跨维度笼（原作 {@code ItemInterdimensionalCage}）。
 * <ul>
 *   <li>容量 1000 PE，且 PE 只用来「捕获」，放生不消耗；</li>
 *   <li>捕获：按 N 键（原作 {@code key.use_cage.desc}）对准星 3 格内的活体，服务端校验
 *       黑名单 / 非 Boss / 无乘客无坐骑 / 未死亡 / PE 足够（{@code w²h×100}）；</li>
 *   <li>放生：右键方块，实体以方块上方 0.5/1.5/0.5 生成，并清空笼内数据；</li>
 *   <li>{@code canTransferPE = false}：不能被充能台/能量容器灌注 PE。</li>
 * </ul>
 */
public class ItemInterdimensionalCage extends Item implements PEItemCapacity {

    /** 原作 {@code getMaxEnergy} 返回 1000，而非通用容器的 10000。 */
    public static final float MAX_PE = 1000.0F;

    /** 客户端按键的 lang 键（之所以写成常量，是为了让 tooltip 能在服务端安全地取翻译名）。 */
    public static final String KEY_NAME = "key.use_cage.desc";

    public ItemInterdimensionalCage(Properties properties) {
        super(properties);
    }

    @Override
    public float peCapacity(ItemStack stack) {
        return MAX_PE;
    }

    /** 笼里有没有东西（原作 {@code hasKey("Entity") && hasKey("EntityName")}）。 */
    public static boolean hasCaptured(ItemStack stack) {
        CompoundTag tag = stack.get(ACDataComponents.CAGED_ENTITY.get());
        return tag != null && tag.contains("Entity") && tag.contains("EntityName");
    }

    // ------------------------------------------------------------------ 使用

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);

        if (hasCaptured(stack)) {
            if (level.isClientSide) {
                return InteractionResultHolder.pass(stack);
            }
            release((ServerPlayer) player, stack);
        }
        // 空笼的捕获由按键（N）触发，右键本身什么也不做——与原作一致。
        return InteractionResultHolder.pass(stack);
    }

    /** 放生：在原作 rayTrace(3, true) 命中的方块上方生成，成功后清空笼内数据。 */
    private static void release(ServerPlayer player, ItemStack stack) {
        Level level = player.level();
        HitResult hit = player.pick(3.0D, 0.0F, true);
        if (!(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK) {
            return;
        }
        if (!level.mayInteract(player, blockHit.getBlockPos())) {
            return;
        }
        releaseAt(level, stack, blockHit.getBlockPos());
    }

    /** 放生到指定方块上方（原作 {@code blockpos.getX()+0.5, getY()+1.5, getZ()+0.5}）。 */
    public static boolean releaseAt(Level level, ItemStack stack, net.minecraft.core.BlockPos pos) {
        CompoundTag stored = stack.get(ACDataComponents.CAGED_ENTITY.get());
        if (stored == null || !stored.contains("Entity")) {
            return false;
        }
        double x = pos.getX() + 0.5D;
        double y = pos.getY() + 1.5D;
        double z = pos.getZ() + 0.5D;
        Entity spawned = spawn(level, stored.getCompound("Entity"), x, y, z);
        if (spawned != null) {
            stack.remove(ACDataComponents.CAGED_ENTITY.get());
            return true;
        }
        return false;
    }

    /** 原作 {@code spawnCreature}：按 NBT 建实体，随机朝向、头随身体、播环境音。 */
    private static Entity spawn(Level level, CompoundTag tag, double x, double y, double z) {
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(
                ResourceLocation.parse(tag.getString("id"))).orElse(null);
        if (type == null) {
            return null;
        }
        Entity entity = type.create(level);
        if (entity == null) {
            return null;
        }
        entity.load(tag);
        float yaw = level.getRandom().nextFloat() * 360.0F;
        entity.moveTo(x, y, z, yaw, 0.0F);
        if (entity instanceof LivingEntity living) {
            living.setYHeadRot(living.getYRot());
            living.yBodyRot = living.getYRot();
        }
        level.addFreshEntity(entity);
        if (entity instanceof net.minecraft.world.entity.Mob mob) {
            net.minecraft.sounds.SoundEvent sound = ambientSoundOf(mob);
            if (sound != null) {
                level.playSound(null, x, y, z, sound, SoundSource.NEUTRAL, 1.0F, mob.getVoicePitch());
            }
        }
        return entity;
    }

    /**
     * 原作的 {@code EntityLiving#playLivingSound()} 在 1.21 是 {@code Mob#getAmbientSound()}，
     * 且被定成 {@code protected}，这里用反射取一次（只在放生时调用，开销可忽略）。
     */
    private static net.minecraft.sounds.SoundEvent ambientSoundOf(net.minecraft.world.entity.Mob mob) {
        try {
            var method = net.minecraft.world.entity.Mob.class.getDeclaredMethod("getAmbientSound");
            method.setAccessible(true);
            return (net.minecraft.sounds.SoundEvent) method.invoke(mob);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return null;
        }
    }

    // ------------------------------------------------------------------ 捕获（服务端）

    /**
     * 服务端捕获（原作 {@code InterdimensionalCageMessage#process}）。
     * 所有校验按原作顺序：活体 → 黑名单 → 非 Boss → 无乘客/无坐骑 → 未死亡 → PE 足够。
     */
    public static void tryCapture(ServerPlayer player, ItemStack stack, Entity entity) {
        if (!(entity instanceof LivingEntity target) || entity == player) {
            return;
        }
        if (isBlacklisted(target)) {
            return;
        }
        if (isBoss(target)) {
            return;
        }
        if (!target.getPassengers().isEmpty() || target.getVehicle() != null) {
            return;
        }
        if (target.isRemoved() || !target.isAlive()) {
            return;
        }
        float cost = peFromSize(target.getBbWidth(), target.getBbHeight());
        if (ItemPE.get(stack) < cost) {
            return;
        }
        CompoundTag snapshot = new CompoundTag();
        target.save(snapshot);
        snapshot.putString("id",
                BuiltInRegistries.ENTITY_TYPE.getKey(target.getType()).toString());
        CompoundTag stored = new CompoundTag();
        stored.put("Entity", snapshot);
        stored.putString("EntityName", target.getName().getString());
        stack.set(ACDataComponents.CAGED_ENTITY.get(), stored);
        ItemPE.drain(stack, cost);
        target.discard();
        if (player.containerMenu != null) {
            player.containerMenu.broadcastChanges();
        }
        player.inventoryMenu.broadcastChanges();
    }

    /** 原作 {@code getPEFromSize}：{@code height × width² × 100}。 */
    public static float peFromSize(float width, float height) {
        return height * width * width * 100.0F;
    }

    private static boolean isBlacklisted(Entity entity) {
        String id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
        return ACConfig.INTERDIMENSIONAL_CAGE_BLACKLIST.get().contains(id);
    }

    /** 原作 {@code isNonBoss()} 的取反：原版两条龙/凋灵 + 本模组四个 Boss 不可捕获。 */
    private static boolean isBoss(Entity entity) {
        if (entity instanceof EnderDragon || entity instanceof WitherBoss) {
            return true;
        }
        return entity instanceof EntityChagaroth || entity instanceof EntityJzahar
                || entity instanceof EntitySacthoth || entity instanceof EntityDragonBoss;
    }

    // ------------------------------------------------------------------ tooltip

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines,
            TooltipFlag flag) {
        CompoundTag stored = stack.get(ACDataComponents.CAGED_ENTITY.get());
        if (stored != null && stored.contains("EntityName")) {
            lines.add(Component.translatable("tooltip.cage.1",
                    Component.literal(stored.getString("EntityName"))));
        }
        lines.add(Component.translatable("tooltip.cage.2",
                        keyName().copy().withStyle(ChatFormatting.GOLD))
                .withStyle(ChatFormatting.GRAY));
    }

    /** 客户端显示真实键名（原作 {@code KeyBinding#getDisplayName}），服务端回落到语言文件里的描述名。 */
    private static Component keyName() {
        if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) {
            return com.shinoow.abyssalcraft.client.CageKeyName.get();
        }
        return Component.translatable(KEY_NAME);
    }
}
