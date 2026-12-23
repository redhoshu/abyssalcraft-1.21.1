package com.shinoow.abyssalcraft.common.block;

import java.util.List;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.blockentity.SacrificialAltarBlockEntity;
import com.shinoow.abyssalcraft.registry.ACBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 献祭祭坛的单格容器交互自检（{@code -Paltar102probe=true}）。
 *
 * <p>对齐原作 {@code api/block/SingletonInventoryUtil#handleBlockActivation}（39–57 行）：</p>
 * <ul>
 *   <li>槽里有东西 → 只有玩家背包 <b>add 成功</b> 才清槽、才播 {@code ENTITY_ITEM_PICKUP}（0.5 音量），
 *       背包满就什么都不做并返回 false——<b>不掉落、不清槽</b>；</li>
 *   <li>槽空且手上有东西 → 复制 1 个放进去、手持 {@code shrink(1)}（<b>创造模式也照样减</b>）、播同一个音效；</li>
 *   <li>其它情况返回 false。</li>
 * </ul>
 * 本类放在 {@code common.block} 包里是为了能直接调 {@code protected useWithoutItem/useItemOn}。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = net.neoforged.api.distmarker.Dist.DEDICATED_SERVER)
public final class Altar102Probe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.altar102probe");

    private static int checked;
    private static int diff;

    private Altar102Probe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED) {
            return;
        }
        MinecraftServer server = event.getServer();
        ServerLevel level = server.overworld();
        BlockPos pos = level.getSharedSpawnPos().above(2);
        level.setBlockAndUpdate(pos, ACBlocks.SACRIFICIAL_ALTAR.get().defaultBlockState());
        if (!(level.getBlockEntity(pos) instanceof SacrificialAltarBlockEntity altar)) {
            AbyssalCraft.LOGGER.warn("[T102] 祭坛方块实体没建出来，跳过");
            server.halt(false);
            return;
        }
        BlockState state = level.getBlockState(pos);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        FakePlayer player = FakePlayerFactory.getMinecraft(level);
        player.moveTo(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, 0.0F, 0.0F);

        // 1) 放入：手持 3 个，槽里应只进 1 个，手持剩 2
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STONE, 3));
        var r1 = ((SacrificialAltarBlock) state.getBlock()).useItemOn(
                player.getMainHandItem(), state, level, pos, player, InteractionHand.MAIN_HAND, hit);
        check("放入返回 SUCCESS", r1 == net.minecraft.world.ItemInteractionResult.SUCCESS, String.valueOf(r1));
        check("槽内 1 个", altar.getItem().getCount() == 1, String.valueOf(altar.getItem().getCount()));
        check("槽内是石头", altar.getItem().is(Items.STONE), altar.getItem().toString());
        check("手持剩 2", player.getMainHandItem().getCount() == 2,
                String.valueOf(player.getMainHandItem().getCount()));

        // 2) 槽非空时再放：不覆盖（返回默认交互）
        var r2 = ((SacrificialAltarBlock) state.getBlock()).useItemOn(
                player.getMainHandItem(), state, level, pos, player, InteractionHand.MAIN_HAND, hit);
        check("槽非空再放不生效",
                r2 == net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION, String.valueOf(r2));
        check("槽内仍是 1 个", altar.getItem().getCount() == 1, String.valueOf(altar.getItem().getCount()));

        // 3) 取回：背包有空位 → 清槽、进背包
        int before = player.getInventory().countItem(Items.STONE);
        player.getInventory().clearContent();
        var r3 = ((SacrificialAltarBlock) state.getBlock()).useWithoutItem(state, level, pos, player, hit);
        check("取回返回 SUCCESS", r3 == net.minecraft.world.InteractionResult.SUCCESS, String.valueOf(r3));
        check("取回后槽空", altar.getItem().isEmpty(), altar.getItem().toString());
        check("取回后背包有 1 个石头", player.getInventory().countItem(Items.STONE) == 1,
                String.valueOf(player.getInventory().countItem(Items.STONE)));

        // 4) 背包塞满 + 槽里有东西 → 原样留着、不取、不掉落
        altar.setItem(new ItemStack(Items.STONE, 1));
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            player.getInventory().setItem(i, new ItemStack(Items.DIRT, 64));
        }
        var r4 = ((SacrificialAltarBlock) state.getBlock()).useWithoutItem(state, level, pos, player, hit);
        check("背包满时取回返回 PASS", r4 == net.minecraft.world.InteractionResult.PASS, String.valueOf(r4));
        check("背包满时槽里还在", !altar.getItem().isEmpty(), altar.getItem().toString());
        List<ItemEntity> dropped = level.getEntitiesOfClass(ItemEntity.class,
                new AABB(pos).inflate(4.0D), e -> e.getItem().is(Items.STONE));
        check("背包满时没有掉落石头", dropped.isEmpty(), String.valueOf(dropped.size()));

        // 5) 创造模式放入也要减 1（原作无条件 shrink）
        player.getInventory().clearContent();
        player.getAbilities().instabuild = true;
        altar.setItem(ItemStack.EMPTY);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND, 5));
        ((SacrificialAltarBlock) state.getBlock()).useItemOn(player.getMainHandItem(), state, level, pos, player,
                InteractionHand.MAIN_HAND, hit);
        check("创造模式放入后手持剩 4", player.getMainHandItem().getCount() == 4,
                String.valueOf(player.getMainHandItem().getCount()));
        check("创造模式槽内 1 个", altar.getItem().getCount() == 1, String.valueOf(altar.getItem().getCount()));
        player.getAbilities().instabuild = false;

        AbyssalCraft.LOGGER.info("[T102] checked={} diff={}", checked, diff);
        level.removeBlock(pos, false);
        server.halt(false);
    }

    private static void check(String label, boolean ok, String actual) {
        checked++;
        if (!ok) {
            diff++;
            AbyssalCraft.LOGGER.warn("[T102] DIFF {} 实际={}", label, actual);
        }
    }
}
