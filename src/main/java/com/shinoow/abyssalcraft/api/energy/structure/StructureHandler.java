package com.shinoow.abyssalcraft.api.energy.structure;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.knowledge.PlayerKnowledge;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * 能量之地注册表（原作 {@code StructureHandler}）。
 */
public final class StructureHandler {

    private static final StructureHandler INSTANCE = new StructureHandler();

    private final Map<ResourceLocation, IPlaceOfPower> structures = new LinkedHashMap<>();

    private StructureHandler() {}

    public static StructureHandler instance() {
        return INSTANCE;
    }

    public void register(IPlaceOfPower place) {
        if (structures.putIfAbsent(place.getId(), place) != null) {
            AbyssalCraft.LOGGER.error("能量之地重复注册：{}", place.getId());
        }
    }

    @Nullable
    public IPlaceOfPower getById(ResourceLocation id) {
        return structures.get(id);
    }

    public Collection<IPlaceOfPower> getAll() {
        return List.copyOf(structures.values());
    }

    /** 找一个当前摆放能成型的结构（书册等级与知识点都要满足）。 */
    @Nullable
    public IPlaceOfPower find(Level level, BlockPos pos, int bookType, Player player) {
        List<IPlaceOfPower> candidates = new ArrayList<>();
        for (IPlaceOfPower place : structures.values()) {
            if (bookType < place.getBookType()) {
                continue;
            }
            if (place.getResearchItem() != null
                    && !PlayerKnowledge.of(player).canUnlock(place.getResearchItem(), player)) {
                continue;
            }
            if (place.canConstruct(level, pos, player)) {
                candidates.add(place);
            }
        }
        return candidates.isEmpty() ? null : candidates.getFirst();
    }

    /** 成型入口；返回是否真的建成了结构。 */
    public boolean form(Level level, BlockPos pos, int bookType, Player player) {
        IPlaceOfPower place = find(level, pos, bookType, player);
        if (place == null) {
            return false;
        }
        if (level instanceof ServerLevel serverLevel) {
            place.construct(serverLevel, pos);
            place.validate(level, pos);
        }
        return true;
    }
}
