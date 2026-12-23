package com.shinoow.abyssalcraft.api.rending;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;

/**
 * 撕裂能量登记表（原作 {@code api/rending/RendingRegistry}）。重名直接拒绝，与原件一致。
 */
public final class RendingRegistry {

    private static final RendingRegistry INSTANCE = new RendingRegistry();

    private final Map<String, Rending> rendings = new LinkedHashMap<>();

    private RendingRegistry() {}

    public static RendingRegistry instance() {
        return INSTANCE;
    }

    public void registerRending(Rending rending) {
        if (this.rendings.putIfAbsent(rending.getName().toLowerCase(), rending) != null) {
            throw new IllegalStateException("Rending already registered: " + rending.getName());
        }
    }

    public List<Rending> getRendings() {
        return new ArrayList<>(this.rendings.values());
    }

    @Nullable
    public Rending getByName(String name) {
        return this.rendings.get(name.toLowerCase());
    }
}
