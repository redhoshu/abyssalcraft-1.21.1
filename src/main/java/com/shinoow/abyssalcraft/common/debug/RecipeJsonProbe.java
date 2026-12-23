package com.shinoow.abyssalcraft.common.debug;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.shinoow.abyssalcraft.AbyssalCraft;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 工作台配方自检（{@code -Precipejsonprobe=true}）。
 *
 * <p>配方是纯数据，写错不会编译报错，只会在玩家打开工作台时表现为"这个配方不出现/合不出来"。
 * 这条探针做两件事：
 * <ol>
 *   <li>把 401 个配方 JSON 原文重新读出来，逐个校验里面的物品名在注册表里存在、物品标签非空
 *       ——这是唯一能抓到"手抄 1.12 旧物品名"的办法（运行时 {@code Ingredient} 不会报错，只会静默变成空材料）；</li>
 *   <li>校验历史偏差涉及的那几条配方现在到底收什么材料。</li>
 * </ol>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.DEDICATED_SERVER)
public final class RecipeJsonProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.recipejsonprobe");

    private static int startedTick = -1;
    private static int pass;
    private static int fail;
    private static net.minecraft.server.MinecraftServer server;

    private RecipeJsonProbe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED) {
            return;
        }
        server = event.getServer();
        startedTick = event.getServer().getTickCount();
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (!ENABLED || startedTick < 0) {
            return;
        }
        if (event.getServer().getTickCount() - startedTick < 40) {
            return;
        }
        startedTick = -1;
        server = event.getServer();

        List<RecipeHolder<?>> mine = new ArrayList<>();
        for (RecipeHolder<?> holder : server.getRecipeManager().getRecipes()) {
            if (holder.id().getNamespace().equals(AbyssalCraft.MOD_ID)) {
                mine.add(holder);
            }
        }
        check("recipe_count", mine.size() == 401, "本模组配方=" + mine.size());

        auditJsonFiles();

        for (String tag : List.of("c:chests/wooden", "minecraft:planks", "c:rods/wooden")) {
            check("tag_" + tag.replace('/', '_').replace(':', '_'), tagSize(tag) > 0,
                    tag + " 成员=" + tagSize(tag));
        }

        check("crate_uses_chest", hasOf("abyssalcraft:crate", Items.CHEST)
                        || hasOf("abyssalcraft:crate", Items.TRAPPED_CHEST),
                "木箱配方要箱子（原作 chestWood）");
        check("statetransformer_uses_chest", hasOf("abyssalcraft:statetransformer", Items.CHEST)
                        || hasOf("abyssalcraft:statetransformer", Items.TRAPPED_CHEST),
                "状态转换器配方要箱子（原作 chestWood）");
        check("gunpowder_uses_charcoal", hasOf("abyssalcraft:gunpowder", Items.CHARCOAL)
                        && !hasOf("abyssalcraft:gunpowder", Items.COAL),
                "火药配方只收木炭（原作 coal data=1），收煤炭就是错");
        check("spawn_egg_recipe", server.getRecipeManager()
                        .byKey(ResourceLocation.parse("abyssalcraft:spawn_egg")).isPresent(),
                "湮灭死弹 → 萨索斯刷怪蛋");
        check("no_extra_gateway_recipe", server.getRecipeManager()
                        .byKey(ResourceLocation.parse("abyssalcraft:gateway_key")).isEmpty(),
                "本仓自造的捷径钥匙配方已删，只剩原作那一条");

        AbyssalCraft.LOGGER.info("[RECIPEJSON] ===== 汇总 PASS={} FAIL={} =====", pass, fail);
        server.halt(false);
    }

    /** 逐个读 data/abyssalcraft/recipe/*.json，校验原料与产物里的物品名/标签。 */
    private static void auditJsonFiles() {
        Set<String> badItems = new LinkedHashSet<>();
        Set<String> badTags = new LinkedHashSet<>();
        int files = 0;
        for (ResourceLocation id : new ArrayList<>(server.getRecipeManager().getRecipeIds().toList())) {
            if (!id.getNamespace().equals(AbyssalCraft.MOD_ID)) {
                continue;
            }
            ResourceLocation file = ResourceLocation.fromNamespaceAndPath(id.getNamespace(),
                    "recipe/" + id.getPath() + ".json");
            Resource res = server.getResourceManager().getResource(file).orElse(null);
            if (res == null) {
                badItems.add("缺文件:" + file);
                continue;
            }
            ++files;
            try (var in = res.open()) {
                JsonObject root = JsonParser.parseReader(
                        new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
                // 原料：shaped 在 key 里、shapeless 在 ingredients 里
                if (root.has("key") && root.get("key").isJsonObject()) {
                    for (var e : root.getAsJsonObject("key").entrySet()) {
                        collectRefs(e.getValue(), "ingredient", badItems, badTags);
                    }
                }
                if (root.has("ingredients")) {
                    collectRefs(root.get("ingredients"), "ingredient", badItems, badTags);
                }
                // 产物
                if (root.has("result")) {
                    collectRefs(root.get("result"), "result", badItems, badTags);
                }
            } catch (Exception ex) {
                badItems.add("解析失败:" + file + " " + ex.getClass().getSimpleName());
            }
        }
        check("json_files_read", files == 401, "读到配方文件=" + files);
        check("json_item_refs_exist", badItems.isEmpty(),
                badItems.isEmpty() ? "全部物品名都在注册表里" : "坏引用: " + String.join(" | ", badItems));
        check("json_tags_nonempty", badTags.isEmpty(),
                badTags.isEmpty() ? "全部标签都有成员" : "空标签: " + String.join(",", badTags));
    }

    private static void collectRefs(JsonElement el, String where, Set<String> badItems, Set<String> badTags) {
        if (el == null || el.isJsonNull()) {
            return;
        }
        if (el.isJsonArray()) {
            JsonArray arr = el.getAsJsonArray();
            for (JsonElement e : arr) {
                collectRefs(e, where, badItems, badTags);
            }
            return;
        }
        if (!el.isJsonObject()) {
            return;
        }
        JsonObject obj = el.getAsJsonObject();
        if (obj.has("item") && obj.get("item").isJsonPrimitive()) {
            ResourceLocation id = ResourceLocation.tryParse(obj.get("item").getAsString());
            if (id == null || !BuiltInRegistries.ITEM.containsKey(id)) {
                badItems.add(where + " item=" + obj.get("item").getAsString());
            }
        }
        if (obj.has("id") && obj.get("id").isJsonPrimitive() && where.equals("result")) {
            ResourceLocation id = ResourceLocation.tryParse(obj.get("id").getAsString());
            if (id == null || !BuiltInRegistries.ITEM.containsKey(id)) {
                badItems.add(where + " id=" + obj.get("id").getAsString());
            }
        }
        if (obj.has("tag") && obj.get("tag").isJsonPrimitive()) {
            String tag = obj.get("tag").getAsString();
            if (tagSize(tag) == 0) {
                badTags.add(tag);
            }
        }
        // neoforge:components 之类的容器，往里再走一层
        if (obj.has("items")) {
            collectRefs(obj.get("items"), where, badItems, badTags);
        }
    }

    private static int tagSize(String tag) {
        ResourceLocation id = ResourceLocation.tryParse(tag);
        if (id == null) {
            return 0;
        }
        var named = BuiltInRegistries.ITEM.getTag(TagKey.create(Registries.ITEM, id));
        return named.map(n -> n.size()).orElse(0);
    }

    private static boolean hasOf(String recipeId, Item item) {
        var holder = server.getRecipeManager().byKey(ResourceLocation.parse(recipeId)).orElse(null);
        if (holder == null) {
            return false;
        }
        for (Ingredient ingredient : holder.value().getIngredients()) {
            for (ItemStack stack : ingredient.getItems()) {
                if (stack.is(item)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void check(String name, boolean ok, String detail) {
        if (ok) {
            ++pass;
        } else {
            ++fail;
        }
        AbyssalCraft.LOGGER.info("[RECIPEJSON] {} {} {}", name, ok ? "PASS" : "FAIL", detail);
    }
}
