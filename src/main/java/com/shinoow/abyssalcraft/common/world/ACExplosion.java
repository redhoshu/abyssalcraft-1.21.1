package com.shinoow.abyssalcraft.common.world;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.entity.misc.EntityODBPrimed;
import com.shinoow.abyssalcraft.common.util.DelayedTasks;
import com.shinoow.abyssalcraft.registry.ACBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * 1:1 移植原作 {@code common/world/ACExplosion.java}（"Somewhat scalable explosion with spheroid craters"）。
 * <p>原作继承 1.12 的 {@code Explosion} 来实现球状弹坑；1.21 的 {@code Explosion} 是原版算法（射线采样），
 * 无法直接复用，所以这里改成独立类，只保留原作真正用到的那几条语义：</p>
 * <ul>
 *   <li>弹坑是<b>椭球</b>：X/Z 半径 {@code size + 0.5}、Y 半径 {@code size * 0.6 + 0.5}；</li>
 *   <li>椭球内的方块收进 {@code innerBlocks}（直接消失），壳层进 {@code outerBlocks}（size ≤ 32 时走"被炸毁"、受保护判定）；</li>
 *   <li>抗爆值 ≥ 600000 的方块（基岩等）不动；</li>
 *   <li>拆方块按 1000 / 100 个一帧延后执行（原作 Scheduler 分帧，避免一次改几十万方块卡死 tick）；</li>
 *   <li>反物质模式把"空气且下方是完整方块"的位置按 1/3 概率灌成液态反物质；</li>
 *   <li>ODB 引爆到最后调用 {@link EntityODBPrimed#finishExplosion(int)}（9×9 黑曜石平台 + 召唤萨库托斯）。</li>
 * </ul>
 */
public class ACExplosion {

    private final ServerLevel level;
    private final Entity exploder;
    public final double explosionX;
    public final double explosionY;
    public final double explosionZ;
    public final float explosionSize;
    private final boolean antimatter;
    private final boolean smoking;

    /** 椭球内（直接挖空）。 */
    private final List<BlockPos> innerBlocks = new ArrayList<>();
    /** 椭球壳层（按抗爆/保护判定）。 */
    private final List<BlockPos> outerBlocks = new ArrayList<>();

    public ACExplosion(ServerLevel level, Entity exploder, double x, double y, double z,
                       float size, boolean antimatter, boolean smoking) {
        this.level = level;
        this.exploder = exploder;
        this.explosionX = x;
        this.explosionY = y;
        this.explosionZ = z;
        this.explosionSize = size;
        this.antimatter = antimatter;
        this.smoking = smoking;
    }

    public ServerLevel level() {
        return level;
    }

    public Entity exploder() {
        return exploder;
    }

    /** 内部方块（探针用）。 */
    public List<BlockPos> innerBlocks() {
        return innerBlocks;
    }

    /** 壳层方块（探针用）。 */
    public List<BlockPos> outerBlocks() {
        return outerBlocks;
    }

    /**
     * 原作 {@code doExplosionA}：算出椭球弹坑里的方块 + 对范围内实体结算伤害与击退。
     */
    public void doExplosionA() {
        double radiusX = explosionSize + 0.5;
        double radiusY = explosionSize * 0.6 + 0.5;
        double radiusZ = explosionSize + 0.5;

        BlockPos origin = BlockPos.containing(explosionX, explosionY, explosionZ);

        final double invX = 1 / radiusX;
        final double invY = 1 / radiusY;
        final double invZ = 1 / radiusZ;

        final int ceilX = (int) Math.ceil(radiusX);
        final int ceilY = (int) Math.ceil(radiusY);
        final int ceilZ = (int) Math.ceil(radiusZ);

        double nextXn = 0;
        forX:
        for (int x = 0; x <= ceilX; ++x) {
            final double xn = nextXn;
            nextXn = (x + 1) * invX;
            double nextYn = 0;
            forY:
            for (int y = 0; y <= ceilY; ++y) {
                final double yn = nextYn;
                nextYn = (y + 1) * invY;
                double nextZn = 0;
                forZ:
                for (int z = 0; z <= ceilZ; ++z) {
                    final double zn = nextZn;
                    nextZn = (z + 1) * invZ;

                    double distanceSq = xn * xn + yn * yn + zn * zn;
                    if (distanceSq > 1) {
                        if (z == 0) {
                            if (y == 0) {
                                break forX;
                            }
                            break forY;
                        }
                        break forZ;
                    }

                    boolean fullyInside = nextXn * nextXn + yn * yn + zn * zn <= 1
                            && xn * xn + nextYn * nextYn + zn * zn <= 1
                            && xn * xn + yn * yn + nextZn * nextZn <= 1;

                    // 八分体对称：一次算 8 个镜像位置
                    addMirrored(origin, x, y, z, fullyInside);
                }
            }
        }

        // 实体伤害 / 击退
        double f3 = explosionSize * 2.0F;
        AABB box = new AABB(
                Math.floor(explosionX - f3 - 1.0D), Math.floor(explosionY - f3 - 1.0D), Math.floor(explosionZ - f3 - 1.0D),
                Math.floor(explosionX + f3 + 1.0D), Math.floor(explosionY + f3 + 1.0D), Math.floor(explosionZ + f3 + 1.0D));
        List<Entity> entities = level.getEntities(exploder, box);
        for (Entity entity : entities) {

            double dist = Math.sqrt(entity.distanceToSqr(explosionX, explosionY, explosionZ)) / f3;
            if (dist > 1.0D) {
                continue;
            }
            double dx = entity.getX() - explosionX;
            double dy = entity.getEyeY() - explosionY;
            double dz = entity.getZ() - explosionZ;
            double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (len == 0.0D) {
                continue;
            }
            dx /= len;
            dy /= len;
            dz /= len;
            double falloff = 1.0D - dist;
            // 原作：(d10*d10 + d10) / 2 * 7 * f3 + 1
            float damage = (float) ((falloff * falloff + falloff) / 2.0D * 7.0D * f3 + 1.0D);
            entity.hurt(level.damageSources().explosion(exploder, exploder), damage);
            if (entity instanceof LivingEntity living) {
                // 原作走 EnchantmentProtection.getBlastDamageReduction（爆炸保护附魔）；1.21 无对应公开方法，
                // 用抗性提升效果等效替代（每级 -20%，与原版附魔曲线一致）
                var resistance = living.getEffect(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE);
                if (resistance != null) {
                    falloff *= Math.max(0.0D, 1.0D - (resistance.getAmplifier() + 1) * 0.2D);
                }
            }
            entity.push(dx * falloff, dy * falloff, dz * falloff);
        }
    }

    private void addMirrored(BlockPos origin, int x, int y, int z, boolean inside) {
        List<BlockPos> target = inside ? innerBlocks : outerBlocks;
        checkAndAdd(origin.offset(x, y, z), target);
        checkAndAdd(origin.offset(-x, y, z), target);
        checkAndAdd(origin.offset(x, -y, z), target);
        checkAndAdd(origin.offset(x, y, -z), target);
        checkAndAdd(origin.offset(-x, -y, z), target);
        checkAndAdd(origin.offset(x, -y, -z), target);
        checkAndAdd(origin.offset(-x, y, -z), target);
        checkAndAdd(origin.offset(-x, -y, -z), target);
    }

    private void checkAndAdd(BlockPos pos, List<BlockPos> list) {
        if (level.isOutsideBuildHeight(pos)) {
            return;
        }
        BlockState state = level.getBlockState(pos);
        if (state.isAir()) {
            return;
        }
        // 原作：exploder 的 getExplosionResistance 或方块自身抗爆值 < 600000 才进列表
        float resistance = state.getBlock().getExplosionResistance();
        if (resistance < 600000.0F) {
            list.add(pos.immutable());
        }
    }

    /**
     * 原作 {@code doExplosionB}：音效 / 粒子 / 分帧拆方块 / 反物质灌注 / ODB 收尾。
     *
     * @param dropBlocks 是否让方块正常掉落（原作 {@code strength <= 32} 时为 true）
     */
    public void doExplosionB(boolean dropBlocks) {
        level.playSound(null, explosionX, explosionY, explosionZ, SoundEvents.GENERIC_EXPLODE,
                SoundSource.BLOCKS, 4.0F,
                (1.0F + (level.random.nextFloat() - level.random.nextFloat()) * 0.2F) * 0.7F);

        if (explosionSize >= 2.0F && smoking) {
            level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, explosionX, explosionY, explosionZ, 1, 0, 0, 0, 0);
        } else {
            level.sendParticles(ParticleTypes.EXPLOSION, explosionX, explosionY, explosionZ, 1, 0, 0, 0, 0);
        }

        if (!smoking) {
            return;
        }

        int frames = 1;

        // 内圈：每帧 1000 个，直接消失（不掉落）
        for (int start = 0; start < innerBlocks.size(); start += 1000) {
            List<BlockPos> slice = new ArrayList<>(
                    innerBlocks.subList(start, Math.min(start + 1000, innerBlocks.size())));
            DelayedTasks.schedule(frames, () -> {
                for (BlockPos pos : slice) {
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                }
            });
            frames++;
        }

        // 壳层：每帧 100 个；size ≤ 32 时走掉落，否则同样直接消失
        final boolean drop = dropBlocks;
        for (int start = 0; start < outerBlocks.size(); start += 100) {
            List<BlockPos> slice = new ArrayList<>(
                    outerBlocks.subList(start, Math.min(start + 100, outerBlocks.size())));
            DelayedTasks.schedule(frames, () -> {
                for (BlockPos pos : slice) {
                    BlockState state = level.getBlockState(pos);
                    if (state.isAir()) {
                        continue;
                    }
                    if (drop) {
                        dropBlock(state, pos);
                    }
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                }
            });
            frames++;
        }

        // 反物质：空气 + 下方完整方块，1/3 概率灌液态反物质
        if (antimatter) {
            List<BlockPos> source = outerBlocks;
            for (int start = 0; start < source.size(); start += 100) {
                List<BlockPos> slice = new ArrayList<>(
                        source.subList(start, Math.min(start + 100, source.size())));
                DelayedTasks.schedule(frames, () -> {
                    for (BlockPos pos : slice) {
                        if (!level.getBlockState(pos).isAir()) {
                            continue;
                        }
                        if (!level.getBlockState(pos.below()).isSolidRender(level, pos.below())) {
                            continue;
                        }
                        if (level.random.nextInt(3) == 0) {
                            level.setBlock(pos, ACBlocks.LIQUID_ANTIMATTER.get().defaultBlockState(), Block.UPDATE_CLIENTS);
                        }
                    }
                });
                frames++;
            }
        }

        // 收尾：玩家区块同步在 1.21 由 setBlock 自动完成，不需要原作那段 SPacketChunkData
        if (exploder instanceof EntityODBPrimed odb) {
            int delay = frames + 10;
            DelayedTasks.schedule(delay, () -> odb.finishExplosion(delay));
        }
    }

    private void dropBlock(BlockState state, BlockPos pos) {
        List<ItemStack> drops = Block.getDrops(state, level, pos, null, exploder, ItemStack.EMPTY);
        for (ItemStack stack : drops) {
            if (stack.isEmpty()) {
                continue;
            }
            ItemEntity item = new ItemEntity(level, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, stack);
            item.setDefaultPickUpDelay();
            level.addFreshEntity(item);
        }
    }

    /** 兼容性辅助：把原作的 {@code Vec3} 击退图换成直接 push（见 {@link #doExplosionA()}）。 */
    public Vec3 center() {
        return new Vec3(explosionX, explosionY, explosionZ);
    }

    /** 原作日志里的两句话，保留以便对照日志。 */
    public void logHell(boolean before) {
        AbyssalCraft.LOGGER.info(before ? "Unleashing hell shortly." : "Hell successfully unleashed.");
    }
}
