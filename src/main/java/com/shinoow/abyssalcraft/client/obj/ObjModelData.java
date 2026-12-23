package com.shinoow.abyssalcraft.client.obj;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;

/**
 * 由 {@code objmodels/*.json} 解析出来的原始四边形模型。
 * <p>
 * 与方块 JSON 模型的区别：这里保留任意朝向的四边形，可以精确还原 OBJ 里的倾斜部件。
 */
public record ObjModelData(ResourceLocation texture, List<Quad> quads) {

    public static final ObjModelData EMPTY = new ObjModelData(
            ResourceLocation.withDefaultNamespace("missingno"), List.of());

    /** 一个四边形：4 个顶点 + 4 组 UV + 面法线。 */
    public record Quad(float[][] pos, float[][] uv, float[] normal) {}

    public static ObjModelData parse(JsonObject json) {
        ResourceLocation texture = ResourceLocation.parse(json.get("texture").getAsString());
        JsonArray array = json.getAsJsonArray("quads");
        List<Quad> quads = new ArrayList<>(array.size());
        for (int i = 0; i < array.size(); i++) {
            JsonObject quad = array.get(i).getAsJsonObject();
            JsonArray vs = quad.getAsJsonArray("v");
            JsonArray uvs = quad.getAsJsonArray("uv");
            float[][] pos = new float[4][3];
            float[][] tex = new float[4][2];
            for (int j = 0; j < 4; j++) {
                JsonArray p = vs.get(j).getAsJsonArray();
                pos[j] = new float[]{p.get(0).getAsFloat(), p.get(1).getAsFloat(), p.get(2).getAsFloat()};
                JsonArray t = uvs.get(j).getAsJsonArray();
                tex[j] = new float[]{t.get(0).getAsFloat(), t.get(1).getAsFloat()};
            }
            quads.add(new Quad(pos, tex, normalOf(pos)));
        }
        return new ObjModelData(texture, List.copyOf(quads));
    }

    private static float[] normalOf(float[][] p) {
        float ax = p[1][0] - p[0][0];
        float ay = p[1][1] - p[0][1];
        float az = p[1][2] - p[0][2];
        float bx = p[2][0] - p[0][0];
        float by = p[2][1] - p[0][1];
        float bz = p[2][2] - p[0][2];
        float nx = ay * bz - az * by;
        float ny = az * bx - ax * bz;
        float nz = ax * by - ay * bx;
        float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (len < 1.0E-6F) {
            return new float[]{0.0F, 1.0F, 0.0F};
        }
        return new float[]{nx / len, ny / len, nz / len};
    }
}
