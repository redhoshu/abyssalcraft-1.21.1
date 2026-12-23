package com.shinoow.abyssalcraft.common.worldgen;

import com.mojang.serialization.MapCodec;
import com.shinoow.abyssalcraft.common.world.ACWorldGen;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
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
 * 奥莫托的三处地标建筑（1:1 移植原作 {@code StructureTemple / StructureTower / StructureStorage}）。
 * <ul>
 *   <li><b>神殿</b>：28×28 的 {@code omothol/temple}，模板标记处随机立一尊神像（7 选 1，朝向随旋转定）。</li>
 *   <li><b>塔</b>：{@code omothol/tower_1} 直接贴地，{@code omothol/tower_2} 叠在正上方 32 格处。</li>
 *   <li><b>仓储</b>：{@code omothol/storage} + 4 选 1 的 {@code omothol/crates_N}，箱子里按原作规则抽战利品
 *       （每处仓储最多一个“宝藏箱”，其余是杂物箱）。</li>
 * </ul>
 * <p>原作三者的最小间距分别是 200 / 200 / 300 格（`tooClose`），这里落到结构集的 spacing/separation 上近似。</p>
 */
public final class ACOmotholLandmarks {

    private ACOmotholLandmarks() {
    }

    /** 神殿：200 格最小间距 → spacing 13 / separation 11。 */
    public static class Temple extends Structure {

        public static final MapCodec<Temple> CODEC = simpleCodec(Temple::new);

        public Temple(Structure.StructureSettings settings) {
            super(settings);
        }

        @Override
        public Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext context) {
            return LandmarkPiece.createStub(context, "temple", 32, 32, 26);
        }

        @Override
        public StructureType<?> type() {
            return ACWorldGen.OMOTHOL_TEMPLE.get();
        }
    }

    /** 塔：200 格最小间距，两层塔叠加（总高约 64）。 */
    public static class Tower extends Structure {

        public static final MapCodec<Tower> CODEC = simpleCodec(Tower::new);

        public Tower(Structure.StructureSettings settings) {
            super(settings);
        }

        @Override
        public Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext context) {
            // 塔基 13×13，塔身向上 32 + 高度，包围盒往上放宽
            return LandmarkPiece.createStub(context, "tower", 14, 14, 70);
        }

        @Override
        public StructureType<?> type() {
            return ACWorldGen.OMOTHOL_TOWER.get();
        }
    }

    /** 仓储：300 格最小间距，主仓 16×18 + 内嵌 4 选 1 的箱堆。 */
    public static class Storage extends Structure {

        public static final MapCodec<Storage> CODEC = simpleCodec(Storage::new);

        public Storage(Structure.StructureSettings settings) {
            super(settings);
        }

        @Override
        public Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext context) {
            return LandmarkPiece.createStub(context, "storage", 40, 40, 22);
        }

        @Override
        public StructureType<?> type() {
            return ACWorldGen.OMOTHOL_STORAGE.get();
        }
    }

    // ------------------------------------------------------------------ 拼片

    /** 三种地标共用一块拼片：按 {@code kind} 决定贴哪几张模板、怎么处理标记方块。 */
    public static class LandmarkPiece extends StructurePiece {

        private static final ResourceKey<LootTable> LOOT_JUNK = ResourceKey.create(
                Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath("abyssalcraft", "chests/omothol/storage_junk"));
        private static final ResourceKey<LootTable> LOOT_TREASURE = ResourceKey.create(
                Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath("abyssalcraft", "chests/omothol/storage_treasure"));

        /** 原作 {@code StructureTemple#getRandomStatue} 的 7 尊神像（顺序一致）。 */
    private static final List<net.minecraft.world.level.block.Block> STATUES = List.of(
                ACBlocks.CTHULHU_STATUE.get(), ACBlocks.HASTUR_STATUE.get(), ACBlocks.JZAHAR_STATUE.get(),
                ACBlocks.AZATHOTH_STATUE.get(), ACBlocks.NYARLATHOTEP_STATUE.get(),
                ACBlocks.YOGSOTHOTH_STATUE.get(), ACBlocks.SHUBNIGGURATH_STATUE.get());

        private final String kind;
        private final Rotation rotation;
        /** 放置原点：postProcess 里会按圆心地表高度整体上移，所以这里不是 final。 */
        private BlockPos origin;
        /** 一块拼片会被它相交的每个区块各调一次 postProcess，用这个标记保证只放一次。 */
        private boolean done;

        public LandmarkPiece(CompoundTag tag) {
            super(ACWorldGen.OMOTHOL_LANDMARK_PIECE.get(), tag);
            this.kind = tag.getString("Kind");
            this.rotation = Rotation.valueOf(tag.getString("Rot"));
            this.origin = new BlockPos(tag.getInt("Ox"), tag.getInt("Oy"), tag.getInt("Oz"));
            this.done = tag.getBoolean("Done");
        }

        LandmarkPiece(String kind, Rotation rotation, BlockPos origin, BoundingBox box) {
            super(ACWorldGen.OMOTHOL_LANDMARK_PIECE.get(), 0, box);
            this.kind = kind;
            this.rotation = rotation;
            this.origin = origin;
        }

        @Override
        protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
            tag.putString("Kind", this.kind);
            tag.putString("Rot", this.rotation.name());
            tag.putInt("Ox", this.origin.getX());
            tag.putInt("Oy", this.origin.getY());
            tag.putInt("Oz", this.origin.getZ());
            tag.putBoolean("Done", this.done);
        }

    
    static Optional<Structure.GenerationStub> createStub(Structure.GenerationContext context, String kind,
                                                             int fallbackX, int fallbackZ, int ySpan) {
            ChunkPos chunk = context.chunkPos();
            int x = chunk.getMinBlockX();
            int z = chunk.getMinBlockZ();
            // 原作坐标偏移：神殿 +1..2、塔 +8..15、仓储 +7..13（x/z 各自独立随机）
            switch (kind) {
                case "temple" -> {
                    x += context.random().nextInt(2) + 1;
                    z += context.random().nextInt(2) + 1;
                }
                case "tower" -> {
                    x += context.random().nextInt(8) + 8;
                    z += context.random().nextInt(8) + 8;
                }
                case "storage" -> {
                    x += context.random().nextInt(7) + 7;
                    z += context.random().nextInt(7) + 7;
                }
                default -> {
                }
            }
            ACOmotholStructureMemory.STATS.merge(kind + "_try", 1, Integer::sum);
            // 原作 ChunkGeneratorOmothol#populate：三种地标都先掷一次 coin，只有正反面之一才继续尝试。
            if (!context.random().nextBoolean()) {
                ACOmotholStructureMemory.STATS.merge(kind + "_coin", 1, Integer::sum);
                return Optional.empty();
            }
            int y = context.chunkGenerator().getFirstFreeHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG,
                    context.heightAccessor(), context.randomState());
            if (y <= 4) {
                ACOmotholStructureMemory.STATS.merge(kind + "_low", 1, Integer::sum);
                return Optional.empty();
            }
            // 原作三个地标都带 `!xxxGen.tooClose(pos) && !cityGen.tooClose(pos)`：
            // 同类互斥 神殿/塔 200、仓储 300；离城市一律 18 格，全部按 3D 距离算
            BlockPos origin = new BlockPos(x, y, z);
            int selfRadius = switch (kind) {
                case "storage" -> 300;
                default -> 200;
            };
            if (ACOmotholStructureMemory.cityWithin(origin, 18)) {
                ACOmotholStructureMemory.STATS.merge(kind + "_city", 1, Integer::sum);
                return Optional.empty();
            }
            if (ACOmotholStructureMemory.landmarkWithin(kind, origin, selfRadius)) {
                ACOmotholStructureMemory.STATS.merge(kind + "_self", 1, Integer::sum);
                return Optional.empty();
            }
            Rotation rotation = Rotation.getRandom(context.random());
            boolean swap = rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90;
            int spanX = swap ? fallbackZ : fallbackX;
            int spanZ = swap ? fallbackX : fallbackZ;
            BoundingBox box = new BoundingBox(x - 2, y - 6, z - 2, x + spanX + 2, y + ySpan, z + spanZ + 2);
            // 原作只在「真的放下」之后才把坐标记进 {xxxGen}.positions（决定后续 200/300 格互斥），
            // 所以登记挪到 postProcess 成功之后，这里不再提前占用。
            return Optional.of(new Structure.GenerationStub(chunk.getWorldPosition(),
                    builder -> builder.addPiece(new LandmarkPiece(kind, rotation, origin, box))));
        }

        @Override
        public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                                RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pos) {
            if (this.done) {
                return;
            }
            // 一条拼片会被相交的每个区块各调一次；反序列化后 done 又是 false，
            // 所以真正的幂等守卫放在存档里的「已处理拼片」表上。
            long pieceKey = BlockPos.asLong(box.minX(), Math.max(box.minY(), level.getMinBuildHeight()), box.minZ());
            if (!ACOmotholStructureMemory.firstTime("piece_" + this.kind, pieceKey)) {
                this.done = true;
                return;
            }
            // —— 原作 StructureTemple / StructureTower / StructureStorage#generate 的头三段 ——
            // 1) 从候选点往下找到第一块非空气方块，贴到地面上；低到世界底就放弃。
            BlockPos base = dropToGround(level, this.origin);
            if (base.getY() <= level.getMinBuildHeight() + 1) {
                ACOmotholStructureMemory.STATS.merge(this.kind + "_low", 1, Integer::sum);
                return;
            }
            // 2) 圆心与四向支撑点必须都是天然奥莫托石，否则整栋不建。
            //    原作三个地标全靠这一条把刷新率压下来，没有它就会满地长建筑。
            if (!groundOk(level, base)) {
                ACOmotholStructureMemory.STATS.merge(this.kind + "_ground", 1, Integer::sum);
                return;
            }
            // 3) 取圆心地表高度，若比当前原点高就整栋上移，避免被地形埋住。
            int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE, base.getX(), base.getZ());
            if (surface > base.getY()) {
                this.origin = this.origin.offset(0, surface - base.getY(), 0);
            }
            switch (this.kind) {
                case "temple" -> placeTemple(level, random, box);
                case "tower" -> placeTower(level, random, box);
                case "storage" -> placeStorage(level, random, box);
                default -> {
                    return;
                }
            }
            this.done = true;
            // 原作在 generate() 末尾才 positions.add(pos)，互斥半径从这里开始生效。
            ACOmotholStructureMemory.markLandmark(this.kind, base);
        }

        /** 原作 {@code while(world.isAirBlock(pos) && pos.getY() > 2) pos = pos.down();} */
        private static BlockPos dropToGround(WorldGenLevel level, BlockPos from) {
            BlockPos cursor = from;
            int floor = level.getMinBuildHeight() + 1;
            while (cursor.getY() > floor && level.getBlockState(cursor).isAir()) {
                cursor = cursor.below();
            }
            return cursor;
        }

        /** 原作三点式地面门槛：center 与 north/south(distZ)、west/east(distX) 五点都必须是 omothol_stone。 */
        private boolean groundOk(WorldGenLevel level, BlockPos center) {
            int distX;
            int distZ;
            switch (this.kind) {
                case "temple" -> {
                    distX = 14;
                    distZ = 14;
                }
                case "tower" -> {
                    distX = 6;
                    distZ = 6;
                }
                default -> {
                    // 仓储：distX/distZ 随旋转在 8/9 之间互换（原作 StructureStorage 的 distX/distZ）
                    boolean swap = this.rotation == Rotation.CLOCKWISE_90
                            || this.rotation == Rotation.COUNTERCLOCKWISE_90;
                    distX = swap ? 9 : 8;
                    distZ = swap ? 8 : 9;
                }
            }
            var stone = ACBlocks.OMOTHOL_STONE.get();
            return level.getBlockState(center).is(stone)
                    && level.getBlockState(center.north(distZ)).is(stone)
                    && level.getBlockState(center.south(distZ)).is(stone)
                    && level.getBlockState(center.west(distX)).is(stone)
                    && level.getBlockState(center.east(distX)).is(stone);
        }

        // -------------------------------------------------------------- 神殿

        private void placeTemple(WorldGenLevel level, RandomSource random, BoundingBox box) {
            StructureTemplate template = template(level, "omothol/temple");
            if (template == null) {
                return;
            }
            StructurePlaceSettings settings = placeSettings(box);
            template.placeInWorld(level, this.origin, this.origin, settings, random, 2);

            for (StructureTemplate.StructureBlockInfo info : template.filterBlocks(this.origin, settings, Blocks.STRUCTURE_BLOCK)) {
                String meta = info.nbt() == null ? "" : info.nbt().getString("metadata");
                BlockPos p = info.pos();
                if (!box.isInside(p)) {
                    continue;
                }
                Direction facing = switch (meta) {
                    case "statue_center" -> switch (this.rotation) {
                        case CLOCKWISE_90 -> Direction.WEST;
                        case COUNTERCLOCKWISE_90 -> Direction.EAST;
                        default -> Direction.SOUTH;
                    };
                    case "statue_left" -> switch (this.rotation) {
                        case CLOCKWISE_180 -> Direction.WEST;
                        case CLOCKWISE_90 -> Direction.SOUTH;
                        case COUNTERCLOCKWISE_90 -> Direction.NORTH;
                        default -> Direction.EAST;
                    };
                    case "statue_right" -> switch (this.rotation) {
                        case CLOCKWISE_180 -> Direction.EAST;
                        case CLOCKWISE_90 -> Direction.NORTH;
                        case COUNTERCLOCKWISE_90 -> Direction.SOUTH;
                        default -> Direction.WEST;
                    };
                    default -> null;
                };
                if (facing == null) {
                    // 未知标记：清掉结构方块，别让它留在世界里
                    level.removeBlock(p, false);
                    continue;
                }
                level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                BlockPos below = p.below();
                if (box.isInside(below)) {
                    Block statue = STATUES.get(random.nextInt(STATUES.size()));
                    level.setBlock(below, statue.defaultBlockState().setValue(
                            net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING, facing), Block.UPDATE_ALL);
                }
            }
        }

        // -------------------------------------------------------------- 塔

        private void placeTower(WorldGenLevel level, RandomSource random, BoundingBox box) {
            StructureTemplate lower = template(level, "omothol/tower_1");
            if (lower == null) {
                return;
            }
            StructureTemplate upper = template(level, "omothol/tower_2");
            StructurePlaceSettings settings = placeSettings(box);
            lower.placeInWorld(level, this.origin, this.origin, settings, random, 2);
            if (upper != null) {
                // 原作：第二段固定叠在第一段正上方 32 格
                BlockPos top = this.origin.above(32);
                upper.placeInWorld(level, top, top, settings, random, 2);
            }
        }

        // -------------------------------------------------------------- 仓储

        private void placeStorage(WorldGenLevel level, RandomSource random, BoundingBox box) {
            StructureTemplate template = template(level, "omothol/storage");
            if (template == null) {
                return;
            }
            StructurePlaceSettings settings = placeSettings(box);
            template.placeInWorld(level, this.origin, this.origin, settings, random, 2);

            // 原作按旋转给出箱堆的落点（相对模板原点）
            int dx;
            int dz;
            switch (this.rotation) {
                case CLOCKWISE_180 -> {
                    dx = 12;
                    dz = 14;
                }
                case CLOCKWISE_90 -> {
                    dx = 14;
                    dz = 4;
                }
                case COUNTERCLOCKWISE_90 -> {
                    dx = 4;
                    dz = 12;
                }
                default -> {
                    dx = 4;
                    dz = 4;
                }
            }
            int crateNum = random.nextInt(4) + 1;
            StructureTemplate crates = template(level, "omothol/crates_" + crateNum);
            if (crates == null) {
                return;
            }
            BlockPos cratePos = this.origin.offset(dx, 0, dz);
            crates.placeInWorld(level, cratePos, cratePos, settings, random, 2);

            boolean treasure = false;
            for (StructureTemplate.StructureBlockInfo info : crates.filterBlocks(cratePos, settings, Blocks.STRUCTURE_BLOCK)) {
                String meta = info.nbt() == null ? "" : info.nbt().getString("metadata");
                BlockPos p = info.pos();
                if (!meta.startsWith("crate")) {
                    if (box.isInside(p)) {
                        level.removeBlock(p, false);
                    }
                    continue;
                }
                if (!box.isInside(p)) {
                    continue;
                }
                level.setBlock(p, ACBlocks.WOODEN_CRATE.get().defaultBlockState(), Block.UPDATE_ALL);
                if (level.getBlockEntity(p) instanceof RandomizableContainerBlockEntity container) {
                    // 原作：每处仓储最多一个宝藏箱（1/5），其余全是杂物箱
                    boolean roll = !treasure && random.nextInt(5) == 0;
                    container.setLootTable(roll ? LOOT_TREASURE : LOOT_JUNK, random.nextLong());
                    if (roll) {
                        treasure = true;
                    }
                }
            }
        }

        // -------------------------------------------------------------- 公共

        private StructureTemplate template(WorldGenLevel level, String name) {
            StructureTemplateManager manager = level.getLevel().getStructureManager();
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath("abyssalcraft", name);
            return manager.get(id).orElse(null);
        }

        private StructurePlaceSettings placeSettings(BoundingBox box) {
            return new StructurePlaceSettings()
                    .setRotation(this.rotation)
                    .setMirror(Mirror.NONE)
                    .setIgnoreEntities(false)
                    .setKnownShape(true)
                    .setBoundingBox(box);
        }
    }
}
