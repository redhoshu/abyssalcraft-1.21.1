package com.shinoow.abyssalcraft.integration.jei;

import com.shinoow.abyssalcraft.api.recipe.MachineRecipeTable;
import com.shinoow.abyssalcraft.api.ritual.RitualRegistry;
import com.shinoow.abyssalcraft.common.machine.MachineKind;
import com.shinoow.abyssalcraft.common.spell.SpellKind;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACItems;
import java.util.ArrayList;
import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;

/**
 * JEI 插件（对应原作 {@code integration/jei} 的八个分类，这里按本仓已有功能收敛为六个）。
 * <p>
 * 数据源一律是运行期注册表与 {@link MachineKind}，不另存一份配方表：
 * <ul>
 *   <li>结晶器 / 嬗变器 / 物质化器 / 连续酿造台：机器配方；</li>
 *   <li>仪式：{@link RitualRegistry} 里的全部仪式；</li>
 *   <li>法术：{@link SpellKind} 的 14 道法术；</li>
 *   <li>撕裂基座 / 状态转换器 / 能量容器等没有「物品→物品」配方的机器，走物品说明页。</li>
 * </ul>
 */
@JeiPlugin
public class ACJeiPlugin implements IModPlugin {

    public static final RecipeType<MachineRecipe> CRYSTALLIZER =
            RecipeType.create("abyssalcraft", "crystallizer", MachineRecipe.class);
    public static final RecipeType<MachineRecipe> TRANSMUTATOR =
            RecipeType.create("abyssalcraft", "transmutator", MachineRecipe.class);
    public static final RecipeType<MachineRecipe> MATERIALIZER =
            RecipeType.create("abyssalcraft", "materializer", MachineRecipe.class);
    public static final RecipeType<MachineRecipe> BREWING =
            RecipeType.create("abyssalcraft", "brewing", MachineRecipe.class);
    public static final RecipeType<RitualRecipe> RITUAL =
            RecipeType.create("abyssalcraft", "ritual", RitualRecipe.class);
    public static final RecipeType<SpellRecipe> SPELL =
            RecipeType.create("abyssalcraft", "spell", SpellRecipe.class);
    public static final RecipeType<RendingRecipe> RENDING =
            RecipeType.create("abyssalcraft", "rending", RendingRecipe.class);
    public static final RecipeType<AnvilForgingRecipe> ANVIL =
            RecipeType.create("abyssalcraft", "anvil", AnvilForgingRecipe.class);

    private static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath("abyssalcraft", "jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper helper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(
                new MachineRecipeCategory(CRYSTALLIZER,
                        Component.translatable("jei.abyssalcraft.category.crystallization"),
                        MachineRecipeCategory.iconOf(helper, ACBlocks.CRYSTALLIZER.get()), 1, 2),
                new MachineRecipeCategory(TRANSMUTATOR,
                        Component.translatable("jei.abyssalcraft.category.transmutation"),
                        MachineRecipeCategory.iconOf(helper, ACBlocks.TRANSMUTATOR.get()), 1, 1),
                new MachineRecipeCategory(MATERIALIZER,
                        Component.translatable("jei.abyssalcraft.category.materialization"),
                        MachineRecipeCategory.iconOf(helper, ACBlocks.MATERIALIZER.get()), 3, 1),
                new MachineRecipeCategory(BREWING,
                        Component.translatable("jei.abyssalcraft.category.brewing"),
                        MachineRecipeCategory.iconOf(helper, ACBlocks.SEQUENTIAL_BREWING_STAND.get()), 2, 1),
                new RitualRecipeCategory(RITUAL,
                        Component.translatable("jei.abyssalcraft.category.ritual"),
                        RitualRecipeCategory.iconOf(helper, ACBlocks.RITUAL_ALTAR.get())),
                new SpellRecipeCategory(SPELL,
                        Component.translatable("jei.abyssalcraft.category.spell"),
                        SpellRecipeCategory.iconOf(helper, ACItems.NECRONOMICON.get())),
                new RendingRecipeCategory(RENDING,
                        Component.translatable("jei.abyssalcraft.category.rending"),
                        RendingRecipeCategory.iconOf(helper, ACItems.STAFF_OF_RENDING.get())),
                new AnvilForgingRecipeCategory(ANVIL,
                        Component.translatable("jei.abyssalcraft.category.anvil"),
                        AnvilForgingRecipeCategory.iconOf(helper, Items.ANVIL)));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        // 三台机器：直接用运行时查表层的解析结果，JEI 里的条目与游戏里能做的完全一致。
        int transmutePe = MachineKind.TRANSMUTATOR.peCost();
        int transmuteTicks = MachineKind.TRANSMUTATOR.ticks();
        List<MachineRecipe> transmutes = new ArrayList<>();
        for (var recipe : MachineRecipeTable.resolvedTransmutes()) {
            transmutes.add(new MachineRecipe("transmutator/" + recipe.input(),
                    List.of(MachineRecipeTable.stack(recipe.input(), recipe.inputCount())),
                    List.of(MachineRecipeTable.stack(recipe.output(), recipe.outputCount())),
                    transmutePe, transmuteTicks));
        }
        registration.addRecipes(TRANSMUTATOR, transmutes);

        int crystalPe = MachineKind.CRYSTALLIZER.peCost();
        int crystalTicks = MachineKind.CRYSTALLIZER.ticks();
        List<MachineRecipe> crystals = new ArrayList<>();
        for (var recipe : MachineRecipeTable.resolvedCrystals()) {
            List<ItemStack> outputs = new ArrayList<>(2);
            outputs.add(MachineRecipeTable.stack(recipe.output1(), recipe.output1Count()));
            if (recipe.output2() != null) {
                ItemStack second = MachineRecipeTable.stack(recipe.output2(), recipe.output2Count());
                if (!second.isEmpty()) {
                    outputs.add(second);
                }
            }
            crystals.add(new MachineRecipe("crystallizer/" + recipe.input(),
                    List.of(MachineRecipeTable.stack(recipe.input(), recipe.inputCount())),
                    outputs, crystalPe, crystalTicks));
        }
        registration.addRecipes(CRYSTALLIZER, crystals);

        int materializePe = MachineKind.MATERIALIZER.peCost();
        int materializeTicks = MachineKind.MATERIALIZER.ticks();
        List<MachineRecipe> materials = new ArrayList<>();
        for (var recipe : MachineRecipeTable.resolvedMaterials()) {
            List<ItemStack> inputs = new ArrayList<>();
            for (var entry : recipe.inputs()) {
                ItemStack crystal = MachineRecipeTable.stack(entry.id(), entry.count());
                if (!crystal.isEmpty()) {
                    inputs.add(crystal);
                }
            }
            materials.add(new MachineRecipe("materializer/" + recipe.output(), inputs,
                    List.of(MachineRecipeTable.stack(recipe.output(), recipe.outputCount())),
                    materializePe, materializeTicks));
        }
        registration.addRecipes(MATERIALIZER, materials);

        registration.addRecipes(BREWING, brewingRecipes());

        List<RitualRecipe> rituals = new ArrayList<>();
        RitualRegistry.instance().getAll().forEach(ritual -> rituals.add(RitualRecipe.of(ritual)));
        registration.addRecipes(RITUAL, rituals);

        List<SpellRecipe> spells = new ArrayList<>();
        for (SpellKind spell : SpellKind.values()) {
            spells.add(SpellRecipe.of(spell));
        }
        registration.addRecipes(SPELL, spells);

        registration.addRecipes(RENDING, rendingRecipes());
        registration.addRecipes(ANVIL, anvilRecipes());

        // 没有「物品→物品」配方的机器，用说明页交代用法。
        registration.addItemStackInfo(new ItemStack(ACBlocks.RENDING_PEDESTAL.get()),
                Component.translatable("jei.abyssalcraft.rending_pedestal.info"));
        registration.addItemStackInfo(new ItemStack(ACBlocks.STATE_TRANSFORMER.get()),
                Component.translatable("jei.abyssalcraft.state_transformer.info"));
        registration.addItemStackInfo(new ItemStack(ACBlocks.ENERGY_CONTAINER.get()),
                Component.translatable("jei.abyssalcraft.energy_container.info"));
        registration.addItemStackInfo(new ItemStack(ACBlocks.ENERGY_DEPOSITIONER.get()),
                Component.translatable("jei.abyssalcraft.energy_depositioner.info"));
        registration.addItemStackInfo(new ItemStack(ACBlocks.RESEARCH_TABLE.get()),
                Component.translatable("jei.abyssalcraft.research_table.info"));
        registration.addItemStackInfo(new ItemStack(ACBlocks.MULTI_BLOCK.get()),
                Component.translatable("jei.abyssalcraft.multi_block.info"));

        com.shinoow.abyssalcraft.AbyssalCraft.LOGGER.info(
                "JEI 分类配方：嬗变 {} / 结晶 {} / 物质化 {} / 酿造 {} / 仪式 {} / 法术 {} / 撕裂 {} / 铁砧 {}",
                transmutes.size(), crystals.size(), materials.size(), brewingRecipes().size(),
                rituals.size(), spells.size(), rendingRecipes().size(), anvilRecipes().size());
        com.shinoow.abyssalcraft.AbyssalCraft.LOGGER.info("JEI 跳过的机器配方（物品未注册）：{}",
                MachineRecipeTable.unresolvedReport());
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalysts(CRYSTALLIZER, ACBlocks.CRYSTALLIZER.get());
        registration.addRecipeCatalysts(TRANSMUTATOR, ACBlocks.TRANSMUTATOR.get());
        registration.addRecipeCatalysts(MATERIALIZER, ACBlocks.MATERIALIZER.get());
        registration.addRecipeCatalysts(BREWING, ACBlocks.SEQUENTIAL_BREWING_STAND.get());
        registration.addRecipeCatalysts(RITUAL, ACBlocks.RITUAL_ALTAR.get());
        registration.addRecipeCatalysts(SPELL, ACItems.NECRONOMICON.get());
        registration.addRecipeCatalysts(ANVIL, Items.ANVIL);
        registration.addRecipeCatalysts(RENDING, ACItems.STAFF_OF_RENDING.get(),
                ACItems.ABYSSAL_WASTELAND_STAFF_OF_RENDING.get(),
                ACItems.DREADLANDS_STAFF_OF_RENDING.get(),
                ACItems.OMOTHOL_STAFF_OF_RENDING.get());
    }

    /** 铁砧锻造：直接读 {@code AnvilForgingRecipes}，不另存配方表。 */
    private static List<AnvilForgingRecipe> anvilRecipes() {
        List<AnvilForgingRecipe> list = new ArrayList<>();
        int index = 0;
        for (com.shinoow.abyssalcraft.api.recipe.AnvilForging forging
                : com.shinoow.abyssalcraft.api.recipe.AnvilForgingRecipes.instance().getRecipes()) {
            list.add(new AnvilForgingRecipe("anvil/" + index++,
                    forging.getInput1(), forging.getInput2(), forging.getOutput(), forging.getPrice()));
        }
        return list;
    }

    /** 撕裂之杖：直接读 {@code RendingRegistry}，按能量名挑对应等级的杖做展示。 */
    private static List<RendingRecipe> rendingRecipes() {
        List<RendingRecipe> list = new ArrayList<>();
        for (com.shinoow.abyssalcraft.api.rending.Rending rending
                : com.shinoow.abyssalcraft.api.rending.RendingRegistry.instance().getRendings()) {
            ItemStack staff = switch (rending.getName().toLowerCase()) {
                case "abyssal" -> new ItemStack(ACItems.ABYSSAL_WASTELAND_STAFF_OF_RENDING.get());
                case "dread" -> new ItemStack(ACItems.DREADLANDS_STAFF_OF_RENDING.get());
                case "omothol" -> new ItemStack(ACItems.OMOTHOL_STAFF_OF_RENDING.get());
                default -> new ItemStack(ACItems.STAFF_OF_RENDING.get());
            };
            list.add(new RendingRecipe("rending/" + rending.getName().toLowerCase(), staff,
                    rending.getOutput(), rending.getMaxEnergy(), rending.getDescriptionKey(),
                    rending.getDimension()));
        }
        return list;
    }

    // ---------------------------------------------------------------- 配方构造

    /** 连续酿造台的配方表与 {@link MachineKind#brew} 保持一一对应。 */
    private static List<MachineRecipe> brewingRecipes() {
        int ticks = MachineKind.BREWING_STAND.ticks();
        List<MachineRecipe> list = new ArrayList<>();
        list.add(brew("brewing/awkward", potion(Potions.WATER), new ItemStack(Items.NETHER_WART),
                potion(Potions.AWKWARD), ticks));
        list.add(brew("brewing/regeneration", potion(Potions.AWKWARD), new ItemStack(Items.GHAST_TEAR),
                potion(Potions.REGENERATION), ticks));
        list.add(brew("brewing/healing", potion(Potions.AWKWARD), new ItemStack(Items.GLISTERING_MELON_SLICE),
                potion(Potions.HEALING), ticks));
        list.add(brew("brewing/strength", potion(Potions.AWKWARD), new ItemStack(Items.BLAZE_POWDER),
                potion(Potions.STRENGTH), ticks));
        list.add(brew("brewing/poison", potion(Potions.AWKWARD), new ItemStack(Items.SPIDER_EYE),
                potion(Potions.POISON), ticks));
        return list;
    }

    private static MachineRecipe brew(String id, ItemStack potionIn, ItemStack ingredient,
                                      ItemStack potionOut, int ticks) {
        return new MachineRecipe(id, List.of(potionIn, ingredient), List.of(potionOut), 0, ticks);
    }

    private static ItemStack potion(Holder<Potion> potion) {
        ItemStack stack = new ItemStack(Items.POTION);
        stack.set(DataComponents.POTION_CONTENTS, new PotionContents(potion));
        return stack;
    }
}
