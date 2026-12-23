package com.shinoow.abyssalcraft.client.render;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/**
 * 发光眼层用的渲染类型。
 * <p>
 * <b>不要用 {@code RenderType.eyes()}</b>：NeoForge 1.21.1 上它走的是
 * {@code rendertype_entity_translucent_emissive} 着色器，该着色器要第二张采样器（Sampler2），
 * 只绑一张眼睛贴图时采样器落空、默认吃白色——结果整只模型被刷成纯白（日志里会看到
 * {@code Shader ... could not find sampler named Sampler2}）。这正是「很多实体白模」的元凶：
 * 所有带眼睛层的实体都被这层白色盖住，只露出眼睛位置的颜色。
 * <p>
 * 改用半透明混合 + 全亮光照：眼睛贴图透明的地方什么都不画，不透明的地方按原色自发光。
 */
public final class EyesRenderTypes {

    /** 全亮光照包（blockLight 15 + skyLight 15）。注意是 0xF000F0，不是 0xF00000。 */
    public static final int FULL_BRIGHT = 0xF000F0;

    private EyesRenderTypes() {}

    public static RenderType eyes(ResourceLocation texture) {
        return RenderType.entityTranslucent(texture);
    }
}
