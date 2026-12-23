package com.shinoow.abyssalcraft.integration.jei;

import java.util.Locale;
import net.minecraft.resources.ResourceLocation;

/**
 * JEI 配方 uid 的构造工具。
 * <p>
 * 我们把「分类/物品注册名」这种复合字符串当作配方标识（例如 {@code crystallizer/abyssalcraft:coralium_ingot}）。
 * 但 1.21 的 {@link ResourceLocation#fromNamespaceAndPath} 会校验 path，只允许 {@code [a-z0-9/._-]}，
 * 里面的 {@code :} 会直接抛 {@code ResourceLocationException}——JEI 打开分类页时整个客户端就崩了。
 * 所以统一走这里做一次「合法化」：小写，并把非法字符替换成 {@code _}。
 */
public final class JeiUid {

    private JeiUid() {}

    public static ResourceLocation of(String path) {
        return ResourceLocation.fromNamespaceAndPath("abyssalcraft", sanitize(path));
    }

    public static String sanitize(String path) {
        String lower = path.toLowerCase(Locale.ROOT);
        StringBuilder sb = new StringBuilder(lower.length());
        for (int i = 0; i < lower.length(); i++) {
            char c = lower.charAt(i);
            boolean ok = (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')
                    || c == '/' || c == '.' || c == '_' || c == '-';
            sb.append(ok ? c : '_');
        }
        return sb.toString();
    }
}
