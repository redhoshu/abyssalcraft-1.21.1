package com.shinoow.abyssalcraft.common.command;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.shinoow.abyssalcraft.api.energy.AmplifierType;
import com.shinoow.abyssalcraft.api.energy.IEnergyContainer;
import com.shinoow.abyssalcraft.api.energy.structure.IPlaceOfPower;
import com.shinoow.abyssalcraft.api.knowledge.IResearchItem;
import com.shinoow.abyssalcraft.api.knowledge.KnowledgeType;
import com.shinoow.abyssalcraft.api.knowledge.ResearchRegistry;
import com.shinoow.abyssalcraft.api.knowledge.UnlockType;
import com.shinoow.abyssalcraft.api.ritual.NecronomiconRitual;
import com.shinoow.abyssalcraft.api.ritual.RitualRegistry;
import com.shinoow.abyssalcraft.common.blockentity.MultiblockBlockEntity;
import com.shinoow.abyssalcraft.common.blockentity.RitualAltarBlockEntity;
import com.shinoow.abyssalcraft.common.blockentity.RitualPedestalBlockEntity;
import com.shinoow.abyssalcraft.common.blockentity.StatueBlockEntity;
import com.shinoow.abyssalcraft.common.capability.ACCapabilities;
import com.shinoow.abyssalcraft.common.energy.ItemPE;
import com.shinoow.abyssalcraft.common.knowledge.PlayerKnowledge;
import com.shinoow.abyssalcraft.common.ritual.RitualUtil;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACDataAttachments;
import java.util.Collection;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * 调试命令。
 * <ul>
 *     <li>{@code /acpe info} / {@code /acpe fill <amount>}：PE 能量网络测试；</li>
 *     <li>{@code /ac knowledge ...}：知识系统测试。</li>
 * </ul>
 * 原版这些功能散落在创造模式工具与死灵之书界面里，移植期先用命令验证底层是否连通。
 */
public final class ACCommands {

    private ACCommands() {}

    public static void register(RegisterCommandsEvent event) {
        com.shinoow.abyssalcraft.common.spell.SpellCommand.register(event.getDispatcher());
        event.getDispatcher().register(Commands.literal("acpe")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("info").executes(ctx -> info(ctx.getSource())))
                .then(Commands.literal("fill")
                        .then(Commands.argument("amount", DoubleArgumentType.doubleArg(0.0D, 1_000_000.0D))
                                .executes(ctx -> fill(ctx.getSource(), DoubleArgumentType.getDouble(ctx, "amount")))))
                .then(Commands.literal("fillhand")
                        .then(Commands.argument("amount", DoubleArgumentType.doubleArg(0.0D, 1_000_000.0D))
                                .executes(ctx -> fillHand(ctx.getSource(), DoubleArgumentType.getDouble(ctx, "amount"))))));

        event.getDispatcher().register(Commands.literal("ac")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("rending")
                        .then(Commands.literal("list").executes(ctx -> listRending(ctx.getSource()))))
                .then(Commands.literal("forging")
                        .then(Commands.literal("list").executes(ctx -> listForging(ctx.getSource())))
)
                .then(Commands.literal("knowledge")
                        .then(Commands.literal("list").executes(ctx -> listKnowledge(ctx.getSource())))
                        .then(Commands.literal("unlock")
                                .then(Commands.argument("id", StringArgumentType.string())
                                        .executes(ctx -> unlock(ctx.getSource(), StringArgumentType.getString(ctx, "id")))))
                        .then(Commands.literal("unlockall")
                                .then(Commands.argument("value", BoolArgumentType.bool())
                                        .executes(ctx -> unlockAll(ctx.getSource(), BoolArgumentType.getBool(ctx, "value")))))
                        .then(Commands.literal("points")
                                .then(Commands.argument("type", StringArgumentType.word())
                                        .then(Commands.argument("value", IntegerArgumentType.integer(0))
                                                .executes(ctx -> setPoints(ctx.getSource(),
                                                        StringArgumentType.getString(ctx, "type"),
                                                        IntegerArgumentType.getInteger(ctx, "value"))))))
                        .then(Commands.literal("level")
                                .then(Commands.argument("value", IntegerArgumentType.integer(0))
                                        .executes(ctx -> setLevel(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "value")))))
                        .then(Commands.literal("trigger")
                                .then(Commands.argument("type", StringArgumentType.word())
                                        .then(Commands.argument("key", StringArgumentType.string())
                                                .executes(ctx -> trigger(ctx.getSource(),
                                                        StringArgumentType.getString(ctx, "type"),
                                                        StringArgumentType.getString(ctx, "key")))))))
                .then(Commands.literal("ritual")
                        .then(Commands.literal("list").executes(ctx -> listRituals(ctx.getSource())))
                        .then(Commands.literal("here").executes(ctx -> ritualHere(ctx.getSource())))
                        .then(Commands.literal("structure")
                                .then(Commands.literal("here").executes(ctx -> structureHere(ctx.getSource())))
                                .then(Commands.literal("build")
                                        .then(Commands.argument("deity", StringArgumentType.word())
                                                .suggests((ctx, builder) -> {
                                                    ACBlocks.STATUES.forEach(statue ->
                                                            builder.suggest(statue.getId().getPath()));
                                                    return builder.buildFuture();
                                                })
                                                .executes(ctx -> buildStructure(ctx.getSource(),
                                                        StringArgumentType.getString(ctx, "deity")))))
                        )));
    }

    // ---------------------------------------------------------------- PE

    private static int info(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.literal("该命令需要玩家执行"));
            return 0;
        }
        HitResult hit = player.pick(10.0D, 0.0F, false);
        if (!(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK) {
            source.sendFailure(Component.literal("请对准一个方块"));
            return 0;
        }
        IEnergyContainer container = player.level().getCapability(
                ACCapabilities.PE_CONTAINER, blockHit.getBlockPos(), blockHit.getDirection().getOpposite());
        if (container == null) {
            source.sendFailure(Component.literal("该方块不存储 PE"));
            return 0;
        }
        source.sendSuccess(() -> Component.literal(String.format("PE: %.1f / %d",
                container.getContainedEnergy(), container.getMaxEnergy())).withStyle(ChatFormatting.AQUA), false);
        return 1;
    }

    private static int fill(CommandSourceStack source, double amount) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.literal("该命令需要玩家执行"));
            return 0;
        }
        HitResult hit = player.pick(10.0D, 0.0F, false);
        if (!(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK) {
            source.sendFailure(Component.literal("请对准一个方块"));
            return 0;
        }
        IEnergyContainer container = player.level().getCapability(
                ACCapabilities.PE_CONTAINER, blockHit.getBlockPos(), blockHit.getDirection().getOpposite());
        if (container == null) {
            source.sendFailure(Component.literal("该方块不存储 PE"));
            return 0;
        }
        float overflow = container.addEnergy((float) amount);
        source.sendSuccess(() -> Component.literal(String.format("已充能，当前 %.1f / %d（溢出 %.1f）",
                container.getContainedEnergy(), container.getMaxEnergy(), overflow)), false);
        return 1;
    }

    // ---------------------------------------------------------------- 知识

    private static PlayerKnowledge knowledgeOf(CommandSourceStack source) {
        Player player = source.getPlayer();
        return player == null ? null : player.getData(ACDataAttachments.KNOWLEDGE);
    }

    private static int listKnowledge(CommandSourceStack source) {
        Player player = source.getPlayer();
        PlayerKnowledge knowledge = knowledgeOf(source);
        if (player == null || knowledge == null) {
            source.sendFailure(Component.literal("该命令需要玩家执行"));
            return 0;
        }
        source.sendSuccess(() -> Component.literal(String.format("知识等级 %d | 条目 %d 条 | 实体 %d / 维度 %d / 群系 %d",
                knowledge.getLevel(),
                ResearchRegistry.instance().getResearchItems().size(),
                knowledge.getTriggers(UnlockType.ENTITY).size(),
                knowledge.getTriggers(UnlockType.DIMENSION).size(),
                knowledge.getTriggers(UnlockType.BIOME).size()))
                .withStyle(ChatFormatting.GOLD), false);
        for (IResearchItem entry : ResearchRegistry.instance().getResearchItems()) {
            boolean unlocked = knowledge.canUnlock(entry, player);
            String line = String.format("%s %s [%s] Lv.%d",
                    unlocked ? "✔" : "✘",
                    entry.getID(),
                    entry.getType().getSerializedName(),
                    entry.getRequiredLevel());
            source.sendSuccess(() -> Component.literal(line)
                    .withStyle(unlocked ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY), false);
        }
        return 1;
    }

    private static int unlock(CommandSourceStack source, String rawId) {
        Player player = source.getPlayer();
        PlayerKnowledge knowledge = knowledgeOf(source);
        if (player == null || knowledge == null) {
            source.sendFailure(Component.literal("该命令需要玩家执行"));
            return 0;
        }
        ResourceLocation id = ResourceLocation.tryParse(rawId);
        if (id == null) {
            source.sendFailure(Component.literal("无效的条目 id：" + rawId));
            return 0;
        }
        IResearchItem entry = ResearchRegistry.instance().getById(id);
        if (entry == null) {
            source.sendFailure(Component.literal("没有这个条目：" + rawId));
            return 0;
        }
        knowledge.complete(entry.getID());
        knowledge.sync(player);
        source.sendSuccess(() -> Component.literal("已解锁条目 " + id).withStyle(ChatFormatting.GREEN), false);
        return 1;
    }

    private static int unlockAll(CommandSourceStack source, boolean value) {
        Player player = source.getPlayer();
        PlayerKnowledge knowledge = knowledgeOf(source);
        if (player == null || knowledge == null) {
            source.sendFailure(Component.literal("该命令需要玩家执行"));
            return 0;
        }
        knowledge.unlockAll(value);
        knowledge.sync(player);
        source.sendSuccess(() -> Component.literal("全知识 = " + value).withStyle(ChatFormatting.GREEN), false);
        return 1;
    }

    private static int setPoints(CommandSourceStack source, String typeName, int value) {
        Player player = source.getPlayer();
        PlayerKnowledge knowledge = knowledgeOf(source);
        if (player == null || knowledge == null) {
            source.sendFailure(Component.literal("该命令需要玩家执行"));
            return 0;
        }
        for (KnowledgeType type : KnowledgeType.values()) {
            if (type.getSerializedName().equalsIgnoreCase(typeName)) {
                knowledge.setPoints(type, value);
                knowledge.sync(player);
                source.sendSuccess(() -> Component.literal(type.getSerializedName() + " 知识点 = " + value)
                        .withStyle(ChatFormatting.GREEN), false);
                return 1;
            }
        }
        source.sendFailure(Component.literal("未知分支：" + typeName));
        return 0;
    }

    private static int setLevel(CommandSourceStack source, int value) {
        Player player = source.getPlayer();
        PlayerKnowledge knowledge = knowledgeOf(source);
        if (player == null || knowledge == null) {
            source.sendFailure(Component.literal("该命令需要玩家执行"));
            return 0;
        }
        knowledge.setLevel(value);
        knowledge.sync(player);
        source.sendSuccess(() -> Component.literal("知识等级 = " + value).withStyle(ChatFormatting.GREEN), false);
        return 1;
    }

    private static int trigger(CommandSourceStack source, String typeName, String key) {
        Player player = source.getPlayer();
        PlayerKnowledge knowledge = knowledgeOf(source);
        if (player == null || knowledge == null) {
            source.sendFailure(Component.literal("该命令需要玩家执行"));
            return 0;
        }
        for (UnlockType type : UnlockType.values()) {
            if (type.getSerializedName().equalsIgnoreCase(typeName)) {
                knowledge.trigger(type, key);
                knowledge.sync(player);
                source.sendSuccess(() -> Component.literal("已记录触发器 " + type.getSerializedName() + " = " + key)
                        .withStyle(ChatFormatting.GREEN), false);
                return 1;
            }
        }
        source.sendFailure(Component.literal("未知条件类型：" + typeName));
        return 0;
    }

    // ---------------------------------------------------------------- 仪式

    private static int fillHand(CommandSourceStack source, double amount) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.literal("该命令需要玩家执行"));
            return 0;
        }
        ItemStack held = player.getMainHandItem();
        if (held.isEmpty()) {
            source.sendFailure(Component.literal("主手是空的"));
            return 0;
        }
        float overflow = ItemPE.add(held, (float) amount);
        source.sendSuccess(() -> Component.literal(String.format("手持物品 PE：%.1f / %.0f（溢出 %.1f）",
                ItemPE.get(held), ItemPE.capacity(held), overflow)).withStyle(ChatFormatting.AQUA), false);
        return 1;
    }

    private static int listRituals(CommandSourceStack source) {
        Collection<NecronomiconRitual> rituals = RitualRegistry.instance().getAll();
        source.sendSuccess(() -> Component.literal("已注册仪式 " + rituals.size() + " 个")
                .withStyle(ChatFormatting.GOLD), false);
        for (NecronomiconRitual ritual : rituals) {
            String line = String.format("%s | 书 %d 册 | PE %.0f | 供品 %d 件 | %s",
                    ritual.getId(),
                    ritual.getBookType(),
                    ritual.getRequiredEnergy(),
                    ritual.getOfferings().size(),
                    ritual.getDimension() == null ? "任意维度" : ritual.getDimension().toString());
            source.sendSuccess(() -> Component.literal(line).withStyle(ChatFormatting.GRAY), false);
        }
        return 1;
    }

    private static int ritualHere(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.literal("该命令需要玩家执行"));
            return 0;
        }
        BlockPos center = player.blockPosition();
        RitualAltarBlockEntity altar = null;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-8, -4, -8), center.offset(8, 4, 8))) {
            if (player.level().getBlockEntity(pos) instanceof RitualAltarBlockEntity found) {
                altar = found;
                break;
            }
        }
        if (altar == null) {
            source.sendFailure(Component.literal("附近 8 格内没有仪式祭坛"));
            return 0;
        }
        RitualAltarBlockEntity finalAltar = altar;
        source.sendSuccess(() -> Component.literal("祭坛位置 " + finalAltar.getBlockPos()
                + (finalAltar.isPerformingRitual() ? "（仪式进行中）" : "")).withStyle(ChatFormatting.AQUA), false);

        List<RitualPedestalBlockEntity> pedestals = RitualUtil.findPedestals(player.level(), altar.getBlockPos());
        if (pedestals == null) {
            source.sendFailure(Component.literal("八个基座没有摆齐（东南西北各 3 格，四个斜角各 2 格）"));
            return 0;
        }
        List<ItemStack> stacks = pedestals.stream().map(RitualPedestalBlockEntity::getStored).toList();
        source.sendSuccess(() -> Component.literal("基座供品：" + stacks.stream()
                .map(stack -> stack.isEmpty() ? "空" : stack.getHoverName().getString())
                .toList()), false);
        NecronomiconRitual matched = RitualRegistry.instance()
                .find(player.level().dimension().location(), 1, stacks);
        source.sendSuccess(() -> Component.literal("匹配仪式：" + (matched == null ? "无" : matched.getId()))
                .withStyle(matched == null ? ChatFormatting.RED : ChatFormatting.GREEN), false);
        return 1;
    }

    // ------------------------------------------------------------ 能量之地

    private static int structureHere(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.literal("该命令需要玩家执行"));
            return 0;
        }
        BlockPos center = player.blockPosition();
        MultiblockBlockEntity core = null;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-12, -6, -12), center.offset(12, 6, 12))) {
            if (player.level().getBlockEntity(pos) instanceof MultiblockBlockEntity found) {
                core = found;
                break;
            }
        }
        if (core == null) {
            source.sendFailure(Component.literal("附近 12 格内没有成型的能量之地"));
            return 0;
        }
        MultiblockBlockEntity finalCore = core;
        IPlaceOfPower place = core.getMultiblock();
        source.sendSuccess(() -> Component.literal("能量之地 " + finalCore.getBlockPos()
                + (place == null ? "（结构已失效）" : "（" + place.getId() + "）"))
                .withStyle(place == null ? ChatFormatting.RED : ChatFormatting.AQUA), false);
        source.sendSuccess(() -> Component.literal(String.format("范围增幅 +%.0f | PE %.1f",
                finalCore.getAmplifier(AmplifierType.RANGE),
                finalCore instanceof com.shinoow.abyssalcraft.api.energy.IEnergyContainer container
                        ? container.getContainedEnergy() : 0.0F)).withStyle(ChatFormatting.GRAY), false);

        int statues = 0;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos statuePos = finalCore.getBlockPos().relative(direction);
            if (player.level().getBlockEntity(statuePos)
                    instanceof com.shinoow.abyssalcraft.common.blockentity.StatueBlockEntity statue) {
                if (statue.isInMultiblock()) {
                    statues++;
                }
                float structure = statue.getRangeAmplifier();
                String charm = statue.getActiveAmplifier() == null
                        ? "无符咒"
                        : statue.getActiveAmplifier().getUnlocalizedName()
                                + (statue.getActiveDeity() == null ? "" : "/" + statue.getActiveDeity().getUnlocalizedName())
                                + " +" + trimmed(statue.getAmplifier(statue.getActiveAmplifier()));
                source.sendSuccess(() -> Component.literal(String.format("  %s %s | 符咒 %s | 结构 +%.0f",
                        player.level().getBlockState(statuePos).getBlock().getName().getString(),
                        statue.isInMultiblock() ? "已接入" : "未接入", charm, structure))
                        .withStyle(statue.isInMultiblock() ? ChatFormatting.GREEN : ChatFormatting.RED), false);
            }
        }
        int count = statues;
        source.sendSuccess(() -> Component.literal("接入雕像 " + count + " / 4")
                .withStyle(count == 4 ? ChatFormatting.GREEN : ChatFormatting.GOLD), false);
        return 1;
    }

    private static String trimmed(float value) {
        return value == Math.round(value) ? String.valueOf((int) value) : String.valueOf(value);
    }

    /** 在玩家脚下搭建一座基础能量之地，方便验收（只铺结构，不消耗材料）。 */
    private static int buildStructure(CommandSourceStack source, String deity) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.literal("该命令需要玩家执行"));
            return 0;
        }
        String id = deity.contains(":") ? deity : "abyssalcraft:" + deity;
        var key = net.minecraft.resources.ResourceLocation.tryParse(id);
        var block = key == null ? null : net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(key);
        if (block == null || !(block instanceof com.shinoow.abyssalcraft.common.block.StatueBlock)) {
            source.sendFailure(Component.literal("不是雕像：" + deity));
            return 0;
        }
        var level = player.serverLevel();
        BlockPos center = player.blockPosition().below(2);
        for (int y = 0; y >= -2; y--) {
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    level.setBlockAndUpdate(center.offset(x, y, z), ACBlocks.MONOLITHSTONE.get().defaultBlockState());
                }
            }
        }
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            level.setBlockAndUpdate(center.below().relative(direction), ACBlocks.MONOLITHSTONE.get().defaultBlockState());
        }
        for (BlockPos corner : new BlockPos[]{
                center.offset(1, -1, 1), center.offset(1, -1, -1),
                center.offset(-1, -1, 1), center.offset(-1, -1, -1)}) {
            level.setBlockAndUpdate(corner, ACBlocks.MONOLITH_PILLAR.get().defaultBlockState());
        }
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            level.setBlockAndUpdate(center.relative(direction),
                    block.defaultBlockState().setValue(
                            net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING,
                            direction.getOpposite()));
        }
        source.sendSuccess(() -> Component.literal("已搭建基础能量之地，把死灵之书拿在手上右键中央独石块即可成型")
                .withStyle(ChatFormatting.GREEN), false);
        return 1;
    }


    /** 列出撕裂能量条目，验证登记表是否装载成功。 */
    private static int listRending(CommandSourceStack source) {
        var rendings = com.shinoow.abyssalcraft.api.rending.RendingRegistry.instance().getRendings();
        source.sendSuccess(() -> Component.literal("Rendings: " + rendings.size())
                .withStyle(ChatFormatting.AQUA), false);
        for (var rending : rendings) {
            String dim = rending.getDimension() == null ? "any" : rending.getDimension().location().toString();
            source.sendSuccess(() -> Component.literal(" - " + rending.getName()
                    + " energy=" + rending.getMaxEnergy()
                    + " -> " + rending.getOutput().getHoverName().getString()
                    + " [" + dim + "]").withStyle(ChatFormatting.GRAY), false);
        }
        return rendings.size();
    }


    /** 列出铁砧锻造条目，方便核对登记表是否装载。 */
    private static int listForging(CommandSourceStack source) {
        var recipes = com.shinoow.abyssalcraft.api.recipe.AnvilForgingRecipes.instance().getRecipes();
        source.sendSuccess(() -> Component.literal("Forgings: " + recipes.size())
                .withStyle(ChatFormatting.AQUA), false);
        recipes.stream().limit(6).forEach(r -> source.sendSuccess(() -> Component.literal(" - "
                + r.getInput1().getHoverName().getString() + " + "
                + r.getInput2().getHoverName().getString() + " -> "
                + r.getOutput().getHoverName().getString() + " (" + r.getPrice() + " lvl)")
                .withStyle(ChatFormatting.GRAY), false));
        return recipes.size();
    }
}

