package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.api.necronomicon.NecronomiconData;
import com.shinoow.abyssalcraft.api.necronomicon.NecronomiconData.Category;
import com.shinoow.abyssalcraft.api.necronomicon.NecronomiconData.Chapter;
import com.shinoow.abyssalcraft.api.necronomicon.NecronomiconData.Page;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 110 批探针（{@code -Pnecro110probe=true}）：把死灵之书的整棵树按 GUI 的取数路径走一遍。
 * <p>
 * 只做「数据是否齐、取得到、文本解析得出东西」的判定，不涉及绘制：
 * <ul>
 *   <li>每个类目的每个子节点能否解析成 cat/chapter/page/gui；</li>
 *   <li>每章页数、首页页码、页码空洞（会导致翻页空白）；</li>
 *   <li>每页标题/正文的语言键能否解析成非空字符串（服务端 en_us）；</li>
 *   <li>每页图标：贴图路径是否存在（走 classpath 资源）、物品 id 是否注册。</li>
 * </ul>
 * 末尾把每章一行摘要打到日志，便于人眼逐章核对。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID)
public final class Necro110Probe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.necro110probe");

    private static int ok;
    private static int bad;
    private static final List<String> lines = new ArrayList<>();

    private Necro110Probe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED) {
            return;
        }
        dumpIds();
        log("categories=" + NecronomiconData.CATEGORIES.size()
                + " chapters=" + NecronomiconData.CHAPTERS.size()
                + " pages=" + NecronomiconData.PAGES.size()
                + " guis=" + NecronomiconData.GUIS.size());

        // 1. 类目子节点
        for (Category cat : NecronomiconData.CATEGORIES.values()) {
            for (String node : cat.children) {
                int sep = node.indexOf(':');
                if (sep < 0) {
                    fail("cat " + cat.id + " 非法子节点 " + node);
                    continue;
                }
                String kind = node.substring(0, sep);
                String id = node.substring(sep + 1);
                switch (kind) {
                    case "cat" -> check("cat " + cat.id + " -> cat:" + id, NecronomiconData.category(id) != null);
                    case "chapter" -> check("cat " + cat.id + " -> chapter:" + id, NecronomiconData.chapter(id) != null);
                    case "page" -> check("cat " + cat.id + " -> page:" + id, NecronomiconData.PAGES.containsKey(id));
                    case "gui" -> check("cat " + cat.id + " -> gui:" + id, NecronomiconData.GUIS.containsKey(id));
                    default -> fail("cat " + cat.id + " 未知节点类型 " + kind);
                }
            }
        }

        // 2. 章节与页面
        int emptyChapter = 0;
        int gapChapters = 0;
        int blankFirst = 0;
        for (Chapter ch : NecronomiconData.CHAPTERS.values()) {
            if (ch.pages.isEmpty()) {
                emptyChapter++;
                fail("chapter " + ch.id + " 没有任何页面");
                continue;
            }
            int first = ch.pages.firstKey();
            int last = ch.pages.lastKey();
            if (first != 1) {
                blankFirst++;
                fail("chapter " + ch.id + " 首页页码是 " + first + "（turnup 0 会空白）");
            }
            int gaps = 0;
            for (int n = first; n <= last; n++) {
                if (ch.pages.get(n) == null) {
                    gaps++;
                }
            }
            if (gaps > 0) {
                gapChapters++;
            }
            StringBuilder sb = new StringBuilder();
            sb.append(String.format("%-32s pages=%-3d first=%-2d last=%-2d gaps=%-2d turnups=%-2d title=", ch.id,
                    ch.pages.size(), first, last, gaps, ch.turnups()));
            sb.append(shorten(Component.translatable(ch.title).getString(), 28));
            lines.add(sb.toString());
        }

        // 2.5 章节 / 类目 / 专用界面的标题键
        int badTitle = 0;
        List<String[]> titled = new ArrayList<>();
        for (Chapter ch : NecronomiconData.CHAPTERS.values()) {
            titled.add(new String[] {"chapter " + ch.id, ch.title});
        }
        for (Category c : NecronomiconData.CATEGORIES.values()) {
            titled.add(new String[] {"category " + c.id, c.title});
            if (c.info != null) {
                titled.add(new String[] {"category " + c.id + " info", c.info});
            }
        }
        for (var g : NecronomiconData.GUIS.values()) {
            titled.add(new String[] {"gui " + g.id, g.title});
        }
        for (String[] pair : titled) {
            String key = pair[1];
            // 跳过原版键（服务端没有 vanilla 语言表）与字面量
            if (key.startsWith("block.minecraft.") || !key.contains(".")) {
                continue;
            }
            String value = Component.translatable(key).getString();
            if (value.equals(key) || value.isBlank()) {
                badTitle++;
                fail(pair[0] + " 标题键未解析：" + key);
            }
        }

        // 3. 每页标题 / 正文 / 图标
        int emptyText = 0;
        int emptyTitle = 0;
        int badIcon = 0;
        for (var entry : NecronomiconData.PAGES.entrySet()) {
            String pKey = entry.getKey();
            Page p = entry.getValue();
            String title = Component.translatable(p.title).getString();
            if (title.startsWith("necronomicon.") || title.isBlank()) {
                emptyTitle++;
                fail("page " + pKey + " 标题键未解析：" + p.title);
            }
            String text = Component.translatable(p.text).getString();
            if (text.startsWith("necronomicon.") || text.isBlank()) {
                emptyText++;
                fail("page " + pKey + " 正文键未解析：" + p.text);
            }
            if (p.icon != null) {
                switch (p.icon.kind()) {
                    case 1 -> {
                        String path = "assets/abyssalcraft/textures/gui/necronomicon/" + p.icon.path() + ".png";
                        boolean exists = Necro110Probe.class.getClassLoader().getResource(path) != null;
                        if (!exists) {
                            badIcon++;
                            fail("page " + pKey + " 缺贴图 " + path);
                        }
                    }
                    case 2 -> {
                        if (!resolves(p.icon.path())) {
                            badIcon++;
                            fail("page " + pKey + " 物品图标未注册 " + p.icon.path() + " → " + suggest(p.icon.path()));
                        }
                    }
                    case 3 -> {
                        for (String cell : p.icon.grid()) {
                            if (cell == null) {
                                continue;
                            }
                            if (!resolves(cell)) {
                                badIcon++;
                                fail("page " + pKey + " 合成格物品未注册 " + cell + " → " + suggest(cell));
                            }
                        }
                        if (p.icon.output() != null && !resolves(p.icon.output())) {
                            badIcon++;
                            fail("page " + pKey + " 合成产物未注册 " + p.icon.output() + " → " + suggest(p.icon.output()));
                        }
                    }
                    default -> {
                    }
                }
            }
        }

        log("chapters_without_pages=" + emptyChapter + " chapters_first_page_not_1=" + blankFirst
                + " chapters_with_gaps=" + gapChapters + " pages_title_unresolved=" + emptyTitle
                + " pages_text_unresolved=" + emptyText + " other_title_unresolved=" + badTitle
                + " bad_icons=" + badIcon);

        log("---- 逐章摘要 ----");
        for (String line : lines) {
            log(line);
        }
        log("===== checked=" + ok + " diff=" + bad + " =====");
    }

    /** 图标最终要落到物品上（方块图标也走 BlockItem），走数据表的同一套别名。 */
    private static boolean resolves(String id) {
        if (id == null) {
            return false;
        }
        var rl = net.minecraft.resources.ResourceLocation.tryParse(NecronomiconData.fixId(id));
        return rl != null && net.minecraft.core.registries.BuiltInRegistries.ITEM.containsKey(rl);
    }

    /** 给未注册的 id 找三个最像的已注册 id，便于人工定别名。 */
    private static String suggest(String id) {
        String bare = id.contains(":") ? id.substring(id.indexOf(':') + 1) : id;
        java.util.List<String> tokens = new ArrayList<>(java.util.List.of(bare.split("_")));
        tokens.removeIf(String::isEmpty);
        record Hit(String id, double score) {}
        java.util.List<Hit> hits = new ArrayList<>();
        for (var key : net.minecraft.core.registries.BuiltInRegistries.ITEM.keySet()) {
            if (!key.getNamespace().equals(AbyssalCraft.MOD_ID)) {
                continue;
            }
            java.util.List<String> other = new ArrayList<>(java.util.List.of(key.getPath().split("_")));
            other.removeIf(String::isEmpty);
            java.util.Set<String> inter = new java.util.HashSet<>(tokens);
            inter.retainAll(other);
            java.util.Set<String> union = new java.util.LinkedHashSet<>(tokens);
            union.addAll(other);
            double score = union.isEmpty() ? 0 : (double) inter.size() / union.size();
            if (score >= 0.34) {
                hits.add(new Hit(key.getPath(), score));
            }
        }
        hits.sort((a, b) -> Double.compare(b.score(), a.score()));
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(3, hits.size()); i++) {
            if (i > 0) {
                sb.append(" | ");
            }
            sb.append(hits.get(i).id());
        }
        return sb.isEmpty() ? "无候选" : sb.toString();
    }

    private static void dumpIds() {
        StringBuilder sb = new StringBuilder();
        for (var key : net.minecraft.core.registries.BuiltInRegistries.ITEM.keySet()) {
            if (key.getNamespace().equals(AbyssalCraft.MOD_ID)) {
                sb.append("item\t").append(key).append('\n');
            }
        }
        for (var key : net.minecraft.core.registries.BuiltInRegistries.BLOCK.keySet()) {
            if (key.getNamespace().equals(AbyssalCraft.MOD_ID)) {
                sb.append("block\t").append(key).append('\n');
            }
        }
        try {
            java.nio.file.Files.writeString(
                    java.nio.file.Path.of("E:/deepseek-workspace/doubao/abyssalcraft-1.21.1/build/reg_ids.txt"),
                    sb.toString());
        } catch (Exception e) {
            log("dumpIds 失败：" + e);
        }
    }

    private static String shorten(String s, int max) {
        s = s.replace('\n', ' ');
        return s.length() <= max ? s : s.substring(0, max) + "…";
    }

    private static void check(String label, boolean okFlag) {
        if (okFlag) {
            ok++;
        } else {
            fail(label);
        }
    }

    private static void fail(String label) {
        bad++;
        log("[DIFF] " + label);
    }

    private static void log(String message) {
        AbyssalCraft.LOGGER.info("[T110] {}", message);
    }
}
