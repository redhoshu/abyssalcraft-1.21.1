package com.shinoow.abyssalcraft.common.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.shinoow.abyssalcraft.common.blockentity.SacrificialAltarBlockEntity;
import com.shinoow.abyssalcraft.common.energy.PeCapacitySource;
import com.shinoow.abyssalcraft.registry.ACBlockEntities;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 献祭祭坛（原作 {@code BlockSacrificialAltar / BlockTieredSacrificialAltar}）。
 * <p>
 * 与「仪式祭坛」{@link RitualAltarBlock} 是两个东西：这里没有仪式，只有「把活物在坛上弄死换 PE」。
 * 原作这一层的行为逐条照抄：
 * <ul>
 *   <li>碰撞箱 {@code (0.15,0,0.15) → (0.85,0.9,0.85)}，非满方块；硬度 6 / 抗性 12 / 石音，**没有光源**；</li>
 *   <li>右键单槽存取（{@code SingletonInventoryUtil.handleBlockActivation}）；</li>
 *   <li>冷却中在 {@code (x+0.5, y+1, z+0.5)} 冒岩浆粒子；</li>
 *   <li>破坏时先掉槽内物品，再掉一件带 {@code PotEnergy / CollectionLimit / CoolDown} 的方块物品
 *       （{@code getDrops} 本身返回空表）；放置时把三个键读回去。</li>
 * </ul>
 */
public class SacrificialAltarBlock extends BaseEntityBlock implements PeCapacitySource {

    public static final MapCodec<SacrificialAltarBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
            .group(Codec.INT.fieldOf("tier").forGetter(SacrificialAltarBlock::peTier), propertiesCodec())
            .apply(instance, SacrificialAltarBlock::new));

    /** 原作 {@code getBoundingBox}。 */
    private static final VoxelShape SHAPE = Block.box(2.4D, 0.0D, 2.4D, 13.6D, 14.4D, 13.6D);

    private final int tier;

    public SacrificialAltarBlock(Properties properties) {
        this(0, properties);
    }

    public SacrificialAltarBlock(int tier, Properties properties) {
        super(properties);
        this.tier = tier;
    }

    /**
     * 原作 {@code BlockTieredSacrificialAltar#getMaxEnergy = 5000 * (1.5 + 0.5 * meta)}，
     * 而方块实体那边写的是 {@code 5000 * (1.5 + 0.5 * (tier - 1))}——原作两处自相矛盾。
     * 这里统一取方块实体的公式（tier 0/1/2/3/4 → 5000/5000/7500/10000/12500），
     * 避免「物品说能装 15000、实际只能存 12500」这种自打脸。
     */
    @Override
    public int peCapacity() {
        if (tier <= 0) {
            return 5_000;
        }
        return (int) (5_000 * (1.5 + 0.5 * (tier - 1)));
    }

    @Override
    public int peTier() {
        return tier;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SacrificialAltarBlockEntity(pos, state);
    }

    /** 自检用：getTicker 被问过几次、其中返回了非 null 几次。 */
    public static int TICKER_ASKS = 0;
    public static int TICKER_GIVEN = 0;

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                 BlockEntityType<T> type) {
        TICKER_ASKS++;
        if (level.isClientSide) {
            return null;
        }
        BlockEntityTicker<T> ticker = createTickerHelper(type, ACBlockEntities.SACRIFICIAL_ALTAR.get(),
                SacrificialAltarBlockEntity::serverTick);
        if (ticker != null) {
            TICKER_GIVEN++;
        }
        return ticker;
    }

    /**
     * 原作 {@code SingletonInventoryUtil.handleBlockActivation} 的取回分支：
     * 槽里有东西时，只有玩家背包<b>放得下</b>才取出并清空槽（背包满就什么都不做，返回 false），
     * 取出成功后播一次捡拾音效。
     */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (!(level.getBlockEntity(pos) instanceof SacrificialAltarBlockEntity altar)) {
            return InteractionResult.PASS;
        }
        if (altar.getItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        ItemStack out = altar.getItem();
        if (!player.getInventory().add(out)) {
            // 原作：addItemStackToInventory 失败就原样留着，不掉落、不清槽。
            return InteractionResult.PASS;
        }
        altar.setItem(ItemStack.EMPTY);
        playPickupSound(level, pos);
        return InteractionResult.SUCCESS;
    }

    /** 放入分支：槽空且有手持物 → 只放 1 个，手持物固定 -1（原作在创造模式下也照样减）。 */
    @Override
    protected net.minecraft.world.ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level,
                                                                 BlockPos pos, Player player, net.minecraft.world.InteractionHand hand,
                                                                 BlockHitResult hit) {
        if (level.isClientSide) {
            return net.minecraft.world.ItemInteractionResult.SUCCESS;
        }
        if (!(level.getBlockEntity(pos) instanceof SacrificialAltarBlockEntity altar)) {
            return net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (altar.getItem().isEmpty() && !stack.isEmpty()) {
            altar.setItem(stack.copyWithCount(1));
            stack.shrink(1);
            playPickupSound(level, pos);
            return net.minecraft.world.ItemInteractionResult.SUCCESS;
        }
        return net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    /** 原作音效：{@code ENTITY_ITEM_PICKUP}，音量 0.5，音高 {@code rand - rand*0.2 + 1}，走 PLAYERS 频道。 */
    private static void playPickupSound(Level level, BlockPos pos) {
        RandomSource random = level.getRandom();
        level.playSound(null, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                net.minecraft.sounds.SoundEvents.ITEM_PICKUP, net.minecraft.sounds.SoundSource.PLAYERS, 0.5F,
                random.nextFloat() - random.nextFloat() * 0.2F + 1.0F);
    }

    /** 原作 {@code randomDisplayTick}：冷却中每 tick 在坛口上方冒一颗岩浆粒子。 */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!(level.getBlockEntity(pos) instanceof SacrificialAltarBlockEntity altar) || !altar.isCoolingDown()) {
            return;
        }
        level.addParticle(ParticleTypes.LAVA,
                pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, 0.0D, 0.0D, 0.0D);
    }

    /**
     * 原作 {@code breakBlock}：先 spawn 槽内物品，再 spawn 一件带
     * {@code PotEnergy / CollectionLimit / CoolDown} 的方块物品；{@code getDrops} 返回空表。
     * 1.21 里统一从 {@code getDrops} 出，两件一起返回，效果等价且不丢东西。
     */
    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> drops = new ArrayList<>();
        if (!(params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof SacrificialAltarBlockEntity altar)) {
            drops.add(new ItemStack(this));
            return drops;
        }
        if (!altar.getItem().isEmpty()) {
            drops.add(altar.getItem());
        }
        ItemStack stack = new ItemStack(this);
        CompoundTag tag = new CompoundTag();
        tag.putFloat("PotEnergy", altar.getContainedEnergy());
        tag.putInt("CollectionLimit", altar.getCollectionLimit());
        tag.putInt("CoolDown", altar.getCoolDown());
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        drops.add(stack);
        return drops;
    }

    /** 原作 {@code onBlockPlacedBy}：物品带 NBT 就把三个键写回方块实体。 */
    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer,
                            ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return;
        }
        CompoundTag tag = data.copyTag();
        if (!(level.getBlockEntity(pos) instanceof SacrificialAltarBlockEntity altar)) {
            return;
        }
        altar.setEnergy(tag.getFloat("PotEnergy"));
        altar.setCollectionLimit(tag.getInt("CollectionLimit"));
        altar.setCoolDown(tag.getInt("CoolDown"));
        altar.setChanged();
    }
}
