package com.shinoow.abyssalcraft.api.necronomicon;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * 死灵之书全量内容表，由 {@code build/gen_necronomicon.py} 从 1.12.2 原作的
 * {@code InternalNecroDataHandler} / {@code NecronomiconText} / {@code NecronomiconResources} 机械搬运生成，
 * 请不要手改；要改就改生成脚本再重跑。
 *
 * <p>结构与原作一致：根目录 {@code root} 下挂类目（NecroData）、章节（Chapter）、页面（Page）。
 * 页面正文一律是语言键，正文文本在 {@code assets/abyssalcraft/lang/*.json} 里。
 */
public final class NecronomiconData {

    /** 图标：0 无 / 1 贴图 / 2 物品 / 3 合成格 / 4 网络图片 */
    public record Icon(int kind, String path, List<String> grid, String output) {
        public static final Icon NONE = new Icon(0, "", List.of(), null);
    }

    public static final class Page {
        public final int num;
        public final int book;
        public final String title;
        public final String text;
        public final String research;
        public final Icon icon;
        public String ref;

        Page(int num, int book, String title, String text, Icon icon, String research) {
            this.num = num;
            this.book = book;
            this.title = title;
            this.text = text;
            this.icon = icon;
            this.research = research;
        }
    }

    public static final class Chapter {
        public final String id;
        public final String title;
        public final int book;
        public final String research;
        public final TreeMap<Integer, Page> pages = new TreeMap<>();

        Chapter(String id, String title, int book, String research) {
            this.id = id;
            this.title = title;
            this.book = book;
            this.research = research;
        }

        public int turnups() {
            if (pages.isEmpty()) return 1;
            int last = pages.lastKey();
            return last / 2 + (last % 2 == 0 ? 0 : 1);
        }

        public Page page(int n) {
            return pages.get(n);
        }
    }

    public static final class Category {
        public final String id;
        public final String title;
        public final int icon;
        public final String info;
        public final String research;
        /** 子节点："cat:xxx" / "chapter:xxx" / "page:xxx" / "gui:xxx" */
        public final List<String> children = new ArrayList<>();

        Category(String id, String title, int icon, String info, String research) {
            this.id = id;
            this.title = title;
            this.icon = icon;
            this.info = info;
            this.research = research;
        }
    }

    public static final class Gui {
        public final String id;
        public final String title;
        /** 原作 displayIcon：仪式目录用它当书档过滤，其余是按钮图标下标。 */
        public final int book;
        /** 原作 GuiInstanceBase 的 id：0 场所 / 1 法术书 / 2 仪式 / 3 铁砧 / 4 转化 / 5 结晶 / 6 物质化 / 7 仪式护符 */
        public final int kind;
        public final String research;

        Gui(String id, String title, int book, int kind, String research) {
            this.id = id;
            this.title = title;
            this.book = book;
            this.kind = kind;
            this.research = research;
        }
    }

    public static final Map<String, Page> PAGES = new LinkedHashMap<>();
    public static final Map<String, Chapter> CHAPTERS = new LinkedHashMap<>();
    public static final Map<String, Category> CATEGORIES = new LinkedHashMap<>();
    /** 原作 GuiInstanceBase 挂的专用界面（法术书、仪式目录、机器配方）。 */
    public static final Map<String, Gui> GUIS = new LinkedHashMap<>();
    /** 原作 setReference 生成的附注章节，键是页面 id。 */
    public static final Map<String, Chapter> REFERENCES = new LinkedHashMap<>();

    public static Category root() {
        return CATEGORIES.get("root");
    }

    /**
     * 1.12 注册名 → 本仓注册名。
     * <p>
     * 生成器是从原作 <b>Java 字段名</b> 反推 id 的（{@code ACItems.dreadium_plate} → {@code dreadium_plate}），
     * 而原作真正的注册名往往不是字段名（{@code registerItem(ACItems.dreadium_plate, "dreadplate")}）；
     * 本仓又按 1.21 命名规范改过一次（{@code coralium_chunk}、{@code necronomicon_dreadlands} 等）。
     * 这里把两边接起来，供书本图标 / 合成格 / JEI 取物品用。
     */
    private static final Map<String, String> ID_ALIASES = Map.ofEntries(
            Map.entry("abyssalcraft:coralium_gem_cluster_3", "abyssalcraft:coralium_gem_cluster"),
            Map.entry("abyssalcraft:skin_of_the_abyssal_wasteland", "abyssalcraft:skin_abyssalwasteland"),
            Map.entry("abyssalcraft:abyssal_wasteland_necronomicon", "abyssalcraft:necronomicon_abyssal_wasteland"),
            Map.entry("abyssalcraft:dreadlands_necronomicon", "abyssalcraft:necronomicon_dreadlands"),
            Map.entry("abyssalcraft:omothol_necronomicon", "abyssalcraft:necronomicon_omothol"),
            Map.entry("abyssalcraft:transmutator_idle", "abyssalcraft:transmutator"),
            Map.entry("abyssalcraft:crystallizer_idle", "abyssalcraft:crystallizer"),
            Map.entry("abyssalcraft:chunk_of_coralium", "abyssalcraft:coralium_chunk"),
            Map.entry("abyssalcraft:skin_of_the_dreadlands", "abyssalcraft:skin_dreadlands"),
            Map.entry("abyssalcraft:skin_of_omothol", "abyssalcraft:skin_omothol"),
            Map.entry("abyssalcraft:block_of_dreadium", "abyssalcraft:dreadium_block"),
            Map.entry("abyssalcraft:dreadium_plate", "abyssalcraft:dread_plate"),
            Map.entry("abyssalcraft:coralium_plague_antidote", "abyssalcraft:coralium_antidote"),
            Map.entry("abyssalcraft:dread_plague_antidote", "abyssalcraft:dread_antidote"),
            Map.entry("abyssalcraft:small_crystal_bag", "abyssalcraft:crystal_bag_small"),
            Map.entry("abyssalcraft:ritual_charm", "abyssalcraft:charm"),
            Map.entry("abyssalcraft:ritual_altar_stone", "abyssalcraft:ritual_altar"),
            Map.entry("abyssalcraft:ritual_pedestal_stone", "abyssalcraft:ritual_pedestal"),
            Map.entry("abyssalcraft:monolith_stone", "abyssalcraft:monolithstone"),
            Map.entry("abyssalcraft:energy_relay", "abyssalcraft:overworld_energy_relay"),
            Map.entry("abyssalcraft:decorative_yog_sothoth_statue", "abyssalcraft:decorative_yogsothoth_statue"),
            Map.entry("abyssalcraft:decorative_shub_niggurath_statue", "abyssalcraft:decorative_shubniggurath_statue"),
            Map.entry("abyssalcraft:liquid_coralium", "abyssalcraft:liquid_coralium_bucket"),
            Map.entry("abyssalcraft:liquid_antimatter", "abyssalcraft:liquid_antimatter_bucket"));

    /** 把数据表里的 1.12 名字翻成本仓注册名（没别名就原样返回）。 */
    public static String fixId(String id) {
        if (id == null) {
            return null;
        }
        String full = id.contains(":") ? id : "abyssalcraft:" + id;
        return ID_ALIASES.getOrDefault(full, full);
    }

    public static Category category(String id) {
        return CATEGORIES.get(id);
    }

    public static Chapter chapter(String id) {
        return CHAPTERS.get(id);
    }

    private static Icon tex(String path) {
        return new Icon(1, path, List.of(), null);
    }

    private static Icon item(String id) {
        return new Icon(2, id, List.of(), null);
    }

    private static Icon grid(String output, String... cells) {
        List<String> g = new ArrayList<>();
        for (String c : cells) g.add(c);
        return new Icon(3, "", g, output);
    }

    private static void page(String key, int num, int book, String title, Icon icon, String text, String research) {
        PAGES.put(key, new Page(num, book, title, text, icon, research));
    }

    private static void chapter(String key, String id, int book, String title, String research) {
        CHAPTERS.put(key, new Chapter(id, title, book, research));
    }

    private static void addPages(String chapterKey, String... keys) {
        Chapter c = CHAPTERS.get(chapterKey);
        for (String k : keys) {
            Page p = PAGES.get(k);
            if (p != null) c.pages.put(p.num, p);
        }
    }

    private static void cat(String id, String title, int icon, String info, String research, String... children) {
        Category c = new Category(id, title, icon, info, research);
        for (String ch : children) c.children.add(ch);
        CATEGORIES.put(id, c);
    }

    private static void gui(String id, String title, int book, int kind, String research) {
        GUIS.put(id, new Gui(id, title, book, kind, research));
    }

    static {
        build();
    }

    private static void build() {
        page("WIP", 1, 0, "necronomicon.text.wip", Icon.NONE, "necronomicon.text.wip", null);
        page("AZATHOTH_1", 1, 0, "necronomicon.information.outergods", tex("azathoth"), "necronomicon.text.azathoth.1", null);
        page("AZATHOTH_2", 2, 0, "necronomicon.information.outergods", Icon.NONE, "necronomicon.text.azathoth.2", null);
        page("NYARLATHOTEP_1", 3, 0, "necronomicon.information.outergods", tex("nyarlathotep"), "necronomicon.text.nyarlathotep.1", null);
        page("NYARLATHOTEP_2", 4, 0, "necronomicon.information.outergods", Icon.NONE, "necronomicon.text.nyarlathotep.2", null);
        page("YOG_SOTHOTH_1", 5, 0, "necronomicon.information.outergods", tex("yog-sothoth"), "necronomicon.text.yog-sothoth.1", null);
        page("YOG_SOTHOTH_2", 6, 0, "necronomicon.information.outergods", Icon.NONE, "necronomicon.text.yog-sothoth.2", null);
        page("SHUB_NIGGURATH_1", 7, 0, "necronomicon.information.outergods", tex("shub-niggurath"), "necronomicon.text.shub-niggurath.1", null);
        page("SHUB_NIGGURATH_2", 8, 0, "necronomicon.information.outergods", Icon.NONE, "necronomicon.text.shub-niggurath.2", null);
        page("CTHULHU_1", 1, 0, "necronomicon.information.goo", tex("cthulhu"), "necronomicon.text.cthulhu.1", null);
        page("CTHULHU_2", 2, 0, "necronomicon.information.goo", Icon.NONE, "necronomicon.text.cthulhu.2", null);
        page("HASTUR_1", 3, 0, "necronomicon.information.goo", tex("hastur"), "necronomicon.text.hastur.1", null);
        page("HASTUR_2", 4, 0, "necronomicon.information.goo", Icon.NONE, "necronomicon.text.hastur.2", null);
        page("JZAHAR_1", 5, 0, "necronomicon.information.goo", tex("j-zahar"), "necronomicon.text.jzahar.1", null);
        page("JZAHAR_2", 6, 0, "necronomicon.information.goo", Icon.NONE, "necronomicon.text.jzahar.2", null);
        page("MATERIAL_ABYSSALNITE_1", 1, 0, "necronomicon.information.materials", item("abyssalcraft:abyssalnite_ore"), "necronomicon.text.materials.abyssalnite.1", null);
        page("MATERIAL_DARKSTONE_1", 3, 0, "necronomicon.information.materials", item("abyssalcraft:darkstone"), "necronomicon.text.materials.darkstone.1", null);
        page("MATERIAL_DARKSTONE_2", 4, 0, "necronomicon.information.materials", Icon.NONE, "necronomicon.text.materials.darkstone.2", null);
        page("MATERIAL_CORALIUM_1", 5, 0, "necronomicon.information.materials", item("abyssalcraft:coralium_ore"), "necronomicon.text.materials.coralium.1", null);
        page("MATERIAL_CORALIUM_2", 6, 0, "necronomicon.information.materials", Icon.NONE, "necronomicon.text.materials.coralium.2", null);
        page("MATERIAL_DARKLANDS_OAK_1", 7, 0, "necronomicon.information.materials", item("abyssalcraft:darklands_oak_sapling"), "necronomicon.text.materials.darklandsoak.1", null);
        page("MATERIAL_NITRE_1", 8, 0, "necronomicon.information.materials", item("abyssalcraft:nitre_ore"), "necronomicon.text.materials.nitre.1", null);
        page("MATERIAL_LIQUID_ANTIMATTER_1", 9, 0, "necronomicon.information.materials", item("abyssalcraft:liquid_antimatter"), "necronomicon.text.materials.liquidantimatter.1", null);
        page("MATERIAL_LIQUID_ANTIMATTER_2", 10, 0, "necronomicon.information.materials", Icon.NONE, "necronomicon.text.materials.liquidantimatter.2", null);
        page("PROGRESSION_OVERWORLD_1", 1, 0, "necronomicon.information.progression", Icon.NONE, "necronomicon.text.overworld.progression.1", null);
        page("PROGRESSION_OVERWORLD_2", 2, 0, "necronomicon.information.progression", Icon.NONE, "necronomicon.text.overworld.progression.2", null);
        page("PROGRESSION_OVERWORLD_3", 3, 0, "necronomicon.information.progression", Icon.NONE, "necronomicon.text.overworld.progression.3", null);
        page("PROGRESSION_OVERWORLD_4", 4, 0, "necronomicon.information.progression", Icon.NONE, "necronomicon.text.overworld.progression.4", null);
        page("PROGRESSION_OVERWORLD_5", 5, 0, "necronomicon.information.progression", Icon.NONE, "necronomicon.text.overworld.progression.5", null);
        page("PROGRESSION_OVERWORLD_6", 6, 0, "necronomicon.information.progression", Icon.NONE, "necronomicon.text.overworld.progression.6", null);
        page("ENTITY_ABYSSAL_ZOMBIE_1", 1, 0, "necronomicon.information.entities", tex("abyssal-zombie"), "necronomicon.text.entity.abyssalzombie.1", "ABYSSAL_ZOMBIE");
        page("ENTITY_ABYSSAL_ZOMBIE_2", 2, 0, "necronomicon.information.entities", Icon.NONE, "necronomicon.text.entity.abyssalzombie.2", "ABYSSAL_ZOMBIE");
        page("ENTITY_DEPTHS_GHOUL_1", 3, 0, "necronomicon.information.entities", tex("ghoul"), "necronomicon.text.entity.depthsghoul.1", "DEPTHS_GHOUL");
        page("ENTITY_DEPTHS_GHOUL_2", 4, 0, "necronomicon.information.entities", Icon.NONE, "necronomicon.text.entity.depthsghoul.2", "DEPTHS_GHOUL");
        page("ENTITY_SHADOW_CREATURE_1", 5, 0, "necronomicon.information.entities", tex("shadow-creature"), "necronomicon.text.entity.shadowcreature.1", "SHADOW_CREATURE");
        page("ENTITY_SHADOW_CREATURE_2", 6, 0, "necronomicon.information.entities", Icon.NONE, "necronomicon.text.entity.shadowcreature.2", "SHADOW_CREATURE");
        page("ENTITY_SHADOW_MONSTER_1", 7, 0, "necronomicon.information.entities", tex("shadow-monster"), "necronomicon.text.entity.shadowmonster.1", "SHADOW_MONSTER");
        page("ENTITY_SHADOW_MONSTER_2", 8, 0, "necronomicon.information.entities", Icon.NONE, "necronomicon.text.entity.shadowmonster.2", "SHADOW_MONSTER");
        page("ENTITY_SHADOW_BEAST_1", 9, 0, "necronomicon.information.entities", tex("shadow-beast"), "necronomicon.text.entity.shadowbeast.1", "SHADOW_BEAST");
        page("ENTITY_SHADOW_BEAST_2", 10, 0, "necronomicon.information.entities", Icon.NONE, "necronomicon.text.entity.shadowbeast.2", "SHADOW_BEAST");
        page("ENTITY_ANTI_1", 11, 0, "necronomicon.information.entities", tex("anti-entities"), "necronomicon.text.entity.anti.1", "ANTI_MOB");
        page("ENTITY_ANTI_2", 12, 0, "necronomicon.information.entities", Icon.NONE, "necronomicon.text.entity.anti.2", "ANTI_MOB");
        page("ENTITY_EVIL_ANIMALS_1", 13, 0, "necronomicon.information.entities", tex("evil-animals"), "necronomicon.text.entity.evilanimals.1", "EVIL_ANIMAL");
        page("ENTITY_EVIL_ANIMALS_2", 14, 0, "necronomicon.information.entities", Icon.NONE, "necronomicon.text.entity.evilanimals.2", "EVIL_ANIMAL");
        page("ENTITY_SHUB_OFFSPRING_1", 15, 0, "necronomicon.information.entities", tex("shub-offspring"), "necronomicon.text.entity.shuboffspring.1", "SHUB_OFFSPRING");
        page("ENTITY_SHUB_OFFSPRING_2", 16, 0, "necronomicon.information.entities", Icon.NONE, "necronomicon.text.entity.shuboffspring.2", "SHUB_OFFSPRING");
        page("ENTITY_GHOUL_1", 17, 0, "necronomicon.information.entities", tex("ghoul"), "necronomicon.text.entity.ghoul.1", "GHOUL");
        page("ENTITY_GHOUL_2", 18, 0, "necronomicon.information.entities", Icon.NONE, "necronomicon.text.entity.ghoul.2", "GHOUL");
        page("ENTITY_SHOGGOTH_1", 18, 0, "necronomicon.information.entities", tex("lesser-shoggoth"), "necronomicon.text.entity.lessershoggoth.1", "SHOGGOTH");
        page("ENTITY_SHOGGOTH_2", 19, 0, "necronomicon.information.entities", Icon.NONE, "necronomicon.text.entity.lessershoggoth.2", "SHOGGOTH");
        page("CRAFTING_CORALIUM_INFUSED_STONE_1", 1, 0, "necronomicon.information.specialmaterials", grid("abyssalcraft:coralium_infused_stone", "minecraft:stone", "minecraft:stone", "minecraft:stone", "abyssalcraft:coralium_gem_cluster_3", "abyssalcraft:coralium_gem_cluster_3", "abyssalcraft:coralium_gem_cluster_3", "minecraft:stone", "minecraft:stone", "minecraft:stone"), "necronomicon.text.crafting.coraliuminfusedstone.1", null);
        page("CRAFTING_CORALIUM_INFUSED_STONE_2", 2, 0, "necronomicon.information.specialmaterials", Icon.NONE, "necronomicon.text.crafting.coraliuminfusedstone.2", null);
        page("CRAFTING_SHADOW_GEM_1", 3, 0, "necronomicon.information.specialmaterials", grid("abyssalcraft:shadow_gem", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.shadowgem.1", null);
        page("CRAFTING_SHADOW_GEM_2", 4, 0, "necronomicon.information.specialmaterials", Icon.NONE, "necronomicon.text.crafting.shadowgem.2", null);
        page("CRAFTING_SHARD_OF_OBLIVION", 5, 0, "necronomicon.information.specialmaterials", grid("abyssalcraft:shard_of_oblivion", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.oblivionshard", null);
        page("CRAFTING_GATEWAY_KEY", 6, 0, "necronomicon.information.specialmaterials", grid("abyssalcraft:gateway_key", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.gk1", null);
        page("CRAFTING_SKIN_OF_THE_ABYSSAL_WASTELAND", 7, 0, "necronomicon.information.specialmaterials", grid("abyssalcraft:skin_of_the_abyssal_wasteland", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.skin_aby", "ABYSSAL_WASTELAND");
        page("CRAFTING_NECRONOMICON_C", 8, 0, "necronomicon.information.specialmaterials", grid("abyssalcraft:abyssal_wasteland_necronomicon", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.necro_c", "ABYSSAL_WASTELAND");
        page("CRAFTING_STAFF_OF_RENDING_1", 1, 0, "necronomicon.information.armortools", grid("abyssalcraft:staff_of_rending", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.rendingstaff.1", null);
        page("CRAFTING_STAFF_OF_RENDING_2", 2, 0, "necronomicon.information.armortools", Icon.NONE, "necronomicon.text.crafting.rendingstaff.2", null);
        page("CRAFTING_SEQUENTIAL_BREWING_STAND_1", 3, 0, "necronomicon.information.armortools", grid("abyssalcraft:sequential_brewing_stand", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.sequential_brewing_stand.1", null);
        page("CRAFTING_SEQUENTIAL_BREWING_STAND_2", 4, 0, "necronomicon.information.armortools", Icon.NONE, "necronomicon.text.crafting.sequential_brewing_stand.2", null);
        page("INFORMATION_OVERWORLD", 1, 0, "necronomicon.information.overworld.title", Icon.NONE, "necronomicon.text.overworld", null);
        page("SHOGGOTH_LAIR", 1, 0, "necronomicon.information.structures", tex("structures/shoggoth_lair"), "necronomicon.text.wip", null);
        page("GRAVEYARD", 2, 0, "necronomicon.information.structures", tex("structures/graveyard"), "necronomicon.text.wip", null);
        page("DARK_SHRINE", 3, 0, "necronomicon.information.structures", tex("structures/dark_shrine"), "necronomicon.text.wip", null);
        page("DARK_STRUCTURE", 4, 0, "necronomicon.information.structures", tex("structures/dark_structure"), "necronomicon.text.wip", null);
        page("MATERIAL_ABYSSAL_STONE", 1, 1, "necronomicon.information.materials", item("abyssalcraft:abyssal_stone"), "necronomicon.text.materials.abyssalstone.1", null);
        page("MATERIAL_ABYSSAL_SAND", 2, 1, "necronomicon.information.materials", item("abyssalcraft:abyssal_sand"), "necronomicon.text.materials.abyssalsand", null);
        page("MATERIAL_FUSED_ABYSSAL_SAND", 3, 1, "necronomicon.information.materials", item("abyssalcraft:fused_abyssal_sand"), "necronomicon.text.materials.fusedabyssalsand", null);
        page("MATERIAL_ABYSSAL_ORES_1", 5, 1, "necronomicon.information.materials", item("abyssalcraft:abyssal_diamond_ore"), "necronomicon.text.materials.abyssalores.1", null);
        page("MATERIAL_ABYSSAL_ORES_2", 6, 1, "necronomicon.information.materials", Icon.NONE, "necronomicon.text.materials.abyssalores.2", null);
        page("MATERIAL_ABYSSAL_CORALIUM", 7, 1, "necronomicon.information.materials", item("abyssalcraft:abyssal_coralium_ore"), "necronomicon.text.materials.abyssalcoralium.1", null);
        page("MATERIAL_LIQUIFIED_CORALIUM", 8, 1, "necronomicon.information.materials", item("abyssalcraft:liquified_coralium_ore"), "necronomicon.text.materials.liquifiedcoralium.1", null);
        page("MATERIAL_PEARLESCENT_CORALIUM", 9, 1, "necronomicon.information.materials", item("abyssalcraft:pearlescent_coralium_ore"), "necronomicon.text.materials.pearlescentcoralium.1", null);
        page("MATERIAL_LIQUID_CORALIUM_1", 11, 1, "necronomicon.information.materials", item("abyssalcraft:liquid_coralium"), "necronomicon.text.materials.liquidcoralium.1", null);
        page("MATERIAL_LIQUID_CORALIUM_2", 12, 1, "necronomicon.information.materials", Icon.NONE, "necronomicon.text.materials.liquidcoralium.2", null);
        page("MATERIAL_DREADLANDS_INFUSED_POWERSTONE", 13, 1, "necronomicon.information.materials", item("abyssalcraft:dreadlands_infused_powerstone"), "necronomicon.text.materials.powerstonedreadlands.1", null);
        page("PROGRESSION_ABYSSAL_1", 1, 1, "necronomicon.information.progression", Icon.NONE, "necronomicon.text.abyssal.progression.1", null);
        page("PROGRESSION_ABYSSAL_2", 2, 1, "necronomicon.information.progression", Icon.NONE, "necronomicon.text.abyssal.progression.2", null);
        page("PROGRESSION_ABYSSAL_3", 3, 1, "necronomicon.information.progression", Icon.NONE, "necronomicon.text.abyssal.progression.3", null);
        page("ENTITY_SKELETON_GOLIATH_1", 5, 1, "necronomicon.information.entities", tex("skeleton-goliath"), "necronomicon.text.entity.skeletongoliath.1", "SKELETON_GOLIATH");
        page("ENTITY_SKELETON_GOLIATH_2", 6, 1, "necronomicon.information.entities", Icon.NONE, "necronomicon.text.entity.skeletongoliath.2", "SKELETON_GOLIATH");
        page("ENTITY_SPECTRAL_DRAGON_1", 7, 1, "necronomicon.information.entities", tex("spectral-dragon"), "necronomicon.text.entity.spectraldragon.1", "SPECTRAL_DRAGON");
        page("ENTITY_SPECTRAL_DRAGON_2", 8, 1, "necronomicon.information.entities", Icon.NONE, "necronomicon.text.entity.spectraldragon.2", "SPECTRAL_DRAGON");
        page("ENTITY_ASORAH_1", 9, 1, "necronomicon.information.entities", tex("asorah"), "necronomicon.text.entity.asorah.1", null);
        page("ENTITY_ASORAH_2", 10, 1, "necronomicon.information.entities", Icon.NONE, "necronomicon.text.entity.asorah.2", null);
        page("ENTITY_CORALIUM_INFESTED_SQUID_1", 11, 1, "necronomicon.information.entities", tex("coralium-infested-squid"), "necronomicon.text.entity.coraliumsquid.1", "CORALIUM_INFESTED_SQUID");
        page("ENTITY_CORALIUM_INFESTED_SQUID_2", 12, 1, "necronomicon.information.entities", Icon.NONE, "necronomicon.text.entity.coraliumsquid.2", "CORALIUM_INFESTED_SQUID");
        page("ENTITY_ABYSSAL_SHOGGOTH_1", 13, 1, "necronomicon.information.entities", tex("lesser-shoggoth"), "necronomicon.text.entity.lessershoggoth.1", "SHOGGOTH");
        page("ENTITY_ABYSSAL_SHOGGOTH_2", 14, 1, "necronomicon.information.entities", Icon.NONE, "necronomicon.text.entity.lessershoggoth.2", "SHOGGOTH");
        page("CRAFTING_POWERSTONE_TRACKER", 1, 1, "necronomicon.information.specialmaterials", grid("abyssalcraft:powerstone_tracker", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.psdltracker", null);
        page("CRAFTING_TRANSMUTATOR_1", 3, 1, "necronomicon.information.specialmaterials", grid("abyssalcraft:transmutator_idle", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.transmutator.1", null);
        page("CRAFTING_TRANSMUTATOR_2", 4, 1, "necronomicon.information.specialmaterials", Icon.NONE, "necronomicon.text.crafting.transmutator.2", null);
        page("CRAFTING_CORALIUM_CHUNK", 5, 1, "necronomicon.information.specialmaterials", grid("abyssalcraft:chunk_of_coralium", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.coraliumchunk", null);
        page("CRAFTING_CORALIUM_PLATE", 6, 1, "necronomicon.information.specialmaterials", grid("abyssalcraft:coralium_plate", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.coraliumplate", null);
        page("CRAFTING_SKIN_OF_THE_DREADLANDS", 7, 1, "necronomicon.information.specialmaterials", grid("abyssalcraft:skin_of_the_dreadlands", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.skin_dre", "DREADLANDS");
        page("CRAFTING_NECRONOMICON_D", 8, 1, "necronomicon.information.specialmaterials", grid("abyssalcraft:dreadlands_necronomicon", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.necro_d", "DREADLANDS");
        page("CRAFTING_PLATED_CORALIUM_HELMET", 1, 1, "necronomicon.information.armortools", grid("abyssalcraft:plated_coralium_helmet", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.corhelmetp", null);
        page("CRAFTING_PLATED_CORALIUM_CHESTPLATE", 2, 1, "necronomicon.information.armortools", grid("abyssalcraft:plated_coralium_chestplate", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.corplatep", null);
        page("CRAFTING_PLATED_CORALIUM_LEGGINGS", 3, 1, "necronomicon.information.armortools", grid("abyssalcraft:plated_coralium_leggings", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.corlegsp", null);
        page("CRAFTING_PLATED_CORALIUM_BOOTS", 4, 1, "necronomicon.information.armortools", grid("abyssalcraft:plated_coralium_boots", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.corbootsp", null);
        page("CRAFTING_CORALIUM_LONGBOW", 5, 1, "necronomicon.information.armortools", grid("abyssalcraft:coralium_longbow", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.corbow", null);
        page("CORALIUM_PLAGUE_INFO_1", 1, 1, "necronomicon.information.coraliumplague", Icon.NONE, "necronomicon.text.coraliumplague.1", "CORALIUM_PLAGUE");
        page("CORALIUM_PLAGUE_INFO_2", 2, 1, "necronomicon.information.coraliumplague", grid("abyssalcraft:coralium_plague_antidote", null, null, null, null, null, null, null, null, null), "necronomicon.text.coraliumplague.2", "CORALIUM_PLAGUE");
        page("INFORMATION_ABYSSAL_WASTELAND", 1, 1, "necronomicon.information.abyssal.title", Icon.NONE, "necronomicon.text.abyssal", null);
        page("CHAINS", 1, 1, "necronomicon.information.structures", tex("structures/chains"), "necronomicon.text.wip", null);
        page("BIOME_ABYSSAL_WASTELAND", 1, 1, "necronomicon.information.biomes", tex("biomes/abyssal_wasteland"), "necronomicon.text.wip", null);
        page("BIOME_ABYSSAL_DESERT", 2, 1, "necronomicon.information.biomes", tex("biomes/abyssal_desert"), "necronomicon.text.wip", null);
        page("BIOME_ABYSSAL_PLATEAU", 3, 1, "necronomicon.information.biomes", tex("biomes/abyssal_plateau"), "necronomicon.text.wip", null);
        page("BIOME_ABYSSAL_SWAMP", 4, 1, "necronomicon.information.biomes", tex("biomes/abyssal_swamp"), "necronomicon.text.wip", null);
        page("BIOME_CORALIUM_LAKE", 5, 1, "necronomicon.information.biomes", tex("biomes/coralium_lake"), "necronomicon.text.wip", null);
        page("MATERIAL_DREADSTONE", 1, 2, "necronomicon.information.materials", item("abyssalcraft:dreadstone"), "necronomicon.text.materials.dreadstone.1", null);
        page("MATERIAL_ABYSSALNITE_STONE_1", 3, 2, "necronomicon.information.materials", item("abyssalcraft:elysian_stone"), "necronomicon.text.materials.abyssalnitestone.1", null);
        page("MATERIAL_ABYSSALNITE_STONE_2", 4, 2, "necronomicon.information.materials", Icon.NONE, "necronomicon.text.materials.abyssalnitestone.2", null);
        page("MATERIAL_DREADLANDS_ABYSSALNITE", 5, 2, "necronomicon.information.materials", item("abyssalcraft:dreadlands_abyssalnite_ore"), "necronomicon.text.materials.dreadlandsabyssalnite.1", null);
        page("MATERIAL_DREADED_ABYSSALNITE", 6, 2, "necronomicon.information.materials", item("abyssalcraft:dreaded_abyssalnite_ore"), "necronomicon.text.materials.dreadedabyssalnite.1", null);
        page("MATERIAL_DREADLANDS_GRASS", 7, 2, "necronomicon.information.materials", item("abyssalcraft:dreadlands_grass"), "necronomicon.text.materials.dreadlandsgrass.1", null);
        page("MATERIAL_DREADLANDS_TREE", 8, 2, "necronomicon.information.materials", item("abyssalcraft:dreadwood_sapling"), "necronomicon.text.materials.dreadlandstree.1", null);
        page("PROGRESSION_DREADLANDS_1", 1, 2, "necronomicon.information.progression", Icon.NONE, "necronomicon.text.dreadlands.progression.1", null);
        page("PROGRESSION_DREADLANDS_2", 2, 2, "necronomicon.information.progression", Icon.NONE, "necronomicon.text.dreadlands.progression.2", null);
        page("PROGRESSION_DREADLANDS_3", 3, 2, "necronomicon.information.progression", Icon.NONE, "necronomicon.text.dreadlands.progression.3", null);
        page("ENTITY_DREADLING_1", 1, 2, "necronomicon.information.entities", tex("dreadling"), "necronomicon.text.entity.dreadling.1", "DREADLING");
        page("ENTITY_DREADLING_2", 2, 2, "necronomicon.information.entities", Icon.NONE, "necronomicon.text.entity.dreadling.2", "DREADLING");
        page("ENTITY_DREAD_SPAWN_1", 3, 2, "necronomicon.information.entities", tex("dread-spawn"), "necronomicon.text.entity.dreadspawn.1", "DREAD_SPAWN");
        page("ENTITY_DREAD_SPAWN_2", 4, 2, "necronomicon.information.entities", Icon.NONE, "necronomicon.text.entity.dreadspawn.2", "DREAD_SPAWN");
        page("ENTITY_DEMON_ANIMALS_1", 5, 2, "necronomicon.information.entities", tex("demon-animals"), "necronomicon.text.entity.demonanimals.1", "DEMON_ANIMAL");
        page("ENTITY_DEMON_ANIMALS_2", 6, 2, "necronomicon.information.entities", Icon.NONE, "necronomicon.text.entity.demonanimals.2", "DEMON_ANIMAL");
        page("ENTITY_SPAWN_OF_CHAGAROTH_1", 7, 2, "necronomicon.information.entities", tex("spawn-of-chagaroth"), "necronomicon.text.entity.chagarothspawn.1", "SPAWN_OF_CHAGAROTH");
        page("ENTITY_SPAWN_OF_CHAGAROTH_2", 8, 2, "necronomicon.information.entities", Icon.NONE, "necronomicon.text.entity.chagarothspawn.2", "SPAWN_OF_CHAGAROTH");
        page("ENTITY_FIST_OF_CHAGAROTH_1", 9, 2, "necronomicon.information.entities", tex("fist-of-chagaroth"), "necronomicon.text.entity.chagarothfist.1", "FIST_OF_CHAGAROTH");
        page("ENTITY_FIST_OF_CHAGAROTH_2", 10, 2, "necronomicon.information.entities", Icon.NONE, "necronomicon.text.entity.chagarothfist.2", "FIST_OF_CHAGAROTH");
        page("ENTITY_DREADGUARD_1", 11, 2, "necronomicon.information.entities", tex("dreadguard"), "necronomicon.text.entity.dreadguard.1", "DREADGUARD");
        page("ENTITY_DREADGUARD_2", 12, 2, "necronomicon.information.entities", Icon.NONE, "necronomicon.text.entity.dreadguard.2", "DREADGUARD");
        page("ENTITY_CHAGAROTH_1", 13, 2, "necronomicon.information.entities", tex("chagaroth"), "necronomicon.text.entity.chagaroth.1", null);
        page("ENTITY_CHAGAROTH_2", 14, 2, "necronomicon.information.entities", Icon.NONE, "necronomicon.text.entity.chagaroth.2", null);
        page("ENTITY_DREADED_GHOUL_1", 15, 2, "necronomicon.information.entities", tex("ghoul"), "necronomicon.text.entity.dreadedghoul.1", "DREADED_GHOUL");
        page("ENTITY_DREADED_GHOUL_2", 16, 2, "necronomicon.information.entities", Icon.NONE, "necronomicon.text.entity.dreadedghoul.2", "DREADED_GHOUL");
        page("ENTITY_DREADLANDS_SHOGGOTH_1", 17, 2, "necronomicon.information.entities", tex("lesser-shoggoth"), "necronomicon.text.entity.lessershoggoth.1", "SHOGGOTH");
        page("ENTITY_DREADLANDS_SHOGGOTH_2", 18, 2, "necronomicon.information.entities", Icon.NONE, "necronomicon.text.entity.lessershoggoth.2", "SHOGGOTH");
        page("CRAFTING_DREADIUM_1", 1, 2, "necronomicon.information.specialmaterials", grid("abyssalcraft:block_of_dreadium", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.dreadium.1", null);
        page("CRAFTING_DREADIUM_2", 2, 2, "necronomicon.information.specialmaterials", Icon.NONE, "necronomicon.text.crafting.dreadium.2", null);
        page("CRAFTING_CRYSTALLIZER_1", 3, 2, "necronomicon.information.specialmaterials", grid("abyssalcraft:crystallizer_idle", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.crystallizer.1", null);
        page("CRAFTING_CRYSTALLIZER_2", 4, 2, "necronomicon.information.specialmaterials", Icon.NONE, "necronomicon.text.crafting.crystallizer.2", null);
        page("CRAFTING_DREAD_CLOTH", 5, 2, "necronomicon.information.specialmaterials", grid("abyssalcraft:dread_cloth", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.dreadcloth", null);
        page("CRAFTING_DREADIUM_PLATE", 6, 2, "necronomicon.information.specialmaterials", grid("abyssalcraft:dreadium_plate", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.dreadplate", null);
        page("CRAFTING_DREADIUM_HILT", 7, 2, "necronomicon.information.specialmaterials", grid("abyssalcraft:dreadium_katana_hilt", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.dreadiumhilt", null);
        page("CRAFTING_DREADIUM_BLADE", 8, 2, "necronomicon.information.specialmaterials", grid("abyssalcraft:dreadium_katana_blade", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.dreadiumblade", null);
        page("CRAFTING_SKIN_OF_OMOTHOL", 9, 2, "necronomicon.information.specialmaterials", grid("abyssalcraft:skin_of_omothol", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.skin_omt", "OMOTHOL");
        page("CRAFTING_NECRONOMICON_O", 10, 2, "necronomicon.information.specialmaterials", grid("abyssalcraft:omothol_necronomicon", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.necro_o", "OMOTHOL");
        page("CRAFTING_DREADIUM_SAMURAI_HELMET", 1, 2, "necronomicon.information.armortools", grid("abyssalcraft:dreadium_samurai_helmet", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.dreadiumshelmet", null);
        page("CRAFTING_DREADIUM_SAMURAI_CHESTPLATE", 2, 2, "necronomicon.information.armortools", grid("abyssalcraft:dreadium_samurai_chestplate", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.dreadiumsplate", null);
        page("CRAFTING_DREADIUM_SAMURAI_LEGGINGS", 3, 2, "necronomicon.information.armortools", grid("abyssalcraft:dreadium_samurai_leggings", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.dreadiumslegs", null);
        page("CRAFTING_DREADIUM_SAMURAI_BOOTS", 4, 2, "necronomicon.information.armortools", grid("abyssalcraft:dreadium_samurai_boots", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.dreadiumsboots", null);
        page("CRAFTING_DREADIUM_KATANA", 5, 2, "necronomicon.information.armortools", grid("abyssalcraft:dreadium_katana", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.dreadiumkatana", null);
        page("DREAD_PLAGUE_INFO_1", 1, 2, "necronomicon.information.dreadplague", Icon.NONE, "necronomicon.text.dreadplague.1", "DREAD_PLAGUE");
        page("DREAD_PLAGUE_INFO_2", 2, 2, "necronomicon.information.dreadplague", grid("abyssalcraft:dread_plague_antidote", null, null, null, null, null, null, null, null, null), "necronomicon.text.dreadplague.2", "DREAD_PLAGUE");
        page("INFORMATION_DREADLANDS", 1, 2, "necronomicon.information.dreadlands.title", Icon.NONE, "necronomicon.text.dreadlands", null);
        page("LAIR_OF_CHAGAROTH_1", 1, 2, "necronomicon.information.structures", tex("structures/lair_entrance"), "necronomicon.text.wip", null);
        page("BIOME_DREADLANDS", 1, 2, "necronomicon.information.biomes", tex("biomes/dreadlands"), "necronomicon.text.wip", null);
        page("BIOME_DREADLANDS_MOUNTAINS", 2, 2, "necronomicon.information.biomes", tex("biomes/dreadlands_mountains"), "necronomicon.text.wip", null);
        page("BIOME_DREADLANDS_FOREST", 3, 2, "necronomicon.information.biomes", tex("biomes/dreadlands_forest"), "necronomicon.text.wip", null);
        page("BIOME_DREADLANDS_OCEAN", 4, 2, "necronomicon.information.biomes", tex("biomes/dreadlands_ocean"), "necronomicon.text.wip", null);
        page("MATERIAL_OMOTHOL_STONE", 1, 3, "necronomicon.information.materials", item("abyssalcraft:omothol_stone"), "necronomicon.text.materials.omotholstone.1", null);
        page("MATERIAL_ETHAXIUM_1", 3, 3, "necronomicon.information.materials", item("abyssalcraft:ethaxium"), "necronomicon.text.materials.ethaxium.1", null);
        page("MATERIAL_ETHAXIUM_2", 4, 3, "necronomicon.information.materials", Icon.NONE, "necronomicon.text.materials.ethaxium.2", null);
        page("MATERIAL_DARK_ETHAXIUM_1", 5, 3, "necronomicon.information.materials", item("abyssalcraft:dark_ethaxium_brick"), "necronomicon.text.materials.darkethaxium.1", null);
        page("PROGRESSION_OMOTHOL_1", 1, 3, "necronomicon.information.progression", Icon.NONE, "necronomicon.text.omothol.progression.1", null);
        page("PROGRESSION_OMOTHOL_2", 2, 3, "necronomicon.information.progression", Icon.NONE, "necronomicon.text.omothol.progression.2", null);
        page("ENTITY_REMNANT_1", 1, 3, "necronomicon.information.entities", tex("remnant"), "necronomicon.text.entity.remnant.1", null);
        page("ENTITY_REMNANT_2", 2, 3, "necronomicon.information.entities", Icon.NONE, "necronomicon.text.entity.remnant.2", null);
        page("ENTITY_OMOTHOL_GHOUL_1", 3, 3, "necronomicon.information.entities", tex("ghoul"), "necronomicon.text.entity.omotholghoul.1", "OMOTHOL_GHOUL");
        page("ENTITY_OMOTHOL_GHOUL_2", 4, 3, "necronomicon.information.entities", Icon.NONE, "necronomicon.text.entity.omotholghoul.2", "OMOTHOL_GHOUL");
        page("ENTITY_MINION_OF_THE_GATEKEEPER_1", 5, 3, "necronomicon.information.entities", tex("minion-of-the-gatekeeper"), "necronomicon.text.entity.gatekeeperminion.1", "MINION_OF_THE_GATEKEEPER");
        page("ENTITY_MINION_OF_THE_GATEKEEPER_2", 6, 3, "necronomicon.information.entities", Icon.NONE, "necronomicon.text.entity.gatekeeperminion.2", "MINION_OF_THE_GATEKEEPER");
        page("ENTITY_JZAHAR_1", 7, 3, "necronomicon.information.entities", tex("jzahar"), "necronomicon.text.entity.jzahar.1", null);
        page("ENTITY_JZAHAR_2", 8, 3, "necronomicon.information.entities", Icon.NONE, "necronomicon.text.entity.jzahar.2", null);
        page("ENTITY_OMOTHOL_SHOGGOTH_1", 9, 3, "necronomicon.information.entities", tex("lesser-shoggoth"), "necronomicon.text.entity.lessershoggoth.1", "SHOGGOTH");
        page("ENTITY_OMOTHOL_SHOGGOTH_2", 10, 3, "necronomicon.information.entities", Icon.NONE, "necronomicon.text.entity.lessershoggoth.2", "SHOGGOTH");
        page("CRAFTING_LIFE_CRYSTAL_1", 1, 3, "necronomicon.information.specialmaterials", grid("abyssalcraft:life_crystal", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.lifecrystal.1", null);
        page("CRAFTING_LIFE_CRYSTAL_2", 2, 3, "necronomicon.information.specialmaterials", Icon.NONE, "necronomicon.text.crafting.lifecrystal.2", null);
        page("CRAFTING_ETHAXIUM_INGOT_1", 3, 3, "necronomicon.information.specialmaterials", grid("abyssalcraft:ethaxium_ingot", "abyssalcraft:ethaxium_brick", "abyssalcraft:ethaxium_brick", "abyssalcraft:ethaxium_brick", "abyssalcraft:ethaxium_brick", "abyssalcraft:life_crystal", "abyssalcraft:ethaxium_brick", "abyssalcraft:ethaxium_brick", "abyssalcraft:ethaxium_brick", "abyssalcraft:ethaxium_brick"), "necronomicon.text.crafting.ethaxiumingot.1", null);
        page("CRAFTING_ETHAXIUM_INGOT_2", 4, 3, "necronomicon.information.specialmaterials", Icon.NONE, "necronomicon.text.crafting.ethaxiumingot.2", null);
        page("CRAFTING_ETHAXIUM_PILLAR", 5, 3, "necronomicon.information.specialmaterials", grid("abyssalcraft:ethaxium_pillar", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.ethaxiumpillar", null);
        page("CRAFTING_DARK_ETHAXIUM_PILLAR", 6, 3, "necronomicon.information.specialmaterials", grid("abyssalcraft:dark_ethaxium_pillar", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.darkethaxiumpillar", null);
        page("CRAFTING_COIN", 7, 3, "necronomicon.information.specialmaterials", grid("abyssalcraft:coin", null, "minecraft:iron_ingot", null, "minecraft:iron_ingot", "minecraft:flint", "minecraft:iron_ingot", null, "minecraft:iron_ingot", null), "necronomicon.text.crafting.coin", null);
        page("CRAFTING_CRYSTAL_BAG_1", 9, 3, "necronomicon.information.specialmaterials", grid("abyssalcraft:small_crystal_bag", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.crystalbag.1", null);
        page("CRAFTING_CRYSTAL_BAG_2", 10, 3, "necronomicon.information.specialmaterials", Icon.NONE, "necronomicon.text.crafting.crystalbag.2", null);
        page("CRAFTING_MATERIALIZER_1", 11, 3, "necronomicon.information.specialmaterials", grid("abyssalcraft:materializer", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.materializer.1", null);
        page("CRAFTING_MATERIALIZER_2", 12, 3, "necronomicon.information.specialmaterials", Icon.NONE, "necronomicon.text.crafting.materializer.2", null);
        page("CRAFTING_ABYSSALNOMICON_1", 13, 3, "necronomicon.information.specialmaterials", grid("abyssalcraft:abyssalnomicon", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.abyssalnomicon.1", null);
        page("CRAFTING_ABYSSALNOMICON_2", 14, 3, "necronomicon.information.specialmaterials", Icon.NONE, "necronomicon.text.crafting.abyssalnomicon.2", null);
        page("ITEM_TRANSPORT_TUT_1", 1, 1, "necronomicon.information.itemtransportsystem", item("abyssalcraft:spirit_tablet_shard"), "necronomicon.text.itemtransportsystem.1", null);
        page("ITEM_TRANSPORT_TUT_2", 2, 1, "necronomicon.information.itemtransportsystem", item("abyssalcraft:spirit_tablet"), "necronomicon.text.itemtransportsystem.2", null);
        page("ITEM_TRANSPORT_TUT_3", 3, 1, "necronomicon.information.itemtransportsystem", tex("transport/transport_1"), "necronomicon.text.itemtransportsystem.3", null);
        page("ITEM_TRANSPORT_TUT_4", 4, 1, "necronomicon.information.itemtransportsystem", Icon.NONE, "necronomicon.text.itemtransportsystem.4", null);
        page("ITEM_TRANSPORT_TUT_5", 5, 1, "necronomicon.information.itemtransportsystem", Icon.NONE, "necronomicon.text.itemtransportsystem.5", null);
        page("ITEM_TRANSPORT_TUT_6", 6, 1, "necronomicon.information.itemtransportsystem", tex("transport/transport_2"), "necronomicon.text.itemtransportsystem.6", null);
        page("ITEM_TRANSPORT_TUT_7", 7, 1, "necronomicon.information.itemtransportsystem", Icon.NONE, "necronomicon.text.itemtransportsystem.7", null);
        page("ITEM_TRANSPORT_TUT_8", 8, 1, "necronomicon.information.itemtransportsystem", item("abyssalcraft:spirit_altar"), "necronomicon.text.itemtransportsystem.8", null);
        page("ITEM_TRANSPORT_TUT_9", 9, 1, "necronomicon.information.itemtransportsystem", tex("transport/transport_3"), "necronomicon.text.itemtransportsystem.9", null);
        page("ITEM_TRANSPORT_TUT_10", 10, 1, "necronomicon.information.itemtransportsystem", Icon.NONE, "necronomicon.text.itemtransportsystem.10", null);
        page("INFORMATION_OMOTHOL", 1, 3, "necronomicon.information.omothol.title", Icon.NONE, "necronomicon.text.omothol", null);
        page("BIOME_OMOTHOL", 1, 3, "necronomicon.information.biomes", tex("biomes/omothol"), "necronomicon.text.wip", null);
        page("MATERIAL_DARKSTONE_DR_1", 1, 3, "necronomicon.information.materials", item("abyssalcraft:darkstone"), "necronomicon.text.materials.darkstone.1", null);
        page("MATERIAL_DARKSTONE_DR_2", 2, 3, "necronomicon.information.materials", Icon.NONE, "necronomicon.text.materials.darkstone.2", null);
        page("PROGRESSION_DARK_REALM_1", 1, 3, "necronomicon.information.progression", Icon.NONE, "necronomicon.text.darkrealm.progression.1", null);
        page("PROGRESSION_DARK_REALM_2", 2, 3, "necronomicon.information.progression", Icon.NONE, "necronomicon.text.darkrealm.progression.2", null);
        page("ENTITY_SHADOW_CREATURE_DR_1", 1, 3, "necronomicon.information.entities", tex("shadow-creature"), "necronomicon.text.entity.shadowcreature.1", "SHADOW_CREATURE");
        page("ENTITY_SHADOW_CREATURE_DR_2", 2, 3, "necronomicon.information.entities", Icon.NONE, "necronomicon.text.entity.shadowcreature.2", "SHADOW_CREATURE");
        page("ENTITY_SHADOW_MONSTER_DR_1", 3, 3, "necronomicon.information.entities", tex("shadow-monster"), "necronomicon.text.entity.shadowmonster.1", "SHADOW_MONSTER");
        page("ENTITY_SHADOW_MONSTER_DR_2", 4, 3, "necronomicon.information.entities", Icon.NONE, "necronomicon.text.entity.shadowmonster.2", "SHADOW_MONSTER");
        page("ENTITY_SHADOW_BEAST_DR_1", 5, 3, "necronomicon.information.entities", tex("shadow-beast"), "necronomicon.text.entity.shadowbeast.1", "SHADOW_BEAST");
        page("ENTITY_SHADOW_BEAST_DR_2", 6, 3, "necronomicon.information.entities", Icon.NONE, "necronomicon.text.entity.shadowbeast.2", "SHADOW_BEAST");
        page("ENTITY_SACTHOTH_1", 7, 3, "necronomicon.information.entities", tex("sacthoth"), "necronomicon.text.entity.sacthoth.1", null);
        page("ENTITY_SACTHOTH_2", 8, 3, "necronomicon.information.entities", Icon.NONE, "necronomicon.text.entity.sacthoth.2", null);
        page("ENTITY_SHADOW_GHOUL_1", 9, 3, "necronomicon.information.entities", tex("ghoul"), "necronomicon.text.entity.shadowghoul.1", "SHADOW_GHOUL");
        page("ENTITY_SHADOW_GHOUL_2", 10, 3, "necronomicon.information.entities", Icon.NONE, "necronomicon.text.entity.shadowghoul.2", "SHADOW_GHOUL");
        page("ENTITY_SHADOW_SHOGGOTH_1", 11, 3, "necronomicon.information.entities", tex("lesser-shoggoth"), "necronomicon.text.entity.lessershoggoth.1", "SHOGGOTH");
        page("ENTITY_SHADOW_SHOGGOTH_2", 12, 3, "necronomicon.information.entities", Icon.NONE, "necronomicon.text.entity.lessershoggoth.2", "SHOGGOTH");
        page("INFORMATION_DARK_REALM", 1, 3, "necronomicon.information.darkrealm.title", Icon.NONE, "necronomicon.text.darkrealm", null);
        page("BIOME_DARK_REALM", 1, 3, "necronomicon.information.biomes", tex("biomes/dark_realm"), "necronomicon.text.wip", null);
        page("CRAFTING_PORTAL_ANCHOR_1", 1, 4, "necronomicon.information.abyssalnomicon", grid("abyssalcraft:portal_anchor", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.portalanchor.1", null);
        page("CRAFTING_PORTAL_ANCHOR_2", 2, 4, "necronomicon.information.abyssalnomicon", Icon.NONE, "necronomicon.text.crafting.portalanchor.2", null);
        page("RITUAL_TUT_1", 1, 0, "necronomicon.gettingstarted", tex("ritual_1"), "necronomicon.text.rituals.1", null);
        page("RITUAL_TUT_2", 2, 0, "necronomicon.gettingstarted", Icon.NONE, "necronomicon.text.rituals.2", null);
        page("RITUAL_TUT_3", 3, 0, "necronomicon.gettingstarted", tex("ritual_2"), "necronomicon.text.rituals.3", null);
        page("RITUAL_TUT_4", 4, 0, "necronomicon.gettingstarted", tex("blank"), "necronomicon.text.rituals.4", null);
        page("RITUAL_TUT_5", 5, 0, "necronomicon.gettingstarted", tex("ritual_3"), "necronomicon.text.rituals.5", null);
        page("RITUAL_TUT_6", 6, 0, "necronomicon.gettingstarted", Icon.NONE, "necronomicon.text.rituals.6", null);
        page("RITUAL_TUT_7", 7, 0, "necronomicon.gettingstarted", Icon.NONE, "necronomicon.text.rituals.7", null);
        page("MATERIAL_RITUAL_ALTAR", 1, 0, "necronomicon.information.materials", item("abyssalcraft:ritual_altar_stone"), "necronomicon.text.materials.ritualaltar.1", null);
        page("MATERIAL_RITUAL_PEDESTAL", 2, 0, "necronomicon.information.materials", item("abyssalcraft:ritual_pedestal_stone"), "necronomicon.text.materials.ritualpedestal.1", null);
        page("MATERIAL_MONOLITH_STONE_1", 3, 0, "necronomicon.information.materials", item("abyssalcraft:monolith_stone"), "necronomicon.text.materials.monolithstone.1", null);
        page("MATERIAL_MONOLITH_STONE_2", 1, 0, "necronomicon.information.materials", item("abyssalcraft:monolith_stone"), "necronomicon.text.materials.monolithstone.1", null);
        page("CRAFTING_ENERGY_PEDESTAL_1", 1, 0, "necronomicon.information.specialmaterials", grid("abyssalcraft:energy_pedestal", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.energypedestal.1", null);
        page("CRAFTING_ENERGY_PEDESTAL_2", 2, 0, "necronomicon.information.specialmaterials", Icon.NONE, "necronomicon.text.crafting.energypedestal.2", null);
        page("CRAFTING_MONOLITH_PILLAR", 3, 0, "necronomicon.information.specialmaterials", grid("abyssalcraft:monolith_pillar", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.monolithpillar.1", null);
        page("CRAFTING_RITUAL_CHARM", 4, 0, "necronomicon.information.specialmaterials", grid("abyssalcraft:ritual_charm", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.ritualcharm.1", null);
        page("CRAFTING_SACRIFICIAL_ALTAR_1", 5, 0, "necronomicon.information.specialmaterials", grid("abyssalcraft:sacrificial_altar", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.sacrificialaltar.1", null);
        page("CRAFTING_SACRIFICIAL_ALTAR_2", 6, 0, "necronomicon.information.specialmaterials", Icon.NONE, "necronomicon.text.crafting.sacrificialaltar.2", null);
        page("CRAFTING_ENERGY_COLLECTOR", 7, 0, "necronomicon.information.specialmaterials", grid("abyssalcraft:energy_collector", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.energycollector", null);
        page("CRAFTING_ENERGY_RELAY", 8, 0, "necronomicon.information.specialmaterials", grid("abyssalcraft:energy_relay", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.energyrelay", null);
        page("CRAFTING_RENDING_PEDESTAL", 9, 0, "necronomicon.information.specialmaterials", grid("abyssalcraft:rending_pedestal", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.rendingpedestal", null);
        page("CRAFTING_STONE_TABLET", 10, 0, "necronomicon.information.specialmaterials", grid("abyssalcraft:stone_tablet", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.stonetablet", null);
        page("CRAFTING_STATE_TRANSFORMER_1", 11, 0, "necronomicon.information.specialmaterials", grid("abyssalcraft:state_transformer", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.statetransformer.1", null);
        page("CRAFTING_STATE_TRANSFORMER_2", 12, 0, "necronomicon.information.specialmaterials", Icon.NONE, "necronomicon.text.crafting.statetransformer.2", null);
        page("CRAFTING_ENERGY_DEPOSITIONER_1", 13, 0, "necronomicon.information.specialmaterials", grid("abyssalcraft:energy_depositioner", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.energydepositioner.1", null);
        page("CRAFTING_ENERGY_DEPOSITIONER_2", 14, 0, "necronomicon.information.specialmaterials", Icon.NONE, "necronomicon.text.crafting.energydepositioner.2", null);
        page("PE_TUT_1", 1, 0, "necronomicon.potentialenergy", Icon.NONE, "necronomicon.text.pe.1", null);
        page("PE_TUT_2", 2, 0, "necronomicon.potentialenergy", tex("pe/shoggoth_lair"), "necronomicon.text.pe.2", null);
        page("PE_TUT_3", 3, 0, "necronomicon.potentialenergy", tex("pe/monoliths"), "necronomicon.text.pe.3", null);
        page("PE_TUT_4", 4, 0, "necronomicon.potentialenergy", Icon.NONE, "necronomicon.text.pe.4", null);
        page("PE_TUT_5", 5, 0, "necronomicon.potentialenergy", tex("pe/shoggoth_infestation"), "necronomicon.text.pe.5", null);
        page("PE_TUT_6", 6, 0, "necronomicon.potentialenergy", Icon.NONE, "necronomicon.text.pe.6", null);
        page("PE_TUT_7", 7, 0, "necronomicon.potentialenergy", tex("pe/statues"), "necronomicon.text.pe.7", null);
        page("PE_TUT_8", 8, 0, "necronomicon.potentialenergy", Icon.NONE, "necronomicon.text.pe.8", null);
        page("PE_TUT_9", 9, 0, "necronomicon.potentialenergy", tex("pe/statue_range"), "necronomicon.text.pe.9", null);
        page("PE_TUT_10", 10, 0, "necronomicon.potentialenergy", tex("pe/statue_range_2"), "necronomicon.text.pe.10", null);
        page("PE_TUT_11", 11, 0, "necronomicon.potentialenergy", tex("pe/energy_depositioner"), "necronomicon.text.pe.11", null);
        page("PE_TUT_12", 12, 0, "necronomicon.potentialenergy", tex("pe/charms"), "necronomicon.text.pe.12", null);
        page("PE_TUT_13", 13, 0, "necronomicon.potentialenergy", tex("pe/energy_pedestal"), "necronomicon.text.pe.13", null);
        page("PE_TUT_14", 14, 0, "necronomicon.potentialenergy", tex("pe/sacrificial_altar"), "necronomicon.text.pe.14", null);
        page("PE_TUT_15", 15, 0, "necronomicon.potentialenergy", tex("pe/energy_collector"), "necronomicon.text.pe.15", null);
        page("PE_TUT_16", 16, 0, "necronomicon.potentialenergy", tex("pe/energy_relay"), "necronomicon.text.pe.16", null);
        page("PE_TUT_17", 17, 0, "necronomicon.potentialenergy", tex("pe/relays"), "necronomicon.text.pe.17", null);
        page("PE_TUT_18", 18, 0, "necronomicon.potentialenergy", tex("pe/energy_container"), "necronomicon.text.pe.18", null);
        page("PE_TUT_19", 19, 0, "necronomicon.potentialenergy", Icon.NONE, "necronomicon.text.pe.19", null);
        page("PLACES_OF_POWER_INFO_1", 1, 0, "necronomicon.information", Icon.NONE, "necronomicon.text.placesofpower.1", null);
        page("PLACES_OF_POWER_INFO_2", 2, 0, "necronomicon.information", Icon.NONE, "necronomicon.text.placesofpower.2", null);
        page("IDOLS_INFO", 1, 0, "necronomicon.information.idols", Icon.NONE, "necronomicon.text.idols.info", null);
        page("MATERIAL_IDOL_OF_FADING", 2, 0, "necronomicon.information.idols", item("abyssalcraft:idol_of_fading"), "necronomicon.text.materials.idoloffading", null);
        page("CRAFTING_ODB_CORE", 1, 0, "necronomicon.information.specialmaterials", grid("abyssalcraft:odb_core", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.odbcore", null);
        page("CRAFTING_ODB", 2, 0, "necronomicon.information.specialmaterials", grid("abyssalcraft:oblivion_deathbomb", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.odb", null);
        page("CRAFTING_CARBON_CLUSTER", 3, 0, "necronomicon.information.specialmaterials", grid("abyssalcraft:carbon_cluster", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.carboncluster", null);
        page("CRAFTING_DENSE_CARBON_CLUSTER", 4, 0, "necronomicon.information.specialmaterials", grid("abyssalcraft:dense_carbon_cluster", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.densecarboncluster", null);
        page("CRAFTING_CRATE", 5, 0, "necronomicon.information.specialmaterials", grid("abyssalcraft:wooden_crate", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.crate", null);
        page("ENCHANTMENT_LIGHT_PIERCE", 1, 0, "necronomicon.information.enchantments", item("minecraft:enchanted_book"), "necronomicon.text.enchantment.lightpierce", "SHADOW_MOBS");
        page("ENCHANTMENT_IRON_WALL", 2, 0, "necronomicon.information.enchantments", item("minecraft:enchanted_book"), "necronomicon.text.enchantment.ironwall", null);
        page("ENCHANTMENT_SAPPING", 3, 0, "necronomicon.information.enchantments", item("minecraft:enchanted_book"), "necronomicon.text.enchantment.sapping", null);
        page("ENCHANTMENT_MULTI_REND", 4, 0, "necronomicon.information.enchantments", item("minecraft:enchanted_book"), "necronomicon.text.enchantment.multirend", null);
        page("ENCHANTMENT_BLINDING_LIGHT", 5, 0, "necronomicon.information.enchantments", item("minecraft:enchanted_book"), "necronomicon.text.enchantment.blindinglight", null);
        page("CRAFTING_DECORATIVE_AZATHOTH_STATUE", 1, 0, "necronomicon.information.decorativestatues", grid("abyssalcraft:decorative_azathoth_statue", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.decorativeazathothstatue", null);
        page("CRAFTING_DECORATIVE_CTHULHU_STATUE", 2, 0, "necronomicon.information.decorativestatues", grid("abyssalcraft:decorative_cthulhu_statue", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.decorativecthulhustatue", null);
        page("CRAFTING_DECORATIVE_HASTUR_STATUE", 3, 0, "necronomicon.information.decorativestatues", grid("abyssalcraft:decorative_hastur_statue", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.decorativehasturstatue", null);
        page("CRAFTING_DECORATIVE_JZAHAR_STATUE", 4, 0, "necronomicon.information.decorativestatues", grid("abyssalcraft:decorative_jzahar_statue", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.decorativejzaharstatue", null);
        page("CRAFTING_DECORATIVE_NYARLATHOTEP_STATUE", 5, 0, "necronomicon.information.decorativestatues", grid("abyssalcraft:decorative_nyarlathotep_statue", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.decorativenyarlathotepstatue", null);
        page("CRAFTING_DECORATIVE_YOG_SOTHOTH_STATUE", 6, 0, "necronomicon.information.decorativestatues", grid("abyssalcraft:decorative_yog_sothoth_statue", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.decorativeyogsothothstatue", null);
        page("CRAFTING_DECORATIVE_SHUB_NIGGURATH_STATUE", 7, 0, "necronomicon.information.decorativestatues", grid("abyssalcraft:decorative_shub_niggurath_statue", null, null, null, null, null, null, null, null, null), "necronomicon.text.crafting.decorativeshubniggurathstatue", null);
        page("SPELL_TUT_1", 1, 0, "necronomicon.gettingstarted", Icon.NONE, "necronomicon.text.spells.1", null);
        page("SPELL_TUT_2", 2, 0, "necronomicon.gettingstarted", Icon.NONE, "necronomicon.text.spells.2", null);
        page("SPELL_TUT_3", 1, 0, "necronomicon.information.casting", Icon.NONE, "necronomicon.text.spells.3", null);
        page("MATERIAL_BASIC_SCROLL", 1, 0, "necronomicon.information.materials", item("abyssalcraft:basic_scroll"), "necronomicon.text.wip", null);
        page("MATERIAL_LESSER_SCROLL", 2, 0, "necronomicon.information.materials", item("abyssalcraft:lesser_scroll"), "necronomicon.text.wip", null);
        page("MATERIAL_MODERATE_SCROLL", 3, 0, "necronomicon.information.materials", item("abyssalcraft:moderate_scroll"), "necronomicon.text.wip", null);
        page("MATERIAL_GREATER_SCROLL", 4, 0, "necronomicon.information.materials", item("abyssalcraft:greater_scroll"), "necronomicon.text.wip", null);
        page("MATERIAL_ANTIMATTER_SCROLL", 5, 0, "necronomicon.information.materials", item("abyssalcraft:antimatter_scroll"), "necronomicon.text.wip", null);
        page("MATERIAL_OBLIVION_SCROLL", 6, 0, "necronomicon.information.materials", item("abyssalcraft:oblivion_scroll"), "necronomicon.text.wip", null);
        page("INFORMATION_ABYSSALCRAFT_PAGE_1", 1, 0, "necronomicon.information.ac", tex("abyssalcraft_1"), "necronomicon.text.abyssalcraft.1", null);
        page("INFORMATION_ABYSSALCRAFT_PAGE_2", 2, 0, "necronomicon.information.ac", tex("blank"), "necronomicon.text.abyssalcraft.2", null);
        page("INFORMATION_ABYSSALCRAFT_PAGE_3", 3, 0, "necronomicon.information.ac", tex("abyssalcraft_2"), "necronomicon.text.abyssalcraft.3", null);
        page("INFORMATION_ABYSSALCRAFT_PAGE_4", 4, 0, "necronomicon.information.ac", tex("blank"), "necronomicon.text.abyssalcraft.4", null);
        page("INFORMATION_ABYSSALCRAFT_PAGE_5", 5, 0, "necronomicon.information.ac", tex("abyssalcraft_3"), "necronomicon.text.abyssalcraft.5", null);
        page("INFORMATION_ABYSSALCRAFT_PAGE_6", 6, 0, "necronomicon.information.ac", tex("blank"), "necronomicon.text.abyssalcraft.6", null);
        page("INFORMATION_NECRONOMICON_PAGE_1", 1, 0, "necronomicon.huh", Icon.NONE, "necronomicon.text.necronomicon.1", null);
        page("INFORMATION_NECRONOMICON_PAGE_2", 2, 0, "necronomicon.huh", Icon.NONE, "necronomicon.text.necronomicon.2", null);
        page("INFORMATION_NECRONOMICON_PAGE_3", 3, 0, "necronomicon.huh", Icon.NONE, "necronomicon.text.necronomicon.3", null);
        page("INFORMATION_NECRONOMICON_PAGE_4", 4, 0, "necronomicon.huh", Icon.NONE, "necronomicon.text.necronomicon.4", null);
        page("INFORMATION_ABYSSALNOMICON_PAGE_1", 1, 4, "necronomicon.huh", Icon.NONE, "necronomicon.text.abyssalnomicon.1", null);
        page("INFORMATION_ABYSSALNOMICON_PAGE_2", 2, 4, "necronomicon.huh", Icon.NONE, "necronomicon.text.abyssalnomicon.2", null);
        page("INFORMATION_KNOWLEDGE_PAGE_1", 1, 0, "necronomicon.information.knowledge", Icon.NONE, "necronomicon.text.knowledge.1", null);
        page("INFORMATION_KNOWLEDGE_PAGE_2", 2, 0, "necronomicon.information.knowledge", Icon.NONE, "necronomicon.text.knowledge.2", null);
        page("INFORMATION_KNOWLEDGE_PAGE_3", 3, 0, "necronomicon.information.knowledge", Icon.NONE, "necronomicon.text.knowledge.3", null);
        page("INFORMATION_KNOWLEDGE_PAGE_4", 4, 0, "necronomicon.information.knowledge", Icon.NONE, "necronomicon.text.aklo", "ALWAYS_LOCKED");
        page("INFORMATION_MACHINE_1", 1, 0, "necronomicon.information.machines", item("minecraft:anvil"), "necronomicon.text.machines.1", null);
        page("INFORMATION_MACHINE_2", 2, 1, "necronomicon.information.machines", item("abyssalcraft:transmutator_idle"), "necronomicon.text.machines.2", "getBookResearch(1)");
        page("INFORMATION_MACHINE_3", 3, 2, "necronomicon.information.machines", item("abyssalcraft:crystallizer_idle"), "necronomicon.text.machines.3", "getBookResearch(2)");
        page("INFORMATION_MACHINE_4", 4, 3, "necronomicon.information.machines", item("abyssalcraft:materializer"), "necronomicon.text.machines.4", "getBookResearch(3)");
        page("INFORMATION_RITUAL_CHARMS_1", 1, 0, "necronomicon.information.ritualcharms", Icon.NONE, "necronomicon.text.ritualcharms.1", null);
        page("INFORMATION_RITUAL_CHARMS_2", 2, 0, "necronomicon.information.ritualcharms", tex("pe/amplified_statues"), "necronomicon.text.ritualcharms.2", null);
        page("PE_UPGRADING_1", 1, 0, "necronomicon.information.upgradingpe", tex("pe/rings"), "necronomicon.text.peupgrading.1", null);
        page("PE_UPGRADING_2", 2, 0, "necronomicon.information.upgradingpe", grid("abyssalcraft:ring", null, null, null, null, null, null, null, null, null), "necronomicon.text.peupgrading.2", null);
        page("PE_UPGRADING_3", 3, 0, "necronomicon.information.upgradingpe", tex("pe/tiers"), "necronomicon.text.peupgrading.3", null);
        page("INLINE_NecronomiconText_LABEL_INFORMATION_ABYSSALNOMICON", 1, 4, "necronomicon.information.abyssalnomicon", Icon.NONE, "necronomicon.text.abyssalnomicon_info", null);

        page("PATRONS_1", 1, 0, "necronomicon.patrons", tex("missing"), "Nobody :/", null);
        chapter("OUTER_GODS", "outergods", 0, "necronomicon.information.outergods", null);
        chapter("GREAT_OLD_ONES", "greatoldones", 0, "necronomicon.information.goo", null);
        chapter("ABYSSAL_WASTELAND_PLAGUE", "coraliumplague", 1, "necronomicon.information.coraliumplague", "CORALIUM_PLAGUE");
        chapter("DREADLANDS_PLAGUE", "dreadplague", 2, "necronomicon.information.dreadplague", "DREAD_PLAGUE");
        chapter("ITEM_TRANSPORT_SYSTEM", "itemtransportsystem", 1, "necronomicon.information.itemtransportsystem", "getBookResearch(1)");
        chapter("RITUAL_GETTING_STARTED", "gettingstarted", 0, "necronomicon.gettingstarted", null);
        chapter("RITUAL_MATERIALS", "materials", 0, "necronomicon.information.materials", null);
        chapter("PE_INFO", "information", 0, "necronomicon.information", null);
        chapter("PE_MATERIALS", "materials", 0, "necronomicon.information.materials", null);
        chapter("PE_CRAFTING", "specialmaterials", 0, "necronomicon.information.specialmaterials", null);
        chapter("PLACES_OF_POWER_INFO", "information", 0, "necronomicon.information", null);
        chapter("IDOLS", "idols", 0, "necronomicon.information.idols", null);
        chapter("MISC_CRAFTING", "specialmaterials", 0, "necronomicon.information.specialmaterials", null);
        chapter("MISC_ENCHANTMENTS", "enchantments", 0, "necronomicon.information.enchantments", null);
        chapter("MISC_STATUES", "decorativestatues", 0, "necronomicon.information.decorativestatues", null);
        chapter("SPELL_GETTING_STARTED", "gettingstarted", 0, "necronomicon.gettingstarted", null);
        chapter("SPELL_CASTING", "casting", 0, "necronomicon.information.casting", null);
        chapter("SPELL_MATERIALS", "materials", 0, "necronomicon.information.materials", null);
        chapter("MACHINES", "machines", 0, "necronomicon.information.machines", null);
        chapter("RITUAL_CHARMS_INFO", "ritualcharminfo", 0, "necronomicon.information.ritualcharms", null);
        chapter("PE_UPGRADING", "upgrading", 0, "necronomicon.information.upgradingpe", null);
        chapter("PATRONS", "patrons", 0, "necronomicon.patrons", null);
        chapter("ABYSSALCRAFT_INFO", "acinfo", 0, "necronomicon.information.ac", null);
        chapter("NECRONOMICON_INFO", "necronomiconinfo", 0, "necronomicon.huh", null);
        chapter("ABYSSALNOMICON_INFO", "abyssalnomiconinfo", 4, "necronomicon.huh", "getBookResearch(4)");
        chapter("KNOWLEDGE_INFO", "knowledgeinfo", 0, "necronomicon.information.knowledge", null);
        chapter("OVERWORLD", "overworld", 0, "necronomicon.information.overworld.title", null);
        chapter("ABYSSAL_WASTELAND", "abyssalwasteland", 1, "necronomicon.information.abyssal.title", "getBookResearch(1)");
        chapter("DREADLANDS", "dreadlands", 2, "necronomicon.information.dreadlands.title", "getBookResearch(2)");
        chapter("OMOTHOL", "omothol", 3, "necronomicon.information.omothol.title", "getBookResearch(3)");
        chapter("DARK_REALM", "darkrealm", 3, "necronomicon.information.darkrealm.title", "getBookResearch(3)");
        chapter("OVERWORLD_PROGRESSION", "overworld", 0, "necronomicon.information.overworld.title", null);
        chapter("ABYSSAL_WASTELAND_PROGRESSION", "abyssalwasteland", 1, "necronomicon.information.abyssal.title", "getBookResearch(1)");
        chapter("DREADLANDS_PROGRESSION", "dreadlands", 2, "necronomicon.information.dreadlands.title", "getBookResearch(2)");
        chapter("OMOTHOL_PROGRESSION", "omothol", 3, "necronomicon.information.omothol.title", "getBookResearch(3)");
        chapter("DARK_REALM_PROGRESSION", "darkrealm", 3, "necronomicon.information.darkrealm.title", "getBookResearch(3)");
        chapter("OVERWORLD_BIOMES", "overworld", 0, "necronomicon.information.overworld.title", null);
        chapter("ABYSSAL_WASTELAND_BIOMES", "abyssalwasteland", 1, "necronomicon.information.abyssal.title", "getBookResearch(1)");
        chapter("DREADLANDS_BIOMES", "dreadlands", 2, "necronomicon.information.dreadlands.title", "getBookResearch(2)");
        chapter("OMOTHOL_BIOMES", "omothol", 3, "necronomicon.information.omothol.title", "getBookResearch(3)");
        chapter("DARK_REALM_BIOMES", "darkrealm", 3, "necronomicon.information.darkrealm.title", "getBookResearch(3)");
        chapter("OVERWORLD_MOBS", "overworld", 0, "necronomicon.information.overworld.title", null);
        chapter("ABYSSAL_WASTELAND_MOBS", "abyssalwasteland", 1, "necronomicon.information.abyssal.title", "getBookResearch(1)");
        chapter("DREADLANDS_MOBS", "dreadlands", 2, "necronomicon.information.dreadlands.title", "getBookResearch(2)");
        chapter("OMOTHOL_MOBS", "omothol", 3, "necronomicon.information.omothol.title", "getBookResearch(3)");
        chapter("DARK_REALM_MOBS", "darkrealm", 3, "necronomicon.information.darkrealm.title", "getBookResearch(3)");
        chapter("OVERWORLD_MATERIALS", "overworld", 0, "necronomicon.information.overworld.title", null);
        chapter("ABYSSAL_WASTELAMD_MATERIALS", "abyssalwasteland", 1, "necronomicon.information.abyssal.title", "getBookResearch(1)");
        chapter("DREADLANDS_MATERIALS", "dreadlands", 2, "necronomicon.information.dreadlands.title", "getBookResearch(2)");
        chapter("OMOTHOL_MATERIALS", "omothol", 3, "necronomicon.information.omothol.title", "getBookResearch(3)");
        chapter("DARK_REALM_MATERIALS", "darkrealm", 3, "necronomicon.information.darkrealm.title", "getBookResearch(3)");
        chapter("OVERWORLD_CRAFTING", "overworld", 0, "necronomicon.information.overworld.title", null);
        chapter("ABYSSAL_WASTELAND_CRAFTING", "abyssalwasteland", 1, "necronomicon.information.abyssal.title", "getBookResearch(1)");
        chapter("DREADLANDS_CRAFTING", "dreadlands", 2, "necronomicon.information.dreadlands.title", "getBookResearch(2)");
        chapter("OMOTHOL_CRAFTING", "omothol", 3, "necronomicon.information.omothol.title", "getBookResearch(3)");
        chapter("ABYSSALNOMICON_CRAFTING", "abyssalnomicon", 4, "necronomicon.information.abyssalnomicon", "getBookResearch(4)");
        chapter("OVERWORLD_ARMORTOOLS", "overworld", 0, "necronomicon.information.overworld.title", null);
        chapter("ABYSSAL_WASTELAND_ARMORTOOLS", "abyssalwasteland", 1, "necronomicon.information.abyssal.title", "getBookResearch(1)");
        chapter("DREADLANDS_ARMORTOOLS", "dreadlands", 2, "necronomicon.information.dreadlands.title", "getBookResearch(2)");
        chapter("OVERWORLD_STRUCTURES", "overworld", 0, "necronomicon.information.overworld.title", null);
        chapter("ABYSSAL_WASTELAND_STRUCTURES", "abyssalwasteland", 1, "necronomicon.information.abyssal.title", "getBookResearch(1)");
        chapter("DREADLANDS_STRUCTURES", "dreadlands", 2, "necronomicon.information.dreadlands.title", "getBookResearch(2)");
        chapter("OMOTHOL_STRUCTURES", "omothol", 3, "necronomicon.information.omothol.title", "getBookResearch(3)");
        chapter("DARK_REALM_STRUCTURES", "darkrealm", 3, "necronomicon.information.darkrealm.title", "getBookResearch(3)");

        addPages("OUTER_GODS", "AZATHOTH_1", "AZATHOTH_2", "NYARLATHOTEP_1", "NYARLATHOTEP_2", "YOG_SOTHOTH_1", "YOG_SOTHOTH_2", "SHUB_NIGGURATH_1", "SHUB_NIGGURATH_2");
        addPages("GREAT_OLD_ONES", "CTHULHU_1", "CTHULHU_2", "HASTUR_1", "HASTUR_2", "JZAHAR_1", "JZAHAR_2");
        addPages("ABYSSAL_WASTELAND_PLAGUE", "CORALIUM_PLAGUE_INFO_1", "CORALIUM_PLAGUE_INFO_2");
        addPages("DREADLANDS_PLAGUE", "DREAD_PLAGUE_INFO_1", "DREAD_PLAGUE_INFO_2");
        addPages("ITEM_TRANSPORT_SYSTEM", "ITEM_TRANSPORT_TUT_1", "ITEM_TRANSPORT_TUT_2", "ITEM_TRANSPORT_TUT_3", "ITEM_TRANSPORT_TUT_4", "ITEM_TRANSPORT_TUT_5", "ITEM_TRANSPORT_TUT_6", "ITEM_TRANSPORT_TUT_7", "ITEM_TRANSPORT_TUT_8", "ITEM_TRANSPORT_TUT_9", "ITEM_TRANSPORT_TUT_10");
        addPages("RITUAL_GETTING_STARTED", "RITUAL_TUT_1", "RITUAL_TUT_2", "RITUAL_TUT_3", "RITUAL_TUT_4", "RITUAL_TUT_5", "RITUAL_TUT_6", "RITUAL_TUT_7");
        addPages("RITUAL_MATERIALS", "MATERIAL_RITUAL_ALTAR", "MATERIAL_RITUAL_PEDESTAL", "MATERIAL_MONOLITH_STONE_1");
        addPages("PE_INFO", "PE_TUT_1", "PE_TUT_2", "PE_TUT_3", "PE_TUT_4", "PE_TUT_5", "PE_TUT_6", "PE_TUT_7", "PE_TUT_8", "PE_TUT_9", "PE_TUT_10", "PE_TUT_11", "PE_TUT_12", "PE_TUT_13", "PE_TUT_14", "PE_TUT_15", "PE_TUT_16", "PE_TUT_17", "PE_TUT_18", "PE_TUT_19");
        addPages("PE_MATERIALS", "MATERIAL_MONOLITH_STONE_2");
        addPages("PE_CRAFTING", "CRAFTING_ENERGY_PEDESTAL_1", "CRAFTING_ENERGY_PEDESTAL_2", "CRAFTING_MONOLITH_PILLAR", "CRAFTING_RITUAL_CHARM", "CRAFTING_SACRIFICIAL_ALTAR_1", "CRAFTING_SACRIFICIAL_ALTAR_2", "CRAFTING_ENERGY_COLLECTOR", "CRAFTING_ENERGY_RELAY", "CRAFTING_RENDING_PEDESTAL", "CRAFTING_STONE_TABLET", "CRAFTING_STATE_TRANSFORMER_1", "CRAFTING_STATE_TRANSFORMER_2", "CRAFTING_ENERGY_DEPOSITIONER_1", "CRAFTING_ENERGY_DEPOSITIONER_2");
        addPages("PLACES_OF_POWER_INFO", "PLACES_OF_POWER_INFO_1", "PLACES_OF_POWER_INFO_2");
        addPages("IDOLS", "IDOLS_INFO", "MATERIAL_IDOL_OF_FADING");
        addPages("MISC_CRAFTING", "CRAFTING_ODB_CORE", "CRAFTING_ODB", "CRAFTING_CARBON_CLUSTER", "CRAFTING_DENSE_CARBON_CLUSTER", "CRAFTING_CRATE");
        addPages("MISC_ENCHANTMENTS", "ENCHANTMENT_LIGHT_PIERCE", "ENCHANTMENT_IRON_WALL", "ENCHANTMENT_SAPPING", "ENCHANTMENT_MULTI_REND", "ENCHANTMENT_BLINDING_LIGHT");
        addPages("MISC_STATUES", "CRAFTING_DECORATIVE_AZATHOTH_STATUE", "CRAFTING_DECORATIVE_CTHULHU_STATUE", "CRAFTING_DECORATIVE_HASTUR_STATUE", "CRAFTING_DECORATIVE_JZAHAR_STATUE", "CRAFTING_DECORATIVE_NYARLATHOTEP_STATUE", "CRAFTING_DECORATIVE_YOG_SOTHOTH_STATUE", "CRAFTING_DECORATIVE_SHUB_NIGGURATH_STATUE");
        addPages("SPELL_GETTING_STARTED", "SPELL_TUT_1", "SPELL_TUT_2");
        addPages("SPELL_CASTING", "SPELL_TUT_3");
        addPages("SPELL_MATERIALS", "MATERIAL_BASIC_SCROLL", "MATERIAL_LESSER_SCROLL", "MATERIAL_MODERATE_SCROLL", "MATERIAL_GREATER_SCROLL", "MATERIAL_ANTIMATTER_SCROLL", "MATERIAL_OBLIVION_SCROLL");
        addPages("MACHINES", "INFORMATION_MACHINE_1", "INFORMATION_MACHINE_2", "INFORMATION_MACHINE_3", "INFORMATION_MACHINE_4");
        addPages("RITUAL_CHARMS_INFO", "INFORMATION_RITUAL_CHARMS_1", "INFORMATION_RITUAL_CHARMS_2");
        addPages("PE_UPGRADING", "PE_UPGRADING_1", "PE_UPGRADING_2", "PE_UPGRADING_3");
        addPages("PATRONS", "PATRONS_1");
        addPages("ABYSSALCRAFT_INFO", "INFORMATION_ABYSSALCRAFT_PAGE_1", "INFORMATION_ABYSSALCRAFT_PAGE_2", "INFORMATION_ABYSSALCRAFT_PAGE_3", "INFORMATION_ABYSSALCRAFT_PAGE_4", "INFORMATION_ABYSSALCRAFT_PAGE_5", "INFORMATION_ABYSSALCRAFT_PAGE_6");
        addPages("NECRONOMICON_INFO", "INFORMATION_NECRONOMICON_PAGE_1", "INFORMATION_NECRONOMICON_PAGE_2", "INFORMATION_NECRONOMICON_PAGE_3", "INFORMATION_NECRONOMICON_PAGE_4");
        addPages("ABYSSALNOMICON_INFO", "INFORMATION_ABYSSALNOMICON_PAGE_1", "INFORMATION_ABYSSALNOMICON_PAGE_2");
        addPages("KNOWLEDGE_INFO", "INFORMATION_KNOWLEDGE_PAGE_1", "INFORMATION_KNOWLEDGE_PAGE_2", "INFORMATION_KNOWLEDGE_PAGE_3", "INFORMATION_KNOWLEDGE_PAGE_4");
        addPages("OVERWORLD", "INFORMATION_OVERWORLD");
        addPages("ABYSSAL_WASTELAND", "INFORMATION_ABYSSAL_WASTELAND");
        addPages("DREADLANDS", "INFORMATION_DREADLANDS");
        addPages("OMOTHOL", "INFORMATION_OMOTHOL");
        addPages("DARK_REALM", "INFORMATION_DARK_REALM");
        addPages("OVERWORLD_PROGRESSION", "PROGRESSION_OVERWORLD_1", "PROGRESSION_OVERWORLD_2", "PROGRESSION_OVERWORLD_3", "PROGRESSION_OVERWORLD_4", "PROGRESSION_OVERWORLD_5", "PROGRESSION_OVERWORLD_6");
        addPages("ABYSSAL_WASTELAND_PROGRESSION", "PROGRESSION_ABYSSAL_1", "PROGRESSION_ABYSSAL_2", "PROGRESSION_ABYSSAL_3");
        addPages("DREADLANDS_PROGRESSION", "PROGRESSION_DREADLANDS_1", "PROGRESSION_DREADLANDS_2", "PROGRESSION_DREADLANDS_3");
        addPages("OMOTHOL_PROGRESSION", "PROGRESSION_OMOTHOL_1", "PROGRESSION_OMOTHOL_2");
        addPages("DARK_REALM_PROGRESSION", "PROGRESSION_DARK_REALM_1", "PROGRESSION_DARK_REALM_2");
        addPages("OVERWORLD_BIOMES", "WIP");
        addPages("ABYSSAL_WASTELAND_BIOMES", "BIOME_ABYSSAL_WASTELAND", "BIOME_ABYSSAL_DESERT", "BIOME_ABYSSAL_PLATEAU", "BIOME_ABYSSAL_SWAMP", "BIOME_CORALIUM_LAKE");
        addPages("DREADLANDS_BIOMES", "BIOME_DREADLANDS", "BIOME_DREADLANDS_MOUNTAINS", "BIOME_DREADLANDS_FOREST", "BIOME_DREADLANDS_OCEAN");
        addPages("OMOTHOL_BIOMES", "BIOME_OMOTHOL");
        addPages("DARK_REALM_BIOMES", "BIOME_DARK_REALM");
        addPages("OVERWORLD_MOBS", "ENTITY_ABYSSAL_ZOMBIE_1", "ENTITY_ABYSSAL_ZOMBIE_2", "ENTITY_DEPTHS_GHOUL_1", "ENTITY_DEPTHS_GHOUL_2", "ENTITY_SHADOW_CREATURE_1", "ENTITY_SHADOW_CREATURE_2", "ENTITY_SHADOW_MONSTER_1", "ENTITY_SHADOW_MONSTER_2", "ENTITY_SHADOW_BEAST_1", "ENTITY_SHADOW_BEAST_2", "ENTITY_ANTI_1", "ENTITY_ANTI_2", "ENTITY_EVIL_ANIMALS_1", "ENTITY_EVIL_ANIMALS_2", "ENTITY_SHUB_OFFSPRING_1", "ENTITY_SHUB_OFFSPRING_2", "ENTITY_GHOUL_1", "ENTITY_GHOUL_2", "ENTITY_SHOGGOTH_1", "ENTITY_SHOGGOTH_2");
        addPages("ABYSSAL_WASTELAND_MOBS", "ENTITY_ABYSSAL_ZOMBIE_1", "ENTITY_ABYSSAL_ZOMBIE_2", "ENTITY_DEPTHS_GHOUL_1", "ENTITY_DEPTHS_GHOUL_2", "ENTITY_SKELETON_GOLIATH_1", "ENTITY_SKELETON_GOLIATH_2", "ENTITY_SPECTRAL_DRAGON_1", "ENTITY_SPECTRAL_DRAGON_2", "ENTITY_ASORAH_1", "ENTITY_ASORAH_2", "ENTITY_CORALIUM_INFESTED_SQUID_1", "ENTITY_CORALIUM_INFESTED_SQUID_2", "ENTITY_ABYSSAL_SHOGGOTH_1", "ENTITY_ABYSSAL_SHOGGOTH_2");
        addPages("DREADLANDS_MOBS", "ENTITY_DREADLING_1", "ENTITY_DREADLING_2", "ENTITY_DREAD_SPAWN_1", "ENTITY_DREAD_SPAWN_2", "ENTITY_DEMON_ANIMALS_1", "ENTITY_DEMON_ANIMALS_2", "ENTITY_SPAWN_OF_CHAGAROTH_1", "ENTITY_SPAWN_OF_CHAGAROTH_2", "ENTITY_FIST_OF_CHAGAROTH_1", "ENTITY_FIST_OF_CHAGAROTH_2", "ENTITY_DREADGUARD_1", "ENTITY_DREADGUARD_2", "ENTITY_CHAGAROTH_1", "ENTITY_CHAGAROTH_2", "ENTITY_DREADED_GHOUL_1", "ENTITY_DREADED_GHOUL_2", "ENTITY_DREADLANDS_SHOGGOTH_1", "ENTITY_DREADLANDS_SHOGGOTH_2");
        addPages("OMOTHOL_MOBS", "ENTITY_REMNANT_1", "ENTITY_REMNANT_2", "ENTITY_OMOTHOL_GHOUL_1", "ENTITY_OMOTHOL_GHOUL_2", "ENTITY_MINION_OF_THE_GATEKEEPER_1", "ENTITY_MINION_OF_THE_GATEKEEPER_2", "ENTITY_JZAHAR_1", "ENTITY_JZAHAR_2", "ENTITY_OMOTHOL_SHOGGOTH_1", "ENTITY_OMOTHOL_SHOGGOTH_2");
        addPages("DARK_REALM_MOBS", "ENTITY_SHADOW_CREATURE_DR_1", "ENTITY_SHADOW_CREATURE_DR_2", "ENTITY_SHADOW_MONSTER_DR_1", "ENTITY_SHADOW_MONSTER_DR_2", "ENTITY_SHADOW_BEAST_DR_1", "ENTITY_SHADOW_BEAST_DR_2", "ENTITY_SACTHOTH_1", "ENTITY_SACTHOTH_2", "ENTITY_SHADOW_GHOUL_1", "ENTITY_SHADOW_GHOUL_2", "ENTITY_SHADOW_SHOGGOTH_1", "ENTITY_SHADOW_SHOGGOTH_2");
        addPages("OVERWORLD_MATERIALS", "MATERIAL_ABYSSALNITE_1", "MATERIAL_DARKSTONE_1", "MATERIAL_DARKSTONE_2", "MATERIAL_CORALIUM_1", "MATERIAL_CORALIUM_2", "MATERIAL_DARKLANDS_OAK_1", "MATERIAL_NITRE_1", "MATERIAL_LIQUID_ANTIMATTER_1", "MATERIAL_LIQUID_ANTIMATTER_2");
        addPages("ABYSSAL_WASTELAMD_MATERIALS", "MATERIAL_ABYSSAL_STONE", "MATERIAL_ABYSSAL_SAND", "MATERIAL_FUSED_ABYSSAL_SAND", "MATERIAL_ABYSSAL_ORES_1", "MATERIAL_ABYSSAL_ORES_2", "MATERIAL_ABYSSAL_CORALIUM", "MATERIAL_LIQUIFIED_CORALIUM", "MATERIAL_PEARLESCENT_CORALIUM", "MATERIAL_LIQUID_CORALIUM_1", "MATERIAL_LIQUID_CORALIUM_2", "MATERIAL_DREADLANDS_INFUSED_POWERSTONE");
        addPages("DREADLANDS_MATERIALS", "MATERIAL_DREADSTONE", "MATERIAL_ABYSSALNITE_STONE_1", "MATERIAL_ABYSSALNITE_STONE_2", "MATERIAL_DREADLANDS_ABYSSALNITE", "MATERIAL_DREADED_ABYSSALNITE", "MATERIAL_DREADLANDS_GRASS", "MATERIAL_DREADLANDS_TREE");
        addPages("OMOTHOL_MATERIALS", "MATERIAL_OMOTHOL_STONE", "MATERIAL_ETHAXIUM_1", "MATERIAL_ETHAXIUM_2", "MATERIAL_DARK_ETHAXIUM_1");
        addPages("DARK_REALM_MATERIALS", "MATERIAL_DARKSTONE_DR_1", "MATERIAL_DARKSTONE_DR_2");
        addPages("OVERWORLD_CRAFTING", "CRAFTING_CORALIUM_INFUSED_STONE_1", "CRAFTING_CORALIUM_INFUSED_STONE_2", "CRAFTING_SHADOW_GEM_1", "CRAFTING_SHADOW_GEM_2", "CRAFTING_SHARD_OF_OBLIVION", "CRAFTING_GATEWAY_KEY", "CRAFTING_SKIN_OF_THE_ABYSSAL_WASTELAND", "CRAFTING_NECRONOMICON_C");
        addPages("ABYSSAL_WASTELAND_CRAFTING", "CRAFTING_POWERSTONE_TRACKER", "CRAFTING_TRANSMUTATOR_1", "CRAFTING_TRANSMUTATOR_2", "CRAFTING_CORALIUM_CHUNK", "CRAFTING_CORALIUM_PLATE", "CRAFTING_SKIN_OF_THE_DREADLANDS", "CRAFTING_NECRONOMICON_D");
        addPages("DREADLANDS_CRAFTING", "CRAFTING_DREADIUM_1", "CRAFTING_DREADIUM_2", "CRAFTING_CRYSTALLIZER_1", "CRAFTING_CRYSTALLIZER_2", "CRAFTING_DREAD_CLOTH", "CRAFTING_DREADIUM_PLATE", "CRAFTING_DREADIUM_HILT", "CRAFTING_DREADIUM_BLADE", "CRAFTING_SKIN_OF_OMOTHOL", "CRAFTING_NECRONOMICON_O");
        addPages("OMOTHOL_CRAFTING", "CRAFTING_LIFE_CRYSTAL_1", "CRAFTING_LIFE_CRYSTAL_2", "CRAFTING_ETHAXIUM_INGOT_1", "CRAFTING_ETHAXIUM_INGOT_2", "CRAFTING_ETHAXIUM_PILLAR", "CRAFTING_DARK_ETHAXIUM_PILLAR", "CRAFTING_COIN", "CRAFTING_CRYSTAL_BAG_1", "CRAFTING_CRYSTAL_BAG_2", "CRAFTING_MATERIALIZER_1", "CRAFTING_MATERIALIZER_2", "CRAFTING_ABYSSALNOMICON_1", "CRAFTING_ABYSSALNOMICON_2");
        addPages("ABYSSALNOMICON_CRAFTING", "CRAFTING_PORTAL_ANCHOR_1", "CRAFTING_PORTAL_ANCHOR_2");
        addPages("OVERWORLD_ARMORTOOLS", "CRAFTING_STAFF_OF_RENDING_1", "CRAFTING_STAFF_OF_RENDING_2", "CRAFTING_SEQUENTIAL_BREWING_STAND_1", "CRAFTING_SEQUENTIAL_BREWING_STAND_2");
        addPages("ABYSSAL_WASTELAND_ARMORTOOLS", "CRAFTING_PLATED_CORALIUM_HELMET", "CRAFTING_PLATED_CORALIUM_CHESTPLATE", "CRAFTING_PLATED_CORALIUM_LEGGINGS", "CRAFTING_PLATED_CORALIUM_BOOTS", "CRAFTING_CORALIUM_LONGBOW");
        addPages("DREADLANDS_ARMORTOOLS", "CRAFTING_DREADIUM_SAMURAI_HELMET", "CRAFTING_DREADIUM_SAMURAI_CHESTPLATE", "CRAFTING_DREADIUM_SAMURAI_LEGGINGS", "CRAFTING_DREADIUM_SAMURAI_BOOTS", "CRAFTING_DREADIUM_KATANA");
        addPages("OVERWORLD_STRUCTURES", "SHOGGOTH_LAIR", "GRAVEYARD", "DARK_SHRINE", "DARK_STRUCTURE");
        addPages("ABYSSAL_WASTELAND_STRUCTURES", "CHAINS");
        addPages("DREADLANDS_STRUCTURES", "LAIR_OF_CHAGAROTH_1");
        addPages("OMOTHOL_STRUCTURES", "WIP");
        addPages("DARK_REALM_STRUCTURES", "WIP");

        cat("pantheon", "necronomicon.information.pantheon", 0, "necronomicon.text.greatoldones", null, "chapter:OUTER_GODS", "chapter:GREAT_OLD_ONES");
        cat("rituals", "necronomicon.information", 0, null, null, "chapter:RITUAL_GETTING_STARTED", "chapter:RITUAL_MATERIALS");
        cat("potentialenergy", "necronomicon.potentialenergy", 0, null, null, "chapter:PE_INFO", "chapter:PE_MATERIALS", "chapter:PE_CRAFTING", "cat:placesofpower", "chapter:IDOLS", "chapter:RITUAL_CHARMS_INFO", "gui:crafingritualcharms", "chapter:PE_UPGRADING");
        cat("miscinfo", "necronomicon.miscinformation", 0, "necronomicon.text.miscinformation", null, "chapter:MISC_CRAFTING", "chapter:MISC_ENCHANTMENTS", "chapter:MISC_STATUES", "chapter:ITEM_TRANSPORT_SYSTEM", "chapter:ABYSSAL_WASTELAND_PLAGUE", "chapter:DREADLANDS_PLAGUE");
        cat("spells", "necronomicon.information", 0, null, null, "chapter:SPELL_GETTING_STARTED", "chapter:SPELL_CASTING", "chapter:SPELL_MATERIALS");
        cat("machines", "necronomicon.information.machines", 0, "necronomicon.text.machines.info", null, "chapter:MACHINES", "gui:anvil", "gui:transmutator", "gui:crystallizer", "gui:materializer");
        cat("progression", "necronomicon.information.progression", 0, "necronomicon.text.wip", null, "chapter:OVERWORLD_PROGRESSION", "chapter:ABYSSAL_WASTELAND_PROGRESSION", "chapter:DREADLANDS_PROGRESSION", "chapter:OMOTHOL_PROGRESSION", "chapter:DARK_REALM_PROGRESSION");
        cat("dimensions", "necronomicon.information.dimensions", 0, "necronomicon.text.wip", null, "chapter:OVERWORLD", "chapter:ABYSSAL_WASTELAND", "chapter:DREADLANDS", "chapter:OMOTHOL", "chapter:DARK_REALM");
        cat("biomes", "necronomicon.information.biomes", 0, "necronomicon.text.wip", null, "chapter:OVERWORLD_BIOMES", "chapter:ABYSSAL_WASTELAND_BIOMES", "chapter:DREADLANDS_BIOMES", "chapter:OMOTHOL_BIOMES", "chapter:DARK_REALM_BIOMES");
        cat("entities", "necronomicon.information.entities", 0, null, null, "chapter:OVERWORLD_MOBS", "chapter:ABYSSAL_WASTELAND_MOBS", "chapter:DREADLANDS_MOBS", "chapter:OMOTHOL_MOBS", "chapter:DARK_REALM_MOBS");
        cat("materials", "necronomicon.information.materials", 0, null, null, "chapter:OVERWORLD_MATERIALS", "chapter:ABYSSAL_WASTELAMD_MATERIALS", "chapter:DREADLANDS_MATERIALS", "chapter:OMOTHOL_MATERIALS", "chapter:DARK_REALM_MATERIALS");
        cat("specialmaterials", "necronomicon.information.specialmaterials", 0, null, null, "chapter:OVERWORLD_CRAFTING", "chapter:ABYSSAL_WASTELAND_CRAFTING", "chapter:DREADLANDS_CRAFTING", "chapter:OMOTHOL_CRAFTING", "chapter:ABYSSALNOMICON_CRAFTING");
        cat("armortools", "necronomicon.information.armortools", 0, null, null, "chapter:OVERWORLD_ARMORTOOLS", "chapter:ABYSSAL_WASTELAND_ARMORTOOLS", "chapter:DREADLANDS_ARMORTOOLS");
        cat("structures", "necronomicon.information.structures", 0, "necronomicon.text.wip", null, "chapter:OVERWORLD_STRUCTURES", "chapter:ABYSSAL_WASTELAND_STRUCTURES", "chapter:DREADLANDS_STRUCTURES", "chapter:OMOTHOL_STRUCTURES", "chapter:DARK_REALM_STRUCTURES");
        cat("information", "necronomicon.information", 0, null, null, "chapter:ABYSSALCRAFT_INFO", "cat:pantheon", "page:INLINE_NecronomiconText_LABEL_INFORMATION_ABYSSALNOMICON", "chapter:PATRONS", "cat:machines", "cat:progression", "cat:dimensions", "cat:biomes", "cat:entities", "cat:materials", "cat:specialmaterials", "cat:armortools", "cat:structures", "cat:miscinfo");
        cat("ritualinfo", "necronomicon.rituals", 0, "necronomicon.text.rituals.info", null, "cat:rituals", "gui:ritualsoverworld", "gui:ritualsabyssalwasteland", "gui:ritualsdreadlands", "gui:ritualsomothol", "gui:ritualsabyssalnomicon");
        cat("root", "necronomicon.huh", 0, "necronomicon.index", null, "cat:information", "gui:spells", "cat:ritualinfo", "cat:potentialenergy", "chapter:NECRONOMICON_INFO", "chapter:ABYSSALNOMICON_INFO", "chapter:KNOWLEDGE_INFO");
        cat("placesofpower", "necronomicon.information.placesofpower", 0, "necronomicon.text.placesofpower.info", null, "chapter:PLACES_OF_POWER_INFO", "gui:structures");

        gui("crafingritualcharms", "necronomicon.information.craftingritualcharms", 0, 7, null);
        gui("anvil", "block.minecraft.anvil", 0, 3, null);
        gui("transmutator", "block.abyssalcraft.transmutator", 1, 4, "BOOK1");
        gui("crystallizer", "block.abyssalcraft.crystallizer", 2, 5, "BOOK2");
        gui("materializer", "block.abyssalcraft.materializer", 3, 6, "BOOK3");
        gui("ritualsoverworld", "necronomicon.normal", 0, 2, "BOOK0");
        gui("ritualsabyssalwasteland", "necronomicon.information.abyssal", 1, 2, "BOOK1");
        gui("ritualsdreadlands", "necronomicon.information.dreadlands", 2, 2, "BOOK2");
        gui("ritualsomothol", "necronomicon.information.omothol", 3, 2, "BOOK3");
        gui("ritualsabyssalnomicon", "item.abyssalcraft.abyssalnomicon", 4, 2, "BOOK4");
        gui("spells", "necronomicon.spells", 0, 1, null);
        gui("structures", "necronomicon.information.structures", 0, 0, null);

        refs("PROGRESSION_OVERWORLD_1", "CRAFTING_GATEWAY_KEY");
        refs("PROGRESSION_OVERWORLD_2", "CRAFTING_STAFF_OF_RENDING_1", "CRAFTING_STAFF_OF_RENDING_2");
        refs("PROGRESSION_OVERWORLD_3", "CRAFTING_SHARD_OF_OBLIVION");
        refs("PROGRESSION_OVERWORLD_6", "CRAFTING_SKIN_OF_THE_ABYSSAL_WASTELAND");
        refs("PROGRESSION_ABYSSAL_1", "MATERIAL_DREADLANDS_INFUSED_POWERSTONE");
        refs("PROGRESSION_ABYSSAL_2", "CRAFTING_POWERSTONE_TRACKER");
        refs("PROGRESSION_ABYSSAL_3", "CRAFTING_SKIN_OF_THE_DREADLANDS");
        refs("PROGRESSION_DREADLANDS_1", "CRAFTING_TRANSMUTATOR_1", "CRAFTING_TRANSMUTATOR_2");
        refs("PROGRESSION_DREADLANDS_3", "CRAFTING_SKIN_OF_OMOTHOL");
        refs("PROGRESSION_OMOTHOL_2", "CRAFTING_ABYSSALNOMICON_1", "CRAFTING_ABYSSALNOMICON_2");
        refs("INFORMATION_RITUAL_CHARMS_1", "CRAFTING_RITUAL_CHARM", "PE_TUT_19");
        refs("PE_UPGRADING_1", "INFORMATION_MACHINE_1");
    }

    /** 原作 {@code Page#setReference}：把被引用的页克隆成最多两页的附注章节。 */
    private static void refs(String pageKey, String... pageKeys) {
        Chapter c = new Chapter("", "necronomicon.reference", 0, null);
        int n = 1;
        for (String k : pageKeys) {
            Page src = PAGES.get(k);
            if (src == null) continue;
            Page copy = new Page(n, src.book, src.title, src.text, src.icon, src.research);
            c.pages.put(n, copy);
            n++;
            if (n > 2) break;
        }
        if (!c.pages.isEmpty()) {
            REFERENCES.put(pageKey, c);
            PAGES.get(pageKey).ref = pageKey;
        }
    }

    private NecronomiconData() {}
}
