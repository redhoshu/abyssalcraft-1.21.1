package com.shinoow.abyssalcraft.common.worldgen;

import java.util.List;
import java.util.Optional;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.shinoow.abyssalcraft.common.blockentity.ShoggothBiomassBlockEntity;
import com.shinoow.abyssalcraft.config.ACConfig;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACItems;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.AlwaysTrueTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.ProcessorRule;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/**
 * 模板类结构的公共基类：负责从 1.12 迁移过来的 {@code .nbt} 模板落位，并把模板里的
 * 「数据方块」标记（{@code structure_block}）交给子类处理。
 * <p>
 * 原作靠 {@code Template#getDataBlocks} 拿到标记位置；这里在转换模板时把标记单独导出成
 * {@code data/abyssalcraft/structure_markers/<组>/<名>.json}，避免解析方块实体。
 */
public abstract class ACLegacyStructure extends Feature<NoneFeatureConfiguration> {

    protected ACLegacyStructure() {
        super(NoneFeatureConfiguration.CODEC);
    }

    /** 模板在 {@code data/abyssalcraft/structure} 下的路径，不含扩展名。 */
    protected abstract String templatePath(RandomSource random);

    /** 相对世界落点（已含原作 pos 偏移）的模板原点。 */
    protected BlockPos templateOrigin(RandomSource random) {
        return BlockPos.ZERO;
    }

    /** 落位前对模板方块的重映射规则（原作 ITemplateProcessor）。 */
    protected void addRules(ServerLevel level, StructurePlaceSettings settings) {
    }

    /** 处理模板中的数据方块标记。 */
    protected void handleMarker(ServerLevel level, RandomSource random, BlockPos pos, String meta) {
        if (meta.startsWith("loot:")) {
            ResourceLocation table = ResourceLocation.parse(meta.substring(5));
            if (level.getBlockEntity(pos) instanceof ChestBlockEntity chest) {
                chest.setLootTable(ResourceKey.create(Registries.LOOT_TABLE, table), random.nextLong());
            }
            return;
        }
        if (meta.startsWith("ladder:")) {
            // 模板里存的梯子是孤立状态，落位时若支撑还没放上会被判定悬空；这里按支撑重新贴一遍
            for (net.minecraft.core.Direction direction : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                BlockPos support = pos.relative(direction.getOpposite());
                if (level.getBlockState(support).isFaceSturdy(level, support, direction)) {
                    level.setBlock(pos, Blocks.LADDER.defaultBlockState()
                            .setValue(net.minecraft.world.level.block.LadderBlock.FACING, direction)
                            .setValue(net.minecraft.world.level.block.LadderBlock.WATERLOGGED, false),
                            Block.UPDATE_CLIENTS);
                    return;
                }
            }
            return;
        }
        if (meta.startsWith("torch") || meta.startsWith("redstone_torch")) {
            boolean redstone = meta.startsWith("redstone");
            Block standing = redstone ? Blocks.REDSTONE_TORCH : Blocks.TORCH;
            Block wall = redstone ? Blocks.REDSTONE_WALL_TORCH : Blocks.WALL_TORCH;
            BlockPos below = pos.below();
            if (!level.getBlockState(below).isFaceSturdy(level, below, net.minecraft.core.Direction.UP)
                    && level.getBlockState(below).getBlock() instanceof net.minecraft.world.level.block.FenceBlock) {
                // 原作允许火把立在栅栏柱顶，1.21 的栅栏不是完整支撑面；把柱顶换成砖墩保持高度与光照位置不变
                level.setBlock(below, ACBlocks.DARKSTONE_BRICK.get().defaultBlockState(), Block.UPDATE_CLIENTS);
            }
            if (level.getBlockState(below).isFaceSturdy(level, below, net.minecraft.core.Direction.UP)) {
                level.setBlock(pos, standing.defaultBlockState(), Block.UPDATE_CLIENTS);
                return;
            }
            for (net.minecraft.core.Direction direction : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                BlockPos side = pos.relative(direction);
                if (level.getBlockState(side).isFaceSturdy(level, side, direction.getOpposite())) {
                    level.setBlock(pos, wall.defaultBlockState()
                            .setValue(net.minecraft.world.level.block.WallTorchBlock.FACING, direction.getOpposite()),
                            Block.UPDATE_CLIENTS);
                    return;
                }
            }
        }
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        // 原作是代码驱动世界生成，generateXXX 配置直接生效；这里把开关收回 Feature 入口。
        if (!ACWorldgenGate.allowed(this)) {
            return false;
        }
        WorldGenLevel level = context.level();
        if (!(level instanceof ServerLevel server)) {
            return false;
        }
        // 原作 tooClose：同类结构间距不足就放弃（墓地 / 修格斯坑各一组配置）
        ACStructureSpacingRegistry.Kind kind = spacingKind();
        if (kind != null && minDistance() > 0
                && ACStructureSpacingRegistry.tooClose(server, kind, context.origin(), minDistance())) {
            return false;
        }
        boolean placed = placeAt(context, server, context.origin());
        if (placed && kind != null) {
            ACStructureSpacingRegistry.remember(server, kind, context.origin());
        }
        return placed;
    }

    /** 原作的最小间距（格）；0 表示不限制。 */
    protected int minDistance() {
        return 0;
    }

    /** 参与间距记录的类别；{@code null} 表示不记录。 */
    protected ACStructureSpacingRegistry.Kind spacingKind() {
        return null;
    }

    /** 子类可改写落点（原作对 pos 做的下沉/位移）。 */
    protected boolean placeAt(FeaturePlaceContext<NoneFeatureConfiguration> context, ServerLevel server, BlockPos contextOrigin) {
        RandomSource random = context.random();
        String path = templatePath(random);
        Optional<StructureTemplate> template = server.getStructureManager()
                .get(ResourceLocation.fromNamespaceAndPath("abyssalcraft", path));
        if (template.isEmpty()) {
            return false;
        }

        BlockPos origin = contextOrigin.offset(templateOrigin(random));
        StructurePlaceSettings settings = new StructurePlaceSettings()
                .setIgnoreEntities(true)
                .setRandom(random);
        addRules(server, settings);
        if (!template.get().placeInWorld(server, origin, origin, settings, random, Block.UPDATE_CLIENTS)) {
            return false;
        }

        JsonObject markers = markers(server, path);
        if (markers != null && markers.has("markers")) {
            JsonArray array = markers.getAsJsonArray("markers");
            for (JsonElement element : array) {
                JsonObject marker = element.getAsJsonObject();
                String meta = marker.has("meta") ? marker.get("meta").getAsString() : "";
                JsonArray rel = marker.getAsJsonArray("pos");
                BlockPos at = origin.offset(rel.get(0).getAsInt(), rel.get(1).getAsInt(), rel.get(2).getAsInt());
                handleMarker(server, random, at, meta);
            }
        }
        refreshConnections(server, origin, origin.offset(template.get().getSize()).offset(-1, -1, -1));
        return true;
    }

    /**
     * 1.12 的栅栏/墙放下时会自动贴合邻居，模板里存的是孤立状态；落位后按世界邻居重算一遍连接，
     * 否则整片栅栏会渲染成一排立柱。
     */
    protected static void refreshConnections(ServerLevel level, BlockPos from, BlockPos to) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int x = from.getX(); x <= to.getX(); x++) {
            for (int y = from.getY(); y <= to.getY(); y++) {
                for (int z = from.getZ(); z <= to.getZ(); z++) {
                    cursor.set(x, y, z);
                    BlockState state = level.getBlockState(cursor);
                    if (!(state.getBlock() instanceof net.minecraft.world.level.block.FenceBlock
                            || state.getBlock() instanceof net.minecraft.world.level.block.WallBlock)) {
                        continue;
                    }
                    BlockState updated = state;
                    for (net.minecraft.core.Direction direction : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                        BlockPos neighbour = cursor.relative(direction);
                        updated = updated.updateShape(direction, level.getBlockState(neighbour), level, cursor, neighbour);
                    }
                    if (updated != state) {
                        level.setBlock(cursor, updated, Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
    }

    private JsonObject markers(ServerLevel level, String path) {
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

    // ------------------------------------------------------------------ 墓地

    /**
     * 墓地（原作 {@code StructureGraveyard}）：小型 / 中型 / 大型三种模板，地表铺草、地下填土，
     * 墓碑按维度换材质，宝藏标记有一半概率变成战利品箱。
     */
    public static class Graveyard extends ACLegacyStructure {

        private static final String[] SIZES = {"small", "medium", "large"};

        @Override
        protected int minDistance() {
            return ACConfig.graveyardGenerationDistance();
        }

        @Override
        protected ACStructureSpacingRegistry.Kind spacingKind() {
            return ACStructureSpacingRegistry.Kind.GRAVEYARD;
        }


        private final int forcedSize;

        public Graveyard() {
            this(-1);
        }

        public Graveyard(int forcedSize) {
            this.forcedSize = forcedSize;
        }

        @Override
        protected String templatePath(RandomSource random) {
            return "graveyard/graveyard_" + SIZES[size(random)];
        }

        private int size(RandomSource random) {
            return forcedSize >= 0 ? forcedSize : random.nextInt(3);
        }

        @Override
        protected BlockPos templateOrigin(RandomSource random) {
            return switch (size(random)) {
                case 1 -> new BlockPos(-4, 0, -5);
                case 2 -> new BlockPos(-6, 0, -8);
                default -> BlockPos.ZERO;
            };
        }

        @Override
        protected void addRules(ServerLevel level, StructurePlaceSettings settings) {
            BlockState top = topBlock(level);
            BlockState filler = fillerBlock(level);
            BlockState slab = slabBlock(level);
            settings.addProcessor(new RuleProcessor(List.of(
                    new ProcessorRule(new BlockMatchTest(Blocks.GRASS_BLOCK), AlwaysTrueTest.INSTANCE, top),
                    new ProcessorRule(new BlockMatchTest(Blocks.DIRT), AlwaysTrueTest.INSTANCE, filler),
                    new ProcessorRule(new BlockMatchTest(Blocks.SAND), AlwaysTrueTest.INSTANCE, slab))));
        }

        @Override
        protected boolean placeAt(FeaturePlaceContext<NoneFeatureConfiguration> context, ServerLevel server, BlockPos origin) {
            // 原作先下沉一格，让模板的草皮与世界地表齐平
            return super.placeAt(context, server, origin.below());
        }


        @Override
        protected void handleMarker(ServerLevel level, RandomSource random, BlockPos pos, String meta) {
            switch (meta) {
                case "tombstone" -> {
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                    level.setBlock(pos.below(), tombstone(level, random, pos), Block.UPDATE_ALL);
                }
                case "tree" -> {
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                    // 树木生成器尚未移植，先补回草皮，避免留下空洞
                    level.setBlock(pos.below(), topBlock(level), Block.UPDATE_ALL);
                }
                case "treasure" -> {
                    if (random.nextBoolean()) {
                        level.setBlock(pos, Blocks.CHEST.defaultBlockState()
                                .setValue(ChestBlock.FACING, net.minecraft.core.Direction.NORTH), Block.UPDATE_ALL);
                        if (level.getBlockEntity(pos) instanceof ChestBlockEntity chest) {
                            fillLoot(chest, level, random);
                        }
                    } else {
                        level.setBlock(pos, fillerBlock(level), Block.UPDATE_ALL);
                    }
                }
                default -> {
                }
            }
        }

        private void fillLoot(ChestBlockEntity chest, ServerLevel level, RandomSource random) {
            List<ItemStack> loot = new java.util.ArrayList<>();
            loot.add(new ItemStack(Items.BONE));
            loot.add(new ItemStack(Items.LEATHER));
            loot.add(ItemStack.EMPTY);
            switch (dimensionKey(level)) {
                case "abyssal_wasteland" -> {
                    loot.add(new ItemStack(ACItems.ABYSSAL_GHOUL_FLESH.get()));
                    loot.add(new ItemStack(ACItems.GHOUL_FLESH.get()));
                }
                case "dreadlands" -> {
                    loot.add(new ItemStack(ACItems.DREADED_GHOUL_FLESH.get()));
                    loot.add(new ItemStack(ACItems.DREAD_FRAGMENT.get()));
                }
                case "omothol" -> loot.add(new ItemStack(ACItems.OMOTHOL_GHOUL_FLESH.get()));
                case "dark_realm" -> {
                    loot.add(new ItemStack(ACItems.SHADOW_GHOUL_FLESH.get()));
                    loot.add(new ItemStack(ACItems.DREAD_FRAGMENT.get()));
                }
                default -> {
                    loot.add(new ItemStack(Items.ROTTEN_FLESH));
                    loot.add(new ItemStack(ACItems.GHOUL_FLESH.get()));
                }
            }
            int rolls = random.nextInt(10);
            for (int i = 0; i < rolls; i++) {
                ItemStack stack = loot.get(random.nextInt(loot.size()));
                if (stack.isEmpty()) {
                    continue;
                }
                ItemStack copy = stack.copy();
                copy.setCount(random.nextInt(16) + 1);
                chest.setItem(random.nextInt(chest.getContainerSize()), copy);
            }
        }

        private BlockState tombstone(ServerLevel level, RandomSource random, BlockPos pos) {
            Block block = ACBlocks.TOMBSTONE_STONE.get();
            switch (dimensionKey(level)) {
                case "abyssal_wasteland" -> block = random.nextBoolean()
                        ? ACBlocks.TOMBSTONE_CORALIUM_STONE.get() : ACBlocks.TOMBSTONE_ABYSSAL_STONE.get();
                case "dreadlands" -> block = random.nextBoolean()
                        ? ACBlocks.TOMBSTONE_ELYSIAN_STONE.get() : ACBlocks.TOMBSTONE_DREADSTONE.get();
                case "omothol" -> block = random.nextBoolean()
                        ? ACBlocks.TOMBSTONE_ETHAXIUM.get() : ACBlocks.TOMBSTONE_OMOTHOL_STONE.get();
                default -> {
                }
            }
            if (isDarklands(level, pos) || random.nextInt(10) == 0) {
                block = ACBlocks.TOMBSTONE_DARKSTONE.get();
            }
            return block.defaultBlockState()
                    .setValue(com.shinoow.abyssalcraft.common.block.TombstoneBlock.FACING,
                            net.minecraft.core.Direction.NORTH);
        }

        private boolean isDarklands(ServerLevel level, BlockPos pos) {
            String key = dimensionKey(level);
            return key.equals("dark_realm")
                    || level.getBiome(pos).unwrapKey().map(k -> k.location().getPath().startsWith("darklands")).orElse(false);
        }

        private BlockState topBlock(ServerLevel level) {
            return switch (dimensionKey(level)) {
                case "abyssal_wasteland" -> ACBlocks.DARKSTONE.get().defaultBlockState();
                case "dreadlands" -> ACBlocks.DREADSTONE.get().defaultBlockState();
                case "omothol", "dark_realm" -> ACBlocks.DARKSTONE.get().defaultBlockState();
                default -> Blocks.GRASS_BLOCK.defaultBlockState();
            };
        }

        private BlockState fillerBlock(ServerLevel level) {
            return switch (dimensionKey(level)) {
                case "abyssal_wasteland", "omothol", "dark_realm" -> ACBlocks.DARKSTONE.get().defaultBlockState();
                case "dreadlands" -> ACBlocks.DREADSTONE.get().defaultBlockState();
                default -> Blocks.DIRT.defaultBlockState();
            };
        }

        private BlockState slabBlock(ServerLevel level) {
            return switch (dimensionKey(level)) {
                case "abyssal_wasteland", "omothol", "dark_realm" -> ACBlocks.DARKSTONE_COBBLESTONE_SLAB.get().defaultBlockState();
                case "dreadlands" -> ACBlocks.DARKSTONE_COBBLESTONE_SLAB.get().defaultBlockState();
                default -> Blocks.STONE_SLAB.defaultBlockState();
            };
        }
    }

    // ------------------------------------------------------------------ 暗黑神龛

    /** 暗黑神龛（原作 {@code StructureDarkShrine}）：地表下沉三格，中央放一尊衰败神像。 */
    public static class DarkShrine extends ACLegacyStructure {


        @Override
        protected String templatePath(RandomSource random) {
            return "shrine/dark_shrine";
        }

        @Override
        protected boolean placeAt(FeaturePlaceContext<NoneFeatureConfiguration> context, ServerLevel server, BlockPos origin) {
            // 与神龛/仪式场共用 40 格最小间距，避免暗祭坛跟别的结构贴在一起
            return super.placeAt(context, server, origin.below(3));
        }


        @Override
        protected void handleMarker(ServerLevel level, RandomSource random, BlockPos pos, String meta) {
            if ("idol".equals(meta)) {
                level.setBlock(pos, ACBlocks.IDOL_OF_FADING.get().defaultBlockState(), Block.UPDATE_ALL);
            }
        }
    }

    // ------------------------------------------------------------------ 修格斯坑

    /** 修格斯坑（原作 {@code StructureShoggothPit}）：三个坑洞模板，边缘立神像、地面铺生物质。 */
    public static class ShoggothLair extends ACLegacyStructure {

        /**
         * 原作 {@code StructureUtil}：主世界沼泽 1/{@code shoggothLairSpawnRate}、
         * 河流 1/{@code shoggothLairSpawnRateRivers} 的概率才落地（0 = 不生成）。
         * 1.21 的概率写在 placed_feature 里读不到配置，所以这里在落位前按配置掷骰。
         */
        @Override
        public boolean place(net.minecraft.world.level.levelgen.feature.FeaturePlaceContext<net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration> context) {
            if (context.level() instanceof ServerLevel server) {
                Holder<Biome> biome = server.getBiome(context.origin());
                boolean river = biome.is(BiomeTags.IS_RIVER);
                boolean swamp = biome.is(TagKey.create(Registries.BIOME,
                        ResourceLocation.fromNamespaceAndPath("abyssalcraft", "shoggoth_lair_swamps")));
                if (river || swamp) {
                    int rate = river ? ACConfig.shoggothLairSpawnRateRivers() : ACConfig.shoggothLairSpawnRate();
                    if (rate <= 0 || context.random().nextInt(rate) != 0) {
                        return false;
                    }
                }
            }
            return super.place(context);
        }

        @Override
        protected int minDistance() {
            return ACConfig.shoggothLairGenerationDistance();
        }

        @Override
        protected ACStructureSpacingRegistry.Kind spacingKind() {
            return ACStructureSpacingRegistry.Kind.SHOGGOTH_LAIR;
        }


        @Override
        protected String templatePath(RandomSource random) {
            return "shoggothlair/shoggothlair_" + (random.nextInt(3) + 1);
        }

        @Override
        protected BlockPos templateOrigin(RandomSource random) {
            return new BlockPos(-6, -9, -27);
        }


        @Override
        protected void handleMarker(ServerLevel level, RandomSource random, BlockPos pos, String meta) {
            if (meta.startsWith("statue")) {
                // 原作 StructureShoggothPit：rand.nextInt(10) < 6 放巨石柱，否则放随机雕像
                // （getRandomStatue 里再走 rand.nextInt(5)==0 的判定，关闭 generateStatuesInLairs 时不放雕像）
                if (random.nextInt(10) < 6 || !ACConfig.generateStatuesInLairs()) {
                    level.setBlock(pos, ACBlocks.MONOLITH_PILLAR.get().defaultBlockState(), Block.UPDATE_ALL);
                } else {
                    Block block = ACBlocks.STATUES.get(random.nextInt(ACBlocks.STATUES.size())).get();
                    level.setBlock(pos, block.defaultBlockState(), Block.UPDATE_ALL);
                }
            } else if (meta.startsWith("bm")) {
                    level.setBlock(pos, ACBlocks.SHOGGOTH_BIOMASS.get().defaultBlockState(), Block.UPDATE_ALL);
                    ShoggothBiomassBlockEntity.initCooldown(level.getBlockEntity(pos), random);
                }
        }
    }

    // ------------------------------------------------------------------ 深渊废墟

    /**
     * 深渊废墟（原作 {@code Abyruin}）：一座塌了半边的深渊石砖建筑，主体埋在地下八格。
     * 原作要求落点必须是深渊石 / 深渊沙，否则放弃生成，这里同样校验。
     */
    public static class Abyruin extends ACLegacyStructure {

        @Override
        protected String templatePath(RandomSource random) {
            return "abyruin/abyruin";
        }

        @Override
        protected boolean placeAt(FeaturePlaceContext<NoneFeatureConfiguration> context, ServerLevel server, BlockPos origin) {
            BlockPos ground = origin.below(); // 原作从地表那一格实体方块开始放
            BlockState state = server.getBlockState(ground);
            boolean valid = state.is(ACBlocks.ABYSSAL_STONE.get())
                    || state.is(ACBlocks.ABYSSAL_SAND.get())
                    || state.is(ACBlocks.FUSED_ABYSSAL_SAND.get());
            if (!valid) {
                return false;
            }
            return super.placeAt(context, server, ground);
        }

    }

    /** 暗地小屋/圣裔小殿这类「直接坐在暗地地表上」的结构。 */
    public abstract static class DarklandsGroundStructure extends ACLegacyStructure {

        @Override
        protected boolean placeAt(FeaturePlaceContext<NoneFeatureConfiguration> context, ServerLevel server, BlockPos origin) {
            BlockPos ground = origin.below();
            if (!isDarklandsGround(server.getBlockState(ground))) {
                return false;
            }
            return super.placeAt(context, server, ground);
        }
    }

    static boolean isDarklandsGround(BlockState state) {
        return state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT)
                || state.is(ACBlocks.DREADLANDS_DIRT.get()) || state.is(ACBlocks.DARKSTONE.get())
                || state.is(ACBlocks.DREADSTONE.get()) || state.is(ACBlocks.ABYSSAL_STONE.get());
    }

    /** 暗地小屋（原作 {@code AChouse1}）。 */
    public static class House1 extends DarklandsGroundStructure {

        @Override
        protected String templatePath(RandomSource random) {
            return "overworld/achouse1";
        }
    }

    /** 暗地小屋（原作 {@code AChouse2}，带地下室的二层屋）。 */
    public static class House2 extends DarklandsGroundStructure {

        @Override
        protected String templatePath(RandomSource random) {
            return "overworld/achouse2";
        }
    }

    /** 圣裔小殿（原作 {@code ACscion2}）。 */
    public static class Scion2 extends DarklandsGroundStructure {

        @Override
        protected String templatePath(RandomSource random) {
            return "overworld/acscion2";
        }
    }

    static String dimensionKey(ServerLevel level) {
        return level.dimension().location().getPath();
    }
}
