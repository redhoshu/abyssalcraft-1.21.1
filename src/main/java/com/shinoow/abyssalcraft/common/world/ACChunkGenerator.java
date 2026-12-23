package com.shinoow.abyssalcraft.common.world;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.util.Mth;

/**
 * 深渊区块生成器：用确定性的低频正弦叠加出地形高度，再按档位铺不同岩石。
 *
 * <p>四个档位：
 * <ul>
 *   <li>ABYSSAL_WASTELAND：起伏荒原，低洼处积水成珊瑚液湖；</li>
 *   <li>DREADLANDS：高差更大的恐惧之地，带尖锐山脊；</li>
 *   <li>OMOTHOL：平坦的奥莫索石台，近乎无起伏；</li>
 *   <li>DARK_REALM：虚空中的悬浮岛，岛上与岛下都是空气。</li>
 * </ul>
 */
public class ACChunkGenerator extends ChunkGenerator {

    public static final MapCodec<ACChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            BiomeSource.CODEC.fieldOf("biome_source").forGetter(generator -> generator.biomeSource),
            ACProfile.CODEC.fieldOf("profile").forGetter(generator -> generator.profile))
            .apply(instance, ACChunkGenerator::new));

    private static final int MIN_Y = 0;
    private static final int HEIGHT = 256;
    private static final int SEA_LEVEL = 55;

    private final ACProfile profile;

    public ACChunkGenerator(BiomeSource biomeSource, ACProfile profile) {
        super(biomeSource);
        this.profile = profile;
    }

    @Override
    protected MapCodec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Blender blender, RandomState randomState,
                                                        StructureManager structureManager, ChunkAccess chunk) {
        ChunkPos chunkPos = chunk.getPos();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        BlockState coralium = ACBlocks.LIQUID_CORALIUM.get().defaultBlockState();

        for (int localX = 0; localX < 16; localX++) {
            for (int localZ = 0; localZ < 16; localZ++) {
                int worldX = chunkPos.getMinBlockX() + localX;
                int worldZ = chunkPos.getMinBlockZ() + localZ;
                // 恐惧之地的三个子群系：原作在群系构造器里换 topBlock / fillerBlock，
                // 并用 baseHeight / heightVariation 拉开高差（山地 1.3/0.9、海洋 -1.0/0.1）。
                // 这里按所在群系决定列高与表层材质，保证地形随群系走、不出现“海洋群系长在山顶”。
                String biomePath = this.profile == ACProfile.DREADLANDS
                        ? this.biomePathAt(worldX, worldZ, randomState)
                        : "";
                double terrain = 0.0D;
                if ("dreadlands_mountains".equals(biomePath) || "dreadlands_ocean".equals(biomePath)) {
                    terrain = Math.sin(worldX / 48.0D) * 6.0D + Math.cos(worldZ / 56.0D) * 6.0D
                            + Math.sin((worldX + worldZ) / 23.0D) * 2.5D;
                }
                int top = Mth.clamp(this.heightAt(worldX, worldZ), MIN_Y, MIN_Y + HEIGHT - 1);
                if ("dreadlands_mountains".equals(biomePath)) {
                    top = Mth.clamp(Mth.floor(79.0D + terrain * 2.6D + Math.abs(Math.sin(worldX / 11.0D)) * 14.0D),
                            MIN_Y, MIN_Y + HEIGHT - 1);
                } else if ("dreadlands_ocean".equals(biomePath)) {
                    top = Mth.clamp(Mth.floor(SEA_LEVEL - 8 + terrain * 0.3D), MIN_Y, MIN_Y + HEIGHT - 1);
                }
                int bottom = this.bottomAt(worldX, worldZ, top);

                BlockState stone = this.stoneFor();
                BlockState surface = this.surfaceFor();
                BlockState filler = surface;
                if ("dreadlands_forest".equals(biomePath)) {
                    // 森林：顶层暗木草，往下 3 层暗木土，再往下恐惧石
                    surface = ACBlocks.DREADLANDS_GRASS.get().defaultBlockState();
                    filler = ACBlocks.DREADLANDS_DIRT.get().defaultBlockState();
                } else if ("dreadlands_ocean".equals(biomePath)) {
                    surface = ACBlocks.DREADLANDS_MUCK.get().defaultBlockState();
                    filler = surface;
                }

                if (top <= MIN_Y && this.profile == ACProfile.DARK_REALM) {
                    continue; // 虚空列：整列留空，没有基岩地板
                }

                for (int y = MIN_Y; y <= top; y++) {
                    pos.set(worldX, y, worldZ);
                    if (y == MIN_Y && this.profile != ACProfile.DARK_REALM) {
                        chunk.setBlockState(pos, Blocks.BEDROCK.defaultBlockState(), false);
                    } else if (y >= bottom) {
                        chunk.setBlockState(pos, y >= top ? surface : y >= top - 3 ? filler : stone, false);
                    }
                }

                // 荒原之海：地形低于海平面的列，从地表往上灌满液态珊瑚（原作 y=55 以下填 liquid_coralium）
                if (this.profile == ACProfile.ABYSSAL_WASTELAND && top < SEA_LEVEL) {
                    BlockState fusedSand = ACBlocks.FUSED_ABYSSAL_SAND.get().defaultBlockState();
                    for (int y = Math.max(this.bottomAt(worldX, worldZ, top), top - 2); y <= top; y++) {
                        pos.set(worldX, y, worldZ);
                        chunk.setBlockState(pos, fusedSand, false);
                    }
                    for (int y = top + 1; y <= SEA_LEVEL; y++) {
                        pos.set(worldX, y, worldZ);
                        chunk.setBlockState(pos, coralium, false);
                    }
                }
            }
        }
        return CompletableFuture.completedFuture(chunk);
    }

    /** 取该列所在群系的路径名（只用于恐惧之地子群系的表层材质分派）。 */
    private String biomePathAt(int x, int z, RandomState randomState) {
        try {
            var holder = this.biomeSource.getNoiseBiome(x >> 2, 0, z >> 2, randomState.sampler());
            return holder.unwrapKey().map(key -> key.location().getPath()).orElse("");
        } catch (RuntimeException notReady) {
            return "";
        }
    }
    /** 该列最顶的实体方块高度。 */
    private int heightAt(int x, int z) {
        double a = Math.sin(x / 48.0D) * 6.0D + Math.cos(z / 56.0D) * 6.0D
                + Math.sin((x + z) / 23.0D) * 2.5D
                + Math.sin(x / 13.7D) * 1.2D + Math.cos(z / 11.3D) * 1.1D;
        return switch (this.profile) {
            case ABYSSAL_WASTELAND -> Mth.floor(62.0D + a);
            case DREADLANDS -> Mth.floor(70.0D + a * 1.8D + Math.abs(Math.sin(x / 17.0D)) * 8.0D);
            case OMOTHOL -> Mth.floor(80.0D + a * 0.25D);
            case DARK_REALM -> {
                if (islandMask(x, z) < 0.28D) {
                    yield MIN_Y;
                }
                yield Mth.floor(88.0D + islandMask(x, z) * 18.0D);
            }
        };
    }

    /** 该列最底的实体方块高度（悬浮岛下缘，其它档位就是基岩层）。 */
    private int bottomAt(int x, int z, int top) {
        if (this.profile != ACProfile.DARK_REALM || top <= MIN_Y) {
            return MIN_Y + 1;
        }
        return Mth.floor(top - 8.0D - islandMask(x, z) * 10.0D);
    }

    /** 悬浮岛遮罩：低频正弦叠加第二层噪声，避免出现规则圆斑。 */
    private static double islandMask(int x, int z) {
        return Math.sin(x / 31.0D) * Math.cos(z / 29.0D)
                + Math.sin((x + z) / 17.3D) * 0.30D
                + Math.cos((x - z) / 23.1D) * 0.22D;
    }

    private BlockState stoneFor() {
        return switch (this.profile) {
            case ABYSSAL_WASTELAND -> ACBlocks.ABYSSAL_STONE.get().defaultBlockState();
            case DREADLANDS -> ACBlocks.DREADSTONE.get().defaultBlockState();
            // 奥莫托整层就是奥莫托石（原作 ChunkGeneratorOmothol 的填充方块）
            case OMOTHOL -> ACBlocks.OMOTHOL_STONE.get().defaultBlockState();
            default -> ACBlocks.DARKSTONE.get().defaultBlockState();
        };
    }

    private BlockState surfaceFor() {
        return switch (this.profile) {
            // 荒原表层就是深渊石；低于海平面的滩地铺深渊熔沙（原作被珊瑚液浸透的沙层）
            case ABYSSAL_WASTELAND -> ACBlocks.ABYSSAL_STONE.get().defaultBlockState();
            case DREADLANDS -> ACBlocks.DREADSTONE.get().defaultBlockState();
            // 奥莫托整层就是奥莫托石（原作 ChunkGeneratorOmothol 的填充方块）
            case OMOTHOL -> ACBlocks.OMOTHOL_STONE.get().defaultBlockState();
            default -> ACBlocks.DARKSTONE.get().defaultBlockState();
        };
    }

    @Override
    public void buildSurface(WorldGenRegion region, StructureManager structureManager,
                             RandomState randomState, ChunkAccess chunk) {
        // 地形在 fillFromNoise 里一次铺完，这里不再叠表层。
    }

    @Override
    public void applyCarvers(WorldGenRegion region, long seed, RandomState randomState,
                             BiomeManager biomeManager, StructureManager structureManager, ChunkAccess chunk,
                             GenerationStep.Carving step) {
    }

    @Override
    public void spawnOriginalMobs(WorldGenRegion region) {
    }

    @Override
    public int getGenDepth() {
        return HEIGHT;
    }

    @Override
    public int getSeaLevel() {
        return SEA_LEVEL;
    }

    @Override
    public int getMinY() {
        return MIN_Y;
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState randomState) {
        return Mth.clamp(this.heightAt(x, z), MIN_Y, MIN_Y + HEIGHT - 1);
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState randomState) {
        int top = Mth.clamp(this.heightAt(x, z), MIN_Y, MIN_Y + HEIGHT - 1);
        BlockState[] states = new BlockState[HEIGHT];
        BlockState stone = this.stoneFor();
        for (int i = 0; i < HEIGHT; i++) {
            int y = MIN_Y + i;
            states[i] = y <= top ? (y >= top - 3 ? this.surfaceFor() : stone) : Blocks.AIR.defaultBlockState();
        }
        return new NoiseColumn(MIN_Y, states);
    }

    @Override
    public void addDebugScreenInfo(List<String> lines, RandomState randomState, BlockPos pos) {
        lines.add("AbyssalCraft profile: " + this.profile.getSerializedName());
    }
}
