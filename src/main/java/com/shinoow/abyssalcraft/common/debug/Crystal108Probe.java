package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.api.recipe.MachineRecipes;
import com.shinoow.abyssalcraft.api.recipe.MachineRecipeTable;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 108 批探针（{@code -Pcrystal108probe=true}）：结晶器 / 嬗变器的「产物数量」与「药水变体」。
 * <p>
 * 两处原作语义：
 * <ul>
 *   <li>产物数量写死在 {@code new ItemStack(item, n)} 的 count 上（氢 shard 6 / 氧 shard 3、骨粉 4、
 *       青金石矿 21+8…），生成脚本以前一律按 1 报，等于把整套机器的产率砍掉一大截。</li>
 *   <li>{@code PotionUtils.addPotionToItemStack(..., PotionTypes.WATER)} 在原作按 meta 精确比较，
 *       只有水瓶能结晶，别的药水一律不认。</li>
 * </ul>
 */
@EventBusSubscriber
public final class Crystal108Probe {

    private static final int[] OK = {0};
    private static final int[] BAD = {0};

    private Crystal108Probe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!Boolean.getBoolean("abyssalcraft.crystal108probe")) {
            return;
        }
        try {
            // ---- 表结构 ----
            int potionRecipes = 0;
            MachineRecipes.Crystal potionRecipe = null;
            for (MachineRecipes.Crystal recipe : MachineRecipes.CRYSTALS) {
                if ("minecraft:potion".equals(recipe.input())) {
                    potionRecipes++;
                    potionRecipe = recipe;
                }
                check("crystal counts positive: " + recipe.input(),
                        recipe.inputCount() > 0 && recipe.output1Count() > 0 && recipe.output2Count() >= 0,
                        recipe.inputCount() + "/" + recipe.output1Count() + "/" + recipe.output2Count());
                check("crystal output id resolvable: " + recipe.input(),
                        !MachineRecipeTable.stack(recipe.output1(), 1).isEmpty(),
                        recipe.output1());
            }
            for (MachineRecipes.Transmute recipe : MachineRecipes.TRANSMUTES) {
                check("transmute counts positive: " + recipe.input(),
                        recipe.inputCount() > 0 && recipe.outputCount() > 0,
                        recipe.inputCount() + "/" + recipe.outputCount());
            }
            // ---- 药水输入：原作不区分药水种类（areStacksEqual 不带 NBT，damage 恒 0） ----
            check("only one potion crystal recipe", potionRecipes == 1, String.valueOf(potionRecipes));
            check("potion crystal output is shards",
                    potionRecipe != null && "abyssalcraft:hydrogen_crystal_shard".equals(potionRecipe.output1()),
                    potionRecipe == null ? "null" : potionRecipe.output1());

            ItemStack plainBottle = new ItemStack(Items.POTION);
            ItemStack explicitWater = PotionContents.createItemStack(Items.POTION, Potions.WATER);
            ItemStack healing = PotionContents.createItemStack(Items.POTION, Potions.HEALING);
            ItemStack strength = PotionContents.createItemStack(Items.POTION, Potions.STRONG_STRENGTH);
            ItemStack nightVision = PotionContents.createItemStack(Items.POTION, Potions.LONG_NIGHT_VISION);
            ItemStack splashWater = PotionContents.createItemStack(Items.SPLASH_POTION, Potions.WATER);
            ItemStack lingeringWater = PotionContents.createItemStack(Items.LINGERING_POTION, Potions.WATER);

            expect("plain bottle", MachineRecipeTable.crystalResults(plainBottle), 2,
                    "abyssalcraft:hydrogen_crystal_shard", 6, "abyssalcraft:oxygen_crystal_shard", 3);
            expect("explicit water", MachineRecipeTable.crystalResults(explicitWater), 2,
                    "abyssalcraft:hydrogen_crystal_shard", 6, "abyssalcraft:oxygen_crystal_shard", 3);
            expect("healing potion", MachineRecipeTable.crystalResults(healing), 2,
                    "abyssalcraft:hydrogen_crystal_shard", 6, "abyssalcraft:oxygen_crystal_shard", 3);
            expect("strong strength potion", MachineRecipeTable.crystalResults(strength), 2,
                    "abyssalcraft:hydrogen_crystal_shard", 6, "abyssalcraft:oxygen_crystal_shard", 3);
            expect("long night vision potion", MachineRecipeTable.crystalResults(nightVision), 2,
                    "abyssalcraft:hydrogen_crystal_shard", 6, "abyssalcraft:oxygen_crystal_shard", 3);
            expectEmpty("splash water rejected", MachineRecipeTable.crystalResults(splashWater));
            expectEmpty("lingering water rejected", MachineRecipeTable.crystalResults(lingeringWater));
            expectEmpty("glass bottle rejected", MachineRecipeTable.crystalResults(new ItemStack(Items.GLASS_BOTTLE)));

            // ---- 数量密集的原作条目 ----
            expect("water bucket", MachineRecipeTable.crystalResults(new ItemStack(Items.WATER_BUCKET)), 2,
                    "abyssalcraft:hydrogen_crystal", 12, "abyssalcraft:oxygen_crystal_shard", 6);
            expect("gunpowder", MachineRecipeTable.crystalResults(new ItemStack(Items.GUNPOWDER)), 2,
                    "abyssalcraft:nitrate_crystal_shard", 16, "abyssalcraft:sulfur_crystal_shard", 4);
            expect("stone", MachineRecipeTable.crystalResults(new ItemStack(Items.STONE)), 2,
                    "abyssalcraft:silica_crystal_shard", 4, "abyssalcraft:magnesia_crystal_shard", 4);
            expect("dark prismarine", MachineRecipeTable.crystalResults(new ItemStack(Items.DARK_PRISMARINE)), 2,
                    "abyssalcraft:silica_crystal_shard", 32, "abyssalcraft:beryl_crystal_shard", 32);
            expect("prismarine bricks", MachineRecipeTable.crystalResults(new ItemStack(Items.PRISMARINE_BRICKS)), 2,
                    "abyssalcraft:silica_crystal", 4, "abyssalcraft:beryl_crystal", 4);
            expect("egg", MachineRecipeTable.crystalResults(new ItemStack(Items.EGG)), 2,
                    "abyssalcraft:calcium_crystal_shard", 4, "abyssalcraft:phosphorus_crystal_shard", 4);
            expect("lapis ore", MachineRecipeTable.crystalResults(new ItemStack(Items.LAPIS_ORE)), 2,
                    "abyssalcraft:silica_crystal", 21, "abyssalcraft:potassium_crystal", 8);
            expect("lapis block", MachineRecipeTable.crystalResults(new ItemStack(Items.LAPIS_BLOCK)), 2,
                    "abyssalcraft:silica_crystal_cluster", 6, "abyssalcraft:sulfur_crystal_cluster", 4);

            // 单产物（addSingleCrystallization）也要带数量
            expect("bone meal", MachineRecipeTable.crystalResults(new ItemStack(Items.BONE_MEAL)), 1,
                    "abyssalcraft:phosphorus_crystal_shard", 4, null, 0);
            expect("bone", MachineRecipeTable.crystalResults(new ItemStack(Items.BONE)), 1,
                    "abyssalcraft:calcium_crystal_shard", 4, null, 0);
            expect("rotten flesh", MachineRecipeTable.crystalResults(new ItemStack(Items.ROTTEN_FLESH)), 1,
                    "abyssalcraft:phosphorus_crystal_shard", 8, null, 0);
            expect("blaze powder", MachineRecipeTable.crystalResults(new ItemStack(Items.BLAZE_POWDER)), 1,
                    "abyssalcraft:blaze_crystal_shard", 4, null, 0);

            // ---- 嬗变数量（原作方向：输入在前，产物是第二个参数） ----
            expectTransmute("anti bone", "abyssalcraft:antibone", "minecraft:bone", 2);
            expectTransmute("anti rotten flesh", "abyssalcraft:antiflesh", "minecraft:rotten_flesh", 2);
            expectTransmute("anti spider eye", "abyssalcraft:antispidereye", "minecraft:spider_eye", 2);
            expectTransmute("stone -> darkstone", "minecraft:stone", "abyssalcraft:darkstone", 1);

            MachineRecipes.Transmute brick = findTransmute("abyssalcraft:coralium_stone_brick");
            check("coralium stone brick -> 4 bricks", brick != null && brick.outputCount() == 4,
                    brick == null ? "null" : String.valueOf(brick.outputCount()));

            log("===== checked=" + OK[0] + " diff=" + BAD[0] + " =====");
        } catch (Throwable t) {
            log("[ERROR] " + t);
            t.printStackTrace();
        }
    }

    private static MachineRecipes.Transmute findTransmute(String inputId) {
        for (MachineRecipes.Transmute recipe : MachineRecipes.TRANSMUTES) {
            if (inputId.equals(recipe.input())) {
                return recipe;
            }
        }
        return null;
    }

    private static void expectTransmute(String name, String inputId, String outputId, int outputCount) {
        ItemStack input = MachineRecipeTable.stack(inputId, 1);
        check(name + " input resolvable", !input.isEmpty(), inputId);
        List<ItemStack> out = MachineRecipeTable.transmuteResult(input);
        boolean ok = out.size() == 1
                && outputId.equals(BuiltInRegistries.ITEM.getKey(out.get(0).getItem()).toString())
                && out.get(0).getCount() == outputCount;
        check(name + " -> " + outputId + " x" + outputCount, ok, describe(out));
        check(name + " recipe input count 1",
                findTransmute(inputId) != null && findTransmute(inputId).inputCount() == 1,
                findTransmute(inputId) == null ? "null" : String.valueOf(findTransmute(inputId).inputCount()));
    }

    private static void expect(String name, List<ItemStack> out, int size,
                               String id1, int n1, String id2, int n2) {
        boolean ok = out.size() == size;
        if (ok && size >= 1) {
            ok = id1.equals(BuiltInRegistries.ITEM.getKey(out.get(0).getItem()).toString())
                    && out.get(0).getCount() == n1;
        }
        if (ok && size >= 2 && id2 != null) {
            ok = id2.equals(BuiltInRegistries.ITEM.getKey(out.get(1).getItem()).toString())
                    && out.get(1).getCount() == n2;
        }
        check(name, ok, describe(out));
    }

    private static void expectEmpty(String name, List<ItemStack> out) {
        check(name, out.isEmpty(), describe(out));
    }

    private static String describe(List<ItemStack> out) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < out.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(BuiltInRegistries.ITEM.getKey(out.get(i).getItem())).append(" x").append(out.get(i).getCount());
        }
        return sb.append(']').toString();
    }

    private static void check(String name, boolean ok, String actual) {
        if (ok) {
            OK[0]++;
        } else {
            BAD[0]++;
            log("[DIFF] " + name + " actual=" + actual);
        }
    }

    private static void log(String message) {
        System.out.println("[T108] " + message);
    }
}
