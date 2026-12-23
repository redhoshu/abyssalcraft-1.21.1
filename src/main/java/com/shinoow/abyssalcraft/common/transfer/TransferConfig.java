package com.shinoow.abyssalcraft.common.transfer;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.ItemStack;

/**
 * 一条「灵魂物品传输」线路，逐项对照原作 {@code api/transfer/ItemTransferConfiguration}：
 * 路径（起点方块 → 若干中转点 → 终点方块）、起点取物面、终点放物面、5 格过滤表。
 */
public final class TransferConfig {

    public static final int FILTER_SIZE = 5;

    private final List<BlockPos> route;
    private final Direction entryFacing;
    private final Direction exitFacing;
    private final List<ItemStack> filter;
    private final boolean filterSubtypes;
    private final boolean filterNbt;

    public TransferConfig(List<BlockPos> route, Direction entryFacing, Direction exitFacing,
                          List<ItemStack> filter, boolean filterSubtypes, boolean filterNbt) {
        this.route = List.copyOf(route);
        this.entryFacing = entryFacing;
        this.exitFacing = exitFacing;
        this.filter = List.copyOf(filter);
        this.filterSubtypes = filterSubtypes;
        this.filterNbt = filterNbt;
    }

    public List<BlockPos> route() {
        return this.route;
    }

    public BlockPos origin() {
        return this.route.get(0);
    }

    public BlockPos destination() {
        return this.route.get(this.route.size() - 1);
    }

    /** 起点抽物品用的面（原作 exitFacing）。 */
    public Direction exitFacing() {
        return this.exitFacing;
    }

    /** 终点塞物品用的面（原作 entryFacing）。 */
    public Direction entryFacing() {
        return this.entryFacing;
    }

    public List<ItemStack> filter() {
        return this.filter;
    }

    public boolean hasFilter() {
        for (ItemStack stack : this.filter) {
            if (!stack.isEmpty()) {
                return true;
            }
        }
        return false;
    }

    /** 原作 {@code SpiritItemUtil.isInFilter}：空过滤表放行一切；否则按开关比对 NBT / 子类型。 */
    public boolean matches(ItemStack stack) {
        if (!hasFilter()) {
            return true;
        }
        for (ItemStack expected : this.filter) {
            if (expected.isEmpty()) {
                continue;
            }
            if (this.filterNbt) {
                if (ItemStack.isSameItemSameComponents(expected, stack)) {
                    return true;
                }
            } else if (this.filterSubtypes) {
                if (expected.getItem() == stack.getItem()) {
                    return true;
                }
            } else if (ItemStack.isSameItem(expected, stack)) {
                return true;
            }
        }
        return false;
    }

    public CompoundTag save(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        ListTag routeTag = new ListTag();
        for (BlockPos pos : this.route) {
            routeTag.add(LongTag.valueOf(pos.asLong()));
        }
        tag.put("Route", routeTag);
        tag.putString("EntryFacing", this.entryFacing.getName());
        tag.putString("ExitFacing", this.exitFacing.getName());
        ListTag filterTag = new ListTag();
        RegistryOps<Tag> ops = RegistryOps.create(NbtOps.INSTANCE, registries);
        for (ItemStack stack : this.filter) {
            filterTag.add(ItemStack.OPTIONAL_CODEC.encodeStart(ops, stack)
                    .resultOrPartial(error -> { }).orElseGet(CompoundTag::new));
        }
        tag.put("Filter", filterTag);
        tag.putBoolean("FilterSubtypes", this.filterSubtypes);
        tag.putBoolean("FilterNBT", this.filterNbt);
        return tag;
    }

    public static TransferConfig load(CompoundTag tag, HolderLookup.Provider registries) {
        List<BlockPos> route = new ArrayList<>();
        ListTag routeTag = tag.getList("Route", Tag.TAG_LONG);
        for (int i = 0; i < routeTag.size(); ++i) {
            route.add(BlockPos.of(((LongTag) routeTag.get(i)).getAsLong()));
        }
        if (route.isEmpty()) {
            return null;
        }
        Direction entry = Direction.byName(tag.getString("EntryFacing"));
        Direction exit = Direction.byName(tag.getString("ExitFacing"));
        RegistryOps<Tag> ops = RegistryOps.create(NbtOps.INSTANCE, registries);
        List<ItemStack> filter = new ArrayList<>(FILTER_SIZE);
        ListTag filterTag = tag.getList("Filter", Tag.TAG_COMPOUND);
        for (int i = 0; i < FILTER_SIZE; ++i) {
            if (i < filterTag.size()) {
                filter.add(ItemStack.OPTIONAL_CODEC.parse(ops, filterTag.get(i))
                        .resultOrPartial(error -> { }).orElse(ItemStack.EMPTY));
            } else {
                filter.add(ItemStack.EMPTY);
            }
        }
        return new TransferConfig(route, entry == null ? Direction.UP : entry, exit == null ? Direction.UP : exit,
                filter, tag.getBoolean("FilterSubtypes"), tag.getBoolean("FilterNBT"));
    }
}
