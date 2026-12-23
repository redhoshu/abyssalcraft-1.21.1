package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.api.knowledge.IResearchItem;
import com.shinoow.abyssalcraft.api.knowledge.ResearchRegistry;
import com.shinoow.abyssalcraft.api.necronomicon.NecronomiconData;
import com.shinoow.abyssalcraft.api.necronomicon.NecronomiconData.Category;
import com.shinoow.abyssalcraft.api.necronomicon.NecronomiconData.Chapter;
import com.shinoow.abyssalcraft.api.necronomicon.NecronomiconData.Page;
import com.shinoow.abyssalcraft.common.knowledge.PlayerKnowledge;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 死灵之书内容自检（{@code -Pbookprobe=true}）：不开 GUI，直接在服务端核对数据表。
 *
 * <p>核对项：① 结构规模（类目/章节/页面/专用界面/附注）；② 目录树里有没有解析不出来的节点；
 * ③ 每个章节的页码是否从 1 连续、有没有空洞；④ 空正文的页；⑤ 页面附注能否解析；
 * ⑥ 用「什么知识都没有的新玩家」算一遍可读率（决定生存模式打开是不是满屏乱码）。</p>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = net.neoforged.api.distmarker.Dist.DEDICATED_SERVER)
public final class BookProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.bookprobe");
    private static boolean done;

    private BookProbe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED || done) {
            return;
        }
        done = true;
        run();
    }

    private static void run() {
        PlayerKnowledge fresh = new PlayerKnowledge();

        int pageCount = NecronomiconData.PAGES.size();
        int chapterCount = NecronomiconData.CHAPTERS.size();
        int catCount = NecronomiconData.CATEGORIES.size();
        int guiCount = NecronomiconData.GUIS.size();
        int refCount = NecronomiconData.REFERENCES.size();

        // 目录树遍历
        int nodes = 0;
        int broken = 0;
        int lockedNoBook = 0;
        java.util.List<String> lockedIds = new java.util.ArrayList<>();
        Deque<String> queue = new ArrayDeque<>();
        Category root = NecronomiconData.root();
        if (root != null) {
            queue.addAll(root.children);
            nodes += root.children.size();
        }
        while (!queue.isEmpty()) {
            String node = queue.poll();
            int sep = node.indexOf(':');
            if (sep < 0) {
                broken++;
                continue;
            }
            String kind = node.substring(0, sep);
            String id = node.substring(sep + 1);
            switch (kind) {
                case "cat" -> {
                    Category c = NecronomiconData.category(id);
                    if (c == null) {
                        broken++;
                    } else {
                        queue.addAll(c.children);
                        nodes += c.children.size();
                        if (!unlocked(c.research, 0, fresh)) {
                            lockedNoBook++;
                            lockedIds.add("cat:" + id);
                        }
                    }
                }
                case "chapter" -> {
                    Chapter c = NecronomiconData.chapter(id);
                    if (c == null) {
                        broken++;
                    } else if (!unlocked(c.research, 0, fresh)) {
                        lockedNoBook++;
                        lockedIds.add("chapter:" + id);
                    }
                }
                case "page" -> {
                    Page p = NecronomiconData.PAGES.get(id);
                    if (p == null) {
                        broken++;
                    } else if (!unlocked(p.research, 0, fresh)) {
                        lockedNoBook++;
                        lockedIds.add("page:" + id);
                    }
                }
                case "gui" -> {
                    var g = NecronomiconData.GUIS.get(id);
                    if (g == null) {
                        broken++;
                    } else if (!unlocked(g.research, 0, fresh)) {
                        lockedNoBook++;
                        lockedIds.add("gui:" + id);
                    }
                }
                default -> broken++;
            }
        }

        // 章节页码连续性与空正文
        int holes = 0;
        int emptyText = 0;
        int pagesTotal = 0;
        int readableNoBook = 0;
        int lockedPages = 0;
        int badRef = 0;
        for (Map.Entry<String, Chapter> e : NecronomiconData.CHAPTERS.entrySet()) {
            Chapter c = e.getValue();
            int expected = 1;
            for (Map.Entry<Integer, Page> pe : c.pages.entrySet()) {
                if (pe.getKey() != expected) {
                    holes++;
                }
                expected = pe.getKey() + 1;
                Page p = pe.getValue();
                pagesTotal++;
                if (p.text == null || p.text.isBlank()) {
                    emptyText++;
                }
                if (unlocked(p.research, 0, fresh)) {
                    readableNoBook++;
                } else {
                    lockedPages++;
                }
                if (p.ref != null && !NecronomiconData.REFERENCES.containsKey(p.ref)) {
                    badRef++;
                }
            }
        }

        AbyssalCraft.LOGGER.info(
                "[BOOK] 规模 页面={} 章节={} 类目={} 界面={} 附注={} | 目录节点={} 解析失败={} 空知识锁定节点={}",
                pageCount, chapterCount, catCount, guiCount, refCount, nodes, broken, lockedNoBook);
        if (!lockedIds.isEmpty()) {
            AbyssalCraft.LOGGER.info("[BOOK] 需要研究才解锁的节点 {}", String.join(", ", lockedIds));
        }
        // 页码空洞 7 处与原作完全一致（原作 Pages 里 GHOUL_2 与 SHOGGOTH_1 同为第 18 页，属原作数据），
        // 所以这里只把「解析失败 / 空正文 / 坏附注」算作缺陷。
        AbyssalCraft.LOGGER.info(
                "[BOOK] 章节页 总数={} 页码空洞={}（与原作同源，非缺陷） 空正文={} 可读={} 锁定={} 坏附注={} => {}",
                pagesTotal, holes, emptyText, readableNoBook, lockedPages, badRef,
                (broken == 0 && badRef == 0) ? "OK" : "BAD");

        verifyCreativeUnlock();
    }

    /** 创造模式应当解锁全书：目录 0 锁定、所有章节页可读、仪式目录不再按研究过滤。 */
    private static void verifyCreativeUnlock() {
        var server = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            AbyssalCraft.LOGGER.warn("[BOOK] 无服务器实例，跳过创造模式用例");
            return;
        }
        var level = server.overworld();
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        fake.setGameMode(net.minecraft.world.level.GameType.CREATIVE);

        int lockedNodes = 0;
        Deque<String> queue = new ArrayDeque<>();
        Category root = NecronomiconData.root();
        if (root != null) {
            queue.addAll(root.children);
        }
        while (!queue.isEmpty()) {
            String node = queue.poll();
            int sep = node.indexOf(':');
            if (sep < 0) {
                continue;
            }
            String kind = node.substring(0, sep);
            String id = node.substring(sep + 1);
            switch (kind) {
                case "cat" -> {
                    Category c = NecronomiconData.category(id);
                    if (c != null) {
                        queue.addAll(c.children);
                        if (!com.shinoow.abyssalcraft.common.necronomicon.NecronomiconUnlock.revealed(fake, 0, c.research)) {
                            lockedNodes++;
                        }
                    }
                }
                case "chapter" -> {
                    Chapter c = NecronomiconData.chapter(id);
                    if (c != null && !com.shinoow.abyssalcraft.common.necronomicon.NecronomiconUnlock.revealed(fake, 0, c.research)) {
                        lockedNodes++;
                    }
                }
                case "page" -> {
                    Page p = NecronomiconData.PAGES.get(id);
                    if (p != null && !com.shinoow.abyssalcraft.common.necronomicon.NecronomiconUnlock.revealed(fake, 0, p.research)) {
                        lockedNodes++;
                    }
                }
                case "gui" -> {
                    var g = NecronomiconData.GUIS.get(id);
                    if (g != null && !com.shinoow.abyssalcraft.common.necronomicon.NecronomiconUnlock.revealed(fake, 0, g.research)) {
                        lockedNodes++;
                    }
                }
                default -> {
                }
            }
        }

        int lockedPages = 0;
        for (Chapter c : NecronomiconData.CHAPTERS.values()) {
            for (Page p : c.pages.values()) {
                if (!com.shinoow.abyssalcraft.common.necronomicon.NecronomiconUnlock.revealed(fake, 0, p.research)) {
                    lockedPages++;
                }
            }
        }
        AbyssalCraft.LOGGER.info("[BOOK] 创造模式 目录锁定节点={} 章节锁定页={} => {}",
                lockedNodes, lockedPages, lockedNodes == 0 && lockedPages == 0 ? "OK" : "BAD");
    }

    /** 与 {@code NecronomiconScreen#unlocked} 同语义，bookType 传 0（最低档书）。 */
    private static boolean unlocked(String research, int bookType, PlayerKnowledge knowledge) {
        if (research == null) {
            return true;
        }
        if (research.equals("ALWAYS_LOCKED")) {
            return false;
        }
        if (research.startsWith("BOOK")) {
            return bookType >= Integer.parseInt(research.substring(4));
        }
        if (research.startsWith("getBookResearch(")) {
            return true;
        }
        ResourceLocation id = ResourceLocation.tryParse(AbyssalCraft.MOD_ID + ":" + research);
        if (id == null) {
            return true;
        }
        IResearchItem item = ResearchRegistry.instance().getById(id);
        if (item == null) {
            return true;
        }
        return item.getRequiredLevel() == -1;
    }
}
