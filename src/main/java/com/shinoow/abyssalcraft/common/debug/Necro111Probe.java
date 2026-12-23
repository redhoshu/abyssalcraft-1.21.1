package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.api.necronomicon.NecronomiconData;
import com.shinoow.abyssalcraft.api.necronomicon.NecronomiconData.Chapter;
import com.shinoow.abyssalcraft.api.necronomicon.NecronomiconData.Gui;
import com.shinoow.abyssalcraft.api.necronomicon.NecronomiconData.Icon;
import com.shinoow.abyssalcraft.api.necronomicon.NecronomiconData.Page;
import com.shinoow.abyssalcraft.api.recipe.AnvilForgingRecipes;
import com.shinoow.abyssalcraft.api.recipe.AnvilForgingType;
import com.shinoow.abyssalcraft.api.recipe.MachineRecipeTable;
import com.shinoow.abyssalcraft.api.recipe.MachineRecipes;
import com.shinoow.abyssalcraft.api.ritual.NecronomiconRitual;
import com.shinoow.abyssalcraft.api.ritual.RitualRegistry;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 111 批探针（{@code -Pnecro111probe=true}）：死灵之书「逐页 + 逐界面」渲染取数体检。
 * <p>
 * 与 110 批的区别：110 只验证「数据在不在」，本探针按 {@code NecronomiconScreen} 的**绘制路径**取数，验证
 * <ul>
 *   <li>每个非章节界面（仪式 / 嬗变 / 结晶 / 物质化 / 铁砧 / 幻符 / 法术）的行数是否 &gt; 0（空表 = 整页空白）；</li>
 *   <li>每一页的图标是「贴图」还是「物品/合成格」，物品 id 是否真能取到 ItemStack，贴图是否真能读到，
 *       并打印贴图真实像素尺寸（用于确认 1024x1024 插图按整图铺放，而不是按 256 采样只取左上角）；</li>
 *   <li>每一页正文的字符数、按 107 像素宽折行后的行数、起始 y 与结束 y（是否溢出书页下沿）；</li>
 *   <li>单独挂页（page:xxx）是否有标题。</li>
 * </ul>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID)
public final class Necro111Probe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.necro111probe");

    private static int ok;
    private static int bad;
    private static final List<String> lines = new ArrayList<>();
    private static final Map<String, Integer> texSizes = new LinkedHashMap<>();

    private Necro111Probe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED) {
            return;
        }

        // ---------- 1. 非章节界面 ----------
        for (Gui gui : NecronomiconData.GUIS.values()) {
            int rows;
            String what;
            switch (gui.kind) {
                case 1 -> {
                    rows = com.shinoow.abyssalcraft.common.spell.SpellKind.values().length;
                    what = "spellbook";
                }
                case 2 -> {
                    rows = rituals(gui.book).size();
                    what = "rituals(book=" + gui.book + ")";
                }
                case 3 -> {
                    rows = (int) AnvilForgingRecipes.instance().getRecipes().stream()
                            .filter(r -> r.getType() == AnvilForgingType.DEFAULT).count();
                    what = "anvil";
                }
                case 7 -> {
                    rows = (int) AnvilForgingRecipes.instance().getRecipes().stream()
                            .filter(r -> r.getType() == AnvilForgingType.RITUAL_CHARM).count();
                    what = "ritualcharms";
                }
                case 4 -> {
                    rows = MachineRecipes.TRANSMUTES.size();
                    what = "transmutator";
                }
                case 5 -> {
                    rows = MachineRecipes.CRYSTALS.size();
                    what = "crystallizer";
                }
                case 6 -> {
                    rows = MachineRecipeTable.materials().size();
                    what = "materializer";
                }
                default -> {
                    rows = -1;
                    what = "other";
                }
            }
            int per = gui.kind == 6 ? 6 : 12;
            int pages = rows <= 0 ? 0 : (rows + per - 1) / per;
            check(rows > 0, "gui " + gui.id + " 行数 " + rows + "（" + what + "）");
            log("gui=" + gui.id + " kind=" + gui.kind + " book=" + gui.book
                    + " rows=" + rows + " pages=" + pages + " title=" + title(gui.title));
        }

        log("rituals total=" + RitualRegistry.instance().getAll().size()
                + " per-book=" + 0 + ":" + rituals(0).size() + " " + 1 + ":" + rituals(1).size()
                + " " + 2 + ":" + rituals(2).size() + " " + 3 + ":" + rituals(3).size()
                + " " + 4 + ":" + rituals(4).size());

        // ---------- 2. 逐页 ----------
        int kindNone = 0, kindTex = 0, kindItem = 0, kindGrid = 0, overflow = 0, emptyText = 0;
        for (var entry : NecronomiconData.PAGES.entrySet()) {
            String key = entry.getKey();
            Page p = entry.getValue();
            Icon icon = p.icon;
            int kind = icon == null ? 0 : icon.kind();
            int textY = switch (kind) {
                case 1 -> 100;
                case 2 -> 50;
                case 3 -> 100;
                default -> 28;
            };
            switch (kind) {
                case 0 -> kindNone++;
                case 1 -> kindTex++;
                case 2 -> kindItem++;
                case 3 -> kindGrid++;
                default -> {
                }
            }

            // 图标
            String iconInfo = "-";
            if (kind == 1) {
                String path = "assets/abyssalcraft/textures/gui/necronomicon/" + icon.path() + ".png";
                int[] size = pngSize("/" + path);
                if (size == null) {
                    fail("页 " + key + " 贴图读不到 " + path);
                } else {
                    iconInfo = icon.path() + ".png " + size[0] + "x" + size[1];
                    texSizes.merge(size[0] + "x" + size[1], 1, Integer::sum);
                }
            } else if (kind == 2) {
                iconInfo = icon.path();
                check(itemExists(icon.path()), "页 " + key + " 物品图标 " + icon.path());
            } else if (kind == 3) {
                String out = icon.output();
                check(itemExists(out), "页 " + key + " 合成产物 " + out);
                List<String> grid = icon.grid();
                for (int i = 0; i < 9 && i < grid.size(); i++) {
                    String cell = grid.get(i);
                    if (cell == null) {
                        continue;
                    }
                    check(itemExists(cell), "页 " + key + " 合成格[" + i + "] " + cell);
                }
                iconInfo = "grid->" + out;
            }

            // 正文
            String body = Component.translatable(p.text).getString();
            int chars = body.length();
            if (chars == 0) {
                emptyText++;
            }
            int perLine = Math.max(1, 107 / 9); // 中文等宽 9px 的保守估计
            int rowsText = Math.max(1, (chars + perLine - 1) / perLine);
            int endY = textY + rowsText * 9;
            if (endY > 192) {
                overflow++;
            }
            log("page=" + key + " num=" + p.num + " book=" + p.book + " kind=" + kind
                    + " icon=" + iconInfo + " chars=" + chars + " lines=" + rowsText
                    + " textY=" + textY + " endY=" + endY + " title=" + title(p.title));
        }

        log("页型统计 无图标=" + kindNone + " 贴图=" + kindTex + " 物品=" + kindItem + " 合成格=" + kindGrid);
        log("贴图尺寸分布 " + texSizes);
        log("正文溢出书页下沿(y>192)的页数=" + overflow + "（原作不裁切，溢出即原作行为）");
        log("正文为空的页=" + emptyText);

        // ---------- 3. 单独挂页 ----------
        for (var entry : NecronomiconData.PAGES.entrySet()) {
            Page p = entry.getValue();
            if (!attachedToChapter(entry.getKey())) {
                log("loose page=" + entry.getKey() + " title=" + title(p.title) + " chars="
                        + Component.translatable(p.text).getString().length());
            }
        }

        // ---------- 4. 章节翻页可达成 ----------
        for (Chapter c : NecronomiconData.CHAPTERS.values()) {
            int turnups = c.turnups();
            int last = c.pages.isEmpty() ? 0 : c.pages.lastKey();
            int reachable = Math.min(last, turnups * 2);
            check(reachable >= last, "章节 " + c.id + " 翻页覆盖 " + reachable + "/" + last);
        }

        log("RESULT ok=" + ok + " bad=" + bad);
        AbyssalCraft.LOGGER.info("[Necro111] 逐页体检完成 ok={} bad={}", ok, bad);
        for (String line : lines) {
            AbyssalCraft.LOGGER.info("[Necro111] {}", line);
        }
    }

    private static List<NecronomiconRitual> rituals(int book) {
        List<NecronomiconRitual> out = new ArrayList<>();
        for (NecronomiconRitual r : RitualRegistry.instance().getAll()) {
            if (r.getBookType() == book) {
                out.add(r);
            }
        }
        return out;
    }

    private static boolean attachedToChapter(String pageKey) {
        Page target = NecronomiconData.PAGES.get(pageKey);
        if (target == null) {
            return false;
        }
        for (Chapter c : NecronomiconData.CHAPTERS.values()) {
            for (Page p : c.pages.values()) {
                if (p == target) {
                    return true;
                }
            }
        }
        return false;
    }

    private static String title(String key) {
        return Component.translatable(key).getString();
    }

    private static boolean itemExists(String id) {
        if (id == null) {
            return false;
        }
        ResourceLocation rl = ResourceLocation.tryParse(NecronomiconData.fixId(id));
        return rl != null && BuiltInRegistries.ITEM.getOptional(rl).isPresent();
    }

    /** 读 PNG 头拿真实像素尺寸。 */
    private static int[] pngSize(String classpath) {
        try (InputStream in = Necro111Probe.class.getResourceAsStream(classpath)) {
            if (in == null) {
                return null;
            }
            byte[] head = in.readNBytes(24);
            if (head.length < 24 || (head[0] & 0xFF) != 0x89 || head[1] != 'P') {
                return null;
            }
            int w = ((head[16] & 0xFF) << 24) | ((head[17] & 0xFF) << 16) | ((head[18] & 0xFF) << 8) | (head[19] & 0xFF);
            int h = ((head[20] & 0xFF) << 24) | ((head[21] & 0xFF) << 16) | ((head[22] & 0xFF) << 8) | (head[23] & 0xFF);
            return w > 0 && h > 0 ? new int[]{w, h} : null;
        } catch (Exception e) {
            return null;
        }
    }

    private static void check(boolean cond, String what) {
        if (cond) {
            ok++;
        } else {
            fail(what);
        }
    }

    private static void fail(String what) {
        bad++;
        lines.add("FAIL " + what);
    }

    private static void log(String s) {
        lines.add(s);
    }
}
