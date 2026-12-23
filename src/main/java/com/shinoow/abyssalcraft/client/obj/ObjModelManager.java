package com.shinoow.abyssalcraft.client.obj;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.shinoow.abyssalcraft.AbyssalCraft;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

/**
 * {@code objmodels/*.json} 的懒加载缓存。
 * <p>
 * 不从资源重载事件走：模型只在渲染时被请求，第一次请求时读文件并缓存，
 * 需要热重载（F3+T）时清空缓存即可。
 */
public final class ObjModelManager {

    private static final Map<ResourceLocation, ObjModelData> CACHE = new HashMap<>();

    private ObjModelManager() {}

    public static ObjModelData get(ResourceLocation id) {
        ObjModelData cached = CACHE.get(id);
        if (cached != null) {
            return cached;
        }
        ResourceLocation file = ResourceLocation.fromNamespaceAndPath(id.getNamespace(),
                "objmodels/" + id.getPath() + ".json");
        try {
            Resource resource = Minecraft.getInstance().getResourceManager().getResourceOrThrow(file);
            JsonObject json;
            try (var stream = resource.open()) {
                json = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
            }
            ObjModelData data = ObjModelData.parse(json);
            CACHE.put(id, data);
            return data;
        } catch (Exception exception) {
            AbyssalCraft.LOGGER.error("读取 OBJ 模型失败：{}", file, exception);
            CACHE.put(id, ObjModelData.EMPTY);
            return ObjModelData.EMPTY;
        }
    }

    public static void clearCache() {
        CACHE.clear();
    }
}
