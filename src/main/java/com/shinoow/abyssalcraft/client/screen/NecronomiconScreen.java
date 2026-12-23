package com.shinoow.abyssalcraft.client.screen;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.api.knowledge.IResearchItem;
import com.shinoow.abyssalcraft.api.knowledge.ResearchRegistry;
import com.shinoow.abyssalcraft.api.necronomicon.NecronomiconData;
import com.shinoow.abyssalcraft.api.necronomicon.NecronomiconData.Category;
import com.shinoow.abyssalcraft.api.necronomicon.NecronomiconData.Chapter;
import com.shinoow.abyssalcraft.api.necronomicon.NecronomiconData.Gui;
import com.shinoow.abyssalcraft.api.necronomicon.NecronomiconData.Icon;
import com.shinoow.abyssalcraft.api.necronomicon.NecronomiconData.Page;
import com.shinoow.abyssalcraft.api.ritual.NecronomiconRitual;
import com.shinoow.abyssalcraft.api.ritual.Offering;
import com.shinoow.abyssalcraft.api.ritual.RitualRegistry;
import com.shinoow.abyssalcraft.common.item.NecronomiconItem;
import com.shinoow.abyssalcraft.common.knowledge.PlayerKnowledge;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * 死灵之书界面，1:1 对齐 1.12.2 的 {@code GuiNecronomicon} 系列：
 * <ul>
 *   <li>书体 255×192，绘制在 {@code x = (width-255)/2}、{@code y = 2}，五档书各一张封面。</li>
 *   <li>左页正文 x = k+17、右页 x = k+137，行宽 107；标题红字 0xC40000 在 y = 18；正文自 y = 28 起，
 *       有物品图标时下移 50、有整页插画或合成格时下移 100。</li>
 *   <li>整页插画铺在 k+0 / k+123；物品图标先画 {@code item.png} 框，物品摆在 (k+60/183, 30)；
 *       合成格先画 {@code crafting.png}，材料落在 (k+24+21i, 33/54/75)，成品在 (k+93, 54)。</li>
 *   <li>页码 y = 165、x = 页起点 + 50；翻页指示 {@code necronomicon.turnupindicator} 在右上角。</li>
 *   <li>目录行 110×16，(k+14, 26+17n)，第 8 项起换到 (k+132, 26+17(n-7))，图标 16×16、文字偏移 +17/+3。</li>
 *   <li>按钮全部取自 {@code necronomicon.png} 下缘：下一页 (0,192) 23×13、上一页 (0,205)、
 *       长翻页 (46,192)/(46,205) 30×13、主页 (106,192) 18×10、附注 (110,206) 10×10。</li>
 * </ul>
 * 内容全部来自 {@link NecronomiconData}（由原作数据表机械搬运生成）。
 */
public class NecronomiconScreen extends Screen {

    private static final String NS = AbyssalCraft.MOD_ID;
    private static final ResourceLocation BUTTONS = tex("gui/necronomicon.png");
    private static final ResourceLocation FRAME_ITEM = tex("gui/necronomicon/item.png");
    private static final ResourceLocation FRAME_CRAFTING = tex("gui/necronomicon/crafting.png");
    private static final ResourceLocation MISSING = tex("gui/necronomicon/missing.png");
    private static final ResourceLocation RITUAL_CIRCLE = tex("gui/necronomicon/ritual.png");

    private static final int BOOK_W = 255;
    private static final int BOOK_H = 192;
    private static final int TOP = 2;
    private static final int LINE = 17;
    private static final int TITLE_COLOR = 0xFFC40000;
    private static final int TEXT_COLOR = 0xFF000000;
    private static final int HOVER = 0x1A000000;

    private static final String[] BOOK_TEXTURES = {
            "necronomicon", "necronomicon_cor", "necronomicon_dre", "necronomicon_omt", "abyssalnomicon"
    };

    /** 按钮图元：{u, v, w, h}，x 方向的 +宽 就是悬停态。 */
    private static final int[][] BTN_NEXT = {{0, 192, 23, 13}, {46, 192, 30, 13}};
    private static final int[][] BTN_PREV = {{0, 205, 23, 13}, {46, 205, 30, 13}};

    private static final Map<String, ItemStack> STACK_CACHE = new HashMap<>();

    private int left;
    private int bookType;

    /**
     * 未解锁页的「阿克罗语」乱码池（原作 {@code GuiNecronomicon} 的 unknown50_1 / unknown50_2 /
     * unknown95 / unknownFull，各由 {@code NecronomiconText.getRandomAklo(0|1|2)} 随机挑一段，
     * 打开书时定下来，整个界面期间不变）。
     */
    /**
     * 原作 {@code AbyssalCraftAPI#getAkloFont}：未解锁内容用阿克罗字形渲染
     * （{@code assets/abyssalcraft/font/aklo.json} → {@code textures/font/aklo.png}）。
     */
    private static final net.minecraft.resources.ResourceLocation AKLO_FONT =
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("abyssalcraft", "aklo");

    private String akloImage;
    private String akloImage2;
    private String akloItem;
    private String akloFull;

    private String catId = "root";
    private String chapterKey;
    private String pageKey;
    private String guiId;
    private int turnup;
    private int ritualPage;
    private int spellPage;

    private final Deque<Snapshot> history = new ArrayDeque<>();

    private record Snapshot(String cat, String chapter, String page, String gui, int turnup, int ritual, int spell) {}

    public NecronomiconScreen() {
        super(Component.translatable("necronomicon.huh"));
    }

    private static ResourceLocation tex(String path) {
        return ResourceLocation.fromNamespaceAndPath(NS, "textures/" + path);
    }

    /** 贴图真实像素尺寸缓存（直读 PNG 头，尊重资源包覆盖）。 */
    private static final Map<ResourceLocation, int[]> TEX_SIZE = new HashMap<>();

    private static int[] textureSize(ResourceLocation loc) {
        return TEX_SIZE.computeIfAbsent(loc, l -> {
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
            if (mc != null) {
                try {
                    var res = mc.getResourceManager().getResource(l);
                    if (res.isPresent()) {
                        try (var in = res.get().open()) {
                            byte[] head = in.readNBytes(24);
                            if (head.length >= 24 && (head[0] & 0xFF) == 0x89 && head[1] == 'P') {
                                int w = ((head[16] & 0xFF) << 24) | ((head[17] & 0xFF) << 16)
                                        | ((head[18] & 0xFF) << 8) | (head[19] & 0xFF);
                                int h = ((head[20] & 0xFF) << 24) | ((head[21] & 0xFF) << 16)
                                        | ((head[22] & 0xFF) << 8) | (head[23] & 0xFF);
                                if (w > 0 && h > 0) {
                                    return new int[]{w, h};
                                }
                            }
                        }
                    }
                } catch (Exception ignored) {
                }
            }
            return new int[]{256, 256};
        });
    }

    /**
     * 把整张贴图缩放进 {@code 256 x 256} 的方框，对齐 1.12 的
     * {@code drawTexturedModalRect(k + offset, 2, 0, 0, 256, 256)}（该 API 以 256 为纹理基准，等于整图铺满）。
     */
    private static void drawWholeTexture(GuiGraphics graphics, ResourceLocation loc, int x, int y) {
        int[] size = textureSize(loc);
        graphics.blit(loc, x, y, 256, 256, 0.0F, 0.0F, size[0], size[1], size[0], size[1]);
    }

    @Override
    protected void init() {
        this.left = (this.width - BOOK_W) / 2;
        this.bookType = resolveBookType();
        this.history.clear();
        this.akloImage = pickAklo("image");
        this.akloImage2 = pickAklo("image");
        this.akloItem = pickAklo("item");
        this.akloFull = pickAklo("full");
    }

    /** 从 27 段原作的阿克罗语里随机挑一段（键 {@code necronomicon.aklo.<pool>.<1-9>}）。 */
    private static String pickAklo(String pool) {
        return "necronomicon.aklo." + pool + "." + (1 + java.util.concurrent.ThreadLocalRandom.current().nextInt(9));
    }

    private int resolveBookType() {
        if (this.minecraft == null || this.minecraft.player == null) {
            return 0;
        }
        Player player = this.minecraft.player;
        for (ItemStack stack : List.of(player.getMainHandItem(), player.getOffhandItem())) {
            if (stack.getItem() instanceof NecronomiconItem book) {
                return book.getBookType();
            }
        }
        return 0;
    }

    private ResourceLocation bookTexture() {
        return tex("gui/" + BOOK_TEXTURES[Math.max(0, Math.min(4, bookType))] + ".png");
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // ------------------------------------------------------------------ 状态

    private void remember() {
        history.push(new Snapshot(catId, chapterKey, pageKey, guiId, turnup, ritualPage, spellPage));
        if (history.size() > 32) {
            history.removeLast();
        }
    }

    private void restore(Snapshot s) {
        catId = s.cat();
        chapterKey = s.chapter();
        pageKey = s.page();
        guiId = s.gui();
        turnup = s.turnup();
        ritualPage = s.ritual();
        spellPage = s.spell();
    }

    private void openCategory(String id) {
        remember();
        catId = id;
        chapterKey = null;
        pageKey = null;
        guiId = null;
        turnup = 0;
    }

    private void openChapter(String key) {
        remember();
        chapterKey = key;
        pageKey = null;
        guiId = null;
        turnup = 0;
    }

    private void openChapterAt(String key, int pageNum) {
        openChapter(key);
        turnup = Math.max(0, (pageNum - 1) / 2);
    }

    private void openPage(String key) {
        remember();
        pageKey = key;
        chapterKey = null;
        guiId = null;
        turnup = 0;
    }

    private void openGui(Gui gui) {
        switch (gui.kind) {
            case 1 -> {
                remember();
                guiId = "spells";
                chapterKey = null;
                pageKey = null;
            }
            case 2 -> {
                remember();
                guiId = "rituals:" + gui.id;
                chapterKey = null;
                pageKey = null;
                ritualPage = 0;
            }
            case 0 -> openCategory("structures");
            case 3 -> {
                remember();
                guiId = "anvil";
                chapterKey = null;
                pageKey = null;
                turnup = 0;
            }
            case 7 -> {
                remember();
                guiId = "charms";
                chapterKey = null;
                pageKey = null;
                turnup = 0;
            }
            case 4, 5, 6 -> {
                remember();
                guiId = "machine:" + gui.id;
                chapterKey = null;
                pageKey = null;
                turnup = 0;
            }
            default -> openChapterAt("MACHINES", Math.min(4, Math.max(1, gui.book + 1)));
        }
    }

    private boolean back() {
        if (history.isEmpty()) {
            return false;
        }
        restore(history.pop());
        return true;
    }

    private PlayerKnowledge knowledge() {
        if (this.minecraft == null || this.minecraft.player == null) {
            return new PlayerKnowledge();
        }
        return PlayerKnowledge.of(this.minecraft.player);
    }

    private Player player() {
        return this.minecraft == null ? null : this.minecraft.player;
    }

    private boolean unlocked(String research) {
        // 创造模式解锁全书；生存模式按原作的研究/书档条件（见 NecronomiconUnlock）
        return com.shinoow.abyssalcraft.common.necronomicon.NecronomiconUnlock.revealed(player(), bookType, research);
    }

    // ------------------------------------------------------------------ 绘制

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0x66000000);
        graphics.blit(bookTexture(), left, TOP, 0, 0, BOOK_W, BOOK_H, 256, 256);

        if (guiId != null && guiId.equals("spells")) {
            drawSpellbook(graphics, mouseX, mouseY);
        } else if (guiId != null && guiId.equals("spelllist")) {
            drawSpellList(graphics);
        } else if (guiId != null && guiId.equals("anvil")) {
            drawAnvil(graphics, com.shinoow.abyssalcraft.api.recipe.AnvilForgingType.DEFAULT);
        } else if (guiId != null && guiId.equals("charms")) {
            drawAnvil(graphics, com.shinoow.abyssalcraft.api.recipe.AnvilForgingType.RITUAL_CHARM);
        } else if (guiId != null && guiId.startsWith("machine:")) {
            drawMachine(graphics, guiId.substring("machine:".length()));
        } else if (guiId != null) {
            drawRituals(graphics, guiId.substring("rituals:".length()));
        } else if (chapterKey != null) {
            drawChapter(graphics, chapterKey);
        } else if (pageKey != null) {
            Page standalone = NecronomiconData.PAGES.get(pageKey);
            if (standalone != null) {
                // 原作 drawChapterOrPage：单独一页先画页标题，再画正文（页码固定 1、无翻页）
                drawTitle(graphics, Component.translatable(standalone.title));
                drawPage(graphics, standalone, false);
            }
        } else {
            drawCategory(graphics, mouseX, mouseY);
        }

        drawButtons(graphics, mouseX, mouseY);
    }

    /** 目录页：左页标题 + 右页类目说明 + 两列条目行。 */
    private void drawCategory(GuiGraphics graphics, int mouseX, int mouseY) {
        Category cat = NecronomiconData.category(catId);
        if (cat == null) {
            return;
        }
        Component title = catId.equals("root") ? Component.translatable("necronomicon.index")
                : Component.translatable(cat.title);
        drawTitle(graphics, title);

        if (cat.info != null) {
            drawText(graphics, Component.translatable(cat.info), left + 137, 28);
        }

        List<String> kids = cat.children;
        for (int i = 0; i < kids.size(); i++) {
            int x = left + (i < 7 ? 14 : 132);
            int y = 26 + LINE * (i < 7 ? i : i - 7);
            boolean hovered = mouseX >= x && mouseY >= y && mouseX < x + 110 && mouseY < y + 16;
            if (hovered) {
                graphics.fill(x, y, x + 110, y + 16, HOVER);
            }
            Child child = child(kids.get(i));
            if (child == null) {
                continue;
            }
            ItemStack icon = child.locked ? stack("abyssalcraft:oblivion_catalyst") : bookIcon(child.icon);
            if (!icon.isEmpty()) {
                graphics.renderItem(icon, x, y);
            }
            // 原作未解锁条目的标题用阿克罗字体渲染（库里的真实字形，不是拉丁转写）
            Component label = child.locked
                    ? Component.translatable("necronomicon.text.test").withStyle(style -> style.withFont(AKLO_FONT))
                    : Component.translatable(child.title);
            for (FormattedCharSequence line : this.font.split(label, 92)) {
                graphics.drawString(this.font, line, x + 17, y + 3, TEXT_COLOR, false);
                break;
            }
        }
    }

    private record Child(String key, String title, int icon, boolean locked, String kind) {}

    private Child child(String node) {
        int sep = node.indexOf(':');
        String kind = node.substring(0, sep);
        String id = node.substring(sep + 1);
        switch (kind) {
            case "cat" -> {
                Category c = NecronomiconData.category(id);
                return c == null ? null : new Child(node, c.title, c.icon, !unlocked(c.research), kind);
            }
            case "chapter" -> {
                Chapter c = NecronomiconData.chapter(id);
                return c == null ? null : new Child(node, c.title, c.book, !unlocked(c.research), kind);
            }
            case "page" -> {
                Page p = NecronomiconData.PAGES.get(id);
                return p == null ? null : new Child(node, p.title, p.book, !unlocked(p.research), kind);
            }
            case "gui" -> {
                Gui g = NecronomiconData.GUIS.get(id);
                return g == null ? null : new Child(node, g.title, g.book, !unlocked(g.research), kind);
            }
            default -> {
                return null;
            }
        }
    }

    /** 章节页：两页一组，标题在左页上方。 */
    /** 章节解析：普通章节走 {@link NecronomiconData#CHAPTERS}，附注章节带 {@code __ref:} 前缀。 */
    private Chapter chapterOf(String key) {
        if (key == null) {
            return null;
        }
        if (key.startsWith("__ref:")) {
            return NecronomiconData.REFERENCES.get(key.substring("__ref:".length()));
        }
        return NecronomiconData.CHAPTERS.get(key);
    }

    private void drawChapter(GuiGraphics graphics, String key) {
        Chapter c = chapterOf(key);
        if (c == null) {
            return;
        }
        drawTitle(graphics, Component.translatable(c.title));
        int limit = c.turnups();
        turnup = Math.max(0, Math.min(turnup, limit - 1));

        Page p1 = c.page(turnup * 2 + 1);
        Page p2 = c.page(turnup * 2 + 2);
        if (p1 != null) {
            drawPage(graphics, p1, false);
        }
        if (p2 != null) {
            drawPage(graphics, p2, true);
        }
        if (limit > 1) {
            Component ind = Component.translatable("necronomicon.turnupindicator",
                    String.valueOf(turnup + 1), String.valueOf(limit));
            int w = this.font.width(ind);
            graphics.drawString(this.font, ind, left + BOOK_W - 22 - w, 18, TEXT_COLOR, false);
        }
    }

    private void drawPage(GuiGraphics graphics, Page page, boolean right) {
        if (page == null) {
            return;
        }
        int offset = right ? 123 : 0;
        // 原作 writeText：左页 x = k + 17，右页 x = k + 137（图标仍按 offset 123 定位）
        int textX = left + (right ? 137 : 17);
        boolean readable = unlocked(page.research);
        int textY = 28;

        Icon icon = page.icon;
        if (icon != null) {
            switch (icon.kind()) {
                case 1 -> {
                    textY = 100;
                    // 原作 drawIcon：drawTexturedModalRect(k + offset, 2, 0, 0, 256, 256)
                    // 1.12 的 drawTexturedModalRect 以 256 为纹理基准，等于「整张图缩放到 256x256」；
                    // 插图实际是 1024x1024，直接按 256 采样只会取到左上角 1/16，故这里按真实尺寸铺满整图。
                    drawWholeTexture(graphics, readable ? tex("gui/necronomicon/" + icon.path() + ".png") : MISSING,
                            left + offset, TOP);
                }
                case 2 -> {
                    textY = 50;
                    graphics.blit(readable ? FRAME_ITEM : MISSING, left + offset, TOP, 0, 0, BOOK_W, BOOK_H, 256, 256);
                    if (readable) {
                        ItemStack stack = stack(icon.path());
                        if (!stack.isEmpty()) {
                            graphics.renderItem(stack, left + 60 + offset, 30);
                        }
                    }
                }
                case 3 -> {
                    textY = 100;
                    graphics.blit(readable ? FRAME_CRAFTING : MISSING, left + offset, TOP, 0, 0, BOOK_W, BOOK_H, 256, 256);
                    if (readable) {
                        List<String> grid = icon.grid();
                        for (int i = 0; i < 9 && i < grid.size(); i++) {
                            String id = grid.get(i);
                            if (id == null) {
                                continue;
                            }
                            ItemStack stack = stack(id);
                            if (!stack.isEmpty()) {
                                graphics.renderItem(stack, left + 24 + offset + (i % 3) * 21, 33 + (i / 3) * 21);
                            }
                        }
                        if (icon.output() != null) {
                            ItemStack out = stack(icon.output());
                            if (!out.isEmpty()) {
                                graphics.renderItem(out, left + 93 + offset, 54);
                            }
                        }
                    }
                }
                default -> {
                }
            }
        }

        // 未解锁时按图标类型挑对应的阿克罗语乱码（原作 unknown50_1 / unknown50_2 / unknown95 / unknownFull）
        String bodyKey = switch (icon == null ? 0 : icon.kind()) {
            case 1 -> akloImage;
            case 2 -> akloItem;
            case 3 -> akloImage2;
            default -> akloFull;
        };
        Component body = readable
                ? Component.translatable(page.text)
                : Component.translatable(bodyKey).withStyle(style -> style.withFont(AKLO_FONT));
        int y = textY;
        for (FormattedCharSequence line : this.font.split(body, 107)) {
            graphics.drawString(this.font, line, textX, y, TEXT_COLOR, false);
            y += 9;
        }
        graphics.drawString(this.font, Component.literal(String.valueOf(page.num)), textX + 50, 165, TEXT_COLOR, false);
    }

    private void drawTitle(GuiGraphics graphics, Component title) {
        int y = 18;
        for (FormattedCharSequence line : this.font.split(title, 116)) {
            graphics.drawString(this.font, line, left + 17, y, TITLE_COLOR, false);
            y += 9;
        }
    }

    private void drawText(GuiGraphics graphics, Component text, int x, int y) {
        for (FormattedCharSequence line : this.font.split(text, 107)) {
            graphics.drawString(this.font, line, x, y, TEXT_COLOR, false);
            y += 9;
        }
    }

    /** 法术书类目页（原作 {@code GuiNecronomiconSpells}）：左页三行，右页说明。 */
    private void drawSpellbook(GuiGraphics graphics, int mouseX, int mouseY) {
        drawTitle(graphics, Component.translatable("necronomicon.spells"));
        List<Component> rows = List.of(
                Component.translatable("necronomicon.createspells"),
                Component.translatable("necronomicon.opencompendium"),
                Component.translatable("necronomicon.information"));
        for (int i = 0; i < rows.size(); i++) {
            int x = left + 14;
            int y = 26 + LINE * i;
            boolean hovered = mouseX >= x && mouseY >= y && mouseX < x + 110 && mouseY < y + 16;
            if (hovered) {
                graphics.fill(x, y, x + 110, y + 16, HOVER);
            }
            graphics.renderItem(bookIcon(0), x, y);
            graphics.drawString(this.font, rows.get(i), x + 17, y + 3, TEXT_COLOR, false);
        }
        drawText(graphics, Component.translatable("necronomicon.text.spells.info"), left + 137, 28);
    }

    /** 法术大全（原作 {@code GuiNecronomiconSpellEntry}）：一道法术一页，五个材料位围着卷轴。 */
    private void drawSpellList(GuiGraphics graphics) {
        var spells = com.shinoow.abyssalcraft.common.spell.SpellKind.values();
        spellPage = Math.max(0, Math.min(spellPage, spells.length - 1));
        var spell = spells[spellPage];

        drawTitle(graphics, Component.translatable("spell.abyssalcraft." + spell.id()));
        graphics.blit(tex("gui/necronomicon/spell.png"), left, TOP, 0, 0, BOOK_W, BOOK_H, 256, 256);

        List<net.minecraft.world.item.crafting.Ingredient> reagents =
                com.shinoow.abyssalcraft.api.spell.SpellInscription.of(spell).reagents();
        int[][] spots = {{58, 43}, {83, 64}, {72, 93}, {45, 93}, {33, 64}};
        for (int i = 0; i < spots.length && i < reagents.size(); i++) {
            ItemStack[] stacks = reagents.get(i).getItems();
            if (stacks.length > 0 && !stacks[0].isEmpty()) {
                graphics.renderItem(stacks[0], left + spots[i][0], spots[i][1]);
            }
        }
        graphics.renderItem(stack(scrollItem(spell.scrollType())), left + 58, 68);

        graphics.drawString(this.font,
                Component.translatable("necronomicon.spell.pe").getString() + ": " + spell.peCost() + " PE",
                left + 17, 125, TEXT_COLOR, false);
        graphics.drawString(this.font,
                Component.translatable("necronomicon.spell.type").getString() + ": "
                        + Component.translatable("necronomicon.spell.type.instant").getString(),
                left + 17, 135, TEXT_COLOR, false);

        drawText(graphics, Component.translatable("spell.abyssalcraft." + spell.id() + ".desc"), left + 137, 28);

        Component ind = Component.translatable("necronomicon.turnupindicator",
                String.valueOf(spellPage + 1), String.valueOf(spells.length));
        graphics.drawString(this.font, ind, left + BOOK_W - 22 - this.font.width(ind), 18, TEXT_COLOR, false);
    }

    /**
     * 铁砧配方页（原作 {@code GuiNecronomiconAnvilEntry}）：一页 12 条，左列 6 条 x=18/46/90，
     * 右列 6 条 x=142/169/213，行距 21（30+21n）；底图先铺 transmutation@+28、crystallization@-77。
     */
    private void drawAnvil(GuiGraphics graphics, com.shinoow.abyssalcraft.api.recipe.AnvilForgingType filter) {
        List<com.shinoow.abyssalcraft.api.recipe.AnvilForging> recipes =
                com.shinoow.abyssalcraft.api.recipe.AnvilForgingRecipes.instance().getRecipes().stream()
                        .filter(r -> r.getType() == filter).toList();
        int limit = Math.max(1, (recipes.size() + 11) / 12);
        turnup = Math.max(0, Math.min(turnup, limit - 1));

        // 原作标题 = tile.anvil.name + " " + (size+12)/12
        drawTitle(graphics, Component.translatable("block.minecraft.anvil")
                .copy().append(" " + (recipes.size() + 12) / 12));

        graphics.blit(tex("gui/necronomicon/transmutation.png"), left + 28, TOP, 0, 0, BOOK_W, BOOK_H, 256, 256);
        graphics.blit(tex("gui/necronomicon/crystallization.png"), left - 77, TOP, 0, 0, BOOK_W, BOOK_H, 256, 256);

        int base = turnup * 12;
        for (int i = 0; i < 12; i++) {
            int index = base + i;
            if (index >= recipes.size()) {
                break;
            }
            var recipe = recipes.get(index);
            if (i < 6) {
                graphics.renderItem(recipe.getInput1(), left + 18, 30 + i * 21);
                graphics.renderItem(recipe.getInput2(), left + 46, 30 + i * 21);
                graphics.renderItem(recipe.getOutput(), left + 90, 30 + i * 21);
            } else {
                int row = i - 6;
                graphics.renderItem(recipe.getInput1(), left + 18 + 124, 30 + row * 21);
                graphics.renderItem(recipe.getInput2(), left + 45 + 124, 30 + row * 21);
                graphics.renderItem(recipe.getOutput(), left + 89 + 124, 30 + row * 21);            }
        }

        if (limit > 1) {
            Component ind = Component.translatable("necronomicon.turnupindicator",
                    String.valueOf(turnup + 1), String.valueOf(limit));
            graphics.drawString(this.font, ind, left + BOOK_W - 22 - this.font.width(ind), 18, TEXT_COLOR, false);
        }
    }

    /**
     * 三台机器的配方页，照原作 {@code GuiNecronomicon{Transmutator,Crystallizer,Materializer}Entry}：
     * <ul>
     *   <li>嬗变器：底图 transmutation，一页 12 条；左列 输入 18 / 输出 62，右列 输入 141 / 输出 185，行距 21。</li>
     *   <li>结晶器：底图 transmutation + crystallization，一页 12 条；左列 18/62/95，右列 141/185/219。</li>
     *   <li>物质化器：底图 materialization，一页 6 条；材料 38/59/80/145/166，成品 210。</li>
     * </ul>
     */
    private void drawMachine(GuiGraphics graphics, String id) {
        var transmutes = com.shinoow.abyssalcraft.api.recipe.MachineRecipes.TRANSMUTES;
        var crystals = com.shinoow.abyssalcraft.api.recipe.MachineRecipes.CRYSTALS;
        var materials = com.shinoow.abyssalcraft.api.recipe.MachineRecipeTable.materials();

        int size = switch (id) {
            case "transmutator" -> transmutes.size();
            case "crystallizer" -> crystals.size();
            default -> materials.size();
        };
        int perPage = "materializer".equals(id) ? 6 : 12;
        int limit = Math.max(1, (size + perPage - 1) / perPage);
        turnup = Math.max(0, Math.min(turnup, limit - 1));

        if ("materializer".equals(id)) {
            graphics.blit(tex("gui/necronomicon/materialization.png"), left, TOP, 0, 0, BOOK_W, BOOK_H, 256, 256);
        } else {
            graphics.blit(tex("gui/necronomicon/transmutation.png"), left, TOP, 0, 0, BOOK_W, BOOK_H, 256, 256);
            if ("crystallizer".equals(id)) {
                graphics.blit(tex("gui/necronomicon/crystallization.png"), left, TOP, 0, 0, BOOK_W, BOOK_H, 256, 256);
            }
        }

        String title = switch (id) {
            case "transmutator" -> "container.abyssalcraft.transmutator";
            case "crystallizer" -> "container.abyssalcraft.crystallizer";
            default -> "container.abyssalcraft.materializer";
        };
        drawTitle(graphics, Component.translatable(title));

        int base = turnup * perPage;
        for (int i = 0; i < perPage; i++) {
            int index = base + i;
            if (index >= size) {
                break;
            }
            int y = 30 + i * 21;
            switch (id) {
                case "transmutator" -> {
                    var r = transmutes.get(index);
                    boolean firstCol = i < 6;
                    int x = left + (firstCol ? 0 : 123);
                    int ry = 30 + (firstCol ? i : i - 6) * 21;
                    graphics.renderItem(stack(r.input()), x + 18, ry);
                    graphics.renderItem(stack(r.output()), x + 62, ry);
                }
                case "crystallizer" -> {
                    var r = crystals.get(index);
                    boolean firstCol = i < 6;
                    int x = left + (firstCol ? 0 : 123);
                    int ry = 30 + (firstCol ? i : i - 6) * 21;
                    graphics.renderItem(stack(r.input()), x + 18, ry);
                    graphics.renderItem(stack(r.output1()), x + 62, ry);
                    if (r.output2() != null) {
                        graphics.renderItem(stack(r.output2()), x + (firstCol ? 95 : 96), ry);
                    }
                }
                default -> {
                    var r = materials.get(index);
                    List<com.shinoow.abyssalcraft.api.recipe.MachineRecipes.Input> ins = r.inputs();
                    int[] xs = {38, 59, 80, 145, 166};
                    for (int k = 0; k < ins.size() && k < xs.length; k++) {
                        var entry = ins.get(k);
                        graphics.renderItem(stack(entry.id()), left + xs[k], y);
                        if (entry.count() > 1) {
                            graphics.renderItemDecorations(this.font, stack(entry.id()),
                                    left + xs[k], y, String.valueOf(entry.count()));
                        }
                    }
                    graphics.renderItem(stack(r.output()), left + 210, y);
                }
            }
        }

        if (limit > 1) {
            Component ind = Component.translatable("necronomicon.turnupindicator",
                    String.valueOf(turnup + 1), String.valueOf(limit));
            graphics.drawString(this.font, ind, left + BOOK_W - 22 - this.font.width(ind), 18, TEXT_COLOR, false);
        }
    }

    private static String scrollItem(com.shinoow.abyssalcraft.api.spell.ScrollType type) {
        return switch (type) {
            case LESSER -> "abyssalcraft:lesser_scroll";
            case MODERATE -> "abyssalcraft:moderate_scroll";
            case GREATER -> "abyssalcraft:greater_scroll";
            case UNIQUE -> "abyssalcraft:oblivion_scroll";
            default -> "abyssalcraft:basic_scroll";
        };
    }

    /** 仪式目录（原作 {@code GuiNecronomiconRitualEntry}）：一条仪式一页。 */
    private void drawRituals(GuiGraphics graphics, String gui) {
        Gui g = NecronomiconData.GUIS.get(gui);
        List<NecronomiconRitual> rituals = rituals(g);
        if (g == null || rituals.isEmpty()) {
            return;
        }
        ritualPage = Math.max(0, Math.min(ritualPage, rituals.size() - 1));
        NecronomiconRitual ritual = rituals.get(ritualPage);

        drawTitle(graphics, Component.translatable(ritual.getUnlocalizedName()));
        graphics.blit(RITUAL_CIRCLE, left, TOP, 0, 0, BOOK_W, BOOK_H, 256, 256);

        int k = left;
        drawOffering(graphics, k + 58, 32, ritual, 0);
        drawOffering(graphics, k + 84, 42, ritual, 1);
        drawOffering(graphics, k + 94, 68, ritual, 2);
        drawOffering(graphics, k + 84, 94, ritual, 3);
        drawOffering(graphics, k + 58, 105, ritual, 4);
        drawOffering(graphics, k + 32, 94, ritual, 5);
        drawOffering(graphics, k + 22, 68, ritual, 6);
        drawOffering(graphics, k + 32, 42, ritual, 7);

        graphics.drawString(this.font,
                Component.translatable("necronomicon.reqenergy").getString() + ": "
                        + (int) ritual.getRequiredEnergy() + " PE",
                left + 17, 125, TEXT_COLOR, false);

        ResourceLocation dim = ritual.getDimension();
        Component where = dim == null ? Component.translatable("necronomicon.anywhere")
                : Component.translatable(dim.toLanguageKey("dimension"));
        int y = 28;
        graphics.drawString(this.font,
                Component.translatable("necronomicon.location").getString() + ": " +
                        this.font.plainSubstrByWidth(where.getString(), 70),
                left + 137, y, TEXT_COLOR, false);

        if (!ritual.getSacrifices().isEmpty() || ritual.isAnySacrifice()) {
            drawText(graphics, Component.translatable("necronomicon.sacrifice"), left + 138, 164);
        }
        Component ind = Component.translatable("necronomicon.turnupindicator",
                String.valueOf(ritualPage + 1), String.valueOf(rituals.size()));
        graphics.drawString(this.font, ind, left + BOOK_W - 22 - this.font.width(ind), 18, TEXT_COLOR, false);
    }

    private void drawOffering(GuiGraphics graphics, int x, int y, NecronomiconRitual ritual, int index) {
        List<Offering> offerings = ritual.getOfferings();
        if (index >= offerings.size()) {
            return;
        }
        Offering offering = offerings.get(index);
        if (offering == null || offering.isEmpty()) {
            return;
        }
        List<ItemStack> stacks = offering.stacks();
        if (!stacks.isEmpty() && !stacks.get(0).isEmpty()) {
            graphics.renderItem(stacks.get(0), x, y);
        }
    }

    private List<NecronomiconRitual> rituals(Gui gui) {
        if (gui == null) {
            return List.of();
        }
        List<NecronomiconRitual> out = new ArrayList<>();
        for (NecronomiconRitual ritual : RitualRegistry.instance().getAll()) {
            if (ritual.getBookType() != gui.book) {
                continue;
            }
            IResearchItem research = ritual.getResearchItem();
            Player p = player();
            // 创造模式列出全部仪式（原作按研究过滤）
            if (research != null && p != null && !p.isCreative() && !knowledge().canUnlock(research, p)) {
                continue;
            }
            out.add(ritual);
        }
        out.sort(Comparator.comparing(r -> r.getId().toString()));
        return out;
    }

    // ------------------------------------------------------------------ 按钮

    private int turnupLimit() {
        if (guiId != null && guiId.equals("spelllist")) {
            return com.shinoow.abyssalcraft.common.spell.SpellKind.values().length;
        }
        if (guiId != null && (guiId.equals("anvil") || guiId.equals("charms"))) {
            var type = guiId.equals("anvil")
                    ? com.shinoow.abyssalcraft.api.recipe.AnvilForgingType.DEFAULT
                    : com.shinoow.abyssalcraft.api.recipe.AnvilForgingType.RITUAL_CHARM;
            long n = com.shinoow.abyssalcraft.api.recipe.AnvilForgingRecipes.instance().getRecipes().stream()
                    .filter(r -> r.getType() == type).count();
            return Math.max(1, (int) ((n + 11) / 12));
        }
        if (guiId != null && guiId.startsWith("machine:")) {
            int n = switch (guiId.substring("machine:".length())) {
                case "transmutator" -> com.shinoow.abyssalcraft.api.recipe.MachineRecipes.TRANSMUTES.size();
                case "crystallizer" -> com.shinoow.abyssalcraft.api.recipe.MachineRecipes.CRYSTALS.size();
                default -> com.shinoow.abyssalcraft.api.recipe.MachineRecipeTable.materials().size();
            };
            int per = guiId.endsWith("materializer") ? 6 : 12;
            return Math.max(1, (n + per - 1) / per);
        }
        if (guiId != null && guiId.startsWith("rituals:")) {
            return rituals(NecronomiconData.GUIS.get(guiId.substring("rituals:".length()))).size();
        }
        if (chapterKey != null) {
            Chapter c = chapterOf(chapterKey);
            return c == null ? 1 : c.turnups();
        }
        return 1;
    }

    private int currentTurnup() {
        if (guiId != null && guiId.equals("spelllist")) {
            return spellPage;
        }
        if (guiId != null && (guiId.equals("anvil") || guiId.equals("charms"))) {
            return turnup;
        }
        if (guiId != null && guiId.startsWith("machine:")) {
            return turnup;
        }
        return guiId != null && guiId.startsWith("rituals:") ? ritualPage : turnup;
    }

    private void setTurnup(int value) {
        if (guiId != null && guiId.equals("spelllist")) {
            spellPage = value;
        } else if (guiId != null && (guiId.equals("anvil") || guiId.equals("charms"))) {
            turnup = value;
        } else if (guiId != null && guiId.startsWith("machine:")) {
            turnup = value;
        } else if (guiId != null && guiId.startsWith("rituals:")) {
            ritualPage = value;
        } else {
            turnup = value;
        }
    }

    private boolean paged() {
        return chapterKey != null || (guiId != null && (guiId.startsWith("rituals:")
                || guiId.equals("spelllist") || guiId.equals("anvil") || guiId.equals("charms")
                || guiId.startsWith("machine:")));
    }

    private void drawButtons(GuiGraphics graphics, int mouseX, int mouseY) {
        int limit = turnupLimit();
        int cur = currentTurnup();
        boolean sub = !catId.equals("root") || chapterKey != null || pageKey != null || guiId != null;

        // 上一页：根目录不画；书内任何一层都能退（原作 PREVIOUS/HOME 的合并行为）
        if (sub) {
            drawSprite(graphics, BUTTONS, left + 18, 156, BTN_PREV[0], mouseX, mouseY);
        }
        if (sub && cur > 4) {
            drawSprite(graphics, BUTTONS, left + 23, 169, BTN_PREV[1], mouseX, mouseY);
        }
        // 下一页：仅分页视图（章节 / 仪式 / 法术大全）
        if (paged() && cur < limit - 1) {
            drawSprite(graphics, BUTTONS, left + 215, 156, BTN_NEXT[0], mouseX, mouseY);
        }
        if (paged() && cur < limit - 5) {
            drawSprite(graphics, BUTTONS, left + 203, 169, BTN_NEXT[1], mouseX, mouseY);
        }
        // 主页：所有子页都有，根目录没有
        if (sub) {
            drawSprite(graphics, BUTTONS, left + 118, 169, new int[] {106, 192, 18, 10}, mouseX, mouseY);
        }
        // 附注按钮：该页挂了 reference 才出现
        if (referencePage(false) != null) {
            drawSprite(graphics, BUTTONS, left + 102, 170, new int[] {110, 206, 10, 10}, mouseX, mouseY);
        }
        if (referencePage(true) != null) {
            drawSprite(graphics, BUTTONS, left + 142, 170, new int[] {110, 206, 10, 10}, mouseX, mouseY);
        }
    }

    private Page referencePage(boolean right) {
        if (chapterKey == null) {
            return null;
        }
        Chapter c = chapterOf(chapterKey);
        if (c == null) {
            return null;
        }
        Page page = c.page(turnup * 2 + (right ? 2 : 1));
        if (page == null || page.ref == null) {
            return null;
        }
        Chapter ref = NecronomiconData.REFERENCES.get(page.ref);
        return ref == null ? null : ref.page(1);
    }

    private void drawSprite(GuiGraphics graphics, ResourceLocation tex, int x, int y, int[] sprite,
                            int mouseX, int mouseY) {
        int u = sprite[0];
        int v = sprite[1];
        int w = sprite[2];
        int h = sprite[3];
        if (mouseX >= x && mouseY >= y && mouseX < x + w && mouseY < y + h) {
            u += w;
        }
        graphics.blit(tex, x, y, u, v, w, h, 256, 256);
    }

    // ------------------------------------------------------------------ 交互

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        int limit = turnupLimit();
        int cur = currentTurnup();
        boolean sub = !catId.equals("root") || chapterKey != null || pageKey != null || guiId != null;

        if (sub && hit(mouseX, mouseY, left + 18, 156, 23, 13)) {
            if (cur > 0) {
                setTurnup(cur - 1);
            } else if (!back()) {
                this.onClose();
            }
            return true;
        }
        if (sub && cur > 4 && hit(mouseX, mouseY, left + 23, 169, 30, 13)) {
            setTurnup(cur - 5);
            return true;
        }
        if (paged() && cur < limit - 1 && hit(mouseX, mouseY, left + 215, 156, 23, 13)) {
            setTurnup(cur + 1);
            return true;
        }
        if (paged() && cur < limit - 5 && hit(mouseX, mouseY, left + 203, 169, 30, 13)) {
            setTurnup(Math.min(limit - 1, cur + 5));
            return true;
        }
        if (sub && hit(mouseX, mouseY, left + 118, 169, 18, 10)) {
            history.clear();
            catId = "root";
            chapterKey = null;
            pageKey = null;
            guiId = null;
            turnup = 0;
            return true;
        }
        if (referencePage(false) != null && hit(mouseX, mouseY, left + 102, 170, 10, 10)) {
            openReference(false);
            return true;
        }
        if (referencePage(true) != null && hit(mouseX, mouseY, left + 142, 170, 10, 10)) {
            openReference(true);
            return true;
        }

        if (guiId != null && guiId.equals("spells")) {
            for (int i = 0; i < 3; i++) {
                if (hit(mouseX, mouseY, left + 14, 26 + LINE * i, 110, 16)) {
                    if (i == 0) {
                        net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                                new com.shinoow.abyssalcraft.common.network.OpenSpellbookPayload());
                        this.onClose();
                    } else if (i == 1) {
                        remember();
                        guiId = "spelllist";
                        spellPage = 0;
                    } else {
                        openCategory("spells");
                    }
                    return true;
                }
            }
            return super.mouseClicked(mouseX, mouseY, button);
        }
        if (guiId != null) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        if (chapterKey != null || pageKey != null) {
            return super.mouseClicked(mouseX, mouseY, button);
        }

        Category cat = NecronomiconData.category(catId);
        if (cat == null) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        for (int i = 0; i < cat.children.size(); i++) {
            int x = left + (i < 7 ? 14 : 132);
            int y = 26 + LINE * (i < 7 ? i : i - 7);
            if (hit(mouseX, mouseY, x, y, 110, 16)) {
                Child child = child(cat.children.get(i));
                if (child == null || child.locked) {
                    return true;
                }
                int sep = child.key.indexOf(':');
                String id = child.key.substring(sep + 1);
                switch (child.kind) {
                    case "cat" -> openCategory(id);
                    case "chapter" -> openChapter(id);
                    case "page" -> openPage(id);
                    case "gui" -> openGui(NecronomiconData.GUIS.get(id));
                    default -> {
                    }
                }
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void openReference(boolean right) {
        if (chapterKey == null) {
            return;
        }
        Chapter c = chapterOf(chapterKey);
        if (c == null) {
            return;
        }
        Page page = c.page(turnup * 2 + (right ? 2 : 1));
        if (page == null || page.ref == null) {
            return;
        }
        Chapter ref = NecronomiconData.REFERENCES.get(page.ref);
        if (ref == null) {
            return;
        }
        remember();
        chapterKey = "__ref:" + page.ref;
        pageKey = null;
        guiId = null;
        turnup = 0;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (paged()) {
            int limit = turnupLimit();
            int cur = currentTurnup();
            int next = Math.max(0, Math.min(limit - 1, cur + (scrollY > 0 ? -1 : 1)));
            if (next != cur) {
                setTurnup(next);
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    private static boolean hit(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private ItemStack stack(String id) {
        if (id == null) {
            return ItemStack.EMPTY;
        }
        return STACK_CACHE.computeIfAbsent(id, key -> {
            ResourceLocation rl = ResourceLocation.tryParse(NecronomiconData.fixId(key));
            if (rl == null) {
                return ItemStack.EMPTY;
            }
            return BuiltInRegistries.ITEM.getOptional(rl).map(ItemStack::new).orElse(ItemStack.EMPTY);
        });
    }

    /** 原作 {@code GuiNecronomicon#getItem}：0~4 是五本书，其余一律「湮灭触媒」。 */
    private ItemStack bookIcon(int index) {
        return switch (index) {
            case 1 -> stack("abyssalcraft:necronomicon_abyssal_wasteland");
            case 2 -> stack("abyssalcraft:necronomicon_dreadlands");
            case 3 -> stack("abyssalcraft:necronomicon_omothol");
            case 4 -> stack("abyssalcraft:abyssalnomicon");
            default -> index == 0 ? stack("abyssalcraft:necronomicon") : stack("abyssalcraft:oblivion_catalyst");
        };
    }
}
