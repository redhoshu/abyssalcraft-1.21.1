package com.shinoow.abyssalcraft.common.worldgen;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.shinoow.abyssalcraft.registry.ACBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/**
 * 多拼片模板结构（M10）：查加罗斯巢穴、扎哈尔神殿、奥莫托城建物。
 * <p>
 * 原作这些结构都是「若干 {@code .nbt} 模板按固定偏移叠起来」，偏移量逐条照抄 1.12 的
 * {@code addBlocksToWorld} 调用；模板里的数据方块标记由 {@link #handleMarker} 处理。
 */
public abstract class ACLegacyMultiPartStructure extends ACLegacyStructure {

    protected record Part(String path, BlockPos offset) {
    }

    /** 世界生成期使用的写入目标（WorldGenRegion），手动触发落位时为 null。 */
    private net.minecraft.world.level.LevelAccessor writeTarget;

    protected ACLegacyMultiPartStructure() {
        super();
    }

    protected abstract List<Part> parts(ServerLevel level, RandomSource random);

    @Override
    protected String templatePath(RandomSource random) {
        return ""; // 多拼片结构不使用单模板入口
    }

    protected abstract String markerGroup(RandomSource random);

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        if (!ACWorldgenGate.allowed(this)) {
            return false;
        }
        WorldGenLevel level = context.level();
        if (!(level instanceof ServerLevel server)) {
            return false;
        }
        RandomSource random = context.random();
        // 世界生成期必须把方块写进 WorldGenRegion，直接写 ServerLevel 会在区块生成中触发跨区块加载而死锁
        this.writeTarget = context.level();
        try {
            return placeAt(server, context.origin().offset(baseOffset(random)), random);
        } finally {
            this.writeTarget = null;
        }
    }

    /**
     * 在指定坐标手动落位整套拼片。
     * <p>
     * 原作里查加罗斯巢穴、扎哈尔神殿都不是按区块随机生成的，而是由某个触发点直接
     * {@code new ChagarothLair().generate(...)}（封印锁 / 奥莫索原点）——这里给出同样的入口。
     */
    public boolean placeAt(ServerLevel server, BlockPos origin, RandomSource random) {
        net.minecraft.world.level.LevelAccessor target = this.writeTarget != null ? this.writeTarget : server;
        List<Part> parts = parts(server, random);
        boolean placedAny = false;
        for (Part part : parts) {
            BlockPos at = origin.offset(part.offset());
            Optional<StructureTemplate> template = server.getStructureManager()
                    .get(ResourceLocation.fromNamespaceAndPath("abyssalcraft", part.path()));
            if (template.isEmpty()) {
                continue;
            }
            StructurePlaceSettings settings = new StructurePlaceSettings().setIgnoreEntities(true).setRandom(random);
            if (!template.get().placeInWorld((net.minecraft.world.level.ServerLevelAccessor) target, at, at, settings, random, Block.UPDATE_CLIENTS)) {
                continue;
            }
            placedAny = true;
            JsonObject markers = markers(server, part.path());
            if (markers != null && markers.has("markers")) {
                JsonArray array = markers.getAsJsonArray("markers");
                for (JsonElement element : array) {
                    JsonObject marker = element.getAsJsonObject();
                    String meta = marker.has("meta") ? marker.get("meta").getAsString() : "";
                    JsonArray rel = marker.getAsJsonArray("pos");
                    BlockPos markerPos = at.offset(rel.get(0).getAsInt(), rel.get(1).getAsInt(), rel.get(2).getAsInt());
                    // 未生成的区块不处理标记，避免世界生成期跨区块加载死锁
                    if (!server.isLoaded(markerPos)) {
                        continue;
                    }
                    handleMarker(server, random, markerPos, meta);
                }
            }
        }
        if (placedAny) {
            afterPlace(server, random, origin, parts);
        }
        return placedAny;
    }

    /** 按「结构原点」语义手动落位（自动套用 {@link #baseOffset}），与特征放置完全一致。 */
    public boolean placeAtOrigin(ServerLevel server, BlockPos origin, RandomSource random) {
        return placeAt(server, origin.offset(baseOffset(random)), random);
    }

    /** 整体落位后的补丁（例如查加罗斯巢穴的裂纹砖替换）。 */
    protected void afterPlace(ServerLevel level, RandomSource random, BlockPos origin, List<Part> parts) {
    }

    protected BlockPos baseOffset(RandomSource random) {
        return BlockPos.ZERO;
    }

    protected JsonObject markers(ServerLevel level, String path) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath("abyssalcraft", "structure_markers/" + path + ".json");
        Optional<Resource> resource = level.getServer().getResourceManager().getResource(id);
        if (resource.isEmpty()) {
            return null;
        }
        try (var reader = resource.get().openAsReader()) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        } catch (Exception exception) {
            return null;
        }
    }

    // ------------------------------------------------------------------ 查加罗斯巢穴

    /** 查加罗斯巢穴（原作 {@code chagarothlair}）：六个拼片叠出一座深入地下的要塞。 */
    public static class ChagarothLair extends ACLegacyMultiPartStructure {

        @Override
        protected List<Part> parts(ServerLevel level, RandomSource random) {
            // 原作先 top，然后 pos = pos.add(0,-9,-17)，后续偏移都基于这个移动后的 pos
            BlockPos shift = new BlockPos(0, -9, -17);
            List<Part> parts = new ArrayList<>();
            parts.add(new Part("chagarothlair/chagarothlair_top", new BlockPos(-6, -5, -23)));
            parts.add(new Part("chagarothlair/chagarothlair_front", shift.offset(-8, -2, -22)));
            parts.add(new Part("chagarothlair/chagarothlair_middle", shift.offset(-8, -17, -54)));
            parts.add(new Part("chagarothlair/chagarothlair_middle_left", shift.offset(-24, 1, -41)));
            parts.add(new Part("chagarothlair/chagarothlair_middle_right", shift.offset(9, 1, -41)));
            parts.add(new Part("chagarothlair/chagarothlair_back", shift.offset(-9, -18, -84)));
            return parts;
        }

        @Override
        protected String markerGroup(RandomSource random) {
            return "chagarothlair";
        }

        @Override
        protected void afterPlace(ServerLevel level, RandomSource random, BlockPos origin, List<Part> parts) {
            // 原作处理器：恐惧石砖有 30% 概率换成裂纹版本
            BlockState brick = ACBlocks.DREADSTONE_BRICK.get().defaultBlockState();
            BlockState cracked = ACBlocks.CRACKED_DREADSTONE_BRICK.get().defaultBlockState();
            BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
            for (int x = -42; x <= 32; x++) {
                for (int y = -30; y <= 6; y++) {
                    for (int z = -104; z <= 0; z++) {
                        cursor.set(origin.getX() + x, origin.getY() + y, origin.getZ() + z);
                        if (!level.getBlockState(cursor).is(ACBlocks.DREADSTONE_BRICK.get())) {
                            continue;
                        }
                        if (random.nextInt(10) <= 3) {
                            level.setBlock(cursor, cracked, Block.UPDATE_CLIENTS);
                        }
                    }
                }
            }
        }

        @Override
        protected void handleMarker(ServerLevel level, RandomSource random, BlockPos pos, String meta) {
            if (!"chest".equals(meta)) {
                return;
            }
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            BlockPos chestPos = pos.below();
            if (!(level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest)) {
                return;
            }
            ItemStack treasure = new ItemStack(Items.DIRT);
            treasure.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,
                    Component.literal("The Legendary Treasure of The Dreadlands")
                            .withStyle(style -> style.withColor(net.minecraft.ChatFormatting.GOLD)));
            chest.setItem(13, treasure);
        }
    }

    /** 查加罗斯巢穴入口（原作 {@code StructureLairEntrance}）：恐惧之海海底的封印门。 */
    public static class ChagarothEntrance extends ACLegacyMultiPartStructure {

        @Override
        protected List<Part> parts(ServerLevel level, RandomSource random) {
            return List.of(new Part("chagarothlair/chagarothlair_entrance", BlockPos.ZERO));
        }

        @Override
        protected String markerGroup(RandomSource random) {
            return "chagarothlair";
        }
    }

    // ------------------------------------------------------------------ 扎哈尔神殿

    /** 扎哈尔神殿（原作 {@code StructureJzaharTemple}）：七块拼片拼成的巨型神殿。 */
    public static class JzaharTemple extends ACLegacyMultiPartStructure {

        @Override
        protected BlockPos baseOffset(RandomSource random) {
            return new BlockPos(-4, -2, -1);
        }

        @Override
        protected List<Part> parts(ServerLevel level, RandomSource random) {
            List<Part> parts = new ArrayList<>();
            parts.add(new Part("temple/jzahartemple_front_right", new BlockPos(-32, 0, 0)));
            parts.add(new Part("temple/jzahartemple_front_middle", BlockPos.ZERO));
            parts.add(new Part("temple/jzahartemple_front_left", new BlockPos(32, 0, 0)));
            parts.add(new Part("temple/jzahartemple_middle_right", new BlockPos(-32, 0, 32)));
            parts.add(new Part("temple/jzahartemple_middle_middle", new BlockPos(0, 0, 32)));
            parts.add(new Part("temple/jzahartemple_middle_left", new BlockPos(32, 0, 32)));
            parts.add(new Part("temple/jzahartemple_back", new BlockPos(-9, 0, 64)));
            return parts;
        }

        @Override
        protected String markerGroup(RandomSource random) {
            return "temple";
        }
    }

    // ------------------------------------------------------------------ 奥莫托城

    /** 奥莫托城的单体建筑（原作 {@code StructureCity} 挑模板后落位的那一步）。 */
    public static class OmotholBuilding extends ACLegacyMultiPartStructure {

        private static final String[] BUILDINGS = {
                "omothol/bar", "omothol/blacksmith", "omothol/church", "omothol/crates_1", "omothol/crates_2",
                "omothol/crates_3", "omothol/crates_4", "omothol/farm", "omothol/farmhouse", "omothol/house",
                "omothol/library", "omothol/storage"
        };

        private final int forced;

        public OmotholBuilding() {
            this(-1);
        }

        public OmotholBuilding(int forced) {
            this.forced = forced;
        }

        @Override
        protected List<Part> parts(ServerLevel level, RandomSource random) {
            int index = forced >= 0 ? Math.min(forced, BUILDINGS.length - 1) : random.nextInt(BUILDINGS.length);
            return List.of(new Part(BUILDINGS[index], BlockPos.ZERO));
        }

        @Override
        protected String markerGroup(RandomSource random) {
            return "omothol";
        }

        @Override
        protected void handleMarker(ServerLevel level, RandomSource random, BlockPos pos, String meta) {
            switch (meta) {
                case "chest" -> level.setBlock(pos, ACBlocks.WOODEN_CRATE.get().defaultBlockState(), Block.UPDATE_ALL);
                case "remnant" -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                default -> {
                }
            }
        }
    }

    /** 奥莫托城大神殿（原作 {@code StructureTemple}）。 */
    public static class OmotholTemple extends ACLegacyMultiPartStructure {

        @Override
        protected List<Part> parts(ServerLevel level, RandomSource random) {
            return List.of(new Part("omothol/temple", BlockPos.ZERO));
        }

        @Override
        protected String markerGroup(RandomSource random) {
            return "omothol";
        }

        @Override
        protected void handleMarker(ServerLevel level, RandomSource random, BlockPos pos, String meta) {
            if ("chest".equals(meta)) {
                level.setBlock(pos, ACBlocks.WOODEN_CRATE.get().defaultBlockState(), Block.UPDATE_ALL);
            } else if ("remnant".equals(meta)) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            }
        }
    }

    /** 奥莫托城高塔（原作 {@code StructureTower}）：塔身 + 塔顶两段。 */
    public static class OmotholTower extends ACLegacyMultiPartStructure {

        @Override
        protected List<Part> parts(ServerLevel level, RandomSource random) {
            return List.of(new Part("omothol/tower_1", BlockPos.ZERO),
                    new Part("omothol/tower_2", new BlockPos(0, 32, 0)));
        }

        @Override
        protected String markerGroup(RandomSource random) {
            return "omothol";
        }
    }

    /** 奥莫托城仓库（原作 {@code StructureStorage}）。 */
    public static class OmotholStorage extends ACLegacyMultiPartStructure {

        @Override
        protected List<Part> parts(ServerLevel level, RandomSource random) {
            return List.of(new Part("omothol/storage", BlockPos.ZERO));
        }

        @Override
        protected String markerGroup(RandomSource random) {
            return "omothol";
        }
    }
}
