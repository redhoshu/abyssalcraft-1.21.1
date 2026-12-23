package com.shinoow.abyssalcraft.api.recipe;

import com.shinoow.abyssalcraft.registry.ACDataComponents;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * {@link MachineRecipes} 的运行时查表层：把 id 字符串解析成物品，并给三台机器提供「输入 → 产物」查询。
 * <p>
 * 生成的数据类只管搬表，这里负责按需建索引，机器每 tick 查表不再做字符串比较。
 * 物质化器沿用原作的机制：水晶袋（{@code abyssalcraft:item_container} 组件）里的晶体决定能"物质化"出什么，
 * 从展示格里取走一件就扣掉配方要求的晶体。
 */
public final class MachineRecipeTable {

    private MachineRecipeTable() {}

    private static final Map<ResourceLocation, MachineRecipes.Transmute> TRANSMUTE_BY_INPUT =
            new HashMap<>();
    private static final Map<ResourceLocation, MachineRecipes.Crystal> CRYSTAL_BY_INPUT =
            new HashMap<>();
    private static final Map<ResourceLocation, MachineRecipes.Materialize> MATERIALIZE_BY_OUTPUT =
            new HashMap<>();

    /** 物质化产物的索引也是懒建的：标签产物要等标签加载完才能展开。 */
    private static volatile boolean materializeIndexed;

    /** 标签产物展开后的物质化表（{@code #minecraft:logs} 这类）；标签还没加载时留空，下次调用再试。 */
    private static volatile List<MachineRecipes.Materialize> expandedMaterials;

    static {
        for (MachineRecipes.Transmute recipe : MachineRecipes.TRANSMUTES) {
            ResourceLocation id = parse(recipe.input());
            if (id != null) {
                TRANSMUTE_BY_INPUT.putIfAbsent(id, recipe);
            }
        }
        for (MachineRecipes.Crystal recipe : MachineRecipes.CRYSTALS) {
            ResourceLocation id = parse(recipe.input());
            if (id != null) {
                CRYSTAL_BY_INPUT.putIfAbsent(id, recipe);
            }
        }
    }

    /** 物质化产物索引（标签展开后按产物去重，一件产物一格，对齐原作展示格语义）。 */
    private static Map<ResourceLocation, MachineRecipes.Materialize> materializeIndex() {
        if (!materializeIndexed) {
            List<MachineRecipes.Materialize> list = materials();
            boolean complete = true;
            for (MachineRecipes.Materialize recipe : MachineRecipes.MATERIALS) {
                if (recipe.output().startsWith("#")) {
                    complete = false;
                    break;
                }
            }
            for (MachineRecipes.Materialize recipe : list) {
                ResourceLocation id = parse(recipe.output());
                if (id != null) {
                    MATERIALIZE_BY_OUTPUT.putIfAbsent(id, recipe);
                }
            }
            materializeIndexed = complete && list.size() > 0;
        }
        return MATERIALIZE_BY_OUTPUT;
    }

    /**
     * 物质化配方表，标签产物展开成「每个成员一条」。
     * <p>
     * 原作这六条是 {@code addMaterialization("logWood", ...)} 这种矿物词典写法，
     * 内部把词典里的每一件都注册成独立配方；1.21 没有矿物词典，用物品标签表达同一组。
     */
    public static List<MachineRecipes.Materialize> materials() {
        List<MachineRecipes.Materialize> cached = expandedMaterials;
        if (cached == null) {
            List<MachineRecipes.Materialize> built = new ArrayList<>();
            boolean pending = false;
            for (MachineRecipes.Materialize recipe : MachineRecipes.MATERIALS) {
                if (!recipe.output().startsWith("#")) {
                    built.add(recipe);
                    continue;
                }
                Optional<? extends HolderSet.Named<Item>> tag = BuiltInRegistries.ITEM
                        .getTag(TagKey.create(Registries.ITEM,
                                ResourceLocation.parse(recipe.output().substring(1))));
                if (tag.isEmpty() || tag.get().size() == 0) {
                    pending = true;
                    continue;
                }
                for (Holder<Item> holder : tag.get()) {
                    ResourceLocation key = BuiltInRegistries.ITEM.getKey(holder.value());
                    built.add(new MachineRecipes.Materialize(key.toString(), recipe.outputCount(),
                            recipe.inputs()));
                }
            }
            if (!pending) {
                expandedMaterials = built;
            }
            return built;
        }
        return cached;
    }

    /** 启动自检用：各表能真正查到的配方条数（在启动日志里能看到，便于确认搬运结果）。 */
    public static String summary() {
        long transmutes = MachineRecipes.TRANSMUTES.stream()
                .filter(r -> parse(r.input()) != null && parse(r.output()) != null).count();
        long crystals = MachineRecipes.CRYSTALS.stream()
                .filter(r -> parse(r.input()) != null && parse(r.output1()) != null).count();
        long materials = materializeIndex().size();
        return "嬗变 %d/%d 条，结晶 %d/%d 条，物质化 %d 种产物（%d 条配方）".formatted(
                transmutes, MachineRecipes.TRANSMUTES.size(),
                crystals, MachineRecipes.CRYSTALS.size(),
                materials, MachineRecipes.MATERIALS.size());
    }

    /**
     * 启动自检：拿第一条物质化配方造一个「装满晶体的水晶袋」，跑一遍「列出可做 → 取走一件 → 扣晶体」，
     * 全程只用真实注册表，日志里看结果就知道搬运 + 组件读写是否通。
     */
    public static String selfTest() {
        try {
            MachineRecipes.Materialize recipe = null;
            for (MachineRecipes.Materialize candidate : materials()) {
                if (!candidate.inputs().isEmpty()) {
                    recipe = candidate;
                    break;
                }
            }
            if (recipe == null) {
                return "物质化自检：配方表为空";
            }
            ItemStack bag = new ItemStack(com.shinoow.abyssalcraft.registry.ACItems.CRYSTAL_BAG.get());
            List<ItemStack> contents = new ArrayList<>();
            for (MachineRecipes.Input in : recipe.inputs()) {
                ItemStack crystal = stack(in.id(), 1);
                if (crystal.isEmpty()) {
                    return "物质化自检：材料 " + in.id() + " 解析失败";
                }
                for (int i = 0; i < in.count(); ++i) {
                    contents.add(crystal.copy());
                }
            }
            bag.set(ACDataComponents.ITEM_CONTAINER.get(), contents);
            boolean listed = !materializable(bag).isEmpty();
            ItemStack wanted = stack(recipe.output(), recipe.outputCount());
            boolean takeable = canMaterialize(wanted, bag);
            boolean consumed = consumeFor(wanted, bag);
            int left = 0;
            for (ItemStack slot : bagContents(bag)) {
                if (!slot.isEmpty()) {
                    left++;
                }
            }
            return "物质化自检（%s）：列出 %s / 可取 %s / 扣晶体 %s / 余 %d 格".formatted(
                    recipe.output(), listed, takeable, consumed, left);
        } catch (Throwable t) {
            return "物质化自检异常：" + t;
        }
    }

    @Nullable
    private static ResourceLocation parse(String id) {
        return ResourceLocation.tryParse(id);
    }

    /** 解析不到物品的配方 id（启动日志里打出来，方便回查数据搬运）。 */
    public static String unresolvedReport() {
        List<String> bad = new ArrayList<>();
        for (MachineRecipes.Transmute r : MachineRecipes.TRANSMUTES) {
            if (stack(r.input(), 1).isEmpty() || stack(r.output(), 1).isEmpty()) {
                bad.add("transmute(" + r.input() + "→" + r.output() + ")");
            }
        }
        for (MachineRecipes.Crystal r : MachineRecipes.CRYSTALS) {
            if (stack(r.input(), 1).isEmpty() || stack(r.output1(), 1).isEmpty()) {
                bad.add("crystal(" + r.input() + "→" + r.output1() + ")");
            }
        }
        for (MachineRecipes.Materialize r : materials()) {
            if (stack(r.output(), 1).isEmpty()) {
                bad.add("materialize(" + r.output() + ")");
            }
        }
        return bad.isEmpty() ? "无" : String.join("，", bad);
    }

    // ---------------------------------------------------------------- 给 JEI 用的解析后清单

    /** 嬗变器配方（已滤掉解析不到的 id）。 */
    public static List<MachineRecipes.Transmute> resolvedTransmutes() {
        return MachineRecipes.TRANSMUTES.stream()
                .filter(r -> !stack(r.input(), 1).isEmpty() && !stack(r.output(), 1).isEmpty())
                .toList();
    }

    /** 结晶器配方（已滤掉解析不到的 id）。 */
    public static List<MachineRecipes.Crystal> resolvedCrystals() {
        return MachineRecipes.CRYSTALS.stream()
                .filter(r -> !stack(r.input(), 1).isEmpty() && !stack(r.output1(), 1).isEmpty())
                .toList();
    }

    /** 物质化器配方（已滤掉解析不到的 id）。 */
    public static List<MachineRecipes.Materialize> resolvedMaterials() {
        return materials().stream()
                .filter(r -> !stack(r.output(), 1).isEmpty())
                .toList();
    }

    /** id → 物品；找不到（拼错 / 未注册）返回 {@link ItemStack#EMPTY}。 */
    public static ItemStack stack(String id, int count) {
        ResourceLocation key = parse(id);
        if (key == null) {
            return ItemStack.EMPTY;
        }
        Item item = BuiltInRegistries.ITEM.get(key);
        if (item == null || item == net.minecraft.world.item.Items.AIR) {
            return ItemStack.EMPTY;
        }
        return new ItemStack(item, Math.max(1, count));
    }

    /** 嬗变器：输入 → 产物（一次消耗一个输入）。 */
    public static List<ItemStack> transmuteResult(ItemStack input) {
        if (input.isEmpty()) {
            return List.of();
        }
        MachineRecipes.Transmute recipe = TRANSMUTE_BY_INPUT.get(BuiltInRegistries.ITEM.getKey(input.getItem()));
        if (recipe == null) {
            return List.of();
        }
        ItemStack out = stack(recipe.output(), recipe.outputCount());
        return out.isEmpty() ? List.of() : List.of(out);
    }

    /** 结晶器：输入 → 主产物 +（可选）副产物。 */
    public static List<ItemStack> crystalResults(ItemStack input) {
        if (input.isEmpty()) {
            return List.of();
        }
        MachineRecipes.Crystal recipe = CRYSTAL_BY_INPUT.get(BuiltInRegistries.ITEM.getKey(input.getItem()));
        if (recipe == null) {
            return List.of();
        }
        List<ItemStack> out = new ArrayList<>(2);
        ItemStack first = stack(recipe.output1(), recipe.output1Count());
        if (!first.isEmpty()) {
            out.add(first);
        }
        if (recipe.output2() != null) {
            ItemStack second = stack(recipe.output2(), recipe.output2Count());
            if (!second.isEmpty()) {
                out.add(second);
            }
        }
        return out;
    }

    // ---------------------------------------------------------------- 物质化器

    /** 水晶袋里的物品（组件是物品栏镜像；没有内容时返回空列表）。 */
    public static List<ItemStack> bagContents(ItemStack bag) {
        if (bag.isEmpty()) {
            return List.of();
        }
        List<ItemStack> stored = bag.get(ACDataComponents.ITEM_CONTAINER.get());
        return stored == null ? List.of() : stored;
    }

    /**
     * 袋子当前能物质化出的产物。一件产物只占一格——原作 {@code refreshRecipes} 是按「能做出什么」铺展示格，
     * 不是按「有多少条配方」铺；同一个产物有多条配方（例如石头有 7 种变体）时只出现一次。
     */
    public static List<ItemStack> materializable(ItemStack bag) {
        List<ItemStack> contents = bagContents(bag);
        if (contents.isEmpty()) {
            return List.of();
        }
        List<ItemStack> out = new ArrayList<>();
        java.util.Set<ResourceLocation> seen = new java.util.HashSet<>();
        for (MachineRecipes.Materialize recipe : materials()) {
            ItemStack candidate = stack(recipe.output(), recipe.outputCount());
            if (candidate.isEmpty()) {
                continue;
            }
            ResourceLocation key = BuiltInRegistries.ITEM.getKey(candidate.getItem());
            if (seen.contains(key) || satisfied(contents, recipe) == null) {
                continue;
            }
            seen.add(key);
            out.add(candidate);
        }
        return out;
    }

    /** 这个展示物能不能做（有配方且袋子里够料）。 */
    public static boolean canMaterialize(ItemStack shown, ItemStack bag) {
        return findRecipe(shown, bagContents(bag)) != null;
    }

    /** 扣掉配方要求的晶体（按数量，不是每种一个）；成功返回 true。 */
    public static boolean consumeFor(ItemStack shown, ItemStack bag) {
        List<ItemStack> contents = new ArrayList<>(bagContents(bag));
        MachineRecipes.Materialize recipe = findRecipe(shown, contents);
        if (recipe == null) {
            return false;
        }
        java.util.Map<Integer, Integer> plan = satisfied(contents, recipe);
        if (plan == null) {
            return false;
        }
        for (java.util.Map.Entry<Integer, Integer> entry : plan.entrySet()) {
            int index = entry.getKey();
            ItemStack slot = contents.get(index);
            slot.shrink(entry.getValue());
            if (slot.isEmpty()) {
                contents.set(index, ItemStack.EMPTY);
            }
        }
        bag.set(ACDataComponents.ITEM_CONTAINER.get(), contents);
        return true;
    }

    /** 找到这个展示物对应、且袋子内容确实满足的那条配方；同一产物有多条配方时逐条试。 */
    @Nullable
    private static MachineRecipes.Materialize findRecipe(ItemStack shown, List<ItemStack> contents) {
        if (shown.isEmpty()) {
            return null;
        }
        ResourceLocation key = BuiltInRegistries.ITEM.getKey(shown.getItem());
        for (MachineRecipes.Materialize recipe : materials()) {
            if (!key.equals(parse(recipe.output()))) {
                continue;
            }
            if (satisfied(contents, recipe) != null) {
                return recipe;
            }
        }
        return null;
    }

    /**
     * 判断袋子内容是否满足配方，返回「槽位 → 要扣几个」；料不够返回 {@code null}。
     * <p>
     * 原作材料带数量（{@code new ItemStack(ACItems.crystal_silica, 4)} 表示要 4 个晶体），
     * 所以这里按需求总数逐槽折算，允许一件材料从同一格取多个。
     */
    @Nullable
    private static java.util.Map<Integer, Integer> satisfied(List<ItemStack> contents,
                                                            MachineRecipes.Materialize recipe) {
        java.util.Map<ResourceLocation, Integer> need = new java.util.HashMap<>();
        for (MachineRecipes.Input in : recipe.inputs()) {
            ResourceLocation key = parse(in.id());
            if (key == null) {
                return null;
            }
            need.merge(key, in.count(), Integer::sum);
        }
        java.util.Map<Integer, Integer> plan = new java.util.HashMap<>();
        for (java.util.Map.Entry<ResourceLocation, Integer> entry : need.entrySet()) {
            int remaining = entry.getValue();
            for (int i = 0; i < contents.size() && remaining > 0; i++) {
                ItemStack slot = contents.get(i);
                if (slot.isEmpty()) {
                    continue;
                }
                if (!BuiltInRegistries.ITEM.getKey(slot.getItem()).equals(entry.getKey())) {
                    continue;
                }
                int take = Math.min(remaining, slot.getCount() - plan.getOrDefault(i, 0));
                if (take <= 0) {
                    continue;
                }
                plan.merge(i, take, Integer::sum);
                remaining -= take;
            }
            if (remaining > 0) {
                return null;
            }
        }
        return plan;
    }
}
