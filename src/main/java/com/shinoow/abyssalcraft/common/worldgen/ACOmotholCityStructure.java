package com.shinoow.abyssalcraft.common.worldgen;

import com.mojang.serialization.MapCodec;
import com.shinoow.abyssalcraft.common.world.ACWorldGen;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACEntities;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * 奥莫托城（移植原作 {@code StructureCity}）。
 * <p>
 * 原作在奥莫托维度地表随机挑选 7 种建筑模板之一（酒吧/铁匠铺/教堂/农场/农舍/房屋/图书馆），
 * 随机旋转后贴到地面，并按模板里的标记方块生成箱子、残影商人、水晶簇与能量基座。
 * 这里同样走模板路线，模板文件位于 {@code data/abyssalcraft/structure/omothol/}。
 */
public class ACOmotholCityStructure extends Structure {

    public static final MapCodec<ACOmotholCityStructure> CODEC = simpleCodec(ACOmotholCityStructure::new);

    /** 世界生成期登记、等 tick 里再生成的遗迹商人（避免生成期 addFreshEntity 死锁）。 */
    private record PendingRemnant(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dim,
                                  BlockPos pos, int profession) {
    }

    private static final java.util.List<PendingRemnant> PENDING_REMNANTS = new java.util.concurrent.CopyOnWriteArrayList<>();

    /** 在服务器 tick 里把登记过的遗迹商人生成出来。 */
    public static void flushPendingRemnants(net.minecraft.server.MinecraftServer server) {
        if (PENDING_REMNANTS.isEmpty()) {
            return;
        }
        java.util.List<PendingRemnant> batch = new java.util.ArrayList<>(PENDING_REMNANTS);
        PENDING_REMNANTS.removeAll(batch);
        for (PendingRemnant pending : batch) {
            var level = server.getLevel(pending.dim());
            if (level == null || !level.isLoaded(pending.pos())) {
                continue;
            }
            var remnant = ACEntities.REMNANT.get().create(level);
            if (remnant == null) {
                continue;
            }
            remnant.moveTo(pending.pos().getX() + 0.5, pending.pos().getY(), pending.pos().getZ() + 0.5, 0.0F, 0.0F);
            remnant.finalizeSpawn(level, level.getCurrentDifficultyAt(pending.pos()),
                    MobSpawnType.STRUCTURE, null);
            remnant.setProfession(pending.profession());
            level.addFreshEntity(remnant);
        }
    }


    /** 原作 getRandomStructure 的 7 个模板。 */
    private static final String[] TEMPLATES = {
            "omothol/bar", "omothol/blacksmith", "omothol/church", "omothol/farm",
            "omothol/farmhouse", "omothol/house", "omothol/library"
    };

    /** 原作各模板的占地（widthX, widthZ）。 */
    private static final int[][] SIZES = {
            {14, 14}, {11, 14}, {9, 14}, {11, 14}, {9, 8}, {19, 14}, {12, 16}
    };

    /** 原作 {@code StructureCity#getLootTable}：按模板编号选战利品表（1 铁匠 / 4 农舍 / 5 房屋 / 6 图书馆，其余房屋）。 */
    private static final ResourceKey<LootTable>[] LOOT_BY_TEMPLATE = new ResourceKey[]{
            omotholLoot("house"),
            omotholLoot("blacksmith"),
            omotholLoot("house"),
            omotholLoot("house"),
            omotholLoot("farmhouse"),
            omotholLoot("house"),
            omotholLoot("library")
    };

    private static ResourceKey<LootTable> omotholLoot(String name) {
        return ResourceKey.create(Registries.LOOT_TABLE,
                ResourceLocation.fromNamespaceAndPath("abyssalcraft", "chests/omothol/" + name));
    }

    /** 原作 {@code StructureCity#getPedestal} 的四种能量基座（主世界 / 深渊荒原 / 恐惧之地 / 奥莫托）。 */
    private static final java.util.List<net.neoforged.neoforge.registries.DeferredBlock<? extends net.minecraft.world.level.block.Block>>
            PEDESTALS = java.util.List.of(
            ACBlocks.OVERWORLD_ENERGY_PEDESTAL,
            ACBlocks.ABYSSAL_WASTELAND_ENERGY_PEDESTAL,
            ACBlocks.DREADLANDS_ENERGY_PEDESTAL,
            ACBlocks.OMOTHOL_ENERGY_PEDESTAL);

    public ACOmotholCityStructure(Structure.StructureSettings settings) {
        super(settings);
    }

    @Override
    public Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext context) {
        return Optional.of(new Structure.GenerationStub(
                context.chunkPos().getWorldPosition(),
                builder -> generatePieces(builder, context)));
    }

    private static void generatePieces(StructurePiecesBuilder builder, Structure.GenerationContext context) {
        RandomSource random = context.random();
        // 原作每区块都尝试，只拒掉「离已有城市 18 格以内」的落点（cityGen.tooClose 半径 18、3D 距离）。
        // 这里用真实的跨结构记忆复现，不再靠 43% 概率近似。
        int num = random.nextInt(TEMPLATES.length);
        Rotation rotation = Rotation.getRandom(random);
        int[] size = SIZES[num];
        int widthX = size[0];
        int widthZ = size[1];

        // 原作：在区块内偏移 4~11 格再落位，避免贴区块边界
        int offX = num == 2 || num == 5 || num == 6 ? random.nextInt(4) + 4 : random.nextInt(8) + 8;
        int offZ = num == 2 || num == 5 || num == 6 ? random.nextInt(4) + 4 : random.nextInt(8) + 8;
        int x = context.chunkPos().getMinBlockX() + offX;
        int z = context.chunkPos().getMinBlockZ() + offZ;
        int y = context.chunkGenerator().getFirstFreeHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG,
                context.heightAccessor(), context.randomState());
        // 原作：酒吧下沉 4 格，农场下沉 1 格
        if (num == 0) {
            y -= 4;
        } else if (num == 3) {
            y -= 1;
        }
        if (y <= 4) {
            return;
        }
        if (ACOmotholStructureMemory.cityWithin(new BlockPos(x, y, z), 18)) {
            return;
        }

        boolean swap = rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90;
        int spanX = swap ? widthZ : widthX;
        int spanZ = swap ? widthX : widthZ;
        BoundingBox box = new BoundingBox(x, y - 8, z, x + spanX, y + 20, z + spanZ);
        builder.addPiece(new CityPiece(TEMPLATES[num], rotation, new BlockPos(x, y, z), box));
        // 登记坐标：神殿 / 塔 / 仓储生成前要按「离城市 18 格」做互斥（原作 placedCities 表）
        ACOmotholStructureMemory.markCity(new BlockPos(x, y, z));
    }

    @Override
    public StructureType<?> type() {
        return ACWorldGen.OMOTHOL_CITY.get();
    }

    // ---------------------------------------------------------------- 模板拼片

    public static class CityPiece extends StructurePiece {

        private final String templateName;
        private final Rotation rotation;
        private final BlockPos origin;

        public CityPiece(CompoundTag tag) {
            super(ACWorldGen.OMOTHOL_CITY_PIECE.get(), tag);
            this.templateName = tag.getString("Template");
            this.rotation = Rotation.valueOf(tag.getString("Rot"));
            this.origin = new BlockPos(tag.getInt("Ox"), tag.getInt("Oy"), tag.getInt("Oz"));
        }

        CityPiece(String templateName, Rotation rotation, BlockPos origin, BoundingBox box) {
            super(ACWorldGen.OMOTHOL_CITY_PIECE.get(), 0, box);
            this.templateName = templateName;
            this.rotation = rotation;
            this.origin = origin;
        }

        @Override
        protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
            tag.putString("Template", this.templateName);
            tag.putString("Rot", this.rotation.name());
            tag.putInt("Ox", this.origin.getX());
            tag.putInt("Oy", this.origin.getY());
            tag.putInt("Oz", this.origin.getZ());
        }

        @Override
        public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                                RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pos) {
            StructureTemplateManager manager = level.getLevel().getStructureManager();
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath("abyssalcraft", this.templateName);
            Optional<StructureTemplate> optional = manager.get(id);
            if (optional.isEmpty()) {
                return;
            }
            StructureTemplate template = optional.get();
            // 关键：把贴图范围限制在“本区块”内。原写法直接整张模板写进世界，
            // 一旦模板跨区块，就会往还没生成的邻近区块 setBlock（日志里 13k 条 far chunk 报错、结构被撕碎）。
            StructurePlaceSettings settings = new StructurePlaceSettings()
                    .setRotation(this.rotation)
                    .setMirror(Mirror.NONE)
                    .setIgnoreEntities(false)
                    .setKnownShape(true)
                    .setBoundingBox(box);

            // 先把地基压平：模板底部一圈换成奥莫托石，避免悬空
            int spanX = template.getSize().getX();
            int spanZ = template.getSize().getZ();
            if (this.rotation == Rotation.CLOCKWISE_90 || this.rotation == Rotation.COUNTERCLOCKWISE_90) {
                int t = spanX;
                spanX = spanZ;
                spanZ = t;
            }
            BlockState omothol = ACBlocks.OMOTHOL_STONE.get().defaultBlockState();
            for (int dx = 0; dx <= spanX; dx++) {
                for (int dz = 0; dz <= spanZ; dz++) {
                    this.placeBlock(level, omothol, this.origin.getX() + dx, this.origin.getY() - 1,
                            this.origin.getZ() + dz, box);
                }
            }

            template.placeInWorld(level, this.origin, this.origin, settings, random, 2);

            // 处理模板标记方块
            int num = templateIndex(this.templateName);
            List<StructureTemplate.StructureBlockInfo> markers =
                    template.filterBlocks(this.origin, settings, Blocks.STRUCTURE_BLOCK);
            for (StructureTemplate.StructureBlockInfo info : markers) {
                String metadata = info.nbt() == null ? "" : info.nbt().getString("metadata");
                BlockPos p = info.pos();
                if (!box.isInside(p)) {
                    continue; // 只处理本区块内的标记，避免跨区块写方块
                }
                if (metadata.equals("chest")) {
                    level.setBlock(p, ACBlocks.WOODEN_CRATE.get().defaultBlockState(), 2);
                    if (level.getBlockEntity(p) instanceof RandomizableContainerBlockEntity container) {
                        container.setLootTable(LOOT_BY_TEMPLATE[Math.max(0, num)], random.nextLong());
                    }
                } else if (metadata.equals("remnant")) {
                    level.removeBlock(p, false);
                    // 世界生成期直接 addFreshEntity 会触发跨区块加载，把区块线程和主线程锁死，
                    // 所以只登记位置，等服务器 tick 里再真正生成商人
                    PENDING_REMNANTS.add(new PendingRemnant(level.getLevel().dimension(),
                            p.immutable(), remnantProfession(num, random)));
                } else if (metadata.startsWith("crystal")) {
                    // 原作：一半概率放东西，其中 1/100 是恐惧之地注能动力石，其余是 26 种晶簇之一；另一半直接留空
                    if (random.nextBoolean()) {
                        if (random.nextInt(100) == 0) {
                            level.setBlock(p, ACBlocks.DREADLANDS_INFUSED_POWERSTONE.get().defaultBlockState(), 2);
                        } else {
                            var clusters = ACBlocks.CRYSTAL_CLUSTERS;
                            level.setBlock(p, clusters.get(random.nextInt(clusters.size())).get().defaultBlockState(), 2);
                        }
                    } else {
                        level.removeBlock(p, false);
                    }
                } else if (metadata.equals("pedestal")) {
                    // 原作 StructureCity#getPedestal：主世界 / 深渊荒原 / 恐惧之地 / 奥莫托四种能量基座等概率
                    var pedestals = PEDESTALS;
                    level.setBlock(p, pedestals.get(random.nextInt(pedestals.size())).get().defaultBlockState(), 2);
                } else {
                    // 原作没有兜底分支，但标记方块留在世界里会露出结构方块，这里一律清掉
                    level.removeBlock(p, false);
                }
            }
        }
    }

    /** 模板名 -> 原作 {@code getRandomStructure} 的编号。 */
    private static int templateIndex(String templateName) {
        for (int i = 0; i < TEMPLATES.length; i++) {
            if (TEMPLATES[i].equals(templateName)) {
                return i;
            }
        }
        return -1;
    }

    /** 原作 {@code StructureCity} 里遗迹商人的职业分配。 */
    private static int remnantProfession(int num, RandomSource random) {
        return switch (num) {
            case 0 -> random.nextBoolean() ? 4 : 0;
            case 1 -> random.nextInt(3) == 0 ? 6 : 3;
            case 2 -> 2;
            case 4 -> 4;
            case 5 -> random.nextBoolean() ? 5 : 0;
            case 6 -> 1;
            default -> 0;
        };
    }
}
