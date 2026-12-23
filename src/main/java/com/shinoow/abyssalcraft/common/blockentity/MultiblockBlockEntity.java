package com.shinoow.abyssalcraft.common.blockentity;

import com.shinoow.abyssalcraft.api.energy.structure.IPlaceOfPower;
import com.shinoow.abyssalcraft.api.energy.structure.IStructureBase;
import com.shinoow.abyssalcraft.api.energy.structure.StructureHandler;
import com.shinoow.abyssalcraft.registry.ACBlockEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 能量之地主方块的方块实体（原作 {@code TileEntityMultiblock}）。
 * <p>
 * 只存结构 id，重启后按 id 重新绑定实现；每 100 tick 复查一次结构是否还成立。
 */
public class MultiblockBlockEntity extends BlockEntity implements IStructureBase {

    @Nullable
    private ResourceLocation structureId;
    @Nullable
    private IPlaceOfPower place;
    private int ticks;

    public MultiblockBlockEntity(BlockPos pos, BlockState state) {
        super(ACBlockEntities.MULTI_BLOCK.get(), pos, state);
    }

    @Override
    @Nullable
    public IPlaceOfPower getMultiblock() {
        return place;
    }

    @Override
    public void setMultiblock(@Nullable IPlaceOfPower multiblock) {
        this.place = multiblock;
        this.structureId = multiblock == null ? null : multiblock.getId();
        setChanged();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, MultiblockBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (be.place == null && be.structureId != null) {
            be.place = StructureHandler.instance().getById(be.structureId);
        }
        if (be.place == null) {
            return;
        }
        be.ticks++;
        if (be.ticks % 100 == 0) {
            be.place.validate(serverLevel, pos);
        }
        int cooldown = be.place.getAmbientEffectCooldown();
        if (cooldown > 0 && be.ticks % cooldown == 0) {
            be.place.triggerAmbientEffect(serverLevel, pos);
        }
    }

    /** 结构失效时的退场处理：断掉记录，但方块留着（原作行为）。 */
    public void invalidateStructure() {
        setMultiblock(null);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (structureId != null) {
            tag.putString("Structure", structureId.toString());
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        structureId = tag.contains("Structure") ? ResourceLocation.tryParse(tag.getString("Structure")) : null;
        place = structureId == null ? null : StructureHandler.instance().getById(structureId);
    }

    /** 供渲染/调试读取。 */
    @Nullable
    public ResourceLocation getStructureId() {
        return structureId;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    /** 同祭坛：不覆盖 getUpdatePacket 则结构性变更不会下发到客户端。 */
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
