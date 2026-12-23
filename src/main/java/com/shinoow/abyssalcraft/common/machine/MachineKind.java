package com.shinoow.abyssalcraft.common.machine;

import com.shinoow.abyssalcraft.registry.ACItems;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;

/**
 * 机器种类表：一台机器的全部「配置」都在这里——GUI 贴图、槽位坐标、PE 容量、配方。
 * <p>
 * 对应原作的 {@code Container*} / {@code TileEntity*} 成对文件。1.21.1 里方块实体、
 * 菜单、界面各只有一份通用实现，差异下沉到本枚举，新增机器只要加一行配置。
 */
public enum MachineKind {

    /** 结晶器：把恐惧碎片在 PE 场里重结晶成暗影宝石碎片；副产物槽吃下溢出。 */
    CRYSTALLIZER("crystallizer", "crystallizer", 166, 4_000, 1_000, 200,
            new int[][]{{56, 17}, {56, 53}}, new int[][]{{116, 35}, {132, 35}}, new int[][]{}),

    /** 转化器：把珊瑚瘟疫腐肉净化为反珊瑚腐肉。原作同样是 200 tick 一件、烧燃料。 */
    TRANSMUTATOR("transmutator", "transmutator", 166, 4_000, 800, 200,
            new int[][]{{56, 17}, {56, 53}}, new int[][]{{116, 35}}, new int[][]{}),

    /**
     * 物质化器：水晶袋放左侧上格、死灵之书放左侧下格，右边 3×6 展示格列出「袋子里的晶体能做出来的东西」，
     * 取走一件就扣掉配方晶体（原作 {@code ContainerMaterializer} 6×3 展示格 + {@code SlotMaterializer}）。
     */
    MATERIALIZER("materializer", "materializer", 166, 8_000, 1_500, 240,
            new int[][]{}, displayGrid(6, 3), new int[][]{{14, 17}, {14, 53}}),

    /** 能量容器：给物品充 PE / 从物品抽 PE。容量照原作 {@code BlockEnergyContainer#getMaxEnergy} = 10000。 */
    ENERGY_CONTAINER("energy_container", "energycontainer", 166, 10_000, 0, 0,
            new int[][]{}, new int[][]{}, new int[][]{{44, 38}, {116, 38}}),

    /** 能量沉积器：把 PE 压进石板一类载体。 */
    ENERGY_DEPOSITIONER("energy_depositioner", "energydepositioner", 166, 10_000, 0, 0,
            new int[][]{{44, 38}}, new int[][]{{116, 38}}, new int[][]{}),

    /** 连续酿造台：三瓶位 + 材料 + 燃料 + 三成品位。 */
    BREWING_STAND("sequential_brewing_stand", "sequential_brewing_stand", 166, 0, 0, 200,
            new int[][]{{56, 51}, {79, 58}, {102, 51}}, new int[][]{{152, 17}, {152, 35}, {152, 53}},
            new int[][]{{79, 17}, {17, 17}}),

    /** 状态转换器：7×7 网格 ↔ 石板，200 tick 一次。 */
    STATE_TRANSFORMER("state_transformer", "statetransformer", 238, 0, 0, 200,
            new int[][]{{8, 71}}, grid49(), new int[][]{}),

    /**
     * 撕裂基座：给物品充 PE，法杖与四格产物按原作落位。
     * PE 上限照原作 {@code TileEntityRendingPedestal#getMaxEnergy()} 是 5000（不是 10000）。
     */
    RENDING_PEDESTAL("rending_pedestal", "rendingpedestal", 166, 5_000, 0, 0,
            new int[][]{{26, 52}, {26, 21}},
            new int[][]{{73, 52}, {94, 52}, {114, 52}, {135, 52}}, new int[][]{}),

    /** 研究台：只有玩家背包，界面用来读知识进度。 */
    RESEARCH_TABLE("research_table", "research_table", 238, 0, 0, 0,
            new int[][]{}, new int[][]{}, new int[][]{});

    private final String id;
    private final String guiTexture;
    private final int guiHeight;
    private final int peCapacity;
    private final int peCost;
    private final int ticks;
    private final int[][] inputs;
    private final int[][] outputs;
    private final int[][] extras;

    MachineKind(String id, String guiTexture, int guiHeight, int peCapacity, int peCost, int ticks,
                int[][] inputs, int[][] outputs, int[][] extras) {
        this.id = id;
        this.guiTexture = guiTexture;
        this.guiHeight = guiHeight;
        this.peCapacity = peCapacity;
        this.peCost = peCost;
        this.ticks = ticks;
        this.inputs = inputs;
        this.outputs = outputs;
        this.extras = extras;
    }

    public String id() {
        return this.id;
    }

    public String guiTexture() {
        return this.guiTexture;
    }

    public int guiHeight() {
        return this.guiHeight;
    }

    public int peCapacity() {
        return this.peCapacity;
    }

    public int peCost() {
        return this.peCost;
    }

    public int ticks() {
        return this.ticks;
    }

    public int[] inputSlot(int index) {
        return this.inputs[index];
    }

    public int[] outputSlot(int index) {
        return this.outputs[index];
    }

    public int[] extraSlot(int index) {
        return this.extras[index];
    }

    /**
     * 输入槽的放置规则，对应原作 {@code Container*} 里给该槽位挑的 {@code Slot} 子类。
     * 默认 {@link SlotRule#ANY}（原作多数输入槽就是裸 {@code Slot}）。
     */
    public SlotRule inputRule(int index) {
        return switch (this) {
            case ENERGY_DEPOSITIONER -> index == 0 ? SlotRule.STONE_TABLET : SlotRule.ANY;
            case STATE_TRANSFORMER -> index == 0 ? SlotRule.STONE_TABLET : SlotRule.ANY;
            case RENDING_PEDESTAL -> switch (index) {
                case 0 -> SlotRule.PE_ITEM;
                case 1 -> SlotRule.RENDING_STAFF;
                default -> SlotRule.ANY;
            };
            case BREWING_STAND -> SlotRule.POTION;
            default -> SlotRule.ANY;
        };
    }

    /**
     * 输出槽的放置规则。默认 {@link SlotRule#NONE}（输出槽一律不受理放入）；
     * 状态转换器的 7×7 网格虽然挂在输出区，原作却是 {@code SlotNoInventory}（可以放东西），
     * 连续酿造台的三个成品位原作也是 {@code Potion}（可以放药水）。
     */
    public SlotRule outputRule(int index) {
        return switch (this) {
            case STATE_TRANSFORMER -> SlotRule.NO_INVENTORY;
            case BREWING_STAND -> SlotRule.POTION;
            default -> SlotRule.NONE;
        };
    }

    /** 额外槽（水晶袋 / 死灵之书 / PE 物品 / 材料 / 燃料）的放置规则。 */
    public SlotRule extraRule(int index) {
        return switch (this) {
            case MATERIALIZER -> index == 0 ? SlotRule.CRYSTAL_BAG : SlotRule.NECRONOMICON;
            case ENERGY_CONTAINER -> SlotRule.PE_ITEM;
            case BREWING_STAND -> index == 0 ? SlotRule.BREW_INGREDIENT : SlotRule.BREW_FUEL;
            default -> SlotRule.ANY;
        };
    }

    /** 本机酿造表认不认这件下料（对应原作 {@code BrewingRecipeRegistry.isValidIngredient}）。 */
    public boolean isBrewIngredient(ItemStack stack) {
        return this == BREWING_STAND && (stack.is(Items.NETHER_WART) || stack.is(Items.GHAST_TEAR)
                || stack.is(Items.GLISTERING_MELON_SLICE) || stack.is(Items.BLAZE_POWDER)
                || stack.is(Items.SPIDER_EYE));
    }

    public int inputCount() {
        return this.inputs.length;
    }

    public int outputCount() {
        return this.outputs.length;
    }

    public int extraCount() {
        return this.extras.length;
    }

    public int slotCount() {
        return this.inputs.length + this.outputs.length + this.extras.length;
    }

    public int playerInvY() {
        return this == RESEARCH_TABLE || this == STATE_TRANSFORMER ? 156 : 84;
    }

    public int hotbarY() {
        return this == RESEARCH_TABLE || this == STATE_TRANSFORMER ? 214 : 142;
    }

    /** 输入槽在主处理链里的位置（第一个输入槽）。 */
    public int firstInput() {
        return 0;
    }

    /** 输出槽起始索引。 */
    public int firstOutput() {
        return this.inputs.length;
    }

    /** 额外槽（燃料 / 书 / 袋子）起始索引。 */
    public int firstExtra() {
        return this.inputs.length + this.outputs.length;
    }

    /** 该机器是否吃 PE。 */
    public boolean usesPe() {
        // 结晶器 / 转化器在原作里是「烧燃料」驱动（TileEntityCrystallizer#getCrystallizationTime /
        // TileEntityTransmutator#getItemBurnTime），一点 PE 都不收；这里不能沿用 PE 通路。
        // 物质化器同样不收 PE：它是拿袋子里的晶体直接换产物。
        if (this.usesFuel() || this == MATERIALIZER) {
            return false;
        }
        // 只剩「给物品充放 PE」的三台：能量容器、能量沉积器、撕裂基座。
        return this == ENERGY_CONTAINER || this == ENERGY_DEPOSITIONER || this == RENDING_PEDESTAL;
    }

    /** 是否燃料驱动（原作结晶器 / 转化器）。 */
    public boolean usesFuel() {
        return this == CRYSTALLIZER || this == TRANSMUTATOR;
    }

    /** 燃料槽在物品栏里的索引：原作 slot 0 = 原料、slot 1 = 燃料、slot 2/3 = 产物。 */
    public int fuelSlot() {
        return 1;
    }

    /**
     * 燃料能烧多少 tick（原作 {@code TileEntityCrystallizer#getCrystallizationTime} 与
     * {@code TileEntityTransmutator#getItemBurnTime}）；0 表示这件东西不是本机的燃料。
     */
    public int fuelBurnTime(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        if (this == CRYSTALLIZER) {
            if (stack.is(ACItems.DREAD_FRAGMENT.get())) {
                return 100;
            }
            if (stack.is(ACItems.DREADED_SHARD_OF_ABYSSALNITE.get())) {
                return 1000;
            }
            if (stack.is(Items.BLAZE_POWDER)) {
                return 1200;
            }
            if (stack.is(Items.BLAZE_ROD)) {
                return 2400;
            }
            if (stack.is(ACItems.METHANE.get())) {
                return 10000;
            }
            if (stack.is(ACItems.CARBON_CLUSTER.get())) {
                return 1600;
            }
            if (stack.is(ACItems.DENSE_CARBON_CLUSTER.get())) {
                return 12800;
            }
            if (stack.is(regItem("carbon_crystal"))) {
                return 200;
            }
            if (stack.is(regBlockItem("carbon_crystal_cluster"))) {
                return 1800;
            }
            return 0;
        }
        if (this == TRANSMUTATOR) {
            if (stack.is(ACItems.CORALIUM_PLAGUED_FLESH.get()) || stack.is(ACItems.GHOUL_FLESH.get())) {
                return 100;
            }
            if (stack.is(ACItems.CORALIUM_BRICK.get()) || stack.is(ACItems.CORALIUM_GEM.get())) {
                return 200;
            }
            // 原作 coralium_gem_cluster_2..9 → 400 / 600 / ... / 1800，本仓 id 是 ccluster2..ccluster9
            for (int size = 2; size <= 9; ++size) {
                if (stack.is(regItem("ccluster" + size))) {
                    return 200 * size;
                }
            }
            if (stack.is(ACItems.CORALIUM_PEARL.get())) {
                return 2000;
            }
            if (stack.is(ACItems.TRANSMUTATION_GEM.get())) {
                return 10000;
            }
            if (stack.is(ACItems.CORALIUM_CHUNK.get())) {
                return 16200;
            }
            if (stack.is(Items.BLAZE_POWDER)) {
                return 1200;
            }
            if (stack.is(Items.BLAZE_ROD)) {
                return 2400;
            }
            if (stack.is(ACItems.METHANE.get())) {
                return 10000;
            }
            return 0;
        }
        return 0;
    }

    private static net.minecraft.world.item.Item regItem(String id) {
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.get(
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("abyssalcraft", id));
    }

    private static net.minecraft.world.item.Item regBlockItem(String id) {
        return net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("abyssalcraft", id)).asItem();
    }

    /** 结果查询：返回 {@code null} 表示这个输入在本机器上没有配方。 */
    @Nullable
    public ItemStack findResult(ItemStack input) {
        List<ItemStack> results = findResults(input);
        return results.isEmpty() ? ItemStack.EMPTY : results.get(0);
    }

    /**
     * 一次加工的全部产物：结晶器可能同时出主产物与副产物，其余机器只有一件。
     * 表来自 {@code api/recipe/MachineRecipes}（原作 {@code AbyssalCrafting} 搬运），不再写死单条配方。
     */
    public List<ItemStack> findResults(ItemStack input) {
        if (input.isEmpty()) {
            return List.of();
        }
        return switch (this) {
            case CRYSTALLIZER -> com.shinoow.abyssalcraft.api.recipe.MachineRecipeTable.crystalResults(input);
            case TRANSMUTATOR -> com.shinoow.abyssalcraft.api.recipe.MachineRecipeTable.transmuteResult(input);
            default -> List.of();
        };
    }

    /** 酿造：材料 → 药水。 */
    @Nullable
    public ItemStack brew(ItemStack potion, ItemStack ingredient) {
        if (potion.is(Items.POTION)) {
            PotionContents contents = potion.get(net.minecraft.core.component.DataComponents.POTION_CONTENTS);
            boolean water = contents != null && contents.is(Potions.WATER);
            if (water && ingredient.is(Items.NETHER_WART)) {
                return potionWith(Potions.AWKWARD);
            }
            boolean awkward = contents != null && contents.is(Potions.AWKWARD);
            if (awkward && ingredient.is(Items.GHAST_TEAR)) {
                return potionWith(Potions.REGENERATION);
            }
            if (awkward && ingredient.is(Items.GLISTERING_MELON_SLICE)) {
                return potionWith(Potions.HEALING);
            }
            if (awkward && ingredient.is(Items.BLAZE_POWDER)) {
                return potionWith(Potions.STRENGTH);
            }
            if (awkward && ingredient.is(Items.SPIDER_EYE)) {
                return potionWith(Potions.POISON);
            }
        }
        return ItemStack.EMPTY;
    }

    private static ItemStack potionWith(net.minecraft.core.Holder<net.minecraft.world.item.alchemy.Potion> potion) {
        ItemStack stack = new ItemStack(Items.POTION);
        stack.set(net.minecraft.core.component.DataComponents.POTION_CONTENTS,
                new PotionContents(potion));
        return stack;
    }

    /** 供 datagen / 调试遍历。 */
    public static List<MachineKind> all() {
        return List.of(values());
    }

    /** 能量竖条的左上角（贴图坐标）；{@code null} 表示这台机器不画能量条。 */
    public int[] energyBarPos() {
        return switch (this) {
            case CRYSTALLIZER -> new int[]{56, 36};
            case TRANSMUTATOR -> new int[]{57, 36};
            default -> null;
        };
    }

    /** 进度箭头的左上角（贴图坐标）；{@code null} 表示不画箭头。 */
    public int[] progressArrowPos() {
        return switch (this) {
            case CRYSTALLIZER, TRANSMUTATOR -> new int[]{79, 34};
            case ENERGY_DEPOSITIONER -> new int[]{76, 38};
            default -> null;
        };
    }

    /** 是否在标题下方居中显示「x/y PE」。 */
    public boolean peText() {
        // 原作 GuiRendingPedestal 第 20 行同样居中打「%d/%d PE」。
        return this == ENERGY_CONTAINER || this == ENERGY_DEPOSITIONER || this == RENDING_PEDESTAL;
    }

    /** 标题用白字（结晶器 / 嬗变器沿用原作）。 */
    public boolean whiteTitle() {
        return this == CRYSTALLIZER || this == TRANSMUTATOR;
    }

    /** 展示格：原作 44 + 17j, 17 + 17i（物质化器 6 列 × 3 行）。 */
    private static int[][] displayGrid(int columns, int rows) {
        int[][] grid = new int[columns * rows][2];
        for (int i = 0; i < grid.length; ++i) {
            grid[i] = new int[]{44 + (i % columns) * 17, 17 + (i / columns) * 17};
        }
        return grid;
    }

    /** 7×7 网格槽位（原作 44 + 18j, 17 + 18i）。 */    private static int[][] grid49() {
        int[][] grid = new int[49][2];
        for (int i = 0; i < 49; ++i) {
            grid[i] = new int[]{44 + (i % 7) * 18, 17 + (i / 7) * 18};
        }
        return grid;
    }
}
