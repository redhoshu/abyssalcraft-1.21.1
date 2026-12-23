package com.shinoow.abyssalcraft.common.blockentity;

import com.shinoow.abyssalcraft.api.ritual.NecronomiconRitual;
import com.shinoow.abyssalcraft.api.ritual.RitualRegistry;
import com.shinoow.abyssalcraft.registry.ACBlockEntities;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 仪式祭坛（原作 {@code TileEntityRitualAltar}）。
 * <p>
 * 与作物的差异：原作的仪式会按秒从玩家身上的物品「边抽 PE 边计时」，
 * 这里在启动时一次性抽取所需 PE（能量不够就根本不启动），计时结束执行仪式动作。
 * 好处是失败状态明确，不会出现抽了一半能量然后断电的中间态。
 */
public class RitualAltarBlockEntity extends BlockEntity implements ItemDisplayHolder {

    /** 仪式吟唱时长（tick）。原作按 PE 总需求换算秒数，这里先用固定节奏。 */
    public static final int RITUAL_TICKS = 100;
    /** 调试用：方块实体 ticker 被调用次数。 */
    public static int TICK_CALLS;

    private ItemStack stored = ItemStack.EMPTY;
    private ItemStack sacrifice = ItemStack.EMPTY;
    /** 仪式开始时八个基座上的供品快照（原作仪式可以读基座内容，例如汇聚附魔仪式）。 */
    private java.util.List<ItemStack> offerings = java.util.List.of();
    private int timer;
    @Nullable
    private ResourceLocation activeRitual;
    @Nullable
    private UUID owner;

    public RitualAltarBlockEntity(BlockPos pos, BlockState state) {
        super(ACBlockEntities.RITUAL_ALTAR.get(), pos, state);
    }

    public ItemStack getStored() {
        return stored;
    }

    public void setStored(ItemStack stack) {
        this.stored = stack;
        sync();
    }

    public boolean isPerformingRitual() {
        return timer > 0;
    }

    /** 当前仪式在基座上该放哪种粒子（原作 {@code TileEntityRitualAltar#getRitualParticle}）。 */
    public com.shinoow.abyssalcraft.api.ritual.RitualParticle getRitualParticle() {
        if (this.activeRitual == null) {
            return com.shinoow.abyssalcraft.api.ritual.RitualParticle.NONE;
        }
        NecronomiconRitual ritual = RitualRegistry.instance().getById(this.activeRitual);
        return ritual == null ? com.shinoow.abyssalcraft.api.ritual.RitualParticle.NONE : ritual.getRitualParticle();
    }
    public int getTimer() {
        return timer;
    }

    @Nullable
    public ResourceLocation getActiveRitual() {
        return activeRitual;
    }

    public void startRitual(NecronomiconRitual ritual, ServerPlayer player, ItemStack sacrifice) {
        this.startRitual(ritual, player, sacrifice, java.util.List.of());
    }

    public void startRitual(NecronomiconRitual ritual, ServerPlayer player, ItemStack sacrifice,
                            java.util.List<ItemStack> offerings) {
        this.activeRitual = ritual.getId();
        this.owner = player.getUUID();
        this.sacrifice = sacrifice == null ? ItemStack.EMPTY : sacrifice.copy();
        this.offerings = offerings == null ? java.util.List.of()
                : offerings.stream().filter(s -> !s.isEmpty()).map(ItemStack::copy).toList();
        this.timer = RITUAL_TICKS;
        sync();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, RitualAltarBlockEntity altar) {
        TICK_CALLS++;
        if (altar.timer <= 0 || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        altar.timer--;
        if (altar.timer <= 0) {
            altar.completeRitual(serverLevel);
        } else if (altar.timer % 20 == 0) {
            altar.setChanged();
        }
    }

    private void completeRitual(ServerLevel level) {
        NecronomiconRitual ritual = activeRitual == null ? null : RitualRegistry.instance().getById(activeRitual);
        ServerPlayer player = owner == null ? null : level.getServer().getPlayerList().getPlayer(owner);
        activeRitual = null;
        owner = null;
        timer = 0;
        if (ritual != null && player != null) {
            // 祭坛物品已经被 startRitual 清空，效果需要知道「祭品原本是什么」以及「基座上原本有什么」，
            // 这样才能像原作 completeRitualServer 那样把结果放回祭坛（例如附魔后的物品）。
            ritual.getAction().completeWith(level, worldPosition, player, sacrifice.copy(), offerings);
            level.playSound(null, worldPosition, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0F, 0.7F);
        }
        sacrifice = ItemStack.EMPTY;
        offerings = java.util.List.of();
        sync();
    }

    private void sync() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    public ItemStack getDisplayedItem() {
        return stored;
    }

    @Override
    public float getDisplayHeight() {
        return 1.1F;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!stored.isEmpty()) {
            tag.put("Item", stored.save(registries));
        }
        tag.putInt("Timer", timer);
        if (!sacrifice.isEmpty()) {
            tag.put("Sacrifice", sacrifice.save(registries));
        }
        if (activeRitual != null) {
            tag.putString("Ritual", activeRitual.toString());
        }
        if (owner != null) {
            tag.putUUID("Owner", owner);
        }
        if (!offerings.isEmpty()) {
            net.minecraft.nbt.ListTag list = new net.minecraft.nbt.ListTag();
            for (ItemStack stack : offerings) {
                list.add(stack.save(registries));
            }
            tag.put("Offerings", list);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        stored = tag.contains("Item") ? ItemStack.parseOptional(registries, tag.getCompound("Item")) : ItemStack.EMPTY;
        sacrifice = tag.contains("Sacrifice")
                ? ItemStack.parseOptional(registries, tag.getCompound("Sacrifice"))
                : ItemStack.EMPTY;
        timer = tag.getInt("Timer");
        activeRitual = tag.contains("Ritual") ? ResourceLocation.tryParse(tag.getString("Ritual")) : null;
        owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        if (tag.contains("Offerings")) {
            net.minecraft.nbt.ListTag list = tag.getList("Offerings", net.minecraft.nbt.Tag.TAG_COMPOUND);
            java.util.List<ItemStack> restored = new java.util.ArrayList<>(list.size());
            for (int i = 0; i < list.size(); i++) {
                restored.add(ItemStack.parseOptional(registries, list.getCompound(i)));
            }
            offerings = java.util.List.copyOf(restored);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    /** 与基座同理：不覆盖 getUpdatePacket，服务端 {@code sendBlockUpdated} 发不出包，客户端看不到供品。 */
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
