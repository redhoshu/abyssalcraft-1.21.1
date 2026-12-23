package com.shinoow.abyssalcraft.common.ritual;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.block.PortalAnchorBlock;
import com.shinoow.abyssalcraft.common.entity.misc.EntityPortal;
import com.shinoow.abyssalcraft.common.blockentity.RitualPedestalBlockEntity;
import com.shinoow.abyssalcraft.common.item.ItemGatewayKey;
import com.shinoow.abyssalcraft.common.world.ACDimensionIds;
import com.shinoow.abyssalcraft.common.world.data.NecromancyData;
import com.shinoow.abyssalcraft.registry.ACEntities;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * 仪式效果的公共实现（原作每条仪式的 {@code completeRitualServer} 里散落的操作）。
 * <p>
 * 全部按资源名取方块/物品/实体：仪式数据表里只写 id 字符串，
 * 这样即使某条仪式的目标方块后来改名，也只会「这条仪式少一个效果」，而不是整模块编译失败。
 */
public final class RitualEffects {

    /** 仪式生效半径：原作统一用 {@code pos.grow(16, 3, 16)} 的 33×7×33 区域。 */
    public static final AABB AREA = new AABB(-16, -3, -16, 16, 3, 16);

    private RitualEffects() {}

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, path);
    }

    // ------------------------------------------------------------------ 物品

    @Nullable
    public static ItemStack stack(String path, int count) {
        var item = BuiltInRegistries.ITEM.getOptional(id(path));
        return item.map(value -> new ItemStack(value, count)).orElse(null);
    }

    public static ItemStack stackOrAir(String path) {
        ItemStack stack = stack(path, 1);
        return stack == null ? ItemStack.EMPTY : stack;
    }

    /** 把产物丢在祭坛上方（原作多条仪式都是把物品加进玩家背包，这里优先塞给玩家）。 */
    public static void give(ServerLevel level, BlockPos pos, ServerPlayer player, ItemStack result) {
        if (result.isEmpty()) {
            return;
        }
        if (!player.getInventory().add(result)) {
            Block.popResource(level, pos.above(), result);
        }
        level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.8F, 1.2F);
    }

    // ------------------------------------------------------------------ 实体

    public static void spawn(ServerLevel level, BlockPos pos, String entityId, int count) {
        var type = BuiltInRegistries.ENTITY_TYPE.getOptional(id(entityId));
        if (type.isEmpty()) {
            AbyssalCraft.LOGGER.warn("[AbyssalCraft] 仪式召唤失败：找不到实体 {}", entityId);
            return;
        }
        EntityType<?> entityType = type.get();
        for (int i = 0; i < count; i++) {
            Entity entity = entityType.create(level);
            if (entity == null) {
                continue;
            }
            double dx = (level.random.nextDouble() - 0.5D) * 2.0D;
            double dz = (level.random.nextDouble() - 0.5D) * 2.0D;
            entity.moveTo(pos.getX() + 0.5D + dx, pos.getY() + 1.0D, pos.getZ() + 0.5D + dz,
                    level.random.nextFloat() * 360.0F, 0.0F);
            level.addFreshEntity(entity);
        }
        lightning(level, pos);
    }

    /** 复制范围内的同类生物（原作「恐惧生成」与「繁衍」都是这个套路）。 */
    public static int duplicate(ServerLevel level, BlockPos pos, Class<? extends Entity> type) {
        List<? extends Entity> found = level.getEntitiesOfClass(type, AREA.move(pos));
        int created = 0;
        for (Entity original : found) {
            Entity copy = original.getType().create(level);
            if (copy == null) {
                continue;
            }
            copy.moveTo(original.getX(), original.getY(), original.getZ(), original.getYRot(), original.getXRot());
            if (copy instanceof LivingEntity living) {
                living.setHealth(living.getMaxHealth());
            }
            level.addFreshEntity(copy);
            created++;
        }
        return created;
    }

    /**
     * 原作 {@code NecronomiconBreedingRitual} 只看这 8 类（1.12 的 EntityOcelot 在 1.21 拆成豹猫与猫，两个都收）。
     * 顺序与原作 if 链一致，用来保证「同一只动物只会被算进一个列表」。
     */
    private static final List<Class<? extends Animal>> BREEDING_TYPES = List.of(
            net.minecraft.world.entity.animal.Cow.class,
            net.minecraft.world.entity.animal.Chicken.class,
            net.minecraft.world.entity.animal.Pig.class,
            net.minecraft.world.entity.animal.Sheep.class,
            net.minecraft.world.entity.animal.horse.Horse.class,
            net.minecraft.world.entity.animal.Ocelot.class,
            net.minecraft.world.entity.animal.Cat.class,
            net.minecraft.world.entity.animal.Wolf.class,
            net.minecraft.world.entity.animal.Rabbit.class);

    /**
     * 繁衍仪式（1:1 复刻原作 {@code NecronomiconBreedingRitual#completeRitualServer}）。
     * <p>
     * 原作语义：把范围内动物按 8 类分开；每类<b>数量 ≥ 2</b> 时只让<b>前 n/2 只</b>各生一只幼崽
     * （奇数时先丢掉最后一只，所以 3 只只生 1 只、5 只生 2 只），幼崽年龄 -24000、位置与朝向照抄父母。
     * 不是「每只都生一只」，也不是「所有 Animal 都参与」—— 这两点是之前实现的主要偏差。
     */
    public static int breed(ServerLevel level, BlockPos pos) {
        List<Animal> animals = level.getEntitiesOfClass(Animal.class, AREA.move(pos));
        int created = 0;
        for (Class<? extends Animal> type : BREEDING_TYPES) {
            List<Animal> group = new ArrayList<>();
            for (Animal animal : animals) {
                if (type.isInstance(animal)) {
                    group.add(animal);
                }
            }
            if (group.size() < 2) {
                continue;
            }
            int pairs = group.size() / 2;
            for (int i = 0; i < pairs; ++i) {
                Animal parent = group.get(i);
                net.minecraft.world.entity.AgeableMob baby = parent.getBreedOffspring(level, parent);
                if (baby == null) {
                    continue;
                }
                baby.setBaby(true);
                baby.moveTo(parent.getX(), parent.getY(), parent.getZ(), parent.getYRot(), parent.getXRot());
                level.addFreshEntity(baby);
                ++created;
            }
        }
        return created;
    }

    public static void lightning(ServerLevel level, BlockPos pos) {
        var lightning = EntityType.LIGHTNING_BOLT.create(level);
        if (lightning != null) {
            lightning.moveTo(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D);
            level.addFreshEntity(lightning);
        }
    }

    // ------------------------------------------------------------------ 腐化

    /**
     * 腐化仪式：把一株主世界方块换成对应的暗黑之地方块，返回 null 表示这一格不动。
     * <p>
     * 逐条照抄原作 {@code NecronomiconCorruptionRitual#completeRitualServer} 里的 if 链（20 组）：
     * 石头→暗石、橡木树叶→黑地橡叶、橡木原木→黑地橡木（原作有 10% 出带皮变体，1.21 本仓只有一种原木）、
     * 圆石→暗石圆石、石砖（普通/雕纹/裂纹）→对应暗石砖、圆石墙、仪式石台/石基座→暗石版、
     * 三种台阶、两种楼梯、橡木木板/楼梯/台阶/栅栏→黑地橡木全家。
     */
    @Nullable
    public static BlockState corruptionTarget(BlockState state, boolean flip) {
        Block block = state.getBlock();
        if (block == Blocks.STONE) {
            return copy(state, com.shinoow.abyssalcraft.registry.ACBlocks.DARKSTONE.get().defaultBlockState());
        }
        if (block == Blocks.OAK_LEAVES) {
            return copy(state, com.shinoow.abyssalcraft.registry.ACBlocks.DARKLANDS_OAK_LEAVES.get()
                    .defaultBlockState());
        }
        if (block == Blocks.OAK_LOG) {
            // 原作 rand.nextInt(10)==0 出 wood_2（带皮），1.21 本仓只注册了一种原木
            return copy(state, com.shinoow.abyssalcraft.registry.ACBlocks.DARKLANDS_OAK_LOG.get()
                    .defaultBlockState());
        }
        if (block == Blocks.COBBLESTONE) {
            return copy(state, com.shinoow.abyssalcraft.registry.ACBlocks.DARKSTONE_COBBLESTONE.get()
                    .defaultBlockState());
        }
        if (block == Blocks.STONE_BRICKS) {
            return copy(state, com.shinoow.abyssalcraft.registry.ACBlocks.DARKSTONE_BRICK.get()
                    .defaultBlockState());
        }
        if (block == Blocks.CHISELED_STONE_BRICKS) {
            return copy(state, com.shinoow.abyssalcraft.registry.ACBlocks.CHISELED_DARKSTONE_BRICK.get()
                    .defaultBlockState());
        }
        if (block == Blocks.CRACKED_STONE_BRICKS) {
            return copy(state, com.shinoow.abyssalcraft.registry.ACBlocks.CRACKED_DARKSTONE_BRICK.get()
                    .defaultBlockState());
        }
        if (block == Blocks.COBBLESTONE_WALL) {
            return copy(state, com.shinoow.abyssalcraft.registry.ACBlocks.DARKSTONE_COBBLESTONE_WALL.get()
                    .defaultBlockState());
        }
        if (block == com.shinoow.abyssalcraft.registry.ACBlocks.RITUAL_ALTAR.get()) {
            return com.shinoow.abyssalcraft.registry.ACBlocks.RITUAL_ALTAR_DARKSTONE.get().defaultBlockState();
        }
        if (block == com.shinoow.abyssalcraft.registry.ACBlocks.RITUAL_PEDESTAL.get()) {
            return com.shinoow.abyssalcraft.registry.ACBlocks.RITUAL_PEDESTAL_DARKSTONE.get()
                    .defaultBlockState();
        }
        if (block == Blocks.STONE_BRICK_SLAB) {
            return copy(state, com.shinoow.abyssalcraft.registry.ACBlocks.DARKSTONE_BRICK_SLAB.get()
                    .defaultBlockState());
        }
        if (block == Blocks.COBBLESTONE_SLAB) {
            return copy(state, com.shinoow.abyssalcraft.registry.ACBlocks.DARKSTONE_COBBLESTONE_SLAB.get()
                    .defaultBlockState());
        }
        if (block == Blocks.SMOOTH_STONE_SLAB) {
            return copy(state, com.shinoow.abyssalcraft.registry.ACBlocks.DARKSTONE_SLAB.get()
                    .defaultBlockState());
        }
        if (block == Blocks.SMOOTH_STONE) {
            // 原作 DOUBLE_STONE_SLAB(变体 STONE) 即现在的平滑石
            return copy(state, com.shinoow.abyssalcraft.registry.ACBlocks.DARKSTONE_SLAB.get()
                    .defaultBlockState());
        }
        if (block == Blocks.STONE_BRICK_STAIRS) {
            return copy(state, com.shinoow.abyssalcraft.registry.ACBlocks.DARKSTONE_BRICK_STAIRS.get()
                    .defaultBlockState());
        }
        if (block == Blocks.COBBLESTONE_STAIRS) {
            return copy(state, com.shinoow.abyssalcraft.registry.ACBlocks.DARKSTONE_COBBLESTONE_STAIRS.get()
                    .defaultBlockState());
        }
        if (block == Blocks.OAK_PLANKS) {
            return copy(state, com.shinoow.abyssalcraft.registry.ACBlocks.DARKLANDS_OAK_PLANKS.get()
                    .defaultBlockState());
        }
        if (block == Blocks.OAK_STAIRS) {
            return copy(state, com.shinoow.abyssalcraft.registry.ACBlocks.DARKLANDS_OAK_STAIRS.get()
                    .defaultBlockState());
        }
        if (block == Blocks.OAK_SLAB) {
            return copy(state, com.shinoow.abyssalcraft.registry.ACBlocks.DARKLANDS_OAK_SLAB.get()
                    .defaultBlockState());
        }
        if (block == Blocks.OAK_FENCE) {
            return copy(state, com.shinoow.abyssalcraft.registry.ACBlocks.DARKLANDS_OAK_FENCE.get()
                    .defaultBlockState());
        }
        return null;
    }

    /** 腐化后的目标群系：平原→暗黑之地（随机取暗黑平原）、森林→黑地森林、丘陵→黑地丘陵/山地、冰峰→黑地山地。 */
    @Nullable
    public static Holder<net.minecraft.world.level.biome.Biome> corruptedBiome(
            ServerLevel level, Holder<net.minecraft.world.level.biome.Biome> current, boolean flip) {
        if (RitualClimate.is(current, "minecraft:plains")) {
            return RitualClimate.biome(level, "darklands_plains");
        }
        if (RitualClimate.is(current, "minecraft:forest")) {
            return RitualClimate.biome(level, "darklands_forest");
        }
        if (RitualClimate.is(current, "minecraft:snowy_peaks")) {
            return RitualClimate.biome(level, "darklands_mountains");
        }
        if (RitualClimate.is(current, "minecraft:windswept_hills")) {
            return flip ? RitualClimate.biome(level, "darklands_mountains")
                    : RitualClimate.biome(level, "darklands_hills");
        }
        return RitualClimate.biome(level, "darklands_plains");
    }

    /** 复制同名属性（朝向、半砖、轴等）。 */
    private static BlockState copy(BlockState from, BlockState to) {
        return com.shinoow.abyssalcraft.common.ritual.RitualClimate.copyProperties(from, to);
    }

    // ------------------------------------------------------------------ 黑暗复活

    /** 复活某具尸体所需的元素结晶尺寸：0 = 碎片、1 = 整块结晶、2 = 结晶簇（原作 getOfferings()[0][size]）。 */
    public static String crystalSuffixFor(int size) {
        return switch (size) {
            case 0 -> "_crystal_shard";
            case 1 -> "_crystal";
            default -> "_crystal_cluster";
        };
    }

    /** 这件物品是哪一档元素结晶：0 碎片、1 整块、2 簇；不是结晶返回 -1。 */
    public static int crystalSizeOf(ItemStack stack) {
        if (stack.isEmpty()) {
            return -1;
        }
        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        if (path.endsWith("_crystal_shard")) {
            return 0;
        }
        if (path.endsWith("_crystal_cluster")) {
            return 2;
        }
        return path.endsWith("_crystal") ? 1 : -1;
    }
    /** 这件物品是不是该尺寸的元素结晶。 */
    public static boolean isCrystalOfSize(ItemStack stack, int size) {
        if (stack.isEmpty()) {
            return false;
        }
        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        return switch (size) {
            case 0 -> path.endsWith("_crystal_shard");
            case 1 -> path.endsWith("_crystal");
            default -> path.endsWith("_crystal_cluster");
        };
    }

    /** 原作 canCompleteRitual 的 mismatch 判定：基座上每一件都必须是该尺寸的结晶。 */
    public static boolean allCrystalsOfSize(List<ItemStack> offered, int size) {
        return offered.stream().allMatch(stack -> stack.isEmpty() || isCrystalOfSize(stack, size));
    }

    /**
     * 黑暗复活仪式（原作 {@code NecronomiconResurrectionRitual#completeRitualServer}）。
     * <p>
     * 命名牌上的名字对应一具存过的尸体时，把它按原样重建出来：打一道雷、放到祭坛上方一格、回满血。
     * 同一具尸体复活超过 3 次之后开始有概率「变味」——按复活次数递增概率变成恐惧生物，
     * 尺寸 0 出恐惧衍生物、1 出大型恐惧衍生物、2 出次级恐惧兽，并且继承原来的自定义名字。
     *
     * @return 实际生成的实体，null 表示没有存尸记录或结晶尺寸不对
     */
    @Nullable
    public static LivingEntity resurrect(ServerLevel level, BlockPos pos, ItemStack nameTag, List<ItemStack> offered) {
        if (nameTag.isEmpty() || !nameTag.is(net.minecraft.world.item.Items.NAME_TAG)) {
            return null;
        }
        NecromancyData data = NecromancyData.get(level);
        String name = nameTag.getHoverName().getString();
        CompoundTag corpse = data.getDataForName(name);
        if (corpse == null) {
            return null;
        }
        int size = corpse.getInt("ResurrectionRitualCrystalSize");
        if (!allCrystalsOfSize(offered, size)) {
            return null;
        }

        ResourceLocation corpseId = ResourceLocation.tryParse(corpse.getString("id"));
        if (corpseId == null) {
            return null;
        }
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(corpseId);
        Entity rebuilt = type.create(level);
        if (rebuilt == null) {
            return null;
        }
        rebuilt.load(corpse);
        if (!(rebuilt instanceof LivingEntity living)) {
            return null;
        }

        int reanimations = living.getPersistentData().getInt("Reanimations");
        LivingEntity result = living;
        if (reanimations > 3) {
            float chance = switch (reanimations) {
                case 4 -> 0.9F;
                case 5 -> 0.75F;
                case 6 -> 0.6F;
                case 7 -> 0.45F;
                case 8 -> 0.3F;
                case 9 -> 0.15F;
                default -> 1.0F;
            };
            if (level.random.nextFloat() < chance) {
                EntityType<? extends LivingEntity> dreadType = switch (size) {
                    case 0 -> ACEntities.DREAD_SPAWN.get();
                    case 1 -> ACEntities.GREATER_DREAD_SPAWN.get();
                    default -> ACEntities.LESSER_DREADBEAST.get();
                };
                LivingEntity dread = dreadType.create(level);
                if (dread != null) {
                    if (living.hasCustomName()) {
                        dread.setCustomName(living.getCustomName());
                        dread.setCustomNameVisible(living.isCustomNameVisible());
                    }
                    result = dread;
                }
            }
        }
        if (result == living) {
            // 原作：没变恐惧生物就把复活次数 +1，存回实体自己的 NBT
            living.getPersistentData().putInt("Reanimations", reanimations + 1);
        }

        lightning(level, pos);
        result.moveTo(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D,
                level.random.nextFloat() * 360.0F, 0.0F);
        result.setHealth(result.getMaxHealth());
        level.addFreshEntity(result);
        // 原作：复活成功后把这具尸体从册子上划掉，一具尸体只能复活一次
        data.clearEntry(name);
        return result;
    }
    // ------------------------------------------------------------------ 方块

    /** 把中心附近（水平 radius、上下 yRadius）的 A 方块替换成 B。 */
    public static int convert(ServerLevel level, BlockPos center, int radius, int yRadius,
                              String fromId, String toId) {
        Block from = BuiltInRegistries.BLOCK.getOptional(id(fromId)).orElse(null);
        Block to = BuiltInRegistries.BLOCK.getOptional(id(toId)).orElse(null);
        if (from == null || to == null) {
            return 0;
        }
        BlockState target = to.defaultBlockState();
        int converted = 0;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -yRadius, -radius),
                center.offset(radius, yRadius, radius))) {
            if (level.getBlockState(pos).is(from)) {
                level.setBlockAndUpdate(pos, target);
                converted++;
            }
        }
        return converted;
    }

    /** 一次替换一条「源 → 目标」的清单，用于净化/腐化/治愈这类多点仪式。 */
    public static int convertAll(ServerLevel level, BlockPos center, int radius, int yRadius,
                                 List<String[]> pairs) {
        int converted = 0;
        for (String[] pair : pairs) {
            converted += convert(level, center, radius, yRadius, pair[0], pair[1]);
        }
        return converted;
    }

    /**
     * 原作环境仪式（腐化/净化/治愈/肃清/侵染）的真实形态：
     * 水平 {@code range} 方块、**垂直覆盖整个世界高度**（1.12.2 里是每列 {@code for(y = 0; y < 256; y++)}）。
     *
     * <p>为等价且不卡死，这里按区块粒度跳过未加载区块——1.12.2 对未加载区块同样读不到方块。</p>
     */
    public static int convertColumn(ServerLevel level, BlockPos center, int radius,
                                    String fromId, String toId) {
        Block from = BuiltInRegistries.BLOCK.getOptional(id(fromId)).orElse(null);
        Block to = BuiltInRegistries.BLOCK.getOptional(id(toId)).orElse(null);
        if (from == null || to == null || radius <= 0) {
            return 0;
        }
        BlockState target = to.defaultBlockState();
        int converted = 0;
        int minY = level.getMinBuildHeight();
        int maxY = level.getMaxBuildHeight() - 1;
        int minX = center.getX() - radius;
        int maxX = center.getX() + radius;
        int minZ = center.getZ() - radius;
        int maxZ = center.getZ() + radius;
        for (int chunkX = minX >> 4; chunkX <= (maxX >> 4); chunkX++) {
            for (int chunkZ = minZ >> 4; chunkZ <= (maxZ >> 4); chunkZ++) {
                if (!level.hasChunk(chunkX, chunkZ)) {
                    continue;
                }
                int fromX = Math.max(minX, chunkX << 4);
                int toX = Math.min(maxX, (chunkX << 4) + 15);
                int fromZ = Math.max(minZ, chunkZ << 4);
                int toZ = Math.min(maxZ, (chunkZ << 4) + 15);
                for (int x = fromX; x <= toX; x++) {
                    for (int z = fromZ; z <= toZ; z++) {
                        for (int y = minY; y <= maxY; y++) {
                            BlockPos pos = new BlockPos(x, y, z);
                            if (level.getBlockState(pos).is(from)) {
                                level.setBlockAndUpdate(pos, target);
                                converted++;
                            }
                        }
                    }
                }
            }
        }
        return converted;
    }

    /** {@link #convertColumn} 的多点版本。 */
    public static int convertColumnAll(ServerLevel level, BlockPos center, int radius,
                                       List<String[]> pairs) {
        int converted = 0;
        for (String[] pair : pairs) {
            converted += convertColumn(level, center, radius, pair[0], pair[1]);
        }
        return converted;
    }

    /** 雕像类仪式：在祭坛上方直接落一个方块（原作把产物放到基座/祭坛上）。 */
    public static void place(ServerLevel level, BlockPos pos, String blockId) {
        Block block = BuiltInRegistries.BLOCK.getOptional(id(blockId)).orElse(null);
        if (block == null) {
            return;
        }
        level.setBlockAndUpdate(pos.above(), block.defaultBlockState());
    }

    // ------------------------------------------------------------------ 状态

    public static void potionAoe(ServerLevel level, BlockPos pos, ServerPlayer caster,
                                 Holder<MobEffect> effect, int duration, int amplifier) {
        // 原作 NecronomiconPotionAoERitual#completeRitualServer：
        // new AxisAlignedBB(pos).grow(16, 3, 16)，排除施法者本人，排除对该效果免疫的生物，
        // 命中者挂 new PotionEffect(effect, 400)（等级 0）。
        AABB box = new AABB(pos).inflate(16.0D, 3.0D, 16.0D);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box,
                entity -> entity != caster && !immuneTo(entity, effect))) {
            target.addEffect(new MobEffectInstance(effect, duration, amplifier));
        }
    }

    /** 原作 {@code EntityUtil.isEntityImmune}：珊瑚 / 恐惧 / 反物质生物分别免疫三种瘟疫与反物质。 */
    private static boolean immuneTo(LivingEntity entity, Holder<MobEffect> effect) {
        if (effect.is(com.shinoow.abyssalcraft.registry.ACEffects.CORALIUM_PLAGUE)) {
            return entity instanceof com.shinoow.abyssalcraft.api.entity.ICoraliumEntity;
        }
        if (effect.is(com.shinoow.abyssalcraft.registry.ACEffects.DREAD_PLAGUE)) {
            return entity instanceof com.shinoow.abyssalcraft.api.entity.IDreadEntity;
        }
        if (effect.is(com.shinoow.abyssalcraft.registry.ACEffects.ANTIMATTER)) {
            return entity instanceof com.shinoow.abyssalcraft.api.entity.IAntiEntity;
        }
        return false;
    }

    /**
     * 天气仪式：晴 → 雨 → 雷雨 → 晴（原作 {@code NecronomiconWeatherRitual} 的三段循环）。
     * <p>
     * 原作只翻 {@code worldInfo} 的两个布尔，<b>不动</b> rainTime/clearTime，雨的持续时间交给原版计时器；
     * 用 {@code setWeatherParameters} 会顺手把时长改成固定值，所以这里直接改存档里的标志位。
     */
    public static void weather(ServerLevel level) {
        net.minecraft.world.level.storage.ServerLevelData data =
                (net.minecraft.world.level.storage.ServerLevelData) level.getLevelData();
        if (!level.isRaining()) {
            data.setRaining(true);
        } else if (!level.isThundering()) {
            data.setThundering(true);
        } else {
            data.setRaining(false);
            data.setThundering(false);
        }
    }

    /** 群附魔：把玩家手上（或快捷栏）的物品随机附上 1~3 个魔咒。 */
    public static int enchantHeld(ServerPlayer player, RandomSource random) {        ItemStack held = player.getMainHandItem();
        if (held.isEmpty() || !held.isEnchantable()) {
            return 0;
        }
        var lookup = player.server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        List<Holder.Reference<Enchantment>> pool = lookup.listElements().toList();
        if (pool.isEmpty()) {
            return 0;
        }
        int count = 1 + random.nextInt(3);
        List<Holder.Reference<Enchantment>> picked = new java.util.ArrayList<>(count);
        List<Integer> levels = new java.util.ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            Holder.Reference<Enchantment> enchantment = pool.get(random.nextInt(pool.size()));
            picked.add(enchantment);
            levels.add(1 + random.nextInt(enchantment.value().getMaxLevel()));
        }
        EnchantmentHelper.updateEnchantments(held, mutable -> {
            for (int i = 0; i < picked.size(); i++) {
                mutable.set(picked.get(i), levels.get(i));
            }
        });
        return count;
    }

    /** 原作 {@code ACConfig.enchantmentMaxLevel}：合计后的单条魔咒等级上限（默认 10）。 */
    private static int massEnchantMaxLevel() {
        return com.shinoow.abyssalcraft.config.ACConfig.num(
                com.shinoow.abyssalcraft.config.ACConfig.ENCHANTMENT_MAX_LEVEL);
    }

    /**
     * 汇聚附魔仪式（原作 {@code NecronomiconMassEnchantRitual#completeRitualServer}）。
     * <p>
     * 语义 1:1：把八本基座上的附魔书里所有魔咒按 id 求和（等级累加、封顶 {@code enchantmentMaxLevel}），
     * 然后<b>一次性覆盖</b>到祭坛上那件物品上；若祭坛上摆的是空白书（{@code minecraft:book}），
     * 则产出一本带同样魔咒的附魔书。结果直接放回祭坛，玩家右键取回。
     *
     * @return 实际写入的魔咒条数，0 表示祭坛上的东西不可附魔（此时会把原物放回祭坛）
     */
    public static int massEnchant(ServerLevel level, BlockPos pos, ServerPlayer player,
                                  ItemStack target, List<ItemStack> books) {
        if (target.isEmpty()) {
            return 0;
        }
        boolean blankBook = target.is(net.minecraft.world.item.Items.BOOK);
        if (!blankBook && !target.isEnchantable()) {
            restoreAltar(level, pos, target);
            player.displayClientMessage(
                    net.minecraft.network.chat.Component.translatable("message.abyssalcraft.ritual.not_enchantable"), true);
            return 0;
        }

        Map<Holder<Enchantment>, Integer> merged = new java.util.LinkedHashMap<>();
        for (ItemStack book : books) {
            var stored = book.getOrDefault(net.minecraft.core.component.DataComponents.STORED_ENCHANTMENTS,
                    net.minecraft.world.item.enchantment.ItemEnchantments.EMPTY);
            for (var entry : stored.entrySet()) {
                // 原作：单条先 clamp 到 enchantmentMaxLevel，同 id 再累加并二次 clamp。
                int lvl = Math.min(entry.getValue(), massEnchantMaxLevel());
                merged.merge(entry.getKey(), lvl,
                        (a, b) -> Math.min(massEnchantMaxLevel(), a + b));
            }
        }
        if (merged.isEmpty()) {
            restoreAltar(level, pos, target);
            return 0;
        }

        ItemStack result;
        if (blankBook) {
            result = new ItemStack(net.minecraft.world.item.Items.ENCHANTED_BOOK);
        } else {
            result = target.copyWithCount(1);
        }
        // 原作 EnchantmentHelper.setEnchantments：整张表<b>替换</b>，祭坛物品原有的魔咒会被清掉。
        EnchantmentHelper.updateEnchantments(result, mutable -> {
            for (Holder<Enchantment> holder : new ArrayList<>(mutable.keySet())) {
                mutable.set(holder, 0);
            }
            merged.forEach(mutable::set);
        });
        restoreAltar(level, pos, result);
        return merged.size();
    }

    /** 把仪式产物放回祭坛（原作 {@code altar.setItem(...)}）。 */
    private static void restoreAltar(ServerLevel level, BlockPos pos, ItemStack stack) {
        if (level.getBlockEntity(pos) instanceof com.shinoow.abyssalcraft.common.blockentity.RitualAltarBlockEntity altar) {
            altar.setStored(stack);
        }
    }

    // ------------------------------------------------------------------ 传送门
    /**
     * 界门仪式（原作 {@code NecronomiconPortalRitual}）：
     * 祭坛变传送门锚点并由它开门、八个基座变独石柱、钥匙还给玩家。
     */
    public static boolean openPortal(ServerLevel level, BlockPos altarPos, ServerPlayer player, ItemStack key) {
        // 原作从钥匙的 NBT "Dimension" 里读目标维度（玩家可以右键切换），不是按物品 id 猜。
        ResourceKey<Level> destination = ItemGatewayKey.targetOf(key, level.dimension());
        if (level.dimension().equals(destination)) {
            return false;
        }
        // 原作 canCompleteRitual：目标维度必须注册过，且双方在钥匙等级下互通。
        int keyType = key.getItem() instanceof ItemGatewayKey gk ? gk.getKeyType() : 0;
        com.shinoow.abyssalcraft.api.dimension.DimensionDataRegistry dims =
                com.shinoow.abyssalcraft.api.dimension.DimensionDataRegistry.instance();
        if (dims.getDataForDim(destination.location()) == null
                || !dims.areDimensionsConnected(level.dimension().location(), destination.location(), keyType)) {
            return false;
        }
        Block anchorBlock = BuiltInRegistries.BLOCK.getOptional(id("portal_anchor")).orElse(null);
        Block pillarBlock = BuiltInRegistries.BLOCK.getOptional(id("monolith_pillar")).orElse(Blocks.STONE);
        if (anchorBlock == null) {
            return false;
        }
        level.setBlockAndUpdate(altarPos, anchorBlock.defaultBlockState()
                .setValue(PortalAnchorBlock.ACTIVE, Boolean.TRUE));
        // 原作遍历的是这台祭坛实际连着的基座（低阶祭坛只有 4 个），不能写死 8 个偏移。
        List<RitualPedestalBlockEntity> pedestals = RitualUtil.findPedestals(level, altarPos);
        if (pedestals != null) {
            for (RitualPedestalBlockEntity pedestal : pedestals) {
                level.setBlockAndUpdate(pedestal.getBlockPos(), pillarBlock.defaultBlockState());
            }
        }
        EntityPortal portal = ACEntities.PORTAL.get().create(level);
        if (portal != null) {
            portal.moveTo(altarPos.getX() + 0.5D, altarPos.getY() + 1.0D, altarPos.getZ() + 0.5D, 0.0F, 0.0F);
            portal.setDestination(destination);
            level.addFreshEntity(portal);
        }
        give(level, altarPos, player, key.copy());
        return true;
    }
}