package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.common.block.PeDeviceBlock;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 106 批探针（{@code -Prelay106probe=true}）：能量中继器的 6 向碰撞箱 + 手搭模型 + 维度贴图。
 * <p>
 * 原作 {@code BlockEnergyRelay#getBoundingBox} 给六个朝向各一个薄盒子（厚 0.6 格、横向 0.1–0.9），
 * blockstates/energyrelay.json 是 6 向 variant，模型是 Blockbench 手搭的 20 段结构（石框 + 绿玻璃 + 十字指针），
 * 四个维度款只是把 {@code #4} 换成该维度的石头贴图。
 */
@EventBusSubscriber
public final class Relay106Probe {

    private static final int[] OK = {0};
    private static final int[] BAD = {0};

    private Relay106Probe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!Boolean.getBoolean("abyssalcraft.relay106probe")) {
            return;
        }
        ServerLevel level = event.getServer().overworld();

        // --- 碰撞箱：六向逐条比对原作数值 ---
        checkShape(level, ACBlocks.PE_RELAY.get(), Direction.EAST, 0.0, 0.1, 0.1, 0.6, 0.9, 0.9);
        checkShape(level, ACBlocks.PE_RELAY.get(), Direction.WEST, 0.4, 0.1, 0.1, 1.0, 0.9, 0.9);
        checkShape(level, ACBlocks.PE_RELAY.get(), Direction.SOUTH, 0.1, 0.1, 0.0, 0.9, 0.9, 0.6);
        checkShape(level, ACBlocks.PE_RELAY.get(), Direction.NORTH, 0.1, 0.1, 0.4, 0.9, 0.9, 1.0);
        checkShape(level, ACBlocks.PE_RELAY.get(), Direction.UP, 0.1, 0.0, 0.1, 0.9, 0.6, 0.9);
        checkShape(level, ACBlocks.PE_RELAY.get(), Direction.DOWN, 0.1, 0.4, 0.1, 0.9, 1.0, 0.9);
        // 四个维度款共用同一份形状
        checkShape(level, ACBlocks.OVERWORLD_ENERGY_RELAY.get(), Direction.NORTH, 0.1, 0.1, 0.4, 0.9, 0.9, 1.0);
        checkShape(level, ACBlocks.OMOTHOL_ENERGY_RELAY.get(), Direction.UP, 0.1, 0.0, 0.1, 0.9, 0.6, 0.9);

        // --- 非中继器的 PE 机器仍是整格 ---
        Block pedestal = ACBlocks.OVERWORLD_ENERGY_PEDESTAL.get();
        VoxelShape full = pedestal.defaultBlockState()
                .getShape(level, new BlockPos(0, 0, 0), CollisionContext.empty());
        AABB bounds = full.bounds();
        check("pedestal stays full cube",
                Math.abs(bounds.minX) < 1.0E-4 && Math.abs(bounds.maxX - 1.0) < 1.0E-4,
                bounds.toString());

        // --- 资源：blockstate / 模型 / 贴图 ---
        Path gen = Path.of("src", "generated", "resources", "assets", "abyssalcraft");
        Path main = Path.of("src", "main", "resources", "assets", "abyssalcraft");
        if (!Files.exists(gen)) {
            gen = Path.of("..", "src", "generated", "resources", "assets", "abyssalcraft");
            main = Path.of("..", "src", "main", "resources", "assets", "abyssalcraft");
        }

        String peRelayState = read(gen.resolve("blockstates/pe_relay.json"));
        check("pe_relay has 6 variants", count(peRelayState, "\"model\"") == 6, "" + count(peRelayState, "\"model\""));
        check("pe_relay points to energyrelay model",
                peRelayState.contains("abyssalcraft:block/energyrelay") && !peRelayState.contains("energycontainer"),
                "wrong model");
        check("pe_relay up/down rotated",
                peRelayState.contains("\"x\": -90") && peRelayState.contains("\"x\": 90"), "missing x rotation");

        String[][] tiered = {
                {"overworld_energy_relay", "minecraft:block/stone"},
                {"abyssal_wasteland_energy_relay", "abyssalcraft:block/as"},
                {"dreadlands_energy_relay", "abyssalcraft:block/drs"},
                {"omothol_energy_relay", "abyssalcraft:block/os"},
        };
        for (String[] spec : tiered) {
            String state = read(gen.resolve("blockstates/" + spec[0] + ".json"));
            check(spec[0] + " 6 variants", count(state, "\"model\"") == 6, "" + count(state, "\"model\""));
            check(spec[0] + " up/down rotated", state.contains("\"x\": -90"), "missing x -90");
            String model = read(gen.resolve("models/block/" + spec[0] + "_model.json"));
            check(spec[0] + " texture 4 = " + spec[1],
                    model.contains("\"parent\": \"abyssalcraft:block/tiered_energyrelay\"")
                            && model.contains(spec[1]),
                    model.replace("\n", " "));
        }

        // 手搭模型本体：20 段（原作 energyrelay.json 是 20 个 elements）
        String handModel = read(main.resolve("models/block/energyrelay.json"));
        check("energyrelay model 23 elements", count(handModel, "\"name\"") == 23, "" + count(handModel, "\"name\""));
        check("energyrelay model uses green glass", handModel.contains("abyssalcraft:block/pe/tinted_green"), "missing");
        String tieredModel = read(main.resolve("models/block/tiered_energyrelay.json"));
        check("tiered model uses extra glass", tieredModel.contains("abyssalcraft:block/pe/extra"), "missing");

        // 贴图
        check("tinted_green.png exists", Files.exists(main.resolve("textures/block/pe/tinted_green.png")), "missing");
        check("extra.png exists", Files.exists(main.resolve("textures/block/pe/extra.png")), "missing");

        // 物品模型：手写的那 5 个（带 display，parent 指向手搭块模型）
        check("item pe_relay parent", read(main.resolve("models/item/pe_relay.json"))
                .contains("\"parent\": \"abyssalcraft:block/energyrelay\""), "wrong parent");
        check("item omothol_energy_relay texture 4", read(main.resolve("models/item/omothol_energy_relay.json"))
                .contains("\"4\": \"abyssalcraft:block/os\""), "wrong texture");

        log("===== checked=" + OK[0] + " diff=" + BAD[0] + " =====");
    }

    private static void checkShape(ServerLevel level, Block block, Direction facing,
                                   double x1, double y1, double z1, double x2, double y2, double z2) {
        BlockState state = block.defaultBlockState();
        if (!state.hasProperty(PeDeviceBlock.FACING)) {
            check("shape " + block, false, "no FACING property");
            return;
        }
        state = state.setValue(PeDeviceBlock.FACING, facing);
        AABB bounds = state.getShape(level, new BlockPos(0, 0, 0), CollisionContext.empty()).bounds();
        boolean ok = near(bounds.minX, x1) && near(bounds.minY, y1) && near(bounds.minZ, z1)
                && near(bounds.maxX, x2) && near(bounds.maxY, y2) && near(bounds.maxZ, z2);
        check("shape " + net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(block).toString() + " " + facing, ok, bounds.toString());
        // 顺便确认不是整格
        check("shape " + facing + " not full cube", !(near(bounds.minX, 0) && near(bounds.maxX, 1)
                && near(bounds.minY, 0) && near(bounds.maxY, 1)), bounds.toString());
    }

    private static boolean near(double a, double b) {
        return Math.abs(a - b) < 1.0E-4;
    }

    private static String read(Path path) {
        try {
            return Files.exists(path) ? Files.readString(path) : "";
        } catch (Exception e) {
            return "";
        }
    }

    private static int count(String text, String needle) {
        int n = 0;
        int at = text.indexOf(needle);
        while (at >= 0) {
            n++;
            at = text.indexOf(needle, at + needle.length());
        }
        return n;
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
        System.out.println("[T106] " + message);
    }
}
