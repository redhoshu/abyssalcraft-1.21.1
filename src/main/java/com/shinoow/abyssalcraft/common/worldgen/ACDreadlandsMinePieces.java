package com.shinoow.abyssalcraft.common.worldgen;

import com.shinoow.abyssalcraft.registry.ACBlocks;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.vehicle.MinecartChest;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * 恐惧矿道拼片（移植原作 {@code StructureDreadlandsMinePieces}）。
 * <p>
 * 结构：起始大厅（Room）→ 走廊（Corridor，带矿车轨道/恐惧木栅栏支撑/天花板火把）→
 * 十字口（Cross）→ 下行阶梯（Stairs）。坐标语义与原作一致：
 * Corridor / Stairs 用局部坐标，Cross / Room 用绝对包围盒坐标。
 */
public final class ACDreadlandsMinePieces {

    private static final int MAX_DEPTH = 8;
    private static final int SEARCH_RANGE = 80;

    /** 战利品表：恐惧矿道。 */
    private static final ResourceKey<LootTable> LOOT =
            ResourceKey.create(Registries.LOOT_TABLE, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("abyssalcraft", "chests/mineshaft"));

    private static BlockState planks() {
        return ACBlocks.DREADWOOD_PLANKS.get().defaultBlockState();
    }

    private static BlockState fence() {
        return ACBlocks.DREADWOOD_FENCE.get().defaultBlockState();
    }

    private static BlockState dirt() {
        return ACBlocks.DREADLANDS_DIRT.get().defaultBlockState();
    }

    private static final BlockState CAVE_AIR = Blocks.CAVE_AIR.defaultBlockState();

    private ACDreadlandsMinePieces() {}

    // ---------------------------------------------------------------- 拼片类型注册

    public static final net.neoforged.neoforge.registries.DeferredRegister<StructurePieceType> PIECES =
            net.neoforged.neoforge.registries.DeferredRegister.create(Registries.STRUCTURE_PIECE, "abyssalcraft");

    public static final net.neoforged.neoforge.registries.DeferredHolder<StructurePieceType, StructurePieceType> DLMS_CORRIDOR =
            PIECES.register("dlms_corridor", () -> (StructurePieceType.ContextlessType) ACDreadlandsMinePieces.Corridor::new);
    public static final net.neoforged.neoforge.registries.DeferredHolder<StructurePieceType, StructurePieceType> DLMS_CROSSING =
            PIECES.register("dlms_crossing", () -> (StructurePieceType.ContextlessType) ACDreadlandsMinePieces.Cross::new);
    public static final net.neoforged.neoforge.registries.DeferredHolder<StructurePieceType, StructurePieceType> DLMS_ROOM =
            PIECES.register("dlms_room", () -> (StructurePieceType.ContextlessType) ACDreadlandsMinePieces.Room::new);
    public static final net.neoforged.neoforge.registries.DeferredHolder<StructurePieceType, StructurePieceType> DLMS_STAIRS =
            PIECES.register("dlms_stairs", () -> (StructurePieceType.ContextlessType) ACDreadlandsMinePieces.Stairs::new);

    public static void register(net.neoforged.bus.api.IEventBus bus) {
        PIECES.register(bus);
    }

    // ---------------------------------------------------------------- 生长逻辑

    @Nullable
    private static StructurePiece randomPiece(StructurePieceAccessor accessor, RandomSource random,
                                              int x, int y, int z, @Nullable Direction dir, int depth) {
        int roll = random.nextInt(100);
        if (roll >= 80) {
            BoundingBox box = Cross.findCrossing(accessor, random, x, y, z, dir);
            if (box != null) {
                return new Cross(depth, box, dir);
            }
        } else if (roll >= 70) {
            BoundingBox box = Stairs.findStairs(accessor, random, x, y, z, dir);
            if (box != null) {
                return new Stairs(depth, box, dir);
            }
        } else {
            BoundingBox box = Corridor.findCorridorSize(accessor, random, x, y, z, dir);
            if (box != null) {
                return new Corridor(depth, random, box, dir);
            }
        }
        return null;
    }

    @Nullable
    private static StructurePiece generateAndAdd(StructurePiece parent, StructurePieceAccessor accessor, RandomSource random,
                                                 int x, int y, int z, @Nullable Direction dir, int depth) {
        if (depth > MAX_DEPTH) {
            return null;
        }
        if (Math.abs(x - parent.getBoundingBox().minX()) > SEARCH_RANGE
                || Math.abs(z - parent.getBoundingBox().minZ()) > SEARCH_RANGE) {
            return null;
        }
        StructurePiece piece = randomPiece(accessor, random, x, y, z, dir, depth + 1);
        if (piece != null) {
            accessor.addPiece(piece);
            piece.addChildren(parent, accessor, random);
        }
        return piece;
    }

    // ---------------------------------------------------------------- 走廊

    public static class Corridor extends StructurePiece {
        private boolean hasRails;
        private int sectionCount;

        public Corridor(CompoundTag tag) {
            super(DLMS_CORRIDOR.get(), tag);
            this.hasRails = tag.getBoolean("hr");
            this.sectionCount = tag.getInt("Num");
        }

        Corridor(int depth, RandomSource random, BoundingBox box, Direction dir) {
            super(DLMS_CORRIDOR.get(), depth, box);
            this.setOrientation(dir);
            this.hasRails = random.nextInt(3) == 0;
            this.sectionCount = this.getOrientation().getAxis() == Direction.Axis.Z
                    ? box.getZSpan() / 5 : box.getXSpan() / 5;
        }

        @Override
        protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
            tag.putBoolean("hr", this.hasRails);
            tag.putInt("Num", this.sectionCount);
        }

        @Nullable
        static BoundingBox findCorridorSize(StructurePieceAccessor accessor, RandomSource random,
                                            int x, int y, int z, @Nullable Direction dir) {
            for (int i = random.nextInt(3) + 2; i > 0; i--) {
                int len = i * 5;
                BoundingBox box = switch (dir) {
                    case SOUTH -> new BoundingBox(0, 0, 0, 2, 2, len - 1);
                    case WEST -> new BoundingBox(-(len - 1), 0, 0, 0, 2, 2);
                    case EAST -> new BoundingBox(0, 0, 0, len - 1, 2, 2);
                    default -> new BoundingBox(0, 0, -(len - 1), 2, 2, 0);
                };
                box.move(x, y, z);
                if (accessor.findCollisionPiece(box) == null) {
                    return box;
                }
            }
            return null;
        }

        @Override
        public void addChildren(StructurePiece parent, StructurePieceAccessor accessor, RandomSource random) {
            int depth = this.getGenDepth();
            int roll = random.nextInt(4);
            Direction dir = this.getOrientation();
            BoundingBox box = this.boundingBox;
            switch (dir) {
                case SOUTH -> {
                    if (roll <= 1) {
                        generateAndAdd(parent, accessor, random, box.minX(), box.minY() - 1 + random.nextInt(3), box.maxZ() + 1, dir, depth);
                    } else if (roll == 2) {
                        generateAndAdd(parent, accessor, random, box.minX() - 1, box.minY() - 1 + random.nextInt(3), box.maxZ() - 3, Direction.WEST, depth);
                    } else {
                        generateAndAdd(parent, accessor, random, box.maxX() + 1, box.minY() - 1 + random.nextInt(3), box.maxZ() - 3, Direction.EAST, depth);
                    }
                }
                case WEST -> {
                    if (roll <= 1) {
                        generateAndAdd(parent, accessor, random, box.minX() - 1, box.minY() - 1 + random.nextInt(3), box.minZ(), dir, depth);
                    } else if (roll == 2) {
                        generateAndAdd(parent, accessor, random, box.minX(), box.minY() - 1 + random.nextInt(3), box.minZ() - 1, Direction.NORTH, depth);
                    } else {
                        generateAndAdd(parent, accessor, random, box.minX(), box.minY() - 1 + random.nextInt(3), box.maxZ() + 1, Direction.SOUTH, depth);
                    }
                }
                case NORTH -> {
                    if (roll <= 1) {
                        generateAndAdd(parent, accessor, random, box.minX(), box.minY() - 1 + random.nextInt(3), box.minZ() - 1, dir, depth);
                    } else if (roll == 2) {
                        generateAndAdd(parent, accessor, random, box.minX() - 1, box.minY() - 1 + random.nextInt(3), box.minZ(), Direction.WEST, depth);
                    } else {
                        generateAndAdd(parent, accessor, random, box.maxX() + 1, box.minY() - 1 + random.nextInt(3), box.minZ(), Direction.EAST, depth);
                    }
                }
                default -> {
                    if (roll <= 1) {
                        generateAndAdd(parent, accessor, random, box.maxX() + 1, box.minY() - 1 + random.nextInt(3), box.minZ(), dir, depth);
                    } else if (roll == 2) {
                        generateAndAdd(parent, accessor, random, box.maxX() - 3, box.minY() - 1 + random.nextInt(3), box.minZ() - 1, Direction.NORTH, depth);
                    } else {
                        generateAndAdd(parent, accessor, random, box.maxX() - 3, box.minY() - 1 + random.nextInt(3), box.maxZ() + 1, Direction.SOUTH, depth);
                    }
                }
            }

            if (depth < 8) {
                if (dir != Direction.NORTH && dir != Direction.SOUTH) {
                    for (int k = box.minX() + 3; k + 3 <= box.maxX(); k += 5) {
                        int roll2 = random.nextInt(5);
                        if (roll2 == 0) {
                            generateAndAdd(parent, accessor, random, k, box.minY(), box.minZ() - 1, Direction.NORTH, depth + 1);
                        } else if (roll2 == 1) {
                            generateAndAdd(parent, accessor, random, k, box.minY(), box.maxZ() + 1, Direction.SOUTH, depth + 1);
                        }
                    }
                } else {
                    for (int k = box.minZ() + 3; k + 3 <= box.maxZ(); k += 5) {
                        int roll2 = random.nextInt(5);
                        if (roll2 == 0) {
                            generateAndAdd(parent, accessor, random, box.minX() - 1, box.minY(), k, Direction.WEST, depth + 1);
                        } else if (roll2 == 1) {
                            generateAndAdd(parent, accessor, random, box.maxX() + 1, box.minY(), k, Direction.EAST, depth + 1);
                        }
                    }
                }
            }
        }

        /** 原作覆写：箱子位置放一段轨道 + 矿车箱。 */
        @Override
        protected boolean createChest(WorldGenLevel level, BoundingBox box, RandomSource random,
                                      int x, int y, int z, ResourceKey<LootTable> loot) {
            BlockPos pos = this.getWorldPos(x, y, z);
            if (box.isInside(pos) && level.getBlockState(pos).isAir() && !level.getBlockState(pos.below()).isAir()) {
                BlockState rail = Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE,
                        random.nextBoolean() ? RailShape.NORTH_SOUTH : RailShape.EAST_WEST);
                this.placeBlock(level, rail, x, y, z, box);
                MinecartChest cart = new MinecartChest(level.getLevel(), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
                cart.setLootTable(loot, random.nextLong());
                level.addFreshEntity(cart);
                return true;
            }
            return false;
        }

        @Override
        public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                                RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pos) {
            int len = this.sectionCount * 5 - 1;
            this.generateBox(level, box, 0, 0, 0, 2, 1, len, CAVE_AIR, CAVE_AIR, false);
            this.generateMaybeBox(level, box, random, 0.8F, 0, 2, 0, 2, 2, len, CAVE_AIR, CAVE_AIR, false, false);

            for (int s = 0; s < this.sectionCount; s++) {
                int k = 2 + s * 5;
                // 支柱：两根恐惧木栅栏 + 顶部横梁
                this.generateBox(level, box, 0, 0, k, 0, 1, k, fence(), CAVE_AIR, false);
                this.generateBox(level, box, 2, 0, k, 2, 1, k, fence(), CAVE_AIR, false);
                if (random.nextInt(4) == 0) {
                    this.placeBlock(level, planks(), 0, 2, k, box);
                    this.placeBlock(level, planks(), 2, 2, k, box);
                } else {
                    this.generateBox(level, box, 0, 2, k, 2, 2, k, planks(), CAVE_AIR, false);
                    this.maybeGenerateBlock(level, box, random, 0.05F, 1, 2, k - 1,
                            Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.SOUTH));
                    this.maybeGenerateBlock(level, box, random, 0.05F, 1, 2, k + 1,
                            Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.NORTH));
                }
                if (random.nextInt(100) == 0) {
                    this.createChest(level, box, random, 2, 0, k - 1, LOOT);
                }
                if (random.nextInt(100) == 0) {
                    this.createChest(level, box, random, 2, 0, k + 1, LOOT);
                }
            }

            // 地板：只在原本是空气的位置补木板
            for (int x = 0; x <= 2; x++) {
                for (int z = 0; z <= len; z++) {
                    if (this.getBlock(level, x, -1, z, box).isAir()) {
                        this.placeBlock(level, planks(), x, -1, z, box);
                    }
                }
            }

            if (this.hasRails) {
                BlockState rail = Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE, RailShape.NORTH_SOUTH);
                for (int z = 0; z <= len; z++) {
                    BlockState below = this.getBlock(level, 1, -1, z, box);
                    if (!below.isAir() && below.isSolidRender(level, this.getWorldPos(1, -1, z))) {
                        this.maybeGenerateBlock(level, box, random, 0.7F, 1, 0, z, rail);
                    }
                }
            }
        }
    }

    // ---------------------------------------------------------------- 十字口

    public static class Cross extends StructurePiece {
        private Direction corridorDirection;
        private boolean twoFloors;

        public Cross(CompoundTag tag) {
            super(DLMS_CROSSING.get(), tag);
            this.twoFloors = tag.getBoolean("tf");
            this.corridorDirection = Direction.from2DDataValue(tag.getInt("D"));
        }

        Cross(int depth, BoundingBox box, @Nullable Direction dir) {
            super(DLMS_CROSSING.get(), depth, box);
            this.setOrientation(dir);
            this.corridorDirection = dir;
            this.twoFloors = box.getYSpan() > 3;
        }

        @Override
        protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
            tag.putBoolean("tf", this.twoFloors);
            tag.putInt("D", this.corridorDirection == null ? 0 : this.corridorDirection.get2DDataValue());
        }

        @Nullable
        static BoundingBox findCrossing(StructurePieceAccessor accessor, RandomSource random,
                                        int x, int y, int z, @Nullable Direction dir) {
            int height = random.nextInt(4) == 0 ? 6 : 2;
            BoundingBox box = switch (dir) {
                case SOUTH -> new BoundingBox(-1, 0, 0, 3, height, 4);
                case WEST -> new BoundingBox(-4, 0, -1, 0, height, 3);
                case EAST -> new BoundingBox(0, 0, -1, 4, height, 3);
                default -> new BoundingBox(-1, 0, -4, 3, height, 0);
            };
            box.move(x, y, z);
            return accessor.findCollisionPiece(box) != null ? null : box;
        }

        @Override
        public void addChildren(StructurePiece parent, StructurePieceAccessor accessor, RandomSource random) {
            int depth = this.getGenDepth();
            BoundingBox box = this.boundingBox;
            switch (this.corridorDirection) {
                case SOUTH -> {
                    generateAndAdd(parent, accessor, random, box.minX() + 1, box.minY(), box.maxZ() + 1, Direction.SOUTH, depth);
                    generateAndAdd(parent, accessor, random, box.minX() - 1, box.minY(), box.minZ() + 1, Direction.WEST, depth);
                    generateAndAdd(parent, accessor, random, box.maxX() + 1, box.minY(), box.minZ() + 1, Direction.EAST, depth);
                }
                case WEST -> {
                    generateAndAdd(parent, accessor, random, box.minX() + 1, box.minY(), box.minZ() - 1, Direction.NORTH, depth);
                    generateAndAdd(parent, accessor, random, box.minX() + 1, box.minY(), box.maxZ() + 1, Direction.SOUTH, depth);
                    generateAndAdd(parent, accessor, random, box.minX() - 1, box.minY(), box.minZ() + 1, Direction.WEST, depth);
                }
                case NORTH -> {
                    generateAndAdd(parent, accessor, random, box.minX() + 1, box.minY(), box.minZ() - 1, Direction.NORTH, depth);
                    generateAndAdd(parent, accessor, random, box.minX() - 1, box.minY(), box.minZ() + 1, Direction.WEST, depth);
                    generateAndAdd(parent, accessor, random, box.maxX() + 1, box.minY(), box.minZ() + 1, Direction.EAST, depth);
                }
                case EAST -> {
                    generateAndAdd(parent, accessor, random, box.minX() + 1, box.minY(), box.minZ() - 1, Direction.NORTH, depth);
                    generateAndAdd(parent, accessor, random, box.minX() + 1, box.minY(), box.maxZ() + 1, Direction.SOUTH, depth);
                    generateAndAdd(parent, accessor, random, box.maxX() + 1, box.minY(), box.minZ() + 1, Direction.EAST, depth);
                }
                default -> {
                }
            }

            if (this.twoFloors) {
                if (random.nextBoolean()) {
                    generateAndAdd(parent, accessor, random, box.minX() + 1, box.minY() + 4, box.minZ() - 1, Direction.NORTH, depth);
                }
                if (random.nextBoolean()) {
                    generateAndAdd(parent, accessor, random, box.minX() - 1, box.minY() + 4, box.minZ() + 1, Direction.WEST, depth);
                }
                if (random.nextBoolean()) {
                    generateAndAdd(parent, accessor, random, box.maxX() + 1, box.minY() + 4, box.minZ() + 1, Direction.EAST, depth);
                }
                if (random.nextBoolean()) {
                    generateAndAdd(parent, accessor, random, box.minX() + 1, box.minY() + 4, box.maxZ() + 1, Direction.SOUTH, depth);
                }
            }
        }

        @Override
        public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                                RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pos) {
            BoundingBox b = this.boundingBox;
            if (this.twoFloors) {
                this.generateBox(level, box, b.minX() + 1, b.minY(), b.minZ(), b.maxX() - 1, b.minY() + 3 - 1, b.maxZ(), CAVE_AIR, CAVE_AIR, false);
                this.generateBox(level, box, b.minX(), b.minY(), b.minZ() + 1, b.maxX(), b.minY() + 3 - 1, b.maxZ() - 1, CAVE_AIR, CAVE_AIR, false);
                this.generateBox(level, box, b.minX() + 1, b.maxY() - 2, b.minZ(), b.maxX() - 1, b.maxY(), b.maxZ(), CAVE_AIR, CAVE_AIR, false);
                this.generateBox(level, box, b.minX(), b.maxY() - 2, b.minZ() + 1, b.maxX(), b.maxY(), b.maxZ() - 1, CAVE_AIR, CAVE_AIR, false);
                this.generateBox(level, box, b.minX() + 1, b.minY() + 3, b.minZ() + 1, b.maxX() - 1, b.minY() + 3, b.maxZ() - 1, CAVE_AIR, CAVE_AIR, false);
            } else {
                this.generateBox(level, box, b.minX() + 1, b.minY(), b.minZ(), b.maxX() - 1, b.maxY(), b.maxZ(), CAVE_AIR, CAVE_AIR, false);
                this.generateBox(level, box, b.minX(), b.minY(), b.minZ() + 1, b.maxX(), b.maxY(), b.maxZ() - 1, CAVE_AIR, CAVE_AIR, false);
            }

            // 四角立柱
            this.generateBox(level, box, b.minX() + 1, b.minY(), b.minZ() + 1, b.minX() + 1, b.maxY(), b.minZ() + 1, planks(), CAVE_AIR, false);
            this.generateBox(level, box, b.minX() + 1, b.minY(), b.maxZ() - 1, b.minX() + 1, b.maxY(), b.maxZ() - 1, planks(), CAVE_AIR, false);
            this.generateBox(level, box, b.maxX() - 1, b.minY(), b.minZ() + 1, b.maxX() - 1, b.maxY(), b.minZ() + 1, planks(), CAVE_AIR, false);
            this.generateBox(level, box, b.maxX() - 1, b.minY(), b.maxZ() - 1, b.maxX() - 1, b.maxY(), b.maxZ() - 1, planks(), CAVE_AIR, false);

            // 地板补齐
            for (int x = b.minX(); x <= b.maxX(); x++) {
                for (int z = b.minZ(); z <= b.maxZ(); z++) {
                    if (this.getBlock(level, x, b.minY() - 1, z, box).isAir()) {
                        this.placeBlock(level, planks(), x, b.minY() - 1, z, box);
                    }
                }
            }
        }
    }

    // ---------------------------------------------------------------- 起始大厅

    public static class Room extends StructurePiece {
        private final List<BoundingBox> entrances = new ArrayList<>();

        public Room(CompoundTag tag) {
            super(DLMS_ROOM.get(), tag);
            ListTag list = tag.getList("Entrances", 11);
            for (int i = 0; i < list.size(); i++) {
                int[] a = ((net.minecraft.nbt.IntArrayTag) list.get(i)).getAsIntArray();
                this.entrances.add(new BoundingBox(a[0], a[1], a[2], a[3], a[4], a[5]));
            }
        }

        public Room(int depth, RandomSource random, int x, int z) {
            super(DLMS_ROOM.get(), depth, new BoundingBox(x, 50, z,
                    x + 7 + random.nextInt(6), 54 + random.nextInt(6), z + 7 + random.nextInt(6)));
        }

        @Override
        protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
            ListTag list = new ListTag();
            for (BoundingBox b : this.entrances) {
                list.add(new net.minecraft.nbt.IntArrayTag(new int[]{b.minX(), b.minY(), b.minZ(), b.maxX(), b.maxY(), b.maxZ()}));
            }
            tag.put("Entrances", list);
        }

        @Override
        public void addChildren(StructurePiece parent, StructurePieceAccessor accessor, RandomSource random) {
            int depth = this.getGenDepth();
            int maxOffset = this.boundingBox.getYSpan() - 3 - 1;
            if (maxOffset <= 0) {
                maxOffset = 1;
            }
            BoundingBox b = this.boundingBox;
            int yOff = random.nextInt(maxOffset) + 1;

            for (int j = 0; j < b.getXSpan(); j += 4) {
                j += random.nextInt(b.getXSpan());
                if (j + 3 > b.getXSpan()) {
                    break;
                }
                StructurePiece piece = generateAndAdd(parent, accessor, random, b.minX() + j,
                        b.minY() + random.nextInt(maxOffset) + 1, b.minZ() - 1, Direction.NORTH, depth);
                if (piece != null) {
                    BoundingBox pb = piece.getBoundingBox();
                    this.entrances.add(new BoundingBox(pb.minX(), pb.minY(), b.minZ(), pb.maxX(), pb.maxY(), b.minZ() + 1));
                }
            }
            for (int j = 0; j < b.getXSpan(); j += 4) {
                j += random.nextInt(b.getXSpan());
                if (j + 3 > b.getXSpan()) {
                    break;
                }
                StructurePiece piece = generateAndAdd(parent, accessor, random, b.minX() + j,
                        b.minY() + random.nextInt(maxOffset) + 1, b.maxZ() + 1, Direction.SOUTH, depth);
                if (piece != null) {
                    BoundingBox pb = piece.getBoundingBox();
                    this.entrances.add(new BoundingBox(pb.minX(), pb.minY(), b.maxZ() - 1, pb.maxX(), pb.maxY(), b.maxZ()));
                }
            }
            for (int j = 0; j < b.getZSpan(); j += 4) {
                j += random.nextInt(b.getZSpan());
                if (j + 3 > b.getZSpan()) {
                    break;
                }
                StructurePiece piece = generateAndAdd(parent, accessor, random, b.minX() - 1,
                        b.minY() + random.nextInt(maxOffset) + 1, b.minZ() + j, Direction.WEST, depth);
                if (piece != null) {
                    BoundingBox pb = piece.getBoundingBox();
                    this.entrances.add(new BoundingBox(b.minX(), pb.minY(), pb.minZ(), b.minX() + 1, pb.maxY(), pb.maxZ()));
                }
            }
            for (int j = 0; j < b.getZSpan(); j += 4) {
                j += random.nextInt(b.getZSpan());
                if (j + 3 > b.getZSpan()) {
                    break;
                }
                StructurePiece piece = generateAndAdd(parent, accessor, random, b.maxX() + 1,
                        b.minY() + random.nextInt(maxOffset) + 1, b.minZ() + j, Direction.EAST, depth);
                if (piece != null) {
                    BoundingBox pb = piece.getBoundingBox();
                    this.entrances.add(new BoundingBox(b.maxX() - 1, pb.minY(), pb.minZ(), b.maxX(), pb.maxY(), pb.maxZ()));
                }
            }
        }

        @Override
        public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                                RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pos) {
            BoundingBox b = this.boundingBox;
            // 地台：只在已有方块处替换成恐惧之地泥土
            this.generateBox(level, box, b.minX(), b.minY(), b.minZ(), b.maxX(), b.minY(), b.maxZ(), dirt(), CAVE_AIR, true);
            this.generateBox(level, box, b.minX(), b.minY() + 1, b.minZ(), b.maxX(), Math.min(b.minY() + 3, b.maxY()), b.maxZ(), CAVE_AIR, CAVE_AIR, false);
            for (BoundingBox entrance : this.entrances) {
                this.generateBox(level, box, entrance.minX(), entrance.maxY() - 2, entrance.minZ(),
                        entrance.maxX(), entrance.maxY(), entrance.maxZ(), CAVE_AIR, CAVE_AIR, false);
            }
            // 厅顶随机掏空（原作 randomlyRareFillWithBlocks）
            for (int x = b.minX(); x <= b.maxX(); x++) {
                for (int y = b.minY() + 4; y <= b.maxY(); y++) {
                    for (int z = b.minZ(); z <= b.maxZ(); z++) {
                        if (random.nextFloat() < 0.02F) {
                            this.placeBlock(level, CAVE_AIR, x, y, z, box);
                        }
                    }
                }
            }
        }
    }

    // ---------------------------------------------------------------- 下行阶梯

    public static class Stairs extends StructurePiece {

        public Stairs(CompoundTag tag) {
            super(DLMS_STAIRS.get(), tag);
        }

        Stairs(int depth, BoundingBox box, @Nullable Direction dir) {
            super(DLMS_STAIRS.get(), depth, box);
            this.setOrientation(dir);
        }

        @Override
        protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        }

        @Nullable
        static BoundingBox findStairs(StructurePieceAccessor accessor, RandomSource random,
                                      int x, int y, int z, @Nullable Direction dir) {
            BoundingBox box = switch (dir) {
                case SOUTH -> new BoundingBox(0, -5, 0, 2, 2, 8);
                case WEST -> new BoundingBox(-8, -5, 0, 0, 2, 2);
                case EAST -> new BoundingBox(0, -5, 0, 8, 2, 2);
                default -> new BoundingBox(0, -5, -8, 2, 2, 0);
            };
            box.move(x, y, z);
            return accessor.findCollisionPiece(box) != null ? null : box;
        }

        @Override
        public void addChildren(StructurePiece parent, StructurePieceAccessor accessor, RandomSource random) {
            int depth = this.getGenDepth();
            BoundingBox b = this.boundingBox;
            switch (this.getOrientation()) {
                case SOUTH -> generateAndAdd(parent, accessor, random, b.minX(), b.minY(), b.maxZ() + 1, Direction.SOUTH, depth);
                case WEST -> generateAndAdd(parent, accessor, random, b.minX() - 1, b.minY(), b.minZ(), Direction.WEST, depth);
                case NORTH -> generateAndAdd(parent, accessor, random, b.minX(), b.minY(), b.minZ() - 1, Direction.NORTH, depth);
                case EAST -> generateAndAdd(parent, accessor, random, b.maxX() + 1, b.minY(), b.minZ(), Direction.EAST, depth);
                default -> {
                }
            }
        }

        @Override
        public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                                RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pos) {
            this.generateBox(level, box, 0, 5, 0, 2, 7, 1, CAVE_AIR, CAVE_AIR, false);
            this.generateBox(level, box, 0, 0, 7, 2, 2, 8, CAVE_AIR, CAVE_AIR, false);
            for (int i = 0; i < 5; i++) {
                this.generateBox(level, box, 0, 5 - i - (i < 4 ? 1 : 0), 2 + i, 2, 7 - i, 2 + i, CAVE_AIR, CAVE_AIR, false);
            }
        }
    }
}
