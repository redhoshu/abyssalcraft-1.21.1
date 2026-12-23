package com.shinoow.abyssalcraft.client.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.blockentity.RitualAltarBlockEntity;
import com.shinoow.abyssalcraft.common.blockentity.RitualPedestalBlockEntity;
import com.shinoow.abyssalcraft.common.energy.ItemPE;
import com.shinoow.abyssalcraft.common.ritual.RitualUtil;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACItems;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * 开发期「汇聚附魔」仪式探针（{@code -Dabyssalcraft.ritualprobe=true}）。
 * <p>
 * 目的：真机验证附魔仪式整条链路——摆祭坛 + 八基座（偏移照抄 {@link RitualUtil#PEDESTAL_OFFSETS}）、
 * 基座放八本带魔咒的附魔书、祭坛放可附魔物品、手持满能量深渊法典右键祭坛，
 * 100 tick 后读祭坛上的产物，核对魔咒是否按原作「八本书求和」写进去了。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.CLIENT)
public final class RitualProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.ritualprobe");

    private static BlockPos altarPos;
    private static int ticks = -1;
    private static boolean done;

    private RitualProbe() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (!ENABLED || done) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.player.connection == null) {
            return;
        }
        ticks++;
        if (ticks == 1) {
            // 探针跑在无焦点窗口里：pauseOnLostFocus 会让内置服务端在约 15 秒后冻结整段世界
            // （熔炉不烧、方块实体不 tick），必须关掉，否则任何依赖 tick 的验证都是假阴性。
            mc.options.pauseOnLostFocus = false;
            mc.options.save();
        } else if (ticks == 30) {
            mc.options.hideGui = true;
            build(mc);
        } else if (ticks == 40) {
            run(mc);
        } else if (ticks >= 60 && ticks <= 400 && ticks % 40 == 0) {
            sample(mc, ticks);
        } else if (ticks == 420) {
            verify(mc);
        }
    }

    private static void build(Minecraft mc) {
        MinecraftServer server = mc.getSingleplayerServer();
        if (server == null) {
            AbyssalCraft.LOGGER.warn("[RITUALTEST] 没有内置服务端，探针跳过");
            done = true;
            mc.stop();
            return;
        }
        // 注意：必须用服务端玩家的坐标摆祭坛。用客户端 eye 坐标时偶尔和服端玩家不同步，
        // 祭坛会落在区块 tick 范围外（shouldTickBlocksAt=false），仪式永远不动。
        server.execute(() -> {
            ServerPlayer sp = server.getPlayerList().getPlayers().get(0);
            ServerLevel level = sp.serverLevel();
            altarPos = sp.blockPosition().relative(sp.getDirection(), 6);
            // 探针环境里玩家票据没有把区块推到 block-ticking，直接强制加载，保证方块实体真的在 tick。
            level.setChunkForced(altarPos.getX() >> 4, altarPos.getZ() >> 4, true);
            clear(level, altarPos);
            level.setBlockAndUpdate(altarPos, ACBlocks.RITUAL_ALTAR.get().defaultBlockState());
            for (BlockPos offset : RitualUtil.PEDESTAL_OFFSETS) {
                level.setBlockAndUpdate(altarPos.offset(offset),
                        ACBlocks.RITUAL_PEDESTAL.get().defaultBlockState());
            }
            // 对照实验：摆一台原版熔炉烧铁矿，用来分辨「区块根本不 tick」和「只有祭坛不 tick」
            BlockPos furnacePos = altarPos.offset(0, 0, -2);
            level.setBlockAndUpdate(furnacePos, Blocks.FURNACE.defaultBlockState());
            if (level.getBlockEntity(furnacePos) instanceof net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity furnace) {
                furnace.setItem(0, new ItemStack(Items.RAW_IRON, 8));
                furnace.setItem(1, new ItemStack(Items.COAL, 8));
            }
            AbyssalCraft.LOGGER.info("[RITUALTEST] 对照熔炉 {}", furnacePos);
            // 八本基座书：分别带 锋利 / 亡灵杀手 / 节肢杀手 / 抢夺 / 耐久 / 经验修补 / 击退 / 火焰附加
            HolderLookup.RegistryLookup<Enchantment> reg =
                    level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            String[] ids = {"sharpness", "smite", "bane_of_arthropods", "looting",
                    "unbreaking", "mending", "knockback", "fire_aspect"};
            int[] levels = {3, 4, 2, 2, 3, 1, 2, 1};
            int i = 0;
            for (BlockPos offset : RitualUtil.PEDESTAL_OFFSETS) {
                ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
                ItemEnchantments.Mutable mut = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
                mut.set(reg.getOrThrow(net.minecraft.resources.ResourceKey.create(
                        Registries.ENCHANTMENT, net.minecraft.resources.ResourceLocation.withDefaultNamespace(ids[i]))),
                        levels[i]);
                book.set(net.minecraft.core.component.DataComponents.STORED_ENCHANTMENTS, mut.toImmutable());
                if (level.getBlockEntity(altarPos.offset(offset)) instanceof RitualPedestalBlockEntity pedestal) {
                    pedestal.setStored(book);
                }
                i++;
            }
            // 祭坛：一把可附魔的铁剑
            ItemStack sword = new ItemStack(Items.IRON_SWORD);
            if (level.getBlockEntity(altarPos) instanceof RitualAltarBlockEntity altar) {
                altar.setStored(sword);
            }
            AbyssalCraft.LOGGER.info("[RITUALTEST] 祭坛 {} + 八基座已就位，祭坛物品={}", altarPos, sword.getItem());
        });
    }

    private static void run(Minecraft mc) {
        MinecraftServer server = mc.getSingleplayerServer();
        if (server == null) {
            return;
        }
        server.execute(() -> {
            ServerLevel level = server.getPlayerList().getPlayers().get(0).serverLevel();
            ServerPlayer player = server.getPlayerList().getPlayers().get(0);
            ItemStack necro = new ItemStack(ACItems.ABYSSALNOMICON.get());
            ItemPE.set(necro, 100_000F);
            // 必须先选槽再塞物品，否则 setItemInHand 写的是旧选中槽，切槽后主手会变成别的东西。
            player.getInventory().selected = 0;
            player.setItemInHand(InteractionHand.MAIN_HAND, necro);
            AbyssalCraft.LOGGER.info("[RITUALTEST] 手持书={} PE={} 容量={}", player.getMainHandItem().getItem(),
                    ItemPE.get(player.getMainHandItem()), ItemPE.capacity(player.getMainHandItem()));

            BlockState state = level.getBlockState(altarPos);
            BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(altarPos), net.minecraft.core.Direction.UP,
                    altarPos, false);
            var result = state.useItemOn(player.getMainHandItem(), level, player, InteractionHand.MAIN_HAND, hit);
            AbyssalCraft.LOGGER.info("[RITUALTEST] 右键祭坛 result={} 剩余PE={}", result,
                    ItemPE.get(player.getMainHandItem()));
            if (level.getBlockEntity(altarPos) instanceof RitualAltarBlockEntity started) {
                AbyssalCraft.LOGGER.info("[RITUALTEST] 开坛={} 仪式={} timer={}", started.isPerformingRitual(),
                        started.getActiveRitual(), started.getTimer());
            }
        });
    }

    private static void sample(Minecraft mc, int clientTick) {
        MinecraftServer server = mc.getSingleplayerServer();
        if (server == null) {
            return;
        }
        server.execute(() -> {
            ServerLevel level = server.getPlayerList().getPlayers().get(0).serverLevel();
            if (level.getBlockEntity(altarPos) instanceof RitualAltarBlockEntity altar) {
                var chunk = level.getChunk(altarPos);
                ServerPlayer sp = server.getPlayerList().getPlayers().get(0);
                AbyssalCraft.LOGGER.info(
                        "[RITUALTEST] tick={} timer={} performing={} 祭坛={} BEtickerCalls={} chunk={} status={} "
                                + "shouldTick={} gameTime={} serverTick={} player={} paused={}",
                        clientTick, altar.getTimer(), altar.isPerformingRitual(),
                        altar.getStored().isEmpty() ? "EMPTY" : altar.getStored().getItem(),
                        RitualAltarBlockEntity.TICK_CALLS, chunk.getPos(), chunk.getPersistedStatus(),
                        level.shouldTickBlocksAt(altarPos), level.getGameTime(), server.getTickCount(),
                        sp.blockPosition(), server.isPaused());
                if (level.getBlockEntity(altarPos.offset(0, 0, -2))
                        instanceof net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity furnace) {
                    AbyssalCraft.LOGGER.info("[RITUALTEST] 熔炉 原料={} 产物={} 燃料={}",
                            furnace.getItem(0).getCount(), furnace.getItem(2),
                            furnace.getItem(1).getCount());
                }
            }
        });
    }

    private static void verify(Minecraft mc) {
        done = true;
        MinecraftServer server = mc.getSingleplayerServer();
        if (server == null) {
            mc.stop();
            return;
        }
        server.execute(() -> {
            ServerLevel level = server.getPlayerList().getPlayers().get(0).serverLevel();
            if (level.getBlockEntity(altarPos) instanceof RitualAltarBlockEntity altar) {
                ItemStack out = altar.getStored();
                AbyssalCraft.LOGGER.info("[RITUALTEST] 结果 祭坛物品={} x{} performing={}", out.isEmpty() ? "EMPTY"
                        : out.getItem(), out.getCount(), altar.isPerformingRitual());
                ItemEnchantments ench = out.getOrDefault(
                        net.minecraft.core.component.DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
                StringBuilder sb = new StringBuilder();
                for (Holder<Enchantment> h : ench.keySet()) {
                    sb.append(h.unwrapKey().map(k -> k.location().getPath()).orElse("?")).append('=')
                            .append(ench.getLevel(h)).append(' ');
                }
                AbyssalCraft.LOGGER.info("[RITUALTEST] 产物魔咒=[{}]", sb.toString().trim());
                AbyssalCraft.LOGGER.info("[RITUALTEST] 断言 产物非空={} 魔咒数={}",
                        !out.isEmpty(), ench.size());
            } else {
                AbyssalCraft.LOGGER.error("[RITUALTEST] 祭坛方块实体不见了：{}", altarPos);
            }
            AbyssalCraft.LOGGER.info("[RITUALTEST] DONE");
        });
        new Thread(() -> {
            try {
                Thread.sleep(2500L);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
            Minecraft.getInstance().execute(() -> Minecraft.getInstance().stop());
        }, "ritual-probe-exit").start();
    }

    private static void clear(ServerLevel level, BlockPos center) {
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                for (int dy = -1; dy <= 2; dy++) {
                    BlockPos p = center.offset(dx, dy, dz);
                    if (dy == -1) {
                        level.setBlockAndUpdate(p, Blocks.STONE.defaultBlockState());
                    } else if (!level.getBlockState(p).isAir()) {
                        level.setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }
    }
}



