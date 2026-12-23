package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.common.machine.MachineBlock;
import com.shinoow.abyssalcraft.common.machine.MachineBlockEntity;
import com.shinoow.abyssalcraft.common.machine.StateTransformerBlock;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 103 批探针（{@code -Pstatetransformer103probe=true}）：状态转换器的 {@code tablet} 状态。
 * <p>
 * 原作 {@code BlockStateTransformer}：状态是 {@code facing} + {@code tablet}，{@code tablet} 取
 * 「槽 0 是否非空」，blockstates 的 {@code tablet=true} 变体在基座上叠一份 {@code stonetablet} 子模型。
 * <p>
 * 顺带核一遍模型资源：所有 {@code models/block/*.json} 里不允许残留 {@code "#-1"} 纹理引用
 * （1.12 用它表示「该面不渲染」，1.21 会把它当成缺失纹理渲染成紫黑），以及
 * {@code statetransformer_tablet.json} 必须是「基座 16 段 + 石板 2 段」的合并模型。
 */
@EventBusSubscriber
public final class StateTransformer103Probe {

    private static final int[] OK = {0};
    private static final int[] BAD = {0};

    private StateTransformer103Probe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!Boolean.getBoolean("abyssalcraft.statetransformer103probe")) {
            return;
        }
        MinecraftServer server = event.getServer();
        var level = server.overworld();
        BlockState raw = ACBlocks.STATE_TRANSFORMER.get().defaultBlockState();

        // --- 状态定义 ---
        check("has tablet", raw.hasProperty(StateTransformerBlock.TABLET), "false");
        check("tablet defaults false", !raw.getValue(StateTransformerBlock.TABLET), "true");
        check("facing defaults north",
                raw.getValue(HorizontalDirectionalBlock.FACING) == Direction.NORTH,
                "" + raw.getValue(HorizontalDirectionalBlock.FACING));
        check("inherits active", raw.hasProperty(MachineBlock.ACTIVE), "false");
        check("no tilted", !raw.hasProperty(MachineBlock.TILTED), "true");

        // --- 槽 0 放石板 → tablet=true；取走 → false ---
        BlockPos pos = new BlockPos(8, 100, 8);
        level.setBlockAndUpdate(pos, raw);
        if (!(level.getBlockEntity(pos) instanceof MachineBlockEntity machine)) {
            check("block entity", false, "null");
            log("===== checked=" + OK[0] + " diff=" + BAD[0] + " =====");
            return;
        }
        machine.items().setStackInSlot(0, new ItemStack(com.shinoow.abyssalcraft.registry.ACItems.STONE_TABLET.get()));
        BlockState planted = level.getBlockState(pos);
        check("tablet true after insert",
                planted.hasProperty(StateTransformerBlock.TABLET)
                        && planted.getValue(StateTransformerBlock.TABLET),
                planted.toString());

        machine.items().setStackInSlot(0, ItemStack.EMPTY);
        BlockState emptied = level.getBlockState(pos);
        check("tablet false after extract",
                emptied.hasProperty(StateTransformerBlock.TABLET)
                        && !emptied.getValue(StateTransformerBlock.TABLET),
                emptied.toString());

        // 网格里的东西（slot>0）不该影响 tablet
        machine.items().setStackInSlot(1, new ItemStack(net.minecraft.world.item.Items.STONE, 3));
        check("grid does not set tablet",
                !level.getBlockState(pos).getValue(StateTransformerBlock.TABLET),
                level.getBlockState(pos).toString());

        // --- 模型资源 ---
        Path models = Path.of("src", "main", "resources", "assets", "abyssalcraft", "models", "block");
        if (!Files.isDirectory(models)) {
            models = Path.of("..", "src", "main", "resources", "assets", "abyssalcraft", "models", "block");
        }
        if (!Files.isDirectory(models)) {
            log("[SKIP] 找不到模型目录，跳过资源检查");
        } else {
            int withBad = 0;
            int total = 0;
            try (var stream = Files.list(models)) {
                for (Path file : stream.filter(p -> p.toString().endsWith(".json")).toList()) {
                    total++;
                    if (Files.readString(file).contains("#-1")) {
                        withBad++;
                    }
                }
            } catch (Exception e) {
                log("[WARN] 读取模型目录失败: " + e);
            }
            check("no #-1 in " + total + " models", withBad == 0, "files=" + withBad);

            Path merged = models.resolve("statetransformer_tablet.json");
            check("tablet model exists", Files.exists(merged), "missing");
            if (Files.exists(merged)) {
                try {
                    String json = Files.readString(merged);
                    int elements = countOccurrences(json, "\"name\":");
                    // 基座 17 段（bottom + base1..5 + pillar1..4 + top1..3 + overlay1..4）+ 石板 2 段
                    check("tablet model has 19 elements", elements == 19, "elements=" + elements);
                    check("tablet model keeps base textures",
                            json.contains("abyssalcraft:block/statetransformer_front"), "missing");
                } catch (Exception e) {
                    check("tablet model readable", false, "" + e);
                }
            }
        }

        // 生成出来的方块状态是否把 tablet 两变体都指向了正确模型
        Path states = Path.of("src", "generated", "resources", "assets", "abyssalcraft", "blockstates",
                "state_transformer.json");
        if (!Files.isDirectory(Path.of("src", "generated"))) {
            states = Path.of("..", "src", "generated", "resources", "assets", "abyssalcraft", "blockstates",
                    "state_transformer.json");
        }
        if (Files.exists(states)) {
            try {
                String json = Files.readString(states);
                check("blockstate mentions tablet=true", json.contains("tablet=true"), "missing");
                check("blockstate points to base model",
                        json.contains("abyssalcraft:block/statetransformer\""), "missing");
                check("blockstate points to tablet model",
                        json.contains("abyssalcraft:block/statetransformer_tablet"), "missing");
                check("blockstate has 16 variants", countOccurrences(json, "\"model\":") == 16,
                        "variants=" + countOccurrences(json, "\"model\":"));
            } catch (Exception e) {
                check("blockstate readable", false, "" + e);
            }
        } else {
            log("[SKIP] 找不到生成的 blockstate，跳过");
        }

        level.removeBlock(pos, false);
        log("===== checked=" + OK[0] + " diff=" + BAD[0] + " =====");
    }

    private static int countOccurrences(String haystack, String needle) {
        int count = 0;
        int index = 0;
        while ((index = haystack.indexOf(needle, index)) >= 0) {
            count++;
            index += needle.length();
        }
        return count;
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
        System.out.println("[T103] " + message);
    }
}
