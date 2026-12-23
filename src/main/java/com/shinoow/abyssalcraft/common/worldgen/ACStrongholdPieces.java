package com.shinoow.abyssalcraft.common.worldgen;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACEntities;
import java.util.ArrayList;
import java.util.function.Supplier;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 深渊要塞拼片（1:1 移植原作 {@code StructureAbyStrongholdPieces}）。
 * <p>
 * 结构骨架、权重表、门类型、各房间尺寸与逐格方块摆放均照抄原作 1.12.2；
 * 仅把 1.12 的 {@code setBlockState/fillWithBlocks} 换成 1.21 的
 * {@code placeBlock/generateBox}，方块换成深渊材质。
 */
public final class ACStrongholdPieces {

    private static final int SMALL_DOOR_WIDTH = 3;
    private static final int SMALL_DOOR_HEIGHT = 3;
    private static final int MAX_DEPTH = 50;
    private static final int LOWEST_Y = 10;
    /** 原作 MapGenAbyStronghold 的起始高度。 */
    public static final int START_Y = 64;
    /** 原作 getNextValidComponent 的水平半径。 */
    private static final int MAX_RADIUS = 112;

    static final ResourceKey<LootTable> LOOT_CORRIDOR = chest("stronghold_corridor");
    static final ResourceKey<LootTable> LOOT_CROSSING = chest("stronghold_crossing");

    private static final PieceWeight[] WEIGHTS = new PieceWeight[]{
            new PieceWeight(Straight.class, 40, 0, 0),
            new PieceWeight(Prison.class, 5, 5, 0),
            new PieceWeight(LeftTurn.class, 20, 0, 0),
            new PieceWeight(RightTurn.class, 20, 0, 0),
            new PieceWeight(RoomCrossing.class, 10, 6, 0),
            new PieceWeight(StairsStraight.class, 5, 5, 0),
            new PieceWeight(Stairs.class, 5, 5, 0),
            new PieceWeight(Crossing.class, 5, 4, 0),
            new PieceWeight(ChestCorridor.class, 5, 4, 0),
            new PieceWeight(PortalRoom.class, 20, 1, 5)
    };

    private static final List<PieceWeight> pieceList = new ArrayList<>();
    private static int totalWeight;
    @Nullable
    private static Class<?> pendingPieceType;

    private static final Stones STONES = new Stones();

    private ACStrongholdPieces() {
    }

    private static ResourceKey<LootTable> chest(String path) {
        return ResourceKey.create(Registries.LOOT_TABLE,
                ResourceLocation.fromNamespaceAndPath("abyssalcraft", "chests/" + path));
    }

    public static void resetPieces() {
        pieceList.clear();
        for (PieceWeight weight : WEIGHTS) {
            weight.placed = 0;
            pieceList.add(weight);
        }
        pendingPieceType = null;
    }

    private static boolean canAddStructurePieces() {
        totalWeight = 0;
        boolean flag = false;
        for (PieceWeight weight : pieceList) {
            if (weight.limit > 0 && weight.placed < weight.limit) {
                flag = true;
            }
            totalWeight += weight.weight;
        }
        return flag;
    }

    @Nullable
    private static StructurePiece generateAndAddPiece(StartPiece start, StructurePieceAccessor accessor,
                                                      RandomSource random, int x, int y, int z,
                                                      Direction direction, int depth) {
        if (depth > MAX_DEPTH
                || Math.abs(x - start.getBoundingBox().minX()) > MAX_RADIUS
                || Math.abs(z - start.getBoundingBox().minZ()) > MAX_RADIUS) {
            return null;
        }
        StructurePiece piece = generatePieceFromWeights(start, accessor, random, x, y, z, direction, depth + 1);
        if (piece != null) {
            accessor.addPiece(piece);
            start.pendingChildren.add(piece);
        }
        return piece;
    }

    @Nullable
    private static StructurePiece generatePieceFromWeights(StartPiece start, StructurePieceAccessor accessor,
                                                           RandomSource random, int x, int y, int z,
                                                           Direction direction, int depth) {
        if (!canAddStructurePieces()) {
            return null;
        }
        if (pendingPieceType != null) {
            StructurePiece piece = createPiece(pendingPieceType, accessor, random, x, y, z, direction, depth);
            pendingPieceType = null;
            if (piece != null) {
                return piece;
            }
        }

        for (int attempt = 0; attempt < 5; attempt++) {
            int roll = random.nextInt(totalWeight);
            for (PieceWeight weight : List.copyOf(pieceList)) {
                roll -= weight.weight;
                if (roll < 0) {
                    if (!weight.canPlaceAt(depth) || weight == start.previousPiece) {
                        break;
                    }
                    StructurePiece piece = createPiece(weight.pieceClass, accessor, random, x, y, z, direction, depth);
                    if (piece != null) {
                        weight.placed++;
                        start.previousPiece = weight;
                        if (!weight.canPlaceMore()) {
                            pieceList.remove(weight);
                        }
                        return piece;
                    }
                }
            }
        }

        BoundingBox box = Corridor.findCorridorSize(accessor, random, x, y, z, direction);
        return box != null && box.minY() > 1 ? new Corridor(CORRIDOR_TYPE.get(), depth, random, box, direction) : null;
    }

    @Nullable
    private static StructurePiece createPiece(Class<?> type, StructurePieceAccessor accessor, RandomSource random,
                                              int x, int y, int z, Direction direction, int depth) {
        if (type == Straight.class) {
            return Straight.createPiece(accessor, random, x, y, z, direction, depth);
        } else if (type == Prison.class) {
            return Prison.createPiece(accessor, random, x, y, z, direction, depth);
        } else if (type == LeftTurn.class) {
            return LeftTurn.createPiece(accessor, random, x, y, z, direction, depth);
        } else if (type == RightTurn.class) {
            return RightTurn.createPiece(accessor, random, x, y, z, direction, depth);
        } else if (type == RoomCrossing.class) {
            return RoomCrossing.createPiece(accessor, random, x, y, z, direction, depth);
        } else if (type == StairsStraight.class) {
            return StairsStraight.createPiece(accessor, random, x, y, z, direction, depth);
        } else if (type == Stairs.class) {
            return Stairs.createPiece(accessor, random, x, y, z, direction, depth);
        } else if (type == Crossing.class) {
            return Crossing.createPiece(accessor, random, x, y, z, direction, depth);
        } else if (type == ChestCorridor.class) {
            return ChestCorridor.createPiece(accessor, random, x, y, z, direction, depth);
        } else if (type == PortalRoom.class) {
            return PortalRoom.createPiece(accessor, random, x, y, z, direction, depth);
        }
        return null;
    }

    // ------------------------------------------------------------------ 基础

    static class PieceWeight {
        final Class<?> pieceClass;
        final int weight;
        final int limit;
        final int minDepth;
        int placed;

        PieceWeight(Class<?> pieceClass, int weight, int limit, int minDepth) {
            this.pieceClass = pieceClass;
            this.weight = weight;
            this.limit = limit;
            this.minDepth = minDepth;
        }

        boolean canPlaceAt(int depth) {
            return (limit == 0 || placed < limit) && (minDepth == 0 || depth > minDepth);
        }

        boolean canPlaceMore() {
            return limit == 0 || placed < limit;
        }
    }

    /** 实心 20% 裂纹砖，其余深渊石砖；非实心位空气。 */
    static class Stones extends StructurePiece.BlockSelector {
        @Override
        public void next(RandomSource random, int x, int y, int z, boolean solid) {
            this.next = solid
                    ? (random.nextFloat() < 0.2F ? ACBlocks.CRACKED_ABYSSAL_STONE_BRICK.get().defaultBlockState()
                            : ACBlocks.ABYSSAL_STONE_BRICK.get().defaultBlockState())
                    : Blocks.CAVE_AIR.defaultBlockState();
        }
    }

    enum SmallDoorType {
        OPENING,
        WOOD_DOOR,
        GRATES,
        IRON_DOOR
    }

    abstract static class Piece extends StructurePiece {
        protected SmallDoorType entryDoor = SmallDoorType.OPENING;

        protected Piece(StructurePieceType type, int depth, BoundingBox box) {
            super(type, depth, box);
        }

        protected Piece(StructurePieceType type, CompoundTag tag) {
            super(type, tag);
            String name = tag.getString("EntryDoor");
            if (!name.isEmpty()) {
                this.entryDoor = SmallDoorType.valueOf(name);
            }
        }

        @Override
        protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
            tag.putString("EntryDoor", this.entryDoor.name());
        }

        protected final BlockState brick() {
            return ACBlocks.ABYSSAL_STONE_BRICK.get().defaultBlockState();
        }

        protected final BlockState slab() {
            return ACBlocks.ABYSSAL_STONE_BRICK_SLAB.get().defaultBlockState();
        }

        protected final BlockState fence() {
            return ACBlocks.ABYSSAL_STONE_BRICK_FENCE.get().defaultBlockState();
        }

        protected final BlockState air() {
            return Blocks.CAVE_AIR.defaultBlockState();
        }

        protected final void brick(WorldGenLevel level, int x, int y, int z, BoundingBox box) {
            this.placeBlock(level, brick(), x, y, z, box);
        }

        protected final void slab(WorldGenLevel level, int x, int y, int z, BoundingBox box) {
            this.placeBlock(level, slab(), x, y, z, box);
        }

        protected final void air(WorldGenLevel level, int x, int y, int z, BoundingBox box) {
            this.placeBlock(level, air(), x, y, z, box);
        }

        protected final void box(WorldGenLevel level, BoundingBox box, int x1, int y1, int z1, int x2, int y2, int z2) {
            this.generateBox(level, box, x1, y1, z1, x2, y2, z2, brick(), brick(), false);
        }

        protected final void boxAir(WorldGenLevel level, BoundingBox box, int x1, int y1, int z1, int x2, int y2, int z2) {
            this.generateBox(level, box, x1, y1, z1, x2, y2, z2, air(), air(), false);
        }

        protected final void boxSlab(WorldGenLevel level, BoundingBox box, int x1, int y1, int z1, int x2, int y2, int z2) {
            this.generateBox(level, box, x1, y1, z1, x2, y2, z2, slab(), slab(), false);
        }

        protected final void boxFence(WorldGenLevel level, BoundingBox box, int x1, int y1, int z1, int x2, int y2, int z2) {
            this.generateBox(level, box, x1, y1, z1, x2, y2, z2, fence(), fence(), false);
        }

        protected final void boxRandom(WorldGenLevel level, BoundingBox box, int x1, int y1, int z1, int x2, int y2, int z2,
                                       boolean solid, RandomSource random) {
            this.generateBox(level, box, x1, y1, z1, x2, y2, z2, solid, random, STONES);
        }

        protected final void placeDoor(WorldGenLevel level, RandomSource random, BoundingBox box,
                                       SmallDoorType type, int x, int y, int z) {
            switch (type) {
                case OPENING:
                    this.boxAir(level, box, x, y, z, x + SMALL_DOOR_WIDTH - 1, y + SMALL_DOOR_HEIGHT - 1, z);
                    break;
                case WOOD_DOOR:
                    this.brick(level, x, y, z, box);
                    this.brick(level, x, y + 1, z, box);
                    this.brick(level, x, y + 2, z, box);
                    this.brick(level, x + 1, y + 2, z, box);
                    this.brick(level, x + 2, y + 2, z, box);
                    this.brick(level, x + 2, y + 1, z, box);
                    this.brick(level, x + 2, y, z, box);
                    this.placeBlock(level, ACBlocks.DARKLANDS_OAK_DOOR.get().defaultBlockState(), x + 1, y, z, box);
                    this.placeBlock(level,
                            ACBlocks.DARKLANDS_OAK_DOOR.get().defaultBlockState()
                                    .setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), x + 1, y + 1, z, box);
                    break;
                case GRATES:
                    this.air(level, x + 1, y, z, box);
                    this.air(level, x + 1, y + 1, z, box);
                    this.placeBlock(level, fence().setValue(FenceBlock.WEST, Boolean.TRUE), x, y, z, box);
                    this.placeBlock(level, fence().setValue(FenceBlock.WEST, Boolean.TRUE), x, y + 1, z, box);
                    this.placeBlock(level, fence().setValue(FenceBlock.EAST, Boolean.TRUE)
                            .setValue(FenceBlock.WEST, Boolean.TRUE), x, y + 2, z, box);
                    this.placeBlock(level, fence().setValue(FenceBlock.EAST, Boolean.TRUE)
                            .setValue(FenceBlock.WEST, Boolean.TRUE), x + 1, y + 2, z, box);
                    this.placeBlock(level, fence().setValue(FenceBlock.EAST, Boolean.TRUE)
                            .setValue(FenceBlock.WEST, Boolean.TRUE), x + 2, y + 2, z, box);
                    this.placeBlock(level, fence().setValue(FenceBlock.EAST, Boolean.TRUE), x + 2, y + 1, z, box);
                    this.placeBlock(level, fence().setValue(FenceBlock.EAST, Boolean.TRUE), x + 2, y, z, box);
                    break;
                case IRON_DOOR:
                    this.brick(level, x, y, z, box);
                    this.brick(level, x, y + 1, z, box);
                    this.brick(level, x, y + 2, z, box);
                    this.brick(level, x + 1, y + 2, z, box);
                    this.brick(level, x + 2, y + 2, z, box);
                    this.brick(level, x + 2, y + 1, z, box);
                    this.brick(level, x + 2, y, z, box);
                    this.placeBlock(level, Blocks.IRON_DOOR.defaultBlockState(), x + 1, y, z, box);
                    this.placeBlock(level, Blocks.IRON_DOOR.defaultBlockState()
                            .setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), x + 1, y + 1, z, box);
                    this.placeBlock(level, Blocks.STONE_BUTTON.defaultBlockState()
                            .setValue(ButtonBlock.FACING, Direction.NORTH), x + 2, y + 1, z + 1, box);
                    this.placeBlock(level, Blocks.STONE_BUTTON.defaultBlockState()
                            .setValue(ButtonBlock.FACING, Direction.SOUTH), x + 2, y + 1, z - 1, box);
                    break;
            }
        }

        protected final SmallDoorType randomDoor(RandomSource random) {
            return switch (random.nextInt(5)) {
                case 2 -> SmallDoorType.WOOD_DOOR;
                case 3 -> SmallDoorType.GRATES;
                case 4 -> SmallDoorType.IRON_DOOR;
                default -> SmallDoorType.OPENING;
            };
        }

        @Nullable
        protected final StructurePiece nextNormal(StartPiece start, StructurePieceAccessor accessor, RandomSource random,
                                                 int dx, int dy) {
            Direction direction = this.getOrientation();
            if (direction == null) {
                return null;
            }
            return switch (direction) {
                case NORTH -> generateAndAddPiece(start, accessor, random,
                        this.boundingBox.minX() + dx, this.boundingBox.minY() + dy,
                        this.boundingBox.minZ() - 1, direction, this.getGenDepth());
                case SOUTH -> generateAndAddPiece(start, accessor, random,
                        this.boundingBox.minX() + dx, this.boundingBox.minY() + dy,
                        this.boundingBox.maxZ() + 1, direction, this.getGenDepth());
                case WEST -> generateAndAddPiece(start, accessor, random,
                        this.boundingBox.minX() - 1, this.boundingBox.minY() + dy,
                        this.boundingBox.minZ() + dx, direction, this.getGenDepth());
                case EAST -> generateAndAddPiece(start, accessor, random,
                        this.boundingBox.maxX() + 1, this.boundingBox.minY() + dy,
                        this.boundingBox.minZ() + dx, direction, this.getGenDepth());
                default -> null;
            };
        }

        @Nullable
        protected final StructurePiece nextX(StartPiece start, StructurePieceAccessor accessor, RandomSource random,
                                             int dy, int dz) {
            Direction direction = this.getOrientation();
            if (direction == null) {
                return null;
            }
            return switch (direction) {
                case SOUTH, NORTH -> generateAndAddPiece(start, accessor, random,
                        this.boundingBox.minX() - 1, this.boundingBox.minY() + dy,
                        this.boundingBox.minZ() + dz, Direction.WEST, this.getGenDepth());
                case WEST, EAST -> generateAndAddPiece(start, accessor, random,
                        this.boundingBox.minX() + dz, this.boundingBox.minY() + dy,
                        this.boundingBox.minZ() - 1, Direction.NORTH, this.getGenDepth());
                default -> null;
            };
        }

        @Nullable
        protected final StructurePiece nextZ(StartPiece start, StructurePieceAccessor accessor, RandomSource random,
                                             int dy, int dz) {
            Direction direction = this.getOrientation();
            if (direction == null) {
                return null;
            }
            return switch (direction) {
                case SOUTH, NORTH -> generateAndAddPiece(start, accessor, random,
                        this.boundingBox.maxX() + 1, this.boundingBox.minY() + dy,
                        this.boundingBox.minZ() + dz, Direction.EAST, this.getGenDepth());
                case WEST, EAST -> generateAndAddPiece(start, accessor, random,
                        this.boundingBox.minX() + dz, this.boundingBox.minY() + dy,
                        this.boundingBox.maxZ() + 1, Direction.SOUTH, this.getGenDepth());
                default -> null;
            };
        }

        protected static boolean canGoDeeper(@Nullable BoundingBox box) {
            return box != null && box.minY() > LOWEST_Y;
        }
    }

    // ------------------------------------------------------------------ 楼梯（起始件）

    public static class Stairs extends Piece {
        private boolean isSource;

        Stairs(StructurePieceType type, int depth, RandomSource random, int x, int z) {
            super(type, depth, new BoundingBox(x, START_Y, z, x + 5 - 1, START_Y + 11 - 1, z + 5 - 1));
            this.isSource = true;
            this.setOrientation(Direction.Plane.HORIZONTAL.getRandomDirection(random));
            this.entryDoor = SmallDoorType.OPENING;
        }

        Stairs(StructurePieceType type, int depth, RandomSource random, BoundingBox box, Direction direction) {
            super(type, depth, box);
            this.setOrientation(direction);
            this.entryDoor = this.randomDoor(random);
        }

        Stairs(StructurePieceType type, CompoundTag tag) {
            super(type, tag);
            this.isSource = tag.getBoolean("Source");
        }

        @Override
        protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
            super.addAdditionalSaveData(context, tag);
            tag.putBoolean("Source", this.isSource);
        }

        @Nullable
        static Stairs createPiece(StructurePieceAccessor accessor, RandomSource random, int x, int y, int z,
                                  Direction direction, int depth) {
            BoundingBox box = BoundingBox.orientBox(x, y, z, -1, -7, 0, 5, 11, 5, direction);
            return canGoDeeper(box) && accessor.findCollisionPiece(box) == null
                    ? new Stairs(STAIRS_TYPE.get(), depth, random, box, direction) : null;
        }

        @Override
        public void addChildren(StructurePiece start, StructurePieceAccessor accessor, RandomSource random) {
            if (this.isSource) {
                pendingPieceType = Crossing.class;
            }
            this.nextNormal((StartPiece) start, accessor, random, 1, 1);
        }

        @Override
        public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator,
                                RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pos) {
            this.boxRandom(level, box, 0, 0, 0, 4, 10, 4, true, random);
            this.placeDoor(level, random, box, this.entryDoor, 1, 7, 0);
            this.placeDoor(level, random, box, SmallDoorType.OPENING, 1, 1, 4);
            this.brick(level, 2, 6, 1, box);
            this.brick(level, 1, 5, 1, box);
            this.slab(level, 1, 6, 1, box);
            this.brick(level, 1, 5, 2, box);
            this.brick(level, 1, 4, 3, box);
            this.slab(level, 1, 5, 3, box);
            this.brick(level, 2, 4, 3, box);
            this.brick(level, 3, 3, 3, box);
            this.slab(level, 3, 4, 3, box);
            this.brick(level, 3, 3, 2, box);
            this.brick(level, 3, 2, 1, box);
            this.slab(level, 3, 3, 1, box);
            this.brick(level, 2, 2, 1, box);
            this.brick(level, 1, 1, 1, box);
            this.slab(level, 1, 2, 1, box);
            this.brick(level, 1, 1, 2, box);
            this.slab(level, 1, 1, 3, box);
        }
    }

    /** 起始件：额外挂载待生成队列与传送门房间指针。 */
    public static class StartPiece extends Stairs {
        PieceWeight previousPiece;
        @Nullable
        PortalRoom portalRoomPiece;
        final List<StructurePiece> pendingChildren = new ArrayList<>();

        public StartPiece(RandomSource random, int x, int z) {
            super(STAIRS_TYPE.get(), 0, random, x, z);
        }
    }

    // ------------------------------------------------------------------ 直廊

    public static class Straight extends Piece {
        private boolean expandsX;
        private boolean expandsZ;

        Straight(StructurePieceType type, int depth, RandomSource random, BoundingBox box, Direction direction) {
            super(type, depth, box);
            this.setOrientation(direction);
            this.entryDoor = this.randomDoor(random);
            this.expandsX = random.nextInt(2) == 0;
            this.expandsZ = random.nextInt(2) == 0;
        }

        Straight(StructurePieceType type, CompoundTag tag) {
            super(type, tag);
            this.expandsX = tag.getBoolean("Left");
            this.expandsZ = tag.getBoolean("Right");
        }

        @Override
        protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
            super.addAdditionalSaveData(context, tag);
            tag.putBoolean("Left", this.expandsX);
            tag.putBoolean("Right", this.expandsZ);
        }

        @Nullable
        static Straight createPiece(StructurePieceAccessor accessor, RandomSource random, int x, int y, int z,
                                    Direction direction, int depth) {
            BoundingBox box = BoundingBox.orientBox(x, y, z, -1, -1, 0, 5, 5, 7, direction);
            return canGoDeeper(box) && accessor.findCollisionPiece(box) == null
                    ? new Straight(STRAIGHT_TYPE.get(), depth, random, box, direction) : null;
        }

        @Override
        public void addChildren(StructurePiece start, StructurePieceAccessor accessor, RandomSource random) {
            this.nextNormal((StartPiece) start, accessor, random, 1, 1);
            if (this.expandsX) {
                this.nextX((StartPiece) start, accessor, random, 1, 2);
            }
            if (this.expandsZ) {
                this.nextZ((StartPiece) start, accessor, random, 1, 2);
            }
        }

        @Override
        public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator,
                                RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pos) {
            this.boxRandom(level, box, 0, 0, 0, 4, 4, 6, true, random);
            this.placeDoor(level, random, box, this.entryDoor, 1, 1, 0);
            this.placeDoor(level, random, box, SmallDoorType.OPENING, 1, 1, 6);
            if (this.expandsX) {
                this.boxAir(level, box, 0, 1, 2, 0, 3, 4);
            }
            if (this.expandsZ) {
                this.boxAir(level, box, 4, 1, 2, 4, 3, 4);
            }
        }
    }

    // ------------------------------------------------------------------ 传送门房间

    public static class PortalRoom extends Piece {
        private boolean hasSpawner;

        PortalRoom(StructurePieceType type, int depth, RandomSource random, BoundingBox box, Direction direction) {
            super(type, depth, box);
            this.setOrientation(direction);
        }

        PortalRoom(StructurePieceType type, CompoundTag tag) {
            super(type, tag);
            this.hasSpawner = tag.getBoolean("Mob");
        }

        @Override
        protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
            super.addAdditionalSaveData(context, tag);
            tag.putBoolean("Mob", this.hasSpawner);
        }

        @Nullable
        static PortalRoom createPiece(StructurePieceAccessor accessor, RandomSource random, int x, int y, int z,
                                      Direction direction, int depth) {
            BoundingBox box = BoundingBox.orientBox(x, y, z, -4, -1, 0, 11, 8, 16, direction);
            return canGoDeeper(box) && accessor.findCollisionPiece(box) == null
                    ? new PortalRoom(PORTAL_ROOM_TYPE.get(), depth, random, box, direction) : null;
        }

        @Override
        public void addChildren(StructurePiece start, StructurePieceAccessor accessor, RandomSource random) {
            if (start != null) {
                ((StartPiece) start).portalRoomPiece = this;
            }
        }

        @Override
        public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator,
                                RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pos) {
            this.boxRandom(level, box, 0, 0, 0, 10, 7, 15, false, random);
            this.placeDoor(level, random, box, SmallDoorType.GRATES, 4, 1, 0);
            int y = 6;
            this.boxRandom(level, box, 1, y, 1, 1, y, 14, false, random);
            this.boxRandom(level, box, 9, y, 1, 9, y, 14, false, random);
            this.boxRandom(level, box, 2, y, 1, 8, y, 2, false, random);
            this.boxRandom(level, box, 2, y, 14, 8, y, 14, false, random);
            this.boxRandom(level, box, 1, 1, 1, 2, 1, 4, false, random);
            this.boxRandom(level, box, 8, 1, 1, 9, 1, 4, false, random);
            this.box(level, box, 1, 1, 1, 1, 1, 3);
            this.box(level, box, 9, 1, 1, 9, 1, 3);
            // 原作这两条是液态珊瑚，用液体方块替换普通砖
            BlockState coralium = ACBlocks.LIQUID_CORALIUM.get().defaultBlockState();
            this.generateBox(level, box, 1, 1, 1, 1, 1, 3, coralium, coralium, false);
            this.generateBox(level, box, 9, 1, 1, 9, 1, 3, coralium, coralium, false);
            this.boxRandom(level, box, 3, 1, 8, 7, 1, 12, false, random);
            this.generateBox(level, box, 4, 1, 9, 6, 1, 11, coralium, coralium, false);

            for (int i = 3; i < 14; i += 2) {
                this.boxFence(level, box, 0, 3, i, 0, 4, i);
                this.boxFence(level, box, 10, 3, i, 10, 4, i);
            }
            for (int i = 2; i < 9; i += 2) {
                this.boxFence(level, box, i, 3, 15, i, 4, 15);
            }

            this.boxRandom(level, box, 4, 1, 5, 6, 1, 7, false, random);
            this.boxRandom(level, box, 4, 2, 6, 6, 2, 7, false, random);
            this.boxRandom(level, box, 4, 3, 7, 6, 3, 7, false, random);

            BlockState stairs = ACBlocks.ABYSSAL_STONE_BRICK_STAIRS.get().defaultBlockState()
                    .setValue(StairBlock.FACING, Direction.NORTH);
            for (int j = 4; j <= 6; j++) {
                this.placeBlock(level, stairs, j, 1, 4, box);
                this.placeBlock(level, stairs, j, 2, 5, box);
                this.placeBlock(level, stairs, j, 3, 6, box);
            }

            this.brick(level, 4, 3, 8, box);
            this.brick(level, 5, 3, 8, box);
            this.brick(level, 6, 3, 8, box);

            this.brick(level, 4, 3, 12, box);
            this.brick(level, 5, 3, 12, box);
            this.brick(level, 6, 3, 12, box);
            this.placeBlock(level, fence(), 4, 4, 12, box);
            this.placeBlock(level, fence(), 5, 4, 12, box);
            this.placeBlock(level, fence(), 6, 4, 12, box);

            // 原作：恐惧之地注能动力石（BlockPSDL）
            this.placeBlock(level, ACBlocks.DREADLANDS_INFUSED_POWERSTONE.get().defaultBlockState(), 5, 4, 10, box);

            this.brick(level, 5, 3, 10, box);
            this.brick(level, 4, 3, 10, box);
            this.brick(level, 6, 3, 10, box);
            this.brick(level, 5, 3, 9, box);
            this.brick(level, 4, 3, 9, box);
            this.brick(level, 6, 3, 9, box);
            this.brick(level, 5, 3, 11, box);
            this.brick(level, 4, 3, 11, box);
            this.brick(level, 6, 3, 11, box);

            this.brick(level, 3, 3, 9, box);
            this.brick(level, 3, 3, 10, box);
            this.brick(level, 3, 3, 11, box);
            this.placeBlock(level, fence(), 3, 4, 9, box);
            this.placeBlock(level, fence(), 3, 4, 10, box);
            this.placeBlock(level, fence(), 3, 4, 11, box);

            this.brick(level, 7, 3, 9, box);
            this.brick(level, 7, 3, 10, box);
            this.brick(level, 7, 3, 11, box);
            this.placeBlock(level, fence(), 7, 4, 9, box);
            this.placeBlock(level, fence(), 7, 4, 10, box);
            this.placeBlock(level, fence(), 7, 4, 11, box);

            this.brick(level, 7, 3, 12, box);
            this.placeBlock(level, fence(), 7, 4, 12, box);
            this.brick(level, 3, 3, 12, box);
            this.placeBlock(level, fence(), 3, 4, 12, box);
            this.brick(level, 7, 3, 8, box);
            this.placeBlock(level, fence(), 7, 4, 8, box);
            this.brick(level, 3, 3, 8, box);
            this.placeBlock(level, fence(), 3, 4, 8, box);

            if (!this.hasSpawner) {
                BlockPos spawnerPos = new BlockPos(this.getWorldX(5, 6), this.getWorldY(3), this.getWorldZ(5, 6));
                if (box.isInside(spawnerPos)) {
                    this.hasSpawner = true;
                    level.setBlock(spawnerPos, Blocks.SPAWNER.defaultBlockState(), 2);
                    BlockEntity blockEntity = level.getBlockEntity(spawnerPos);
                    if (blockEntity instanceof SpawnerBlockEntity spawner) {
                        spawner.setEntityId(ACEntities.ABYSSAL_ZOMBIE.get(), random);
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------ 箱廊

    public static class ChestCorridor extends Piece {
        private boolean hasMadeChest;

        ChestCorridor(StructurePieceType type, int depth, RandomSource random, BoundingBox box, Direction direction) {
            super(type, depth, box);
            this.setOrientation(direction);
            this.entryDoor = this.randomDoor(random);
        }

        ChestCorridor(StructurePieceType type, CompoundTag tag) {
            super(type, tag);
            this.hasMadeChest = tag.getBoolean("Chest");
        }

        @Override
        protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
            super.addAdditionalSaveData(context, tag);
            tag.putBoolean("Chest", this.hasMadeChest);
        }

        @Nullable
        static ChestCorridor createPiece(StructurePieceAccessor accessor, RandomSource random, int x, int y, int z,
                                         Direction direction, int depth) {
            BoundingBox box = BoundingBox.orientBox(x, y, z, -1, -1, 0, 5, 5, 7, direction);
            return canGoDeeper(box) && accessor.findCollisionPiece(box) == null
                    ? new ChestCorridor(CHEST_CORRIDOR_TYPE.get(), depth, random, box, direction) : null;
        }

        @Override
        public void addChildren(StructurePiece start, StructurePieceAccessor accessor, RandomSource random) {
            this.nextNormal((StartPiece) start, accessor, random, 1, 1);
        }

        @Override
        public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator,
                                RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pos) {
            this.boxRandom(level, box, 0, 0, 0, 4, 4, 6, true, random);
            this.placeDoor(level, random, box, this.entryDoor, 1, 1, 0);
            this.placeDoor(level, random, box, SmallDoorType.OPENING, 1, 1, 6);
            this.box(level, box, 3, 1, 2, 3, 1, 4);
            this.slab(level, 3, 1, 1, box);
            this.slab(level, 3, 1, 5, box);
            this.slab(level, 3, 2, 2, box);
            this.slab(level, 3, 2, 4, box);
            for (int i = 2; i <= 4; i++) {
                this.slab(level, 2, 1, i, box);
            }
            if (!this.hasMadeChest && box.isInside(new BlockPos(this.getWorldX(3, 3), this.getWorldY(2), this.getWorldZ(3, 3)))) {
                this.hasMadeChest = true;
                this.createChest(level, box, random, 3, 2, 3, LOOT_CORRIDOR);
            }
        }
    }

    // ------------------------------------------------------------------ 十字厅

    public static class RoomCrossing extends Piece {
        private int roomType;

        RoomCrossing(StructurePieceType type, int depth, RandomSource random, BoundingBox box, Direction direction) {
            super(type, depth, box);
            this.setOrientation(direction);
            this.entryDoor = this.randomDoor(random);
            this.roomType = random.nextInt(5);
        }

        RoomCrossing(StructurePieceType type, CompoundTag tag) {
            super(type, tag);
            this.roomType = tag.getInt("Type");
        }

        @Override
        protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
            super.addAdditionalSaveData(context, tag);
            tag.putInt("Type", this.roomType);
        }

        @Nullable
        static RoomCrossing createPiece(StructurePieceAccessor accessor, RandomSource random, int x, int y, int z,
                                        Direction direction, int depth) {
            BoundingBox box = BoundingBox.orientBox(x, y, z, -4, -1, 0, 11, 7, 11, direction);
            return canGoDeeper(box) && accessor.findCollisionPiece(box) == null
                    ? new RoomCrossing(ROOM_CROSSING_TYPE.get(), depth, random, box, direction) : null;
        }

        @Override
        public void addChildren(StructurePiece start, StructurePieceAccessor accessor, RandomSource random) {
            this.nextNormal((StartPiece) start, accessor, random, 4, 1);
            this.nextX((StartPiece) start, accessor, random, 1, 4);
            this.nextZ((StartPiece) start, accessor, random, 1, 4);
        }

        @Override
        public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator,
                                RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pos) {
            this.boxRandom(level, box, 0, 0, 0, 10, 6, 10, true, random);
            this.placeDoor(level, random, box, this.entryDoor, 4, 1, 0);
            this.boxAir(level, box, 4, 1, 10, 6, 3, 10);
            this.boxAir(level, box, 0, 1, 4, 0, 3, 6);
            this.boxAir(level, box, 10, 1, 4, 10, 3, 6);

            BlockState torch = Blocks.TORCH.defaultBlockState();
            BlockState wallTorch = Blocks.WALL_TORCH.defaultBlockState();
            switch (this.roomType) {
                case 0 -> {
                    this.brick(level, 5, 1, 5, box);
                    this.brick(level, 5, 2, 5, box);
                    this.brick(level, 5, 3, 5, box);
                    this.placeBlock(level, wallTorch.setValue(WallTorchBlock.FACING, Direction.WEST), 4, 3, 5, box);
                    this.placeBlock(level, wallTorch.setValue(WallTorchBlock.FACING, Direction.EAST), 6, 3, 5, box);
                    this.placeBlock(level, wallTorch.setValue(WallTorchBlock.FACING, Direction.SOUTH), 5, 3, 4, box);
                    this.placeBlock(level, wallTorch.setValue(WallTorchBlock.FACING, Direction.NORTH), 5, 3, 6, box);
                    this.slab(level, 4, 1, 4, box);
                    this.slab(level, 4, 1, 5, box);
                    this.slab(level, 4, 1, 6, box);
                    this.slab(level, 6, 1, 4, box);
                    this.slab(level, 6, 1, 5, box);
                    this.slab(level, 6, 1, 6, box);
                    this.slab(level, 5, 1, 4, box);
                    this.slab(level, 5, 1, 6, box);
                }
                case 1 -> {
                    for (int i = 0; i < 5; i++) {
                        this.brick(level, 3, 1, 3 + i, box);
                        this.brick(level, 7, 1, 3 + i, box);
                        this.brick(level, 3 + i, 1, 3, box);
                        this.brick(level, 3 + i, 1, 7, box);
                    }
                    this.brick(level, 5, 1, 5, box);
                    this.brick(level, 5, 2, 5, box);
                    this.brick(level, 5, 3, 5, box);
                    this.placeBlock(level, ACBlocks.LIQUID_CORALIUM.get().defaultBlockState(), 5, 4, 5, box);
                }
                case 2 -> {
                    for (int i = 1; i <= 9; i++) {
                        this.placeBlock(level, ACBlocks.ABYSSAL_STONE.get().defaultBlockState(), 1, 3, i, box);
                        this.placeBlock(level, ACBlocks.ABYSSAL_STONE.get().defaultBlockState(), 9, 3, i, box);
                    }
                    for (int i = 1; i <= 9; i++) {
                        this.placeBlock(level, ACBlocks.ABYSSAL_STONE.get().defaultBlockState(), i, 3, 1, box);
                        this.placeBlock(level, ACBlocks.ABYSSAL_STONE.get().defaultBlockState(), i, 3, 9, box);
                    }
                    this.placeBlock(level, ACBlocks.ABYSSAL_STONE.get().defaultBlockState(), 5, 1, 4, box);
                    this.placeBlock(level, ACBlocks.ABYSSAL_STONE.get().defaultBlockState(), 5, 1, 6, box);
                    this.placeBlock(level, ACBlocks.ABYSSAL_STONE.get().defaultBlockState(), 5, 3, 4, box);
                    this.placeBlock(level, ACBlocks.ABYSSAL_STONE.get().defaultBlockState(), 5, 3, 6, box);
                    this.placeBlock(level, ACBlocks.ABYSSAL_STONE.get().defaultBlockState(), 4, 1, 5, box);
                    this.placeBlock(level, ACBlocks.ABYSSAL_STONE.get().defaultBlockState(), 6, 1, 5, box);
                    this.placeBlock(level, ACBlocks.ABYSSAL_STONE.get().defaultBlockState(), 4, 3, 5, box);
                    this.placeBlock(level, ACBlocks.ABYSSAL_STONE.get().defaultBlockState(), 6, 3, 5, box);
                    for (int i = 1; i <= 3; i++) {
                        this.placeBlock(level, ACBlocks.ABYSSAL_STONE.get().defaultBlockState(), 4, i, 4, box);
                        this.placeBlock(level, ACBlocks.ABYSSAL_STONE.get().defaultBlockState(), 6, i, 4, box);
                        this.placeBlock(level, ACBlocks.ABYSSAL_STONE.get().defaultBlockState(), 4, i, 6, box);
                        this.placeBlock(level, ACBlocks.ABYSSAL_STONE.get().defaultBlockState(), 6, i, 6, box);
                    }
                    this.placeBlock(level, torch, 5, 3, 5, box);
                    BlockState planks = ACBlocks.DARKLANDS_OAK_PLANKS.get().defaultBlockState();
                    for (int i = 2; i <= 8; i++) {
                        this.placeBlock(level, planks, 2, 3, i, box);
                        this.placeBlock(level, planks, 3, 3, i, box);
                        if (i <= 3 || i >= 7) {
                            this.placeBlock(level, planks, 4, 3, i, box);
                            this.placeBlock(level, planks, 5, 3, i, box);
                            this.placeBlock(level, planks, 6, 3, i, box);
                        }
                        this.placeBlock(level, planks, 7, 3, i, box);
                        this.placeBlock(level, planks, 8, 3, i, box);
                    }
                    BlockState ladder = Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.WEST);
                    this.placeBlock(level, ladder, 9, 1, 3, box);
                    this.placeBlock(level, ladder, 9, 2, 3, box);
                    this.placeBlock(level, ladder, 9, 3, 3, box);
                    this.createChest(level, box, random, 3, 4, 8, LOOT_CROSSING);
                }
                default -> {
                    // 原作仅使用 0~2 号房型，其余取空房
                }
            }
        }
    }

    // ------------------------------------------------------------------ 直楼梯

    public static class StairsStraight extends Piece {
        StairsStraight(StructurePieceType type, int depth, RandomSource random, BoundingBox box, Direction direction) {
            super(type, depth, box);
            this.setOrientation(direction);
            this.entryDoor = this.randomDoor(random);
        }

        StairsStraight(StructurePieceType type, CompoundTag tag) {
            super(type, tag);
        }

        @Nullable
        static StairsStraight createPiece(StructurePieceAccessor accessor, RandomSource random, int x, int y, int z,
                                          Direction direction, int depth) {
            BoundingBox box = BoundingBox.orientBox(x, y, z, -1, -7, 0, 5, 11, 8, direction);
            return canGoDeeper(box) && accessor.findCollisionPiece(box) == null
                    ? new StairsStraight(STAIRS_STRAIGHT_TYPE.get(), depth, random, box, direction) : null;
        }

        @Override
        public void addChildren(StructurePiece start, StructurePieceAccessor accessor, RandomSource random) {
            this.nextNormal((StartPiece) start, accessor, random, 1, 1);
        }

        @Override
        public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator,
                                RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pos) {
            this.boxRandom(level, box, 0, 0, 0, 4, 10, 7, true, random);
            this.placeDoor(level, random, box, this.entryDoor, 1, 7, 0);
            this.placeDoor(level, random, box, SmallDoorType.OPENING, 1, 1, 7);
            BlockState stairs = ACBlocks.ABYSSAL_COBBLESTONE_STAIRS.get().defaultBlockState()
                    .setValue(StairBlock.FACING, Direction.SOUTH);
            for (int j = 0; j < 6; j++) {
                this.placeBlock(level, stairs, 1, 6 - j, 1 + j, box);
                this.placeBlock(level, stairs, 2, 6 - j, 1 + j, box);
                this.placeBlock(level, stairs, 3, 6 - j, 1 + j, box);
                if (j < 5) {
                    this.brick(level, 1, 5 - j, 1 + j, box);
                    this.brick(level, 2, 5 - j, 1 + j, box);
                    this.brick(level, 3, 5 - j, 1 + j, box);
                }
            }
        }
    }

    // ------------------------------------------------------------------ 牢房

    public static class Prison extends Piece {
        Prison(StructurePieceType type, int depth, RandomSource random, BoundingBox box, Direction direction) {
            super(type, depth, box);
            this.setOrientation(direction);
            this.entryDoor = this.randomDoor(random);
        }

        Prison(StructurePieceType type, CompoundTag tag) {
            super(type, tag);
        }

        @Nullable
        static Prison createPiece(StructurePieceAccessor accessor, RandomSource random, int x, int y, int z,
                                  Direction direction, int depth) {
            BoundingBox box = BoundingBox.orientBox(x, y, z, -1, -1, 0, 9, 5, 11, direction);
            return canGoDeeper(box) && accessor.findCollisionPiece(box) == null
                    ? new Prison(PRISON_TYPE.get(), depth, random, box, direction) : null;
        }

        @Override
        public void addChildren(StructurePiece start, StructurePieceAccessor accessor, RandomSource random) {
            this.nextNormal((StartPiece) start, accessor, random, 1, 1);
        }

        @Override
        public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator,
                                RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pos) {
            this.boxRandom(level, box, 0, 0, 0, 8, 4, 10, true, random);
            this.placeDoor(level, random, box, this.entryDoor, 1, 1, 0);
            this.boxAir(level, box, 1, 1, 10, 3, 3, 10);
            this.boxRandom(level, box, 4, 1, 1, 4, 3, 1, false, random);
            this.boxRandom(level, box, 4, 1, 3, 4, 3, 3, false, random);
            this.boxRandom(level, box, 4, 1, 7, 4, 3, 7, false, random);
            this.boxRandom(level, box, 4, 1, 9, 4, 3, 9, false, random);
            this.boxFence(level, box, 4, 1, 4, 4, 3, 6);
            this.boxFence(level, box, 5, 1, 5, 7, 3, 5);
            this.placeBlock(level, fence(), 4, 3, 2, box);
            this.placeBlock(level, fence(), 4, 3, 8, box);
            BlockState lower = Blocks.IRON_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.WEST);
            BlockState upper = Blocks.IRON_DOOR.defaultBlockState()
                    .setValue(DoorBlock.FACING, Direction.WEST)
                    .setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER);
            this.placeBlock(level, lower, 4, 1, 2, box);
            this.placeBlock(level, upper, 4, 2, 2, box);
            this.placeBlock(level, lower, 4, 1, 8, box);
            this.placeBlock(level, upper, 4, 2, 8, box);
        }
    }

    // ------------------------------------------------------------------ 拐弯

    public static class LeftTurn extends Piece {
        LeftTurn(StructurePieceType type, int depth, RandomSource random, BoundingBox box, Direction direction) {
            super(type, depth, box);
            this.setOrientation(direction);
            this.entryDoor = this.randomDoor(random);
        }

        LeftTurn(StructurePieceType type, CompoundTag tag) {
            super(type, tag);
        }

        @Nullable
        static LeftTurn createPiece(StructurePieceAccessor accessor, RandomSource random, int x, int y, int z,
                                    Direction direction, int depth) {
            BoundingBox box = BoundingBox.orientBox(x, y, z, -1, -1, 0, 5, 5, 5, direction);
            return canGoDeeper(box) && accessor.findCollisionPiece(box) == null
                    ? new LeftTurn(LEFT_TURN_TYPE.get(), depth, random, box, direction) : null;
        }

        @Override
        public void addChildren(StructurePiece start, StructurePieceAccessor accessor, RandomSource random) {
            Direction direction = this.getOrientation();
            if (direction != Direction.NORTH && direction != Direction.EAST) {
                this.nextZ((StartPiece) start, accessor, random, 1, 1);
            } else {
                this.nextX((StartPiece) start, accessor, random, 1, 1);
            }
        }

        @Override
        public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator,
                                RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pos) {
            this.boxRandom(level, box, 0, 0, 0, 4, 4, 4, true, random);
            this.placeDoor(level, random, box, this.entryDoor, 1, 1, 0);
            Direction direction = this.getOrientation();
            if (direction != Direction.NORTH && direction != Direction.EAST) {
                this.boxAir(level, box, 4, 1, 1, 4, 3, 3);
            } else {
                this.boxAir(level, box, 0, 1, 1, 0, 3, 3);
            }
        }
    }

    public static class RightTurn extends LeftTurn {
        RightTurn(StructurePieceType type, int depth, RandomSource random, BoundingBox box, Direction direction) {
            super(type, depth, random, box, direction);
        }

        RightTurn(StructurePieceType type, CompoundTag tag) {
            super(type, tag);
        }

        @Nullable
        static RightTurn createPiece(StructurePieceAccessor accessor, RandomSource random, int x, int y, int z,
                                     Direction direction, int depth) {
            BoundingBox box = BoundingBox.orientBox(x, y, z, -1, -1, 0, 5, 5, 5, direction);
            return canGoDeeper(box) && accessor.findCollisionPiece(box) == null
                    ? new RightTurn(RIGHT_TURN_TYPE.get(), depth, random, box, direction) : null;
        }

        @Override
        public void addChildren(StructurePiece start, StructurePieceAccessor accessor, RandomSource random) {
            Direction direction = this.getOrientation();
            if (direction != Direction.NORTH && direction != Direction.EAST) {
                this.nextX((StartPiece) start, accessor, random, 1, 1);
            } else {
                this.nextZ((StartPiece) start, accessor, random, 1, 1);
            }
        }

        @Override
        public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator,
                                RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pos) {
            this.boxRandom(level, box, 0, 0, 0, 4, 4, 4, true, random);
            this.placeDoor(level, random, box, this.entryDoor, 1, 1, 0);
            Direction direction = this.getOrientation();
            if (direction != Direction.NORTH && direction != Direction.EAST) {
                this.boxAir(level, box, 0, 1, 1, 0, 3, 3);
            } else {
                this.boxAir(level, box, 4, 1, 1, 4, 3, 3);
            }
        }
    }

    // ------------------------------------------------------------------ 大十字

    public static class Crossing extends Piece {
        private boolean leftLow;
        private boolean leftHigh;
        private boolean rightLow;
        private boolean rightHigh;

        Crossing(StructurePieceType type, int depth, RandomSource random, BoundingBox box, Direction direction) {
            super(type, depth, box);
            this.setOrientation(direction);
            this.entryDoor = this.randomDoor(random);
            this.leftLow = random.nextBoolean();
            this.leftHigh = random.nextBoolean();
            this.rightLow = random.nextBoolean();
            this.rightHigh = random.nextInt(3) > 0;
        }

        Crossing(StructurePieceType type, CompoundTag tag) {
            super(type, tag);
            this.leftLow = tag.getBoolean("leftLow");
            this.leftHigh = tag.getBoolean("leftHigh");
            this.rightLow = tag.getBoolean("rightLow");
            this.rightHigh = tag.getBoolean("rightHigh");
        }

        @Override
        protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
            super.addAdditionalSaveData(context, tag);
            tag.putBoolean("leftLow", this.leftLow);
            tag.putBoolean("leftHigh", this.leftHigh);
            tag.putBoolean("rightLow", this.rightLow);
            tag.putBoolean("rightHigh", this.rightHigh);
        }

        @Nullable
        static Crossing createPiece(StructurePieceAccessor accessor, RandomSource random, int x, int y, int z,
                                    Direction direction, int depth) {
            BoundingBox box = BoundingBox.orientBox(x, y, z, -4, -3, 0, 10, 9, 11, direction);
            return canGoDeeper(box) && accessor.findCollisionPiece(box) == null
                    ? new Crossing(CROSSING_TYPE.get(), depth, random, box, direction) : null;
        }

        @Override
        public void addChildren(StructurePiece start, StructurePieceAccessor accessor, RandomSource random) {
            int dx = 3;
            int dz = 5;
            Direction direction = this.getOrientation();
            if (direction == Direction.WEST || direction == Direction.NORTH) {
                dx = 8 - dx;
                dz = 8 - dz;
            }
            this.nextNormal((StartPiece) start, accessor, random, 5, 1);
            if (this.leftLow) {
                this.nextX((StartPiece) start, accessor, random, dx, 1);
            }
            if (this.leftHigh) {
                this.nextX((StartPiece) start, accessor, random, dz, 7);
            }
            if (this.rightLow) {
                this.nextZ((StartPiece) start, accessor, random, dx, 1);
            }
            if (this.rightHigh) {
                this.nextZ((StartPiece) start, accessor, random, dz, 7);
            }
        }

        @Override
        public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator,
                                RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pos) {
            this.boxRandom(level, box, 0, 0, 0, 9, 8, 10, true, random);
            this.placeDoor(level, random, box, this.entryDoor, 4, 3, 0);
            if (this.leftLow) {
                this.boxAir(level, box, 0, 3, 1, 0, 5, 3);
            }
            if (this.rightLow) {
                this.boxAir(level, box, 9, 3, 1, 9, 5, 3);
            }
            if (this.leftHigh) {
                this.boxAir(level, box, 0, 5, 7, 0, 7, 9);
            }
            if (this.rightHigh) {
                this.boxAir(level, box, 9, 5, 7, 9, 7, 9);
            }
            this.boxAir(level, box, 5, 1, 10, 7, 3, 10);
            this.boxRandom(level, box, 1, 2, 1, 8, 2, 6, false, random);
            this.boxRandom(level, box, 4, 1, 5, 4, 4, 9, false, random);
            this.boxRandom(level, box, 8, 1, 5, 8, 4, 9, false, random);
            this.boxRandom(level, box, 1, 4, 7, 3, 4, 9, false, random);
            this.boxRandom(level, box, 1, 3, 5, 3, 3, 6, false, random);
            this.boxSlab(level, box, 1, 3, 4, 3, 3, 4);
            this.boxSlab(level, box, 1, 4, 6, 3, 4, 6);
            this.boxRandom(level, box, 5, 1, 7, 7, 1, 8, false, random);
            this.boxSlab(level, box, 5, 1, 9, 7, 1, 9);
            this.boxSlab(level, box, 5, 2, 7, 7, 2, 7);
            this.boxSlab(level, box, 4, 5, 7, 4, 5, 9);
            this.boxSlab(level, box, 8, 5, 7, 8, 5, 9);
            this.boxSlab(level, box, 5, 5, 7, 7, 5, 9);
        }
    }

    // ------------------------------------------------------------------ 长廊

    public static class Corridor extends Piece {
        private int steps;

        Corridor(StructurePieceType type, int depth, RandomSource random, BoundingBox box, Direction direction) {
            super(type, depth, box);
            this.setOrientation(direction);
            this.steps = direction != Direction.NORTH && direction != Direction.SOUTH
                    ? box.getXSpan() : box.getZSpan();
        }

        Corridor(StructurePieceType type, CompoundTag tag) {
            super(type, tag);
            this.steps = tag.getInt("Steps");
        }

        @Override
        protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
            super.addAdditionalSaveData(context, tag);
            tag.putInt("Steps", this.steps);
        }

        @Nullable
        static BoundingBox findCorridorSize(StructurePieceAccessor accessor, RandomSource random, int x, int y, int z,
                                            Direction direction) {
            BoundingBox box = BoundingBox.orientBox(x, y, z, -1, -1, 0, 5, 5, 4, direction);
            StructurePiece collide = accessor.findCollisionPiece(box);
            if (collide == null) {
                return null;
            }
            if (collide.getBoundingBox().minY() == box.minY()) {
                for (int i = 3; i >= 1; i--) {
                    BoundingBox shrunk = BoundingBox.orientBox(x, y, z, -1, -1, 0, 5, 5, Math.max(1, i - 1), direction);
                    if (!collide.getBoundingBox().intersects(shrunk)) {
                        return BoundingBox.orientBox(x, y, z, -1, -1, 0, 5, 5, i, direction);
                    }
                }
            }
            return null;
        }

        @Override
        public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator,
                                RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pos) {
            for (int i = 0; i < this.steps; i++) {
                this.brick(level, 0, 0, i, box);
                this.brick(level, 1, 0, i, box);
                this.brick(level, 2, 0, i, box);
                this.brick(level, 3, 0, i, box);
                this.brick(level, 4, 0, i, box);
                for (int j = 1; j <= 3; j++) {
                    this.brick(level, 0, j, i, box);
                    this.air(level, 1, j, i, box);
                    this.air(level, 2, j, i, box);
                    this.air(level, 3, j, i, box);
                    this.brick(level, 4, j, i, box);
                }
                this.brick(level, 0, 4, i, box);
                this.brick(level, 1, 4, i, box);
                this.brick(level, 2, 4, i, box);
                this.brick(level, 3, 4, i, box);
                this.brick(level, 4, 4, i, box);
            }
        }
    }
    // ------------------------------------------------------------------ 拼片类型注册

    public static final DeferredRegister<StructurePieceType> PIECES =
            DeferredRegister.create(Registries.STRUCTURE_PIECE, AbyssalCraft.MOD_ID);

    public static final Supplier<StructurePieceType> STAIRS_TYPE = PIECES.register("aby_stronghold_stairs",
            () -> (context, tag) -> loadStairs(tag));
    public static final Supplier<StructurePieceType> STRAIGHT_TYPE = PIECES.register("aby_stronghold_straight",
            () -> (context, tag) -> loadStraight(tag));
    public static final Supplier<StructurePieceType> PORTAL_ROOM_TYPE = PIECES.register("aby_stronghold_portal_room",
            () -> (context, tag) -> loadPortalRoom(tag));
    public static final Supplier<StructurePieceType> CHEST_CORRIDOR_TYPE = PIECES.register("aby_stronghold_chest_corridor",
            () -> (context, tag) -> loadChestCorridor(tag));
    public static final Supplier<StructurePieceType> ROOM_CROSSING_TYPE = PIECES.register("aby_stronghold_room_crossing",
            () -> (context, tag) -> loadRoomCrossing(tag));
    public static final Supplier<StructurePieceType> STAIRS_STRAIGHT_TYPE = PIECES.register("aby_stronghold_stairs_straight",
            () -> (context, tag) -> loadStairsStraight(tag));
    public static final Supplier<StructurePieceType> PRISON_TYPE = PIECES.register("aby_stronghold_prison",
            () -> (context, tag) -> loadPrison(tag));
    public static final Supplier<StructurePieceType> LEFT_TURN_TYPE = PIECES.register("aby_stronghold_left_turn",
            () -> (context, tag) -> loadLeftTurn(tag));
    public static final Supplier<StructurePieceType> RIGHT_TURN_TYPE = PIECES.register("aby_stronghold_right_turn",
            () -> (context, tag) -> loadRightTurn(tag));
    public static final Supplier<StructurePieceType> CROSSING_TYPE = PIECES.register("aby_stronghold_crossing",
            () -> (context, tag) -> loadCrossing(tag));
    public static final Supplier<StructurePieceType> CORRIDOR_TYPE = PIECES.register("aby_stronghold_corridor",
            () -> (context, tag) -> loadCorridor(tag));

    private static StructurePiece loadStairs(CompoundTag tag) {
        return new Stairs(STAIRS_TYPE.get(), tag);
    }

    private static StructurePiece loadStraight(CompoundTag tag) {
        return new Straight(STRAIGHT_TYPE.get(), tag);
    }

    private static StructurePiece loadPortalRoom(CompoundTag tag) {
        return new PortalRoom(PORTAL_ROOM_TYPE.get(), tag);
    }

    private static StructurePiece loadChestCorridor(CompoundTag tag) {
        return new ChestCorridor(CHEST_CORRIDOR_TYPE.get(), tag);
    }

    private static StructurePiece loadRoomCrossing(CompoundTag tag) {
        return new RoomCrossing(ROOM_CROSSING_TYPE.get(), tag);
    }

    private static StructurePiece loadStairsStraight(CompoundTag tag) {
        return new StairsStraight(STAIRS_STRAIGHT_TYPE.get(), tag);
    }

    private static StructurePiece loadPrison(CompoundTag tag) {
        return new Prison(PRISON_TYPE.get(), tag);
    }

    private static StructurePiece loadLeftTurn(CompoundTag tag) {
        return new LeftTurn(LEFT_TURN_TYPE.get(), tag);
    }

    private static StructurePiece loadRightTurn(CompoundTag tag) {
        return new RightTurn(RIGHT_TURN_TYPE.get(), tag);
    }

    private static StructurePiece loadCrossing(CompoundTag tag) {
        return new Crossing(CROSSING_TYPE.get(), tag);
    }

    private static StructurePiece loadCorridor(CompoundTag tag) {
        return new Corridor(CORRIDOR_TYPE.get(), tag);
    }

    public static void register(IEventBus modBus) {
        PIECES.register(modBus);
    }
}
