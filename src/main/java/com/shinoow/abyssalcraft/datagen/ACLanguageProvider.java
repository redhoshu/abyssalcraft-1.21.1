package com.shinoow.abyssalcraft.datagen;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACItems;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.LanguageProvider;

import java.util.function.Supplier;

/**
 * 语言文件生成。
 * <p>
 * 原作是 {@code en_US.lang} / {@code zh_cn.lang} 的 {@code tile.xxx.name} 格式，
 * 1.21.1 改为 {@code block.abyssalcraft.xxx} 的 JSON 键，中文名沿用原作译名。
 */
public final class ACLanguageProvider extends LanguageProvider {

    private final boolean chinese;

    public ACLanguageProvider(PackOutput output, String locale) {
        super(output, AbyssalCraft.MOD_ID, locale);
        this.chinese = locale.startsWith("zh");
    }

    @Override
    protected void addTranslations() {
        necronomiconPages();
        ritualTranslations();
        bossDialogs();
        darklandsOakDoor();
        dreadwoodFence();
        block(ACBlocks.DARKSTONE, "Darkstone", "黑暗石");
        block(ACBlocks.DREADSTONE, "Dreadstone", "恐惧石");
        block(ACBlocks.PE_RELAY, "Energy Relay", "能量继电器");
        block(ACBlocks.RITUAL_ALTAR, "Ritual Altar", "仪式祭坛");
        block(ACBlocks.RITUAL_PEDESTAL, "Ritual Pedestal", "仪式基座");
        // 原作 8 种材质共用同一显示名（原作只有 tile.ritualaltar.name / tile.ritualpedestal.name），靠外观区分
        block(ACBlocks.RITUAL_ALTAR_DARKSTONE, "Ritual Altar", "仪式祭坛");
        block(ACBlocks.RITUAL_ALTAR_ABYSSAL_STONE, "Ritual Altar", "仪式祭坛");
        block(ACBlocks.RITUAL_ALTAR_CORALIUM_STONE, "Ritual Altar", "仪式祭坛");
        block(ACBlocks.RITUAL_ALTAR_DREADSTONE, "Ritual Altar", "仪式祭坛");
        block(ACBlocks.RITUAL_ALTAR_ELYSIAN_STONE, "Ritual Altar", "仪式祭坛");
        block(ACBlocks.RITUAL_ALTAR_ETHAXIUM, "Ritual Altar", "仪式祭坛");
        block(ACBlocks.RITUAL_ALTAR_DARK_ETHAXIUM, "Ritual Altar", "仪式祭坛");
        block(ACBlocks.RITUAL_PEDESTAL_DARKSTONE, "Ritual Pedestal", "仪式基座");
        block(ACBlocks.RITUAL_PEDESTAL_ABYSSAL_STONE, "Ritual Pedestal", "仪式基座");
        block(ACBlocks.RITUAL_PEDESTAL_CORALIUM_STONE, "Ritual Pedestal", "仪式基座");
        block(ACBlocks.RITUAL_PEDESTAL_DREADSTONE, "Ritual Pedestal", "仪式基座");
        block(ACBlocks.RITUAL_PEDESTAL_ELYSIAN_STONE, "Ritual Pedestal", "仪式基座");
        block(ACBlocks.RITUAL_PEDESTAL_ETHAXIUM, "Ritual Pedestal", "仪式基座");
        block(ACBlocks.RITUAL_PEDESTAL_DARK_ETHAXIUM, "Ritual Pedestal", "仪式基座");
        block(ACBlocks.MONOLITHSTONE, "Monolith Stone", "独石");
        block(ACBlocks.MONOLITH_PILLAR, "Monolith Stone Pillar", "独石柱");
        block(ACBlocks.PORTAL_ANCHOR, "Portal Anchor", "传送门锚点");
        block(ACBlocks.SHOGGOTH_OOZE, "Shoggoth Ooze", "修格斯黏液");
        block(ACBlocks.DARKSTONE_BRICK, "Darkstone Brick", "黑石砖");
        block(ACBlocks.CHISELED_DARKSTONE_BRICK, "Chiseled Darkstone Brick", "雕纹黑石砖");
        block(ACBlocks.CRACKED_DARKSTONE_BRICK, "Cracked Darkstone Brick", "裂纹黑石砖");
        block(ACBlocks.GLOWING_DARKSTONE_BRICKS, "Glowing Darkstone Bricks", "发光黑石砖");
        block(ACBlocks.DARKSTONE_COBBLESTONE, "Darkstone Cobblestone", "黑石圆石");
        block(ACBlocks.DARKSTONE_BRICK_SLAB, "Darkstone Brick Slab", "黑石砖台阶");
        block(ACBlocks.DARKSTONE_COBBLESTONE_SLAB, "Darkstone Cobblestone Slab", "黑石圆石台阶");
        block(ACBlocks.DARKSTONE_SLAB, "Darkstone Slab", "黑石台阶");
        block(ACBlocks.DARKSTONE_BRICK_STAIRS, "Darkstone Brick Stairs", "黑石砖楼梯");
        block(ACBlocks.DARKSTONE_COBBLESTONE_STAIRS, "Darkstone Cobblestone Stairs", "黑石圆石楼梯");
        block(ACBlocks.DARKSTONE_COBBLESTONE_WALL, "Darkstone Cobblestone Wall", "黑石圆石墙");
        block(ACBlocks.DARKSTONE_BRICK_FENCE, "Darkstone Brick Fence", "黑石砖栅栏");
        block(ACBlocks.IDOL_OF_FADING, "Idol of Fading", "衰败神像");
        block(ACBlocks.SHOGGOTH_BIOMASS, "Shoggoth Biomass", "修格斯生物质");
        block(ACBlocks.TOMBSTONE_STONE, "Tombstone", "墓碑");
        block(ACBlocks.TOMBSTONE_DARKSTONE, "Darkstone Tombstone", "黑石墓碑");
        block(ACBlocks.TOMBSTONE_ABYSSAL_STONE, "Abyssal Stone Tombstone", "深渊石墓碑");
        block(ACBlocks.TOMBSTONE_CORALIUM_STONE, "Coralium Stone Tombstone", "珊瑚石墓碑");
        block(ACBlocks.TOMBSTONE_DREADSTONE, "Dreadstone Tombstone", "恐惧石墓碑");
        block(ACBlocks.TOMBSTONE_ELYSIAN_STONE, "Elysian Stone Tombstone", "极乐石墓碑");
        block(ACBlocks.TOMBSTONE_ETHAXIUM, "Ethaxium Tombstone", "以太墓碑");
        block(ACBlocks.TOMBSTONE_MONOLITH_STONE, "Monolith Stone Tombstone", "独石墓碑");
        block(ACBlocks.TOMBSTONE_OMOTHOL_STONE, "Omothol Stone Tombstone", "奥莫索石墓碑");
        block(ACBlocks.DARKLANDS_OAK_LOG, "Darklands Oak Wood", "暗地橡木原木");
        block(ACBlocks.DARKLANDS_OAK_LEAVES, "Darklands Oak Leaves", "暗地橡木树叶");
        block(ACBlocks.DARKLANDS_OAK_PLANKS, "Darklands Oak Planks", "暗地橡木板");
        block(ACBlocks.DREADWOOD_LOG, "Dreadwood Log", "恐惧木原木");
        block(ACBlocks.DREADWOOD_LEAVES, "Dreadwood Leaves", "恐惧木树叶");
        block(ACBlocks.DREADWOOD_PLANKS, "Dreadwood Planks", "恐惧木板");
        block(ACBlocks.DEAD_TREE_LOG, "Dead Tree Log", "死木原木");
        block(ACBlocks.DREADLANDS_DIRT, "Dreadlands Dirt", "恐惧之地泥土");
        // 深渊荒原建材（M10 第四批）
        addBlockByKey("abyssal_stone", "Abyssal Stone", "深渊石");
        addBlockByKey("abyssal_stone_brick", "Abyssal Stone Bricks", "深渊石砖");
        addBlockByKey("chiseled_abyssal_stone_brick", "Chiseled Abyssal Stone Bricks", "錾制深渊石砖");
        addBlockByKey("cracked_abyssal_stone_brick", "Cracked Abyssal Stone Bricks", "裂纹深渊石砖");
        addBlockByKey("abyssal_stone_brick_slab", "Abyssal Stone Brick Slab", "深渊石砖台阶");
        addBlockByKey("abyssal_stone_brick_stairs", "Abyssal Stone Brick Stairs", "深渊石砖楼梯");
        addBlockByKey("abyssal_stone_brick_fence", "Abyssal Stone Brick Fence", "深渊石砖栅栏");
        addBlockByKey("coralium_stone", "Coralium Stone", "珊瑚石");
        addBlockByKey("coralium_stone_brick", "Coralium Bricks", "珊瑚砖块");
        addBlockByKey("chiseled_coralium_stone_brick", "Chiseled Coralium Bricks", "錾制珊瑚砖块");
        addBlockByKey("cracked_coralium_stone_brick", "Cracked Coralium Bricks", "裂纹珊瑚砖块");
        addBlockByKey("coralium_stone_brick_slab", "Coralium Brick Slab", "珊瑚砖台阶");
        addBlockByKey("coralium_stone_brick_stairs", "Coralium Brick Stairs", "珊瑚砖楼梯");
        addBlockByKey("coralium_stone_brick_fence", "Coralium Brick Fence", "珊瑚砖栅栏");
        addBlockByKey("abyssal_cobblestone", "Abyssal Cobblestone", "深渊圆石");
        addBlockByKey("abyssal_cobblestone_slab", "Abyssal Cobblestone Slab", "深渊圆石台阶");
        addBlockByKey("abyssal_cobblestone_stairs", "Abyssal Cobblestone Stairs", "深渊圆石楼梯");
        addBlockByKey("abyssal_cobblestone_wall", "Abyssal Cobblestone Wall", "深渊圆石墙");
        addBlockByKey("coralium_cobblestone", "Coralium Cobblestone", "珊瑚圆石");
        addBlockByKey("coralium_cobblestone_slab", "Coralium Cobblestone Slab", "珊瑚圆石台阶");
        addBlockByKey("coralium_cobblestone_stairs", "Coralium Cobblestone Stairs", "珊瑚圆石楼梯");
        addBlockByKey("coralium_cobblestone_wall", "Coralium Cobblestone Wall", "珊瑚圆石墙");
        addBlockByKey("abyssal_sand", "Abyssal Sand", "深渊沙子");
        addBlockByKey("fused_abyssal_sand", "Fused Abyssal Sand", "深渊熔沙");
        addBlockByKey("abyssal_sand_glass", "Abyssal Sand Glass", "深渊沙玻璃");
        addBlockByKey("dreadstone_brick", "Dreadstone Bricks", "恐惧石砖");
        addBlockByKey("chiseled_dreadstone_brick", "Chiseled Dreadstone Bricks", "雕纹恐惧石砖");
        addBlockByKey("cracked_dreadstone_brick", "Cracked Dreadstone Bricks", "裂纹恐惧石砖");
        addBlockByKey("dreadstone_brick_slab", "Dreadstone Brick Slab", "恐惧石砖台阶");
        addBlockByKey("dreadstone_brick_stairs", "Dreadstone Brick Stairs", "恐惧石砖楼梯");
        addBlockByKey("dreadstone_brick_fence", "Dreadstone Brick Fence", "恐惧石砖栅栏");
        addBlockByKey("dreadstone_cobblestone", "Dreadstone Cobblestone", "恐惧圆石");
        addBlockByKey("dreadstone_cobblestone_slab", "Dreadstone Cobblestone Slab", "恐惧圆石台阶");
        addBlockByKey("dreadstone_cobblestone_stairs", "Dreadstone Cobblestone Stairs", "恐惧圆石楼梯");
        addBlockByKey("elysian_stone", "Elysian Stone", "极乐石");
        addBlockByKey("elysian_stone_brick", "Elysian Stone Bricks", "极乐石砖");
        addBlockByKey("chiseled_elysian_stone_brick", "Chiseled Elysian Stone Bricks", "雕纹极乐石砖");
        addBlockByKey("cracked_elysian_stone_brick", "Cracked Elysian Stone Bricks", "裂纹极乐石砖");
        addBlockByKey("elysian_stone_brick_slab", "Elysian Stone Brick Slab", "极乐石砖台阶");
        addBlockByKey("elysian_stone_brick_stairs", "Elysian Stone Brick Stairs", "极乐石砖楼梯");
        addBlockByKey("elysian_stone_brick_fence", "Elysian Stone Brick Fence", "极乐石砖栅栏");
        addBlockByKey("elysian_cobblestone", "Elysian Cobblestone", "极乐圆石");
        addBlockByKey("elysian_cobblestone_slab", "Elysian Cobblestone Slab", "极乐圆石台阶");
        addBlockByKey("ethaxium", "Ethaxium", "以太石");
        addBlockByKey("ethaxium_brick", "Ethaxium Bricks", "以太砖");
        addBlockByKey("chiseled_ethaxium_brick", "Chiseled Ethaxium Bricks", "雕纹以太砖");
        addBlockByKey("cracked_ethaxium_brick", "Cracked Ethaxium Bricks", "裂纹以太砖");
        addBlockByKey("ethaxium_brick_slab", "Ethaxium Brick Slab", "以太砖台阶");
        addBlockByKey("ethaxium_brick_stairs", "Ethaxium Brick Stairs", "以太砖楼梯");
        addBlockByKey("ethaxium_fence", "Ethaxium Brick Fence", "以太栅栏");
        addBlockByKey("ethaxium_pillar", "Ethaxium Pillar", "以太柱");
        addBlockByKey("dark_ethaxium_brick", "Dark Ethaxium Bricks", "暗以太砖");
        addBlockByKey("chiseled_dark_ethaxium_brick", "Chiseled Dark Ethaxium Bricks", "雕纹暗以太砖");
        addBlockByKey("dark_ethaxium_brick_slab", "Dark Ethaxium Brick Slab", "暗以太砖台阶");
        addBlockByKey("dark_ethaxium_brick_stairs", "Dark Ethaxium Brick Stairs", "暗以太砖楼梯");
        addBlockByKey("dark_ethaxium_brick_fence", "Dark Ethaxium Brick Fence", "暗以太砖栅栏");
        addBlockByKey("dark_ethaxium_pillar", "Dark Ethaxium Pillar", "暗以太柱");
        addBlockByKey("omothol_stone", "Omothol Stone", "奥莫索石");
        addBlockByKey("calcified_stone", "Calcified Stone", "钙化石");
        addBlockByKey("dreadium_block", "Block of Dreadium", "恐惧金属块");
        addBlockByKey("wooden_crate", "Wooden Crate", "木箱");
        addBlockByKey("sealing_lock", "Sealing Lock", "封印锁");
        addBlockByKey("unlocked_sealing_lock", "Unlocked Sealing Lock", "解封的封印锁");
        block(ACBlocks.CTHULHU_STATUE, "Cthulhu Statue", "克苏鲁雕像");
        block(ACBlocks.HASTUR_STATUE, "Hastur Statue", "哈斯塔雕像");
        block(ACBlocks.JZAHAR_STATUE, "J'zahar Statue", "扎哈尔雕像");
        block(ACBlocks.AZATHOTH_STATUE, "Azathoth Statue", "阿撒托斯雕像");
        block(ACBlocks.NYARLATHOTEP_STATUE, "Nyarlathotep Statue", "奈亚拉托提普雕像");
        block(ACBlocks.YOGSOTHOTH_STATUE, "Yog-Sothoth Statue", "犹格·索托斯雕像");
        block(ACBlocks.SHUBNIGGURATH_STATUE, "Shub-Niggurath Statue", "莎布·尼古拉丝雕像");
        // 装饰雕像与崇拜雕像同名，靠物品侧的前缀（"Decorative %s"）区分。
        block(ACBlocks.DECORATIVE_CTHULHU_STATUE, "Cthulhu Statue", "克苏鲁雕像");
        block(ACBlocks.DECORATIVE_HASTUR_STATUE, "Hastur Statue", "哈斯塔雕像");
        block(ACBlocks.DECORATIVE_JZAHAR_STATUE, "J'zahar Statue", "扎哈尔雕像");
        block(ACBlocks.DECORATIVE_AZATHOTH_STATUE, "Azathoth Statue", "阿撒托斯雕像");
        block(ACBlocks.DECORATIVE_NYARLATHOTEP_STATUE, "Nyarlathotep Statue", "奈亚拉托提普雕像");
        block(ACBlocks.DECORATIVE_YOGSOTHOTH_STATUE, "Yog-Sothoth Statue", "犹格·索托斯雕像");
        block(ACBlocks.DECORATIVE_SHUBNIGGURATH_STATUE, "Shub-Niggurath Statue", "莎布·尼古拉丝雕像");
        both("decorativestatue.prefix", "Decorative %s", "装饰用%s");
        both("tooltip.decorativestatue", "This block is purely for decoration, and won't do anything",
                "此方块仅用于装饰，无其它用途");
        block(ACBlocks.MULTI_BLOCK, "Multiblock", "能量之地核心");
        add("itemGroup.abyssalcraft.main", chinese ? "深渊国度" : "AbyssalCraft");
        both(ACItems.NECRONOMICON.get().getDescriptionId(), "Necronomicon", "死灵之书");
        both(ACItems.GATEWAY_KEY.get().getDescriptionId(), "Gateway Key", "界门钥匙");
        both("tooltip.abyssalcraft.gateway_key", "Right-click a Portal Anchor to open a gateway to the next Abyssal dimension",
                "对着传送门锚点右键，开启通往下一个深渊维度的门户");
        // 原作 ItemACBasic#addInformation：只有深渊之眼带这一行；ItemCrystalBag：水晶袋通用说明
        both("tooltip.eoa", "Eye of Asorah, The Fallen.", "堕落者阿索拉之眼。");
        both("tooltip.crystalbag", "This bag holds crystallized elements", "这个袋子可存储结晶化的元素");
        // 原作 AbyssalCraftTool（The Dev Blade）：两行硬编码英文，这里补中文副本
        both("item.abyssalcraft.devsword", "The Dev Blade", "The Dev Blade");
        both("tooltip.devblade.1", "This blade is so unholy that your", "这把刀如此不洁，以至于");
        both("tooltip.devblade.2", "hand starts to decay while holding it.", "握着它的手会开始腐朽。");
        both("fluid_type.abyssalcraft.liquid_coralium", "Liquid Coralium", "液态珊瑚");
        // 5 个自定义伤害类型的死亡讯息（原作 DamageSource 名：coralium / dread / antimatter / shadow / shoggoth_acid）
        both("death.attack.coralium", "%1$s was consumed by liquid coralium", "%1$s被液态珊瑚吞噬了");
        both("death.attack.dread", "%1$s was devoured by Dread", "%1$s被恐惧吞噬了");
        both("death.attack.antimatter", "%1$s was annihilated by antimatter", "%1$s被反物质湮灭了");
        both("death.attack.shadow", "%1$s was swallowed by shadow", "%1$s被暗影吞没了");
        both("death.attack.shoggoth_acid", "%1$s dissolved in shoggoth acid", "%1$s被修格斯酸液溶解了");
        // 5 个状态效果的显示名（原作 potion.Cplague / Dplague / Antimatter / coralium_antidote / dread_antidote）
        both("effect.abyssalcraft.coralium_plague", "Coralium Plague", "珊瑚瘟疫");
        both("effect.abyssalcraft.dread_plague", "Dread Plague", "恐惧瘟疫");
        both("effect.abyssalcraft.antimatter", "Antimatter", "反物质");
        both("effect.abyssalcraft.coralium_antidote", "Coralium Antidote", "珊瑚解药");
        both("effect.abyssalcraft.dread_antidote", "Dread Antidote", "恐惧解药");

        // 7 个药水类型的物品名（原作 potion.effect.Cplague / Dplague / Antimatter 三种短名，延长与强化沿用同名）
        potionType("cplague", "Potion of Coralium Plague", "珊瑚瘟疫药水");
        potionType("cplague_long", "Potion of Coralium Plague", "珊瑚瘟疫药水");
        potionType("dplague", "Potion of Dread Plague", "恐惧瘟疫药水");
        potionType("dplague_long", "Potion of Dread Plague", "恐惧瘟疫药水");
        potionType("dplague_strong", "Potion of Dread Plague", "恐惧瘟疫药水");
        potionType("antimatter", "Potion of Annihilation", "湮灭药水");
        potionType("antimatter_long", "Potion of Annihilation", "湮灭药水");
        both("tooltip.antidote.contents", "Remaining uses: %d", "剩余使用次数：%d");
        // 传送门安置器（原作 tooltip.portalplacer.*）
        both("tooltip.portalplacer.1", "Right-click or Shift Right-click to cycle", "右击或按住Shift并右击");
        both("tooltip.portalplacer.2", "back and forth between available dimensions", "以在可用维度间循环切换");
        both("tooltip.portalplacer.3", "Dimension: %s", "维度： %s");
        both("tooltip.portalplacer.4", "You can't create a portal for that dimension here!",
                "你不能在这里创建那个维度的传送门！");
        // 维度名（原作由 DimensionDataRegistry 提供）
        both("dimension.abyssalcraft.abyssal_wasteland", "Abyssal Wasteland", "深渊荒原");
        both("dimension.abyssalcraft.dreadlands", "Dreadlands", "恐惧之地");
        both("dimension.abyssalcraft.omothol", "Omothol", "奥莫索");
        both("dimension.abyssalcraft.dark_realm", "Dark Realm", "黑暗领域");
        both("dimension.minecraft.overworld", "Overworld", "主世界");
        // 守门者之杖（原作 tooltip.staff.1 中文，2–5 原作未翻译，这里补成中文）
        both("tooltip.staff.1", "The staff of J'zahar, Gatekeeper of the Abyss.", "深渊守门者扎哈尔的权杖。");
        both("tooltip.staff.2", "You can create temporary portals by", "你可以放置临时传送门：");
        both("tooltip.staff.3", "Right-clicking on the ground", "右键点击地面");
        both("tooltip.staff.4", "Shift Right-click to cycle between", "潜行右键在可用维度之间循环切换");
        both("tooltip.staff.5", "available dimensions", "（切换目标维度）");
        both("tooltip.rending.energy", "%s: %d/%d", "%s：%d/%d");
        both("block.abyssalcraft.liquid_coralium", "Liquid Coralium", "液态珊瑚");
        both("biome.abyssalcraft.abyssal_wasteland", "Abyssal Wasteland", "深渊荒原");
        both("biome.abyssalcraft.dreadlands", "Dreadlands", "恐惧之地");
        both("biome.abyssalcraft.omothol", "Omothol", "奥莫索");
        both("biome.abyssalcraft.dark_realm", "Dark Realm", "黑暗领域");
        both(ACItems.GHOUL_FLESH.get().getDescriptionId(), "Ghoul Flesh", "食尸鬼肉");
        both(ACItems.ABYSSAL_GHOUL_FLESH.get().getDescriptionId(), "Abyssal Ghoul Flesh", "深渊食尸鬼肉");
        both(ACItems.DREADED_GHOUL_FLESH.get().getDescriptionId(), "Dreaded Ghoul Flesh", "恐惧食尸鬼肉");
        both(ACItems.OMOTHOL_GHOUL_FLESH.get().getDescriptionId(), "Omothol Ghoul Flesh", "奥莫索食尸鬼肉");
        both(ACItems.SHADOW_GHOUL_FLESH.get().getDescriptionId(), "Shadow Ghoul Flesh", "暗影食尸鬼肉");
        both(ACItems.GHOUL_SPAWN_EGG.get().getDescriptionId(), "Ghoul Spawn Egg", "食尸鬼生成蛋");
        both(ACItems.DEPTHS_GHOUL_SPAWN_EGG.get().getDescriptionId(),
                "Depths Ghoul Spawn Egg", "深渊食尸鬼生成蛋");
        both(ACItems.DREADED_GHOUL_SPAWN_EGG.get().getDescriptionId(),
                "Dreaded Ghoul Spawn Egg", "恐惧食尸鬼生成蛋");
        both(ACItems.OMOTHOL_GHOUL_SPAWN_EGG.get().getDescriptionId(),
                "Omothol Ghoul Spawn Egg", "奥莫索食尸鬼生成蛋");
        both(ACItems.SHADOW_GHOUL_SPAWN_EGG.get().getDescriptionId(),
                "Shadow Ghoul Spawn Egg", "暗影食尸鬼生成蛋");
        both(ACItems.ABYSSAL_ZOMBIE_SPAWN_EGG.get().getDescriptionId(),
                "Abyssal Zombie Spawn Egg", "深渊僵尸生成蛋");
        both(ACItems.CORALIUM_PLAGUED_FLESH.get().getDescriptionId(),
                "Coralium Plagued Flesh", "珊瑚瘟疫腐肉");
        both(ACItems.CORALIUM.get().getDescriptionId(), "Coralium Ingot", "珊瑚锭");
        both("block.abyssalcraft.mimic_fire", "Mimic Fire", "拟态火焰");
        both("block.abyssalcraft.crystallizer", "Crystallizer", "结晶器");
        both("block.abyssalcraft.transmutator", "Transmutator", "嬗变器");
        both("block.abyssalcraft.materializer", "Materializer", "物质化器");
        both("block.abyssalcraft.energy_container", "Energy Container", "能量容器");
        both("block.abyssalcraft.energy_depositioner", "Energy Depositioner", "能量沉积器");
        both("block.abyssalcraft.research_table", "Research Table", "研究台");
        both("block.abyssalcraft.sequential_brewing_stand", "Sequential Brewing Stand", "连续酿造台");
        both("block.abyssalcraft.state_transformer", "State Transformer", "状态转换器");
        both("spell.abyssalcraft.compass.found", "The gate lies to the %s at %s, %s, %s", "传送门在%s方向 %s, %s, %s");
        both("spell.abyssalcraft.compass.none", "No gate within reach", "附近没有传送门");
        both("gui.abyssalcraft.state_transformer.store", "Mode: store into tablet", "模式：写入石板");
        both("gui.abyssalcraft.state_transformer.restore", "Mode: restore from tablet", "模式：还原到网格");
        both("item.abyssalcraft.crystal_bag", "Crystal Bag", "水晶袋");
        both("item.abyssalcraft.spirit_tablet", "Spirit Tablet", "灵魂石板");
        both("gui.abyssalcraft.necronomicon.page.spells", "Spells", "法术");
        both("gui.abyssalcraft.necronomicon.page.knowledge", "Knowledge", "知识");
        both("gui.abyssalcraft.necronomicon.spells.title", "Spells", "法术");
        both("gui.abyssalcraft.necronomicon.spells.pe", "PE: %s", "PE：%s");
        both("gui.abyssalcraft.necronomicon.spells.cost", "Cost: %s PE", "消耗：%s PE");
        both("gui.abyssalcraft.necronomicon.spells.hint", "Click to cast", "点击施放");
        both("spell.abyssalcraft.cast", "Cast %s", "施放 %s");
        both("spell.abyssalcraft.compass", "Compass", "指北");
        both("spell.abyssalcraft.compass.desc", "Points to the nearest abyssal gate within 24 blocks.", "指出 24 格内最近传送门的方位与坐标。");
        both("spell.abyssalcraft.detachment", "Detachment", "卸除");
        both("spell.abyssalcraft.detachment.desc", "Knocks the main hand item out of the nearest creature.", "把 20 格内最近生物的主手物品打落。");
        both("spell.abyssalcraft.entropy", "Entropy", "熵");
        both("spell.abyssalcraft.entropy.desc", "Weakens and slows everything nearby, and jams machines for 30 seconds.", "周围 8 格生物虚弱缓慢，并干扰机器 30 秒。");
        both("spell.abyssalcraft.floating", "Floating", "漂浮");
        both("spell.abyssalcraft.floating.desc", "Lifts the caster and softens the fall.", "抬起施法者并给予缓降。");
        both("spell.abyssalcraft.grasp_of_cthulhu", "Grasp of Cthulhu", "克苏鲁之握");
        both("spell.abyssalcraft.grasp_of_cthulhu.desc", "Drags the nearest creature to the caster and slows it.", "把 30 格内最近生物拽向施法者并缓慢。");
        both("spell.abyssalcraft.invisibility", "Invisibility", "隐身");
        both("spell.abyssalcraft.invisibility.desc", "Hides the caster for 30 seconds.", "隐身 30 秒。");
        both("spell.abyssalcraft.life_drain", "Life Drain", "生命汲取");
        both("spell.abyssalcraft.life_drain.desc", "Drains 3 hearts from the nearest creature into the caster.", "抽取最近生物 3 颗心回复自身。");
        both("spell.abyssalcraft.mining", "Mining", "挖掘");
        both("spell.abyssalcraft.mining.desc", "Pushes a plane of transmutation forward through the block you are looking at.", "以视线命中的方块为起点，沿朝向逐层推进一片嬗变平面。");
        // 本移植新增的两道法术（由专属卷轴提供）
        both("spell.abyssalcraft.miner", "Miner's Scroll", "矿工的卷轴");
        both("spell.abyssalcraft.miner.desc",
                "Hollows out a 16x16x16 cube layer by layer within two seconds, through anything but bedrock.",
                "两秒内逐层向内挖空 16×16×16 的立方体，除基岩外一律挖穿。");
        both("spell.abyssalcraft.freedom", "Scroll of Freedom", "自由的卷轴");
        both("spell.abyssalcraft.freedom.desc",
                "Grants creative flight at four times the usual speed for five minutes.",
                "获得五分钟的四倍速创造模式飞行。");
        both("spell.abyssalcraft.freedom.expired", "The wings fade. Flight returns to normal.",
                "翅膀的光褪去了，飞行恢复原样。");
        both("spell.abyssalcraft.ooze_removal", "Ooze Removal", "清苔");
        both("spell.abyssalcraft.ooze_removal.desc", "Dissolves shoggoth ooze within 8 blocks.", "溶解 8 格内的修格斯黏液。");
        both("spell.abyssalcraft.sirens_song", "Siren's Song", "塞壬之歌");
        both("spell.abyssalcraft.sirens_song.desc", "Blinds and slows nearby creatures while hiding the caster.", "周围生物失明缓慢，施法者短暂隐身。");
        both("spell.abyssalcraft.steal_vigor", "Steal Vigor", "窃取活力");
        both("spell.abyssalcraft.steal_vigor.desc", "Moves the target's beneficial effects onto the caster.", "把目标的正面效果搬到施法者身上。");
        // 法术卷轴（原作 ItemScroll）：卷轴等级、等级不足、PE 不足、无目标四种提示
        both("spell.abyssalcraft.scroll.tier.none", "Blank Scroll", "空白卷轴");
        both("spell.abyssalcraft.scroll.tier.basic", "Basic Scroll - amplifies up to Basic spells", "基础卷轴 — 可承载基础法术");
        both("spell.abyssalcraft.scroll.tier.lesser", "Lesser Scroll - amplifies up to Lesser spells", "低级卷轴 — 可承载低级法术");
        both("spell.abyssalcraft.scroll.tier.moderate", "Moderate Scroll - amplifies up to Moderate spells", "中等卷轴 — 可承载中等法术");
        both("spell.abyssalcraft.scroll.tier.greater", "Greater Scroll - amplifies up to Greater spells", "高级卷轴 — 可承载高级法术");
        both("spell.abyssalcraft.scroll.tier.unique", "Unique Scroll - amplifies every spell", "特殊卷轴 — 可承载全部法术");
        both("spell.abyssalcraft.scroll.too_weak", "This scroll cannot hold a spell of that tier", "这张卷轴的等级不足以承载该法术");
        both("spell.abyssalcraft.not_enough_pe", "Not enough PE: %s / %s", "PE 不足：%s / %s");
        both("spell.abyssalcraft.no_target", "No suitable target", "没有合适的目标");
        both("spell.abyssalcraft.scroll.blank", "This scroll is blank - inscribe a spell in the Necronomicon first",
                "这张卷轴还是空白的 —— 先在死灵之书里把法术刻上去");
        both("spell.abyssalcraft.scroll.unknown", "Unknown spell on this scroll: %s", "卷轴上的法术无法识别：%s");
        both("spell.abyssalcraft.scroll.charging", "Hold right-click to charge", "按住右键蓄力施放");
        // 书内「创建法术」刻录台（原作 GuiSpellbook / ContainerSpellbook）
        both("gui.abyssalcraft.spellbook.title", "Spellbook", "法术书");
        both("gui.abyssalcraft.spellbook.name", "Spell: ", "法术：");
        both("gui.abyssalcraft.spellbook.pe", "PE cost: ", "PE 需求：");
        both("gui.abyssalcraft.spellbook.type", "Type: ", "类型：");
        both("gui.abyssalcraft.spellbook.instant", "Instant", "瞬发");
        both("gui.abyssalcraft.spellbook.create", "Create Spells", "创建法术");
        both("gui.abyssalcraft.spellbook.compendium", "Open Compendium", "法术大全");
        both("gui.abyssalcraft.spellbook.info", "Information", "说明");
        both("gui.abyssalcraft.necronomicon.spellbook.title", "Spellbook", "法术书");
        both("gui.abyssalcraft.necronomicon.spellbook.info",
                "A spell is not cast from this book: blank scrolls are inscribed here, then cast by right-clicking the scroll in your hand. Each scroll tier only holds spells of its own tier or lower.",
                "法术不是从书里放出来的：书里只负责把空白卷轴刻上法术，刻好后拿在手上右键施放。卷轴等级只能承载同级或更低的法术。");
        both("spell.abyssalcraft.teleport_home", "Teleport Home", "归家");
        both("spell.abyssalcraft.teleport_home.desc", "Returns the caster to the world spawn.", "把施法者送回世界出生点。");
        both("spell.abyssalcraft.teleport_hostiles", "Teleport Hostiles", "放逐");
        both("spell.abyssalcraft.teleport_hostiles.desc", "Scatters hostile creatures within 16 blocks.", "把 16 格内敌对生物随机丢走。");
        both("spell.abyssalcraft.undeath_to_dust", "Undeath to Dust", "亡灵化尘");
        both("spell.abyssalcraft.undeath_to_dust.desc", "Burns undead within 8 blocks into dust.", "8 格内亡灵受到 5 颗心魔法伤害并化尘。");
        both("block.abyssalcraft.rending_pedestal", "Rending Pedestal", "撕裂基座");
        both(ACItems.DREAD_FRAGMENT.get().getDescriptionId(), "Dread Fragment", "恐惧碎片");
        both(ACItems.DREADED_SHARD_OF_ABYSSALNITE.get().getDescriptionId(),
                "Dreaded Shard of Abyssalnite", "恐惧渊素碎片");
        both(ACItems.DREADIUM_INGOT.get().getDescriptionId(), "Dreadium Ingot", "恐惧锭");
        both(ACItems.DREAD_PLAGUED_GATEWAY_KEY.get().getDescriptionId(),
                "Dread-plagued Gateway Key", "染疫界门钥匙");
        both(ACItems.EYE_OF_THE_ABYSS.get().getDescriptionId(), "Eye of The Abyss", "深渊之眼");
        both(ACItems.SACTHOTHS_SOUL_HARVESTING_BLADE.get().getDescriptionId(),
                "Sacthoth's Soul Reaper Blade", "萨克索斯的噬魂之刃");
        both(ACItems.SHADOW_FRAGMENT.get().getDescriptionId(), "Shadow Fragment", "暗影碎片");
        both(ACItems.SHADOW_GEM_SHARD.get().getDescriptionId(), "Shadow Gem Shard", "暗影宝石碎片");
        both(ACItems.SHADOW_GEM.get().getDescriptionId(), "Shadow Gem", "暗影宝石");
        both(ACItems.SHARD_OF_OBLIVION.get().getDescriptionId(), "Shard of Oblivion", "湮灭碎片");
        both(ACItems.ANTI_GHOUL_FLESH.get().getDescriptionId(), "Anti-Ghoul Flesh", "反食尸鬼肉");
        both(ACItems.ROTTEN_ANTI_FLESH.get().getDescriptionId(), "Rotten Anti-Flesh", "腐烂反物质肉");
        both(ACItems.ANTI_PLAGUED_FLESH.get().getDescriptionId(), "Anti-Coralium Flesh", "反珊瑚瘟疫腐肉");
        both(ACItems.ANTI_BONE.get().getDescriptionId(), "Anti-Bone", "反骨");
        both(ACItems.ANTI_BEEF.get().getDescriptionId(), "Anti-Beef", "反牛肉");
        both(ACItems.ANTI_PORK.get().getDescriptionId(), "Anti-Pork", "反猪肉");
        both(ACItems.ANTI_CHICKEN_MEAT.get().getDescriptionId(), "Anti-Chicken", "反鸡肉");
        both(ACItems.ANTI_SPIDER_EYE.get().getDescriptionId(), "Anti-Spider Eye", "反蜘蛛眼");
        both(ACItems.ANTI_COW_SPAWN_EGG.get().getDescriptionId(), "Anti-Cow Spawn Egg", "反牛生成蛋");
        both(ACItems.ANTI_PIG_SPAWN_EGG.get().getDescriptionId(), "Anti-Pig Spawn Egg", "反猪生成蛋");
        both(ACItems.ANTI_CHICKEN_SPAWN_EGG.get().getDescriptionId(), "Anti-Chicken Spawn Egg", "反鸡生成蛋");
        both(ACItems.ANTI_BAT_SPAWN_EGG.get().getDescriptionId(), "Anti-Bat Spawn Egg", "反蝙蝠生成蛋");
        both(ACItems.ANTI_SPIDER_SPAWN_EGG.get().getDescriptionId(), "Anti-Spider Spawn Egg", "反蜘蛛生成蛋");
        both(ACItems.ANTI_CREEPER_SPAWN_EGG.get().getDescriptionId(), "Anti-Creeper Spawn Egg", "反苦力怕生成蛋");
        both(ACItems.ANTI_PLAYER_SPAWN_EGG.get().getDescriptionId(), "Anti-Player Spawn Egg", "反玩家生成蛋");
        both(ACItems.DEMON_COW_SPAWN_EGG.get().getDescriptionId(), "Demon Cow Spawn Egg", "恶魔牛生成蛋");
        both(ACItems.DEMON_PIG_SPAWN_EGG.get().getDescriptionId(), "Demon Pig Spawn Egg", "恶魔猪生成蛋");
        both(ACItems.DEMON_CHICKEN_SPAWN_EGG.get().getDescriptionId(), "Demon Chicken Spawn Egg", "恶魔鸡生成蛋");
        both(ACItems.DEMON_SHEEP_SPAWN_EGG.get().getDescriptionId(), "Demon Sheep Spawn Egg", "恶魔羊生成蛋");
        both(ACItems.EVIL_COW_SPAWN_EGG.get().getDescriptionId(), "Evil Cow Spawn Egg", "邪恶牛生成蛋");
        both(ACItems.EVIL_PIG_SPAWN_EGG.get().getDescriptionId(), "Evil Pig Spawn Egg", "邪恶猪生成蛋");
        both(ACItems.EVIL_CHICKEN_SPAWN_EGG.get().getDescriptionId(), "Evil Chicken Spawn Egg", "邪恶鸡生成蛋");
        both(ACItems.EVIL_SHEEP_SPAWN_EGG.get().getDescriptionId(), "Evil Sheep Spawn Egg", "邪恶羊生成蛋");
        both(ACItems.SHADOW_CREATURE_SPAWN_EGG.get().getDescriptionId(), "Shadow Creature Spawn Egg", "阴影爬行者生成蛋");
        both(ACItems.SHADOW_MONSTER_SPAWN_EGG.get().getDescriptionId(), "Shadow Monster Spawn Egg", "阴影巨兽生成蛋");
        both(ACItems.SHADOW_BEAST_SPAWN_EGG.get().getDescriptionId(), "Shadow Beast Spawn Egg", "暗影兽生成蛋");
        both(ACItems.SHUB_OFFSPRING_SPAWN_EGG.get().getDescriptionId(), "Shub Offspring Spawn Egg", "莎布子嗣生成蛋");
        both(ACItems.SKELETON_GOLIATH_SPAWN_EGG.get().getDescriptionId(), "Skeleton Goliath Spawn Egg", "骸骨巨人生成蛋");
        both(ACItems.DREADLING_SPAWN_EGG.get().getDescriptionId(), "Dreadling Spawn Egg", "小恐惧者生成蛋");
        both(ACItems.DREAD_SPAWN_SPAWN_EGG.get().getDescriptionId(), "Dread Spawn Spawn Egg", "恐惧孽生生成蛋");
        both(ACItems.GREATER_DREAD_SPAWN_SPAWN_EGG.get().getDescriptionId(), "Greater Dread Spawn Spawn Egg", "大恐惧孽生生成蛋");
        both(ACItems.LESSER_DREADBEAST_SPAWN_EGG.get().getDescriptionId(), "Lesser Dreadbeast Spawn Egg", "小恐惧兽生成蛋");
        both(ACItems.DREADGUARD_SPAWN_EGG.get().getDescriptionId(), "Dreadguard Spawn Egg", "恐惧守卫生成蛋");
        both(ACItems.SHOGGOTH_SPAWN_EGG.get().getDescriptionId(), "Shoggoth Spawn Egg", "修格斯生成蛋");
        both(ACItems.LESSER_SHOGGOTH_SPAWN_EGG.get().getDescriptionId(), "Lesser Shoggoth Spawn Egg", "小修格斯生成蛋");
        both(ACItems.GREATER_SHOGGOTH_SPAWN_EGG.get().getDescriptionId(), "Greater Shoggoth Spawn Egg", "大修格斯生成蛋");
        both(ACItems.CORALIUM_SQUID_SPAWN_EGG.get().getDescriptionId(), "Coralium Squid Spawn Egg", "珊瑚鱿鱼生成蛋");
        both(ACItems.GATEKEEPER_MINION_SPAWN_EGG.get().getDescriptionId(), "Minion of the Gatekeeper Spawn Egg", "守门人仆从生成蛋");
        both(ACItems.DRAGON_MINION_SPAWN_EGG.get().getDescriptionId(), "Dragon Minion Spawn Egg", "小龙生成蛋");
        both(ACItems.REMNANT_SPAWN_EGG.get().getDescriptionId(), "Remnant Spawn Egg", "残骸生成蛋");
        both(ACItems.CHAGAROTH_SPAWN_EGG.get().getDescriptionId(), "Chagaroth Spawn Egg", "查加罗斯生成蛋");
        both(ACItems.CHAGAROTH_FIST_SPAWN_EGG.get().getDescriptionId(), "Chagaroth's Fist Spawn Egg", "查加罗斯之拳生成蛋");
        both(ACItems.CHAGAROTH_SPAWN_SPAWN_EGG.get().getDescriptionId(), "Spawn of Chagaroth Spawn Egg", "查加罗斯之子生成蛋");
        both(ACItems.JZAHAR_SPAWN_EGG.get().getDescriptionId(), "J'zahar Spawn Egg", "杰扎哈生成蛋");
        both(ACItems.SACTHOTH_SPAWN_EGG.get().getDescriptionId(), "Sacthoth Spawn Egg", "萨克索斯生成蛋");
        both(ACItems.DRAGON_BOSS_SPAWN_EGG.get().getDescriptionId(), "Dragon Boss Spawn Egg", "末尾之龙生成蛋");
        both(ACItems.ANTI_GHOUL_SPAWN_EGG.get().getDescriptionId(),
                "Anti-Ghoul Spawn Egg", "反食尸鬼生成蛋");
        both(ACItems.ANTI_ZOMBIE_SPAWN_EGG.get().getDescriptionId(),
                "Anti-Zombie Spawn Egg", "反僵尸生成蛋");
        both(ACItems.ANTI_ABYSSAL_ZOMBIE_SPAWN_EGG.get().getDescriptionId(),
                "Anti-Abyssal Zombie Spawn Egg", "反深渊僵尸生成蛋");
        both(ACItems.ANTI_SKELETON_SPAWN_EGG.get().getDescriptionId(),
                "Anti-Skeleton Spawn Egg", "反骷髅生成蛋");

        // 生物
        both("entity.abyssalcraft.ghoul", "Ghoul", "食尸鬼");
        both("entity.abyssalcraft.depths_ghoul", "Depths Ghoul", "深渊食尸鬼");
        both("entity.abyssalcraft.dreaded_ghoul", "Dreaded Ghoul", "恐惧食尸鬼");
        both("entity.abyssalcraft.omothol_ghoul", "Omothol Ghoul", "奥莫索食尸鬼");
        both("entity.abyssalcraft.shadow_ghoul", "Shadow Ghoul", "暗影食尸鬼");
        both("entity.abyssalcraft.abyssal_zombie", "Abyssal Zombie", "深渊僵尸");
        both("entity.abyssalcraft.anti_ghoul", "Anti-Ghoul", "反食尸鬼");
        both("entity.abyssalcraft.anti_zombie", "Anti-Zombie", "反僵尸");
        both("entity.abyssalcraft.anti_abyssal_zombie", "Anti-Abyssal Zombie", "反深渊僵尸");
        both("entity.abyssalcraft.anti_skeleton", "Anti-Skeleton", "反骷髅");
        both("entity.abyssalcraft.anti_cow", "Anti-Cow", "反牛");
        both("entity.abyssalcraft.anti_pig", "Anti-Pig", "反猪");
        both("entity.abyssalcraft.anti_chicken", "Anti-Chicken", "反鸡");
        both("entity.abyssalcraft.anti_bat", "Anti-Bat", "反蝙蝠");
        both("entity.abyssalcraft.anti_spider", "Anti-Spider", "反蜘蛛");
        both("entity.abyssalcraft.anti_creeper", "Anti-Creeper", "反苦力怕");
        both("entity.abyssalcraft.anti_player", "Anti-Player", "反玩家");
        both("entity.abyssalcraft.demon_cow", "Demon Cow", "恶魔牛");
        both("entity.abyssalcraft.demon_pig", "Demon Pig", "恶魔猪");
        both("entity.abyssalcraft.demon_chicken", "Demon Chicken", "恶魔鸡");
        both("entity.abyssalcraft.demon_sheep", "Demon Sheep", "恶魔羊");
        both("entity.abyssalcraft.evil_cow", "Evil Cow", "邪恶牛");
        both("entity.abyssalcraft.evil_pig", "Evil Pig", "邪恶猪");
        both("entity.abyssalcraft.evil_chicken", "Evil Chicken", "邪恶鸡");
        both("entity.abyssalcraft.evil_sheep", "Evil Sheep", "邪恶羊");
        both("entity.abyssalcraft.shadow_creature", "Shadow Creature", "阴影爬行者");
        both("entity.abyssalcraft.shadow_monster", "Shadow Monster", "阴影巨兽");
        both("entity.abyssalcraft.shadow_beast", "Shadow Beast", "暗影兽");
        both("entity.abyssalcraft.shub_offspring", "Shub Offspring", "莎布子嗣");
        both("entity.abyssalcraft.skeleton_goliath", "Skeleton Goliath", "骸骨巨人");
        both("entity.abyssalcraft.dreadling", "Dreadling", "小恐惧者");
        both("entity.abyssalcraft.dread_spawn", "Dread Spawn", "恐惧孽生");
        both("entity.abyssalcraft.greater_dread_spawn", "Greater Dread Spawn", "大恐惧孽生");
        both("entity.abyssalcraft.lesser_dreadbeast", "Lesser Dreadbeast", "小恐惧兽");
        both("entity.abyssalcraft.dreadguard", "Dreadguard", "恐惧守卫");
        both("entity.abyssalcraft.shoggoth", "Shoggoth", "修格斯");
        both("entity.abyssalcraft.lesser_shoggoth", "Lesser Shoggoth", "小修格斯");
        both("entity.abyssalcraft.greater_shoggoth", "Greater Shoggoth", "大修格斯");
        both("entity.abyssalcraft.coralium_squid", "Coralium Squid", "珊瑙鱿鱿");
        both("entity.abyssalcraft.gatekeeper_minion", "Minion of the Gatekeeper", "守门人仆从");
        both("entity.abyssalcraft.dragon_minion", "Dragon Minion", "小龙");
        both("entity.abyssalcraft.remnant", "Remnant", "残骸");
        both("entity.abyssalcraft.chagaroth", "Chagaroth", "查加罗斯");
        both("entity.abyssalcraft.chagaroth_fist", "Chagaroth's Fist", "查加罗斯之拳");
        both("entity.abyssalcraft.chagaroth_spawn", "Spawn of Chagaroth", "查加罗斯之子");
        both("entity.abyssalcraft.jzahar", "J'zahar", "杰扎哈");
        both("entity.abyssalcraft.sacthoth", "Sacthoth", "萨克索斯");
        both("entity.abyssalcraft.dragon_boss", "Dragon Boss", "末尾之龙");
        both("entity.abyssalcraft.acid_projectile", "Acid Projectile", "酸液弹");
        both("entity.abyssalcraft.coralium_arrow", "Coralium Arrow", "珊瑚箭");
        both("entity.abyssalcraft.dread_slug", "Dread Slug", "恐惧黏液弹");
        both("entity.abyssalcraft.dreaded_charge", "Dreaded Charge", "恐惧爆弹");
        both("entity.abyssalcraft.ink_projectile", "Ink Projectile", "墨汁弹");
        both("entity.abyssalcraft.black_hole", "Black Hole", "黑洞");
        both("entity.abyssalcraft.implosion", "Implosion", "内爆");
        both("entity.abyssalcraft.portal", "Portal", "传送门");
        both("entity.abyssalcraft.single_portal", "Single Portal", "单向传送门");
        both("entity.abyssalcraft.compass_tentacle", "Compass Tentacle", "触手罗盘");
        both("entity.abyssalcraft.psdl_tracker", "PSDL Tracker", "PSDL 追踪器");
        both("entity.abyssalcraft.gatekeeper_essence", "Gatekeeper Essence", "守门人精华");
        both("entity.abyssalcraft.spirit_item", "Spirit Item", "灵魂物品");
        both("entity.abyssalcraft.odb_primed", "Primed ODB", "已点燃的深渊炸药");
        both("entity.abyssalcraft.odbc_primed", "Primed ODB Core", "已点燃的深渊炸药核心");

        // 音效字幕
        both("subtitle.abyssalcraft.ghoul.normal.idle", "Ghoul groans", "食尸鬼低吼");
        both("subtitle.abyssalcraft.ghoul.hit", "Ghoul hurts", "食尸鬼受伤");
        both("subtitle.abyssalcraft.ghoul.death", "Ghoul dies", "食尸鬼死亡");
        both("subtitle.abyssalcraft.ghoul.pete.idle", "Pete groans", "皮特低吼");
        both("subtitle.abyssalcraft.ghoul.wilson.idle", "Mr. Wilson groans", "威尔逊先生低吼");
        both("subtitle.abyssalcraft.ghoul.orange.idle", "Dr. Orange groans", "奥兰治医生低吼");
        both("subtitle.abyssalcraft.abyssalzombie.idle", "Abyssal Zombie groans", "深渊僵尸低吼");
        both("subtitle.abyssalcraft.abyssalzombie.hit", "Abyssal Zombie hurts", "深渊僵尸受伤");
        both("subtitle.abyssalcraft.abyssalzombie.death", "Abyssal Zombie dies", "深渊僵尸死亡");
        // 其余字幕（原作 en_us.lang 的 subtitle.abyssalcraft.*，逐条照抄）
        both("subtitle.abyssalcraft.dreadguard.death", "Dreadguard dies", "恐惧守卫死亡");
        both("subtitle.abyssalcraft.dreadguard.idle", "Dreadguard mumbles ominously", "恐惧守卫低声嘟囔");
        both("subtitle.abyssalcraft.dreadguard.hit", "Dreadguard hurts", "恐惧守卫受伤");
        both("subtitle.abyssalcraft.dreadguard.barf", "Dreadguard barfs", "恐惧守卫呕吐");
        both("subtitle.abyssalcraft.dreadspawn.idle", "Dread Spawn groans", "恐惧孽生低吼");
        both("subtitle.abyssalcraft.dreadspawn.hit", "Dread Spawn hurts", "恐惧孽生受伤");
        both("subtitle.abyssalcraft.dreadspawn.death", "Dread Spawn dies", "恐惧孽生死亡");
        both("subtitle.abyssalcraft.golem.death", "Golem dies", "魔像死亡");
        both("subtitle.abyssalcraft.golem.hit", "Golem hurts", "魔像受伤");
        both("subtitle.abyssalcraft.golem.idle", "Golem makes rumbling noises", "魔像发出轰鸣");
        both("subtitle.abyssalcraft.sacthoth.death", "Sacthoth dies", "萨克索斯死亡");
        both("subtitle.abyssalcraft.shadow.death", "Living shadow dies", "活影死亡");
        both("subtitle.abyssalcraft.shadow.hit", "Living shadow hurts", "活影受伤");
        both("subtitle.abyssalcraft.antiplayer.hurt", "Anti-Player hurts", "反玩家受伤");
        both("subtitle.abyssalcraft.shoggoth.idle", "Lesser Shoggoth makes a noise", "小修格斯低鸣");
        both("subtitle.abyssalcraft.shoggoth.hit", "Lesser Shoggoth hurts", "小修格斯受伤");
        both("subtitle.abyssalcraft.shoggoth.death", "Lesser Shoggoth dies", "小修格斯死亡");
        both("subtitle.abyssalcraft.remnant.scream", "Remnant screams abysmally", "遗迹者凄厉尖叫");
        both("subtitle.abyssalcraft.remnant.yes", "Remnant says yes", "遗迹者说了声是");
        both("subtitle.abyssalcraft.remnant.no", "Remnant says no", "遗迹者说了声不");
        both("subtitle.abyssalcraft.remnant.priest.chant", "Remnant priest chants", "遗迹祭司咏唱");
        both("subtitle.abyssalcraft.jzahar.charge", "J'zahar intensifies", "扎哈尔冥想蓄力");
        both("subtitle.abyssalcraft.jzahar.blast", "BOOM", "轰！");
        both("subtitle.abyssalcraft.jzahar.shouts", "J'zahar tries to Fus Ro Dah", "扎哈尔试图龙吼");
        // 原作 sounds.json 用的是单数 shout、lang 里却写成 shouts，导致这条字幕在 1.12.2 里一直显示原始键名；两把都补上
        both("subtitle.abyssalcraft.jzahar.shout", "J'zahar tries to Fus Ro Dah", "扎哈尔试图龙吼");
        both("subtitle.abyssalcraft.jzahar.earthquake", "J'zahar tries to rearrange the tectonic plates", "扎哈尔试图重排地质板块");
        both("subtitle.abyssalcraft.jzahar.implosion", "J'zahar tries to replace gravity with his own version", "扎哈尔试图用他的重力取而代之");
        both("subtitle.abyssalcraft.jzahar.black_hole", "J'zahar tries to do a cover of a Soundgarden song", "扎哈尔试图翻唱歌声花园的歌");
        both("subtitle.abyssalcraft.chant.cthulhu", "Voices chant to Cthulhu", "低语吟诵克苏鲁");
        both("subtitle.abyssalcraft.chant.yog_sothoth", "Voices chant to Yog-Sothoth", "低语吟诵犹格·索托斯");
        both("subtitle.abyssalcraft.chant.hastur", "Voices chant to Hastur", "低语吟诵哈斯塔");
        both("subtitle.abyssalcraft.chant.sleeping", "Voices chant to one that sleeps", "低语吟诵沉睡者");
        both("subtitle.abyssalcraft.chant.cthugha", "Voices chant to Cthugha", "低语吟诵克图格亚");
        both("subtitle.abyssalcraft.misc.compass", "\"J'zahar forever waits, come\"", "“扎哈尔永远等待着，来吧”");

        // 进度（advancement json 里的 translate 键，原作 en_us.lang 原句）
        both("advancements.abyssalcraft.necro.title", "AbyssalCraft", "深渊国度");
        both("advancements.abyssalcraft.necro.description", "Crafted a Necronomicon, now what?", "合成了一本死灵之书，然后呢？");
        both("advancements.abyssalcraft.mineaby.title", "Better than diamonds!", "比钻石还好！");
        both("advancements.abyssalcraft.mineaby.description", "Mined some Abyssalnite.", "挖到了一些深渊石。");
        both("advancements.abyssalcraft.minecorgem.title", "Gems of the ocean", "海洋之宝");
        both("advancements.abyssalcraft.minecorgem.description", "Mined some Coralium Gems.", "挖到了一些珊瑚宝石。");
        both("advancements.abyssalcraft.shadowgems.title", "Gems of pure darkness", "纯粹黑暗之宝");
        both("advancements.abyssalcraft.shadowgems.description", "Obtained a Shadow Gem.", "获得了一枚暗影宝石。");
        both("advancements.abyssalcraft.minecor.title", "Green stuff", "绿色的东西");
        both("advancements.abyssalcraft.minecor.description", "Mined some Abyssal Coralium.", "挖到了一些深渊珊瑚。");
        both("advancements.abyssalcraft.mineabyores.title", "Didn't I see these in the overworld?", "这些东西主世界不是也有？");
        both("advancements.abyssalcraft.mineabyores.description", "Mined some Abyssal Ores.", "挖到了一些深渊矿石。");
        both("advancements.abyssalcraft.minedread.title", "Minerals of the Dreadlands", "恐惧之地的矿物");
        both("advancements.abyssalcraft.minedread.description", "Mined some Dreadlands Ores", "挖到了一些恐惧之地矿石");
        both("advancements.abyssalcraft.dreadium.title", "Plague-free Ingots", "不受瘟疫侵扰的锭");
        both("advancements.abyssalcraft.dreadium.description", "Transmuted some Dreadium", "转化出了一些恐惧金属");
        both("advancements.abyssalcraft.ethaxium.title", "What souls are made out of...", "灵魂是什么做的……");
        both("advancements.abyssalcraft.ethaxium.description", "Crafted an Ethaxium Ingot", "合成了一块埃萨西姆锭");

        // 符咒（增幅）
        both(ACItems.RITUAL_CHARM.get().getDescriptionId(), "Ritual Charm", "仪式符咒");
        both(ACItems.RITUAL_CHARM_RANGE.get().getDescriptionId(),
                "Ritual Charm (Range)", "仪式符咒（范围）");
        both(ACItems.RITUAL_CHARM_DURATION.get().getDescriptionId(),
                "Ritual Charm (Duration)", "仪式符咒（连续）");
        both(ACItems.RITUAL_CHARM_POWER.get().getDescriptionId(),
                "Ritual Charm (Power)", "仪式符咒（能量）");
        for (var entry : ACItems.deityCharmTable().entrySet()) {
            var charm = entry.getValue().get();
            String englishName = englishDeity(charm.getDeity()) + " Charm" + englishSuffix(charm.getAmplifier());
            String chineseName = charm.getDeity().getChineseName() + "符咒" + chineseSuffix(charm.getAmplifier());
            both(charm.getDescriptionId(), englishName, chineseName);
        }

        // 增幅 / 神祇名称（符咒 tooltip 使用）
        both("ac.text.amplifier", "Amplifier", "增幅");
        both("ac.text.deity", "Deity", "神祇");
        both("ac.amplifier.none", "None", "无");
        both("ac.deity.none", "None", "无");
        both("ac.amplifier.range", "Range", "范围");
        both("ac.amplifier.duration", "Duration", "连续");
        both("ac.amplifier.power", "Power", "能量");
        for (com.shinoow.abyssalcraft.api.energy.DeityType deity
                : com.shinoow.abyssalcraft.api.energy.DeityType.values()) {
            both(deity.getTranslationKey(), englishDeity(deity), deity.getChineseName());
        }

        // 死灵之书界面
        both("gui.abyssalcraft.necronomicon.title", "Necronomicon", "死灵之书");
        both("gui.abyssalcraft.necronomicon.hint", "Right-click to read", "右键翻开");
        both("gui.abyssalcraft.necronomicon.level", "Knowledge Level %s", "知识等级 %s");
        both("gui.abyssalcraft.necronomicon.empty", "Nothing recorded in this chapter", "本章暂无条目");
        both("gui.abyssalcraft.necronomicon.locked", "This knowledge has not opened itself to you yet.", "这条知识还没有向你敞开。");
        both("gui.abyssalcraft.necronomicon.conditions", "Unlock conditions", "解锁条件");

        // 知识分支
        both("ac.knowledge.type.base", "Base", "基础");
        both("ac.knowledge.type.abyssal", "Abyssal", "深渊");
        both("ac.knowledge.type.dread", "Dread", "恐惧");
        both("ac.knowledge.type.omothol", "Omothol", "奥莫索尔");
        both("ac.knowledge.type.shadow", "Shadow", "暗影");

        // 条件提示
        both("ac.condition.always", "Always known", "默认已知");
        both("ac.condition.entity", "Slay %s", "击杀过 %s");
        both("ac.condition.biome", "Visit %s", "到访过群系 %s");
        both("ac.condition.dimension", "Reach %s", "抵达过维度 %s");
        both("ac.condition.artifact", "Obtain %s", "获得过 %s");
        both("ac.condition.page", "Read %s", "读到过 %s");
        both("ac.condition.whisper", "Hear %s", "听到过 %s");
        both("ac.condition.misc", "Attain %s", "达成 %s");
        both("ac.condition.necronomicon", "Own volume %s", "持有第 %s 册死灵之书");
        both("ac.condition.impossible", "Never", "无法解锁");

        // 研究条目
        research("necronomicon", "Necronomicon", "死灵之书",
                "The gate to the abyss is written on its title page.", "深渊的入口就写在它的扉页上。");
        research("darkstone", "Darkstone", "黑暗石",
                "Stone torn from the Darklands; the humblest material of the deep.", "从黑暗之地采出的石头，深渊最基础的材料。");
        research("abyssal_wasteland", "Abyssal Wasteland", "深渊荒原",
                "A rotting wasteland beneath the world.", "位于世界之下的腐朽荒原。");
        research("darklands", "Darklands", "黑暗之地",
                "A biome slowly consumed by the abyss.", "被深渊缓慢侵蚀的生物群系。");
        research("abyssal_wasteland_necro", "Abyssal Wasteland Necronomicon", "荒原之书",
                "The second volume, written for those who survived the first.", "第二册，写给熬过第一册的人。");
        research("abyssal_zombie", "Abyssal Zombie", "深渊僵尸",
                "They walk out of the coralium mire and keep walking.", "它们从珊瑚淤泥里走出来，然后一直走。");
        research("depths_ghoul", "Depths Ghoul", "深渊食尸鬼",
                "A hunger that outlived the body it belonged to.", "一种比宿主活得更久的饥饿。");
        research("coralium_plague", "Coralium Plague", "珊瑚瘟疫",
                "Coralium does not kill you; it recruits you.", "珊瑚质不会杀死你，它只是招募你。");
        research("dreadlands", "Dreadlands", "恐惧之地",
                "A dimension that hates being looked at.", "一个讨厌被注视的维度。");
        research("dread_plague", "Dread Plague", "恐惧瘟疫",
                "Dread spreads the way silence spreads in a crowded room.", "恐惧的传播方式，就像满屋人突然安静下来。");
        research("omothol", "Omothol", "奥莫索尔",
                "The dead city where the gatekeeper keeps its ledger.", "守门者记账的死城。");
        research("shadow_creature", "Shadow Creature", "暗影生物",
                "Something that learned to be a silhouette.", "某种学会把自己变成剪影的东西。");

        // 仪式名与描述整表来自原作（ACRitualLang）

        // 仪式提示（原作 message.ritual.* 等词条见 bossDialogs()）
        both("message.abyssalcraft.ritual.busy", "A ritual is already underway.", "仪式正在进行中。");
        both("message.abyssalcraft.ritual.player_condition",
                "You are not attuned to the Coralium Plague.", "你还没被珊瑚ium瘟疫同化。");
        both("message.abyssalcraft.ritual.no_pedestals",
                "The eight ritual pedestals are not in place.", "八个仪式基座没有摆齐。");
        both("message.abyssalcraft.ritual.no_match",
                "The offerings match no ritual you know.", "这些供品不匹配任何已知仪式。");
        both("message.abyssalcraft.ritual.locked",
                "This ritual has not opened itself to you yet.", "这个仪式还没有向你敞开。");
        both("message.abyssalcraft.ritual.wrong_dimension",
                "No ritual can be performed in this dimension.", "这个维度里无法举行仪式。");
        both("message.abyssalcraft.ritual.book_too_weak",
                "This dimension demands a stronger Necronomicon (tier %s).",
                "这个维度需要更高等级的死灵之书（等级 %s）。");
        both("message.abyssalcraft.ritual.bad_location",
                "The land around this altar is not what this ritual needs.",
                "这座祭坛周围的土地不符合该仪式的要求。");
        both("message.abyssalcraft.ritual.no_energy",
                "The Necronomicon holds too little PE (needs %s).", "死灵之书中的 PE 不足（需要 %s）。");
        both("message.abyssalcraft.ritual.started", "The ritual begins: %s", "仪式开始：%s");
        both("message.abyssalcraft.ritual.bad_offering",
                "The item on the altar does not suit this ritual.",
                "祭坛上的物品不满足这条仪式的要求。");
        both("message.abyssalcraft.ritual.not_enchantable",
                "Only enchantable items (or a blank book) accept the mass enchantment.",
                "只有可附魔的物品（或一本空白书）能接受汇聚附魔。");
        both("message.abyssalcraft.ritual.deep", "The deep accepts your offering.", "深渊收下了你的供奉。");
        both("message.abyssalcraft.ritual.resurrection_failed",
                "The ritual finds no name on that tag. Necromancy keeps only what died with a name.",
                "这个名字不在死灵名册上。死灵法术只留得下「死时有名字」的东西。");
        both("message.abyssalcraft.ritual.resurrection_done",
                "%s claws its way back out of the dark.",
                "%s 从黑暗里爬了回来。");
        both("message.abyssalcraft.ritual.missing_sacrifice_mobs",
                "The ritual demands living sacrifices now: %s",
                "仪式需要当场献祭活物，还差：%s");

        // 本移植新增的两条仪式（原作没有），名字与效果说明随卷轴一起给出
        both("ac.ritual.minerScroll", "Ritual of the Delver", "掘进之仪");
        both("ac.ritual.freedomScroll", "Ritual of Unbound Wings", "无羁之翼");
        both("ac.ritual.minerScroll.desc",
                "Three diamond pickaxes on the pedestals. Yields the Miner's Scroll.",
                "三把钻石镐摆在基座上，产出一张矿工的卷轴。");
        both("ac.ritual.freedomScroll.desc",
                "Four feathers and four gold ingots, plus four chickens and four pigs sacrificed on the spot. Yields the Scroll of Freedom.",
                "四根羽毛与四块金锭，并当场献祭四只鸡与四只猪，产出一张自由的卷轴。");

        // 能量之地
        both("ac.structure.archway", "Archway", "拱门");
        both("ac.structure.archway.description",
                "A small piece that can be used in a decorative manner. Any stair, slab and wall blocks can be used to form it.",
                "一种可用于装饰的小型构造。任何楼梯、台阶和墙方块都可以用来建造它。");
        both("ac.structure.archway.blocks",
                "6x Wall Block (any);4x Stair Block (any);6x Slab Block (any);1x Statue (any);1x Monolith Stone",
                "6 个墙方块（任意）；4 个楼梯方块（任意）；6 个台阶方块（任意）；1 尊雕像（任意）；1 块独石");
        // ---- JEI ----
        both("jei.abyssalcraft.category.crystallization", "Crystallization", "结晶化");
        both("jei.abyssalcraft.category.transmutation", "Transmutation", "嬗变化");
        both("jei.abyssalcraft.category.materialization", "Materialization", "物质化");
        both("jei.abyssalcraft.category.brewing", "Sequential Brewing", "连续酿造");
        both("jei.abyssalcraft.category.ritual", "Necronomicon Ritual", "死灵之书仪式");
        both("jei.abyssalcraft.category.spell", "Spells", "咒语");
        both("jei.abyssalcraft.category.rending", "Staff of Rending", "撕裂之杖");
        // ---------------------------------------------------------------- 批次A 装备文案
        both("item.abyssalcraft.abyssalnite_ingot", "Abyssalnite Ingot", "渊素锭");
        both("item.abyssalcraft.coralium_gem", "Coralium Gem", "珊瑚宝石");
        both("item.abyssalcraft.refined_coralium_ingot", "Refined Coralium Ingot", "精炼珊瑚锭");
        both("item.abyssalcraft.coralium_plate", "Coralium Plate", "珊瑚板");
        both("item.abyssalcraft.dread_plate", "Dreadium Plate", "惧质板");
        both("item.abyssalcraft.dread_cloth", "Dread Cloth", "恐惧之布");
        both("item.abyssalcraft.dreadium_katana_blade", "Dreadium Katana Blade", "惧质武士刀刀刃");
        both("item.abyssalcraft.ethaxium_ingot", "Ethaxium Ingot", "魂素锭");
        both("item.abyssalcraft.eldritch_scale", "Eldritch Scale", "邪术鳞片");
        both("item.abyssalcraft.abyssalnite_sword", "Abyssalnite Sword", "渊素剑");
        both("item.abyssalcraft.abyssalnite_pickaxe", "Abyssalnite Pickaxe", "渊素镐");
        both("item.abyssalcraft.abyssalnite_axe", "Abyssalnite Axe", "渊素斧");
        both("item.abyssalcraft.abyssalnite_shovel", "Abyssalnite Shovel", "渊素锹");
        both("item.abyssalcraft.abyssalnite_hoe", "Abyssalnite Hoe", "渊素锄");
        both("item.abyssalcraft.refined_coralium_sword", "Refined Coralium Sword", "精炼珊瑚剑");
        both("item.abyssalcraft.refined_coralium_pickaxe", "Refined Coralium Pickaxe", "精炼珊瑚镐");
        both("item.abyssalcraft.refined_coralium_axe", "Refined Coralium Axe", "精炼珊瑚斧");
        both("item.abyssalcraft.refined_coralium_shovel", "Refined Coralium Shovel", "精炼珊瑚锹");
        both("item.abyssalcraft.refined_coralium_hoe", "Refined Coralium Hoe", "精炼珊瑚锄");
        both("item.abyssalcraft.dreadium_sword", "Dreadium Sword", "惧质剑");
        both("item.abyssalcraft.dreadium_pickaxe", "Dreadium Pickaxe", "惧质镐");
        both("item.abyssalcraft.dreadium_axe", "Dreadium Axe", "惧质斧");
        both("item.abyssalcraft.dreadium_shovel", "Dreadium Shovel", "惧质锹");
        both("item.abyssalcraft.dreadium_hoe", "Dreadium Hoe", "惧质锄");
        both("item.abyssalcraft.ethaxium_sword", "Ethaxium Sword", "魂素剑");
        both("item.abyssalcraft.ethaxium_pickaxe", "Ethaxium Pickaxe", "魂素镐");
        both("item.abyssalcraft.ethaxium_axe", "Ethaxium Axe", "魂素斧");
        both("item.abyssalcraft.ethaxium_shovel", "Ethaxium Shovel", "魂素锹");
        both("item.abyssalcraft.ethaxium_hoe", "Ethaxium Hoe", "魂素锄");
        both("item.abyssalcraft.abyssalnite_helmet", "Abyssalnite Helmet", "渊素头盔");
        both("item.abyssalcraft.abyssalnite_chestplate", "Abyssalnite Chestplate", "渊素胸甲");
        both("item.abyssalcraft.abyssalnite_leggings", "Abyssalnite Leggings", "渊素护腿");
        both("item.abyssalcraft.abyssalnite_boots", "Abyssalnite Boots", "渊素靴子");
        both("item.abyssalcraft.refined_coralium_helmet", "Refined Coralium Helmet", "精炼珊瑚头盔");
        both("item.abyssalcraft.refined_coralium_chestplate", "Refined Coralium Chestplate", "精炼珊瑚胸甲");
        both("item.abyssalcraft.refined_coralium_leggings", "Refined Coralium Leggings", "精炼珊瑚护腿");
        both("item.abyssalcraft.refined_coralium_boots", "Refined Coralium Boots", "精炼珊瑚靴子");
        both("item.abyssalcraft.plated_coralium_helmet", "Plated Coralium Helmet", "珊瑚板头盔");
        both("item.abyssalcraft.plated_coralium_chestplate", "Plated Coralium Chestplate", "珊瑚板胸甲");
        both("item.abyssalcraft.plated_coralium_leggings", "Plated Coralium Leggings", "珊瑚板护腿");
        both("item.abyssalcraft.plated_coralium_boots", "Plated Coralium Boots", "珊瑚板靴子");
        both("item.abyssalcraft.depths_helmet", "Visage of The Depths", "深海面罩");
        both("item.abyssalcraft.depths_chestplate", "Chestplate of The Depths", "深海胸甲");
        both("item.abyssalcraft.depths_leggings", "Legguards of The Depths", "深海护腿");
        both("item.abyssalcraft.depths_boots", "Boots of The Depths", "深海之靴");
        both("item.abyssalcraft.dreadium_helmet", "Dreadium Helmet", "惧质头盔");
        both("item.abyssalcraft.dreadium_chestplate", "Dreadium Chestplate", "惧质胸甲");
        both("item.abyssalcraft.dreadium_leggings", "Dreadium Leggings", "惧质护腿");
        both("item.abyssalcraft.dreadium_boots", "Dreadium Boots", "惧质靴子");
        both("item.abyssalcraft.dreadium_samurai_helmet", "Dreadium Samurai Helmet", "惧质武士头盔");
        both("item.abyssalcraft.dreadium_samurai_chestplate", "Dreadium Samurai Chestplate", "惧质武士胸甲");
        both("item.abyssalcraft.dreadium_samurai_leggings", "Dreadium Samurai Leggings", "惧质武士护腿");
        both("item.abyssalcraft.dreadium_samurai_boots", "Dreadium Samurai Boots", "惧质武士靴子");
        both("item.abyssalcraft.ethaxium_helmet", "Ethaxium Helmet", "魂素头盔");
        both("item.abyssalcraft.ethaxium_chestplate", "Ethaxium Chestplate", "魂素胸甲");
        both("item.abyssalcraft.ethaxium_leggings", "Ethaxium Leggings", "魂素护腿");
        both("item.abyssalcraft.ethaxium_boots", "Ethaxium Boots", "魂素靴子");
        // ---------------------------------------------------------------- 批次B 方块文案
        both("block.abyssalcraft.abyssalnite_ore", "Abyssalnite Ore", "渊素矿石");
        both("block.abyssalcraft.coralium_ore", "Coralium Ore", "珊瑚矿石");
        both("block.abyssalcraft.nitre_ore", "Nitre Ore", "硝石矿石");
        both("block.abyssalcraft.abyssal_coralium_ore", "Abyssal Coralium Ore", "深渊珊瑚矿石");
        both("block.abyssalcraft.abyssal_diamond_ore", "Abyssal Diamond Ore", "深渊钻石矿石");
        both("block.abyssalcraft.abyssal_gold_ore", "Abyssal Gold Ore", "深渊金矿石");
        both("block.abyssalcraft.abyssal_iron_ore", "Abyssal Iron Ore", "深渊铁矿石");
        both("block.abyssalcraft.abyssal_nitre_ore", "Abyssal Nitre Ore", "深渊硝石矿石");
        both("block.abyssalcraft.pearlescent_coralium_ore", "Pearlescent Coralium Ore", "珠光四射的珊瑚矿石");
        both("block.abyssalcraft.liquified_coralium_ore", "Liquified Coralium Ore", "液化珊瑚矿石");
        both("block.abyssalcraft.dreadlands_abyssalnite_ore", "Dreadlands Abyssalnite Ore", "恐惧之地渊素矿石");
        both("block.abyssalcraft.dreaded_abyssalnite_ore", "Dreaded Abyssalnite Ore", "恐惧渊素矿石");
        both("block.abyssalcraft.block_of_abyssalnite", "Block of Abyssalnite", "渊素块");
        both("block.abyssalcraft.block_of_refined_coralium", "Block of Refined Coralium", "精炼珊瑚块");
        both("block.abyssalcraft.dreadlands_muck", "Dreadlands Muck", "恐惧之地淤泥");
        both("block.abyssalcraft.dreadlands_grass", "Dreadlands Grass", "恐惧之地草方块");
        both("block.abyssalcraft.darklands_oak_fence_gate", "Darklands Oak Fence Gate", "黑暗之地橡木栅栏门");
        both("block.abyssalcraft.darklands_oak_slab", "Darklands Oak Wood Slab", "黑暗之地橡木台阶");
        both("block.abyssalcraft.darklands_oak_stairs", "Darklands Oak Wood Stairs", "黑暗之地橡木楼梯");
        both("block.abyssalcraft.darklands_oak_button", "Button", "黑暗之地橡木按钮");
        both("block.abyssalcraft.darklands_oak_pressure_plate", "Darklands Oak Pressure Plate", "黑暗之地橡木压力板");
        both("block.abyssalcraft.dreadwood_slab", "Dreadwood Slab", "恐惧木台阶");
        both("block.abyssalcraft.dreadwood_stairs", "Dreadwood Stairs", "恐惧木楼梯");
        both("block.abyssalcraft.dreadwood_fence_gate", "Dreadwood Fence Gate", "恐惧木栅栏门");
        both("block.abyssalcraft.dreadwood_button", "Button", "恐惧木按钮");
        both("block.abyssalcraft.dreadwood_pressure_plate", "Dreadwood Pressure Plate", "恐惧木压力板");
        both("block.abyssalcraft.dreadwood_door", "Dreadwood Door", "恐惧之地木门");
        both("block.abyssalcraft.darkstone_button", "Button", "黑暗石按钮");
        both("block.abyssalcraft.darkstone_pressure_plate", "Darkstone Pressure Plate", "黑暗石压力板");
        both("block.abyssalcraft.abyssal_stone_button", "Button", "深渊石按钮");
        both("block.abyssalcraft.abyssal_stone_pressure_plate", "Abyssal Stone Pressure Plate", "深渊石压力板");
        both("block.abyssalcraft.coralium_stone_button", "Button", "珊瑚石按钮");
        both("block.abyssalcraft.coralium_stone_pressure_plate", "Coralium Stone Pressure Plate", "珊瑚石压力板");
        both("block.abyssalcraft.dreadstone_cobblestone_wall", "Dreadstone Cobblestone Wall", "恐惧圆石墙");
        both("block.abyssalcraft.elysian_cobblestone_wall", "Elysian Cobblestone Wall", "乐土圆石墙");
        // ---------------------------------------------------------------- 批次D：杂项物品文案
        both("item.abyssalcraft.abyssalnomicon", "Abyssalnomicon", "深渊之书");
        both("item.abyssalcraft.antimatter_scroll", "Antimatter Scroll", "反物质卷轴");
        both("item.abyssalcraft.basic_scroll", "Basic Scroll", "基础卷轴");
        both("item.abyssalcraft.coin", "Coin", "铸币");
        both("item.abyssalcraft.carbon_cluster", "Carbon Cluster", "碳簇");
        both("item.abyssalcraft.coralium_brick", "Coralium Brick", "珊瑚砖");
        both("item.abyssalcraft.coralium_chunk", "Chunk of Coralium", "珊瑚岩块");
        both("item.abyssalcraft.coralium_gem_cluster", "Coralium Gem Cluster", "珊瑚宝石簇");
        both("item.abyssalcraft.charcoal_lump", "Cha'rcoal", "查洛炭");
        both("item.abyssalcraft.spirit_tablet_shard", "Spirit Tablet Shard", "灵魂石板碎片");
        both("item.abyssalcraft.cooked_generic_meat", "Cooked Generic Meat", "熟泛制肉");
        both("item.abyssalcraft.coralium_longbow", "Coralium Longbow", "珊瑚长弓");
        both("item.abyssalcraft.coralium_pearl", "Coralium Pearl", "珊瑚珍珠");
        both("item.abyssalcraft.crystal_bag_huge", "Huge Crystal Bag", "巨型晶体袋");
        both("item.abyssalcraft.crystal_bag_large", "Large Crystal Bag", "大型晶体袋");
        both("item.abyssalcraft.crystal_bag_medium", "Medium Crystal Bag", "中型晶体袋");
        both("item.abyssalcraft.crystal_bag_small", "Small Crystal Bag", "小型晶体袋");
        both("item.abyssalcraft.cudgel", "Cudgel", "棍棒");
        both("item.abyssalcraft.dense_carbon_cluster", "Dense Carbon Cluster", "高密碳簇");
        both("item.abyssalcraft.dreadium_katana_hilt", "Dreadium Katana Hilt", "惧质武士刀刀把");
        both("item.abyssalcraft.dreadium_katana", "Dreadium Katana", "惧质武士刀");
        both("item.abyssalcraft.book_of_many_faces", "Book of Many Faces", "千面之书");
        both("item.abyssalcraft.essence_of_the_gatekeeper", "Essence of The Gatekeeper", "守门者精华");
        both("item.abyssalcraft.staff_of_the_gatekeeper", "Staff of The Gatekeeper", "守门者之杖");
        both("item.abyssalcraft.gateway_key_dreadlands", "Dreadlands Infused Gateway Key", "恐惧之地蕴能门钥匙");
        both("item.abyssalcraft.gateway_key_omothol", "Omothol-forged Gateway Key", "奥穆索铸门钥匙");
        both("item.abyssalcraft.generic_meat", "Generic Meat", "泛制肉");
        both("item.abyssalcraft.greater_scroll", "Greater Scroll", "高级卷轴");
        both("item.abyssalcraft.interdimensional_cage", "Interdimensional Cage", "跨维度笼");
        both("tooltip.cage.1", "Captured Entity: %s", "已捕捉实体：%s");
        both("tooltip.cage.2", "Press %s to capture a mob", "按 %s 捕捉生物");
        both("key.use_cage.desc", "Capture Entity", "捕捉实体");
        both("item.abyssalcraft.token_of_jzahar", "Token of J'zahar", "扎哈尔的铸币");
        both("item.abyssalcraft.lesser_scroll", "Lesser Scroll", "低级卷轴");
        both("item.abyssalcraft.life_crystal", "Life Crystal", "生命结晶");
        // 本移植新增的两张专属卷轴
        both("item.abyssalcraft.miner_scroll", "Miner's Scroll", "矿工的卷轴");
        both("item.abyssalcraft.freedom_scroll", "Scroll of Freedom", "自由的卷轴");
        both("item.abyssalcraft.liquid_antimatter_bucket", "Liquid Antimatter Bucket", "液态反物质桶");
        both("item.abyssalcraft.liquid_coralium_bucket", "Liquid Coralium Bucket", "液态珊瑚桶");
        both("item.abyssalcraft.lost_page", "Lost Page", "散失书页");
        both("item.abyssalcraft.methane", "Methane", "甲烷");
        both("item.abyssalcraft.moderate_scroll", "Moderate Scroll", "中等卷轴");
        both("item.abyssalcraft.necronomicon_abyssal_wasteland", "Abyssal Wasteland Necronomicon", "深渊荒原死灵之书");
        both("item.abyssalcraft.necronomicon_dreadlands", "Dreadlands Necronomicon", "恐惧之地死灵之书");
        both("item.abyssalcraft.necronomicon_omothol", "Omothol Necronomicon", "奥穆索死灵之书");
        both("item.abyssalcraft.nitre", "Nitre", "硝石");
        both("item.abyssalcraft.oblivion_scroll", "Oblivion Scroll", "湮灭卷轴");
        both("item.abyssalcraft.oblivion_catalyst", "Oblivion Catalyst", "湮灭媒介");
        both("item.abyssalcraft.powerstone_tracker", "Powerstone Tracker", "蕴能石追踪器");
        both("item.abyssalcraft.ring", "Ring", "Ring");
        both("item.abyssalcraft.ring_abyssal_wasteland", "Abyssal Wasteland-Embossed Ring", "Abyssal Wasteland-Embossed Ring");
        both("item.abyssalcraft.ring_dreadlands", "Dreadlands-Embossed Ring", "Dreadlands-Embossed Ring");
        both("item.abyssalcraft.ring_omothol", "Omothol-Embossed Ring", "Omothol-Embossed Ring");
        both("item.abyssalcraft.ring_overworld", "Overworld-Embossed Ring", "Overworld-Embossed Ring");
        both("item.abyssalcraft.scriptures_of_omniscience", "Scriptures of Omniscience", "全知经文");
        both("item.abyssalcraft.sealing_key", "Sealing Key", "封印钥匙");
        both("item.abyssalcraft.shadow_titan_armor_plate", "Shadow Titan Armor Plate", "阴影泰坦甲板");
        both("item.abyssalcraft.silver_key", "Silver Key", "银钥匙");
        both("item.abyssalcraft.soul_reaper_blade", "Sacthoth's Soul Reaper Blade", "萨托斯的灵魂收割之刃");
        both("item.abyssalcraft.stone_tablet", "Stone Tablet", "石板");
        both("item.abyssalcraft.sulfur", "Sulfur", "硫磺");
        both("item.abyssalcraft.transmutation_gem", "Transmutation Gem", "嬗变宝石");
        // ---------------------------------------------------------------- 批次C：方块文案
        both("block.abyssalcraft.energy_pedestal", "Energy Pedestal", "能量基座");
        both("block.abyssalcraft.energy_collector", "Energy Collector", "能量收集器");
        both("block.abyssalcraft.overworld_energy_pedestal", "Overworld Energy Pedestal", "主世界能量基座");
        both("block.abyssalcraft.overworld_energy_collector", "Overworld Energy Collector", "主世界能量收集器");
        both("block.abyssalcraft.overworld_energy_relay", "Overworld Energy Relay", "主世界能量中继器");
        both("block.abyssalcraft.overworld_energy_container", "Overworld Energy Container", "主世界能量容器");
        both("block.abyssalcraft.abyssal_wasteland_energy_pedestal", "Abyssal Wasteland Energy Pedestal", "深渊荒原能量基座");
        both("block.abyssalcraft.abyssal_wasteland_energy_collector", "Abyssal Wasteland Energy Collector", "深渊荒原能量收集器");
        both("block.abyssalcraft.abyssal_wasteland_energy_relay", "Abyssal Wasteland Energy Relay", "深渊荒原能量中继器");
        both("block.abyssalcraft.abyssal_wasteland_energy_container", "Abyssal Wasteland Energy Container", "深渊荒原能量容器");
        both("block.abyssalcraft.dreadlands_energy_pedestal", "Dreadlands Energy Pedestal", "恐惧之地能量基座");
        both("block.abyssalcraft.dreadlands_energy_collector", "Dreadlands Energy Collector", "恐惧之地能量收集器");
        both("block.abyssalcraft.dreadlands_energy_relay", "Dreadlands Energy Relay", "恐惧之地能量中继器");
        both("block.abyssalcraft.dreadlands_energy_container", "Dreadlands Energy Container", "恐惧之地能量容器");
        both("block.abyssalcraft.omothol_energy_pedestal", "Omothol Energy Pedestal", "奥穆索能量基座");
        both("block.abyssalcraft.omothol_energy_collector", "Omothol Energy Collector", "奥穆索能量收集器");
        both("block.abyssalcraft.omothol_energy_relay", "Omothol Energy Relay", "奥穆索能量中继器");
        both("block.abyssalcraft.omothol_energy_container", "Omothol Energy Container", "奥穆索能量容器");
        both("block.abyssalcraft.sacrificial_altar", "Sacrificial Altar", "献祭祭坛");
        both("block.abyssalcraft.overworld_sacrificial_altar", "Overworld Sacrificial Altar", "主世界献祭祭坛");
        both("block.abyssalcraft.abyssal_wasteland_sacrificial_altar", "Abyssal Wasteland Sacrificial Altar", "深渊荒原献祭祭坛");
        both("block.abyssalcraft.dreadlands_sacrificial_altar", "Dreadlands Sacrificial Altar", "恐惧之地献祭祭坛");
        both("block.abyssalcraft.omothol_sacrificial_altar", "Omothol Sacrificial Altar", "奥穆索献祭祭坛");
        both("block.abyssalcraft.spirit_altar", "Spirit Altar", "灵魂祭坛");
        both("block.abyssalcraft.altar", "Altar", "祭坛");
        both("block.abyssalcraft.chagaroth_spawner", "Cha'garoth Spawner Block", "查伽洛斯生成方块");
        both("block.abyssalcraft.dreadguard_spawner", "Dreadguard Spawner Block", "恐惧守卫生成方块");
        both("block.abyssalcraft.gatekeeper_minion_spawner", "Minion of The Gatekeeper Spawner Block", "守门者仆从生成方块");
        both("block.abyssalcraft.jzahar_spawner", "J'zahar Spawner Block", "扎哈尔生成方块");
        both("block.abyssalcraft.depths_ghoul_head", "Depths Ghoul head", "深渊食尸鬼头颅");
        both("block.abyssalcraft.dr_orange_head", "Dr. Orange's head", "奥兰治医生的头颅");
        both("block.abyssalcraft.pete_head", "Pete's head", "皮特的头颅");
        both("block.abyssalcraft.mr_wilson_head", "Mr. Wilson's head", "威尔逊先生的头颅");
        both("block.abyssalcraft.dreadlands_infused_powerstone", "Dreadlands Infused Powerstone", "恐惧之地蕴能石");
        both("block.abyssalcraft.odb_core", "ODB Core", "湮灭弹核心");
        both("block.abyssalcraft.oblivion_deathbomb", "Oblivion Deathbomb", "湮灭弹");
        both("tooltip.odb", "Heavy explosive, use at own risk.", "重型炸药，使用需谨慎。");
        both("tooltip.idoloffading.1", "It can summon beings from beyond", "它可以从彼岸召唤存在");
        both("tooltip.idoloffading.2", "when shaded from the sky.", "只要它看不见天空。");
        both("tooltip.corb", "This item can alter properties of other materials.", "该物品能改变其他材料的性质。");
        both("tooltip.corbow.1", "Arrows will apply", "弓箭在命中时会");
        both("tooltip.corbow.2", "Coralium Plague on hit", "附加珊瑚瘟疫");
        both("tooltip.oc.1", "If you stare int... Oh, it's looking around,", "如果你一直盯着它看……哦，它也在四处打量，");
        both("tooltip.oc.2", "trying to figure out where you are", "想弄清楚你在哪儿。");
        both("tooltip.face_book.1", "If you listen closely, you can hear the", "如果你侧耳倾听，你会听到");
        both("tooltip.face_book.2", "voices of lost souls calling out their names", "失落的灵魂在呼喊它们的姓名");
        both("tooltip.gatekeeperessence.1", "A mere fragment of J'zahar.", "扎哈尔的一小块碎片。");
        both("tooltip.gatekeeperessence.2", "You can feel it pulsating with power.", "你能感觉到它在随着力量脉动。");
        both("tooltip.scriptures", "Everything... all in your hands...", "一切……尽在你手中……");
        both("tooltip.stonetablet.cursed", "Cursed", "被诅咒的");
        both("tooltip.stonetablet.contents", "%d stacks", "%d 组");
        both("block.abyssalcraft.mural", "Mural", "壁画");
        both("block.abyssalcraft.solid_lava", "Solid lava", "固态熔岩");
        both("block.abyssalcraft.summoning_statue_bottom", "Summoning Statue", "Summoning Statue");
        both("block.abyssalcraft.summoning_statue_top", "Summoning Statue", "Summoning Statue");
        both("block.abyssalcraft.engraver_on", "A House", "一个房子");
        both("block.abyssalcraft.block_of_ethaxium", "Block of Ethaxium", "魂素块");
        both("block.abyssalcraft.elysian_cobblestone_stairs", "Elysian Cobblestone Stairs", "乐土圆石楼梯");
        both("block.abyssalcraft.darklands_oak_fence", "Darklands Oak Fence", "黑暗之地橡木栅栏");
        both("block.abyssalcraft.darklands_oak_sapling", "Darklands Oak Sapling", "黑暗之地橡树树苗");
        both("block.abyssalcraft.dreadwood_sapling", "Dreadwood Sapling", "恐惧木树苗");
        both("block.abyssalcraft.luminous_thistle", "Luminous Thistle", "发光蓟");
        both("block.abyssalcraft.wasteland_thorn", "Wasteland's Thorn", "荒原之刺");
        both("ac.pe.readout", "%1$s / %2$s PE", "%1$s / %2$s PE");
        // 原作 5 个附魔（名称与描述逐字取自原作 en_us.lang / zh_CN.lang）
        both("enchantment.abyssalcraft.light_pierce", "Light Pierce", "光之穿刺");
        both("enchantment.abyssalcraft.light_pierce.desc", "Increases damage against Shadow mobs", "增加对阴影生物的伤害");
        both("enchantment.abyssalcraft.iron_wall", "Iron Wall", "铁壁");
        both("enchantment.abyssalcraft.iron_wall.desc", "Reduces the amount of knockback applied when hit by an attack", "减少被击中时的击退量");
        both("enchantment.abyssalcraft.sapping", "Sapping", "削弱");
        both("enchantment.abyssalcraft.sapping.desc", "Increases the amount of energy a Staff of Rending can drain", "增加撕裂法杖吸取的能量");
        both("enchantment.abyssalcraft.multi_rend", "Multi-rend", "多重撕裂");
        both("enchantment.abyssalcraft.multi_rend.desc", "Drains energy from mobs surrounding the target", "从目标周围的怪物身上吸取能量");
        both("enchantment.abyssalcraft.blinding_light", "Blinding Light", "耀眼之光");
        both("enchantment.abyssalcraft.blinding_light.desc", "Makes your shield absorb darkness damage", "使你的盾牌吸收黑暗伤害");
        both("tooltip.soulreaper", "Souls harvested", "收割的灵魂");
        both("block.abyssalcraft.abyssal_abyssalnite_ore", "Abyssal Abyssalnite Ore", "深渊渊素矿石");
        both("block.abyssalcraft.coralium_infused_stone", "Coralium Infused Stone", "蕴含珊瑚的石头");
        both("block.abyssalcraft.cha_garoth_altar_bottom", "Altar of Cha'garoth (bottom)", "查伽洛斯祭坛（底部）");
        both("block.abyssalcraft.cha_garoth_altar_top", "Altar of Cha'garoth (top)", "查伽洛斯祭坛（顶部）");
        both("block.abyssalcraft.unchained_portal_anchor", "Unchained Portal Anchor", "无束缚传送门锚");
        both("item.abyssalcraft.iron_crystal", "Crystallized Iron", "结晶铁");
        both("item.abyssalcraft.iron_crystal_shard", "Crystallized Iron Shard", "结晶铁碎屑");
        both("item.abyssalcraft.iron_crystal_fragment", "Crystallized Iron Fragment", "结晶铁碎片");
        both("block.abyssalcraft.iron_crystal_cluster", "Iron Crystal Cluster", "结晶铁簇");
        both("item.abyssalcraft.gold_crystal", "Crystallized Gold", "结晶金");
        both("item.abyssalcraft.gold_crystal_shard", "Crystallized Gold Shard", "结晶金碎屑");
        both("item.abyssalcraft.gold_crystal_fragment", "Crystallized Gold Fragment", "结晶金碎片");
        both("block.abyssalcraft.gold_crystal_cluster", "Gold Crystal Cluster", "结晶金簇");
        both("item.abyssalcraft.sulfur_crystal", "Crystallized Sulfur", "结晶硫");
        both("item.abyssalcraft.sulfur_crystal_shard", "Crystallized Sulfur Shard", "结晶硫碎屑");
        both("item.abyssalcraft.sulfur_crystal_fragment", "Crystallized Sulfur Fragment", "结晶硫碎片");
        both("block.abyssalcraft.sulfur_crystal_cluster", "Sulfur Crystal Cluster", "结晶硫簇");
        both("item.abyssalcraft.carbon_crystal", "Crystallized Carbon", "结晶碳");
        both("item.abyssalcraft.carbon_crystal_shard", "Crystallized Carbon Shard", "结晶碳碎屑");
        both("item.abyssalcraft.carbon_crystal_fragment", "Crystallized Carbon Fragment", "结晶碳碎片");
        both("block.abyssalcraft.carbon_crystal_cluster", "Carbon Crystal Cluster", "结晶碳簇");
        both("item.abyssalcraft.oxygen_crystal", "Crystallized Oxygen", "结晶氧");
        both("item.abyssalcraft.oxygen_crystal_shard", "Crystallized Oxygen Shard", "结晶氧碎屑");
        both("item.abyssalcraft.oxygen_crystal_fragment", "Crystallized Oxygen Fragment", "结晶氧碎片");
        both("block.abyssalcraft.oxygen_crystal_cluster", "Oxygen Crystal Cluster", "结晶氧簇");
        both("item.abyssalcraft.hydrogen_crystal", "Crystallized Hydrogen", "结晶氢");
        both("item.abyssalcraft.hydrogen_crystal_shard", "Crystallized Hydrogen Shard", "结晶氢碎屑");
        both("item.abyssalcraft.hydrogen_crystal_fragment", "Crystallized Hydrogen Fragment", "结晶氢碎片");
        both("block.abyssalcraft.hydrogen_crystal_cluster", "Hydrogen Crystal Cluster", "结晶氢簇");
        both("item.abyssalcraft.nitrogen_crystal", "Crystallized Nitrogen", "结晶氮");
        both("item.abyssalcraft.nitrogen_crystal_shard", "Crystallized Nitrogen Shard", "结晶氮碎屑");
        both("item.abyssalcraft.nitrogen_crystal_fragment", "Crystallized Nitrogen Fragment", "结晶氮碎片");
        both("block.abyssalcraft.nitrogen_crystal_cluster", "Nitrogen Crystal Cluster", "结晶氮簇");
        both("item.abyssalcraft.phosphorus_crystal", "Crystallized Phosphorus", "结晶磷");
        both("item.abyssalcraft.phosphorus_crystal_shard", "Crystallized Phosphorus Shard", "结晶磷碎屑");
        both("item.abyssalcraft.phosphorus_crystal_fragment", "Crystallized Phosphorus Fragment", "结晶磷碎片");
        both("block.abyssalcraft.phosphorus_crystal_cluster", "Phosphorus Crystal Cluster", "结晶磷簇");
        both("item.abyssalcraft.potassium_crystal", "Crystallized Potassium", "结晶钾");
        both("item.abyssalcraft.potassium_crystal_shard", "Crystallized Potassium Shard", "结晶钾碎屑");
        both("item.abyssalcraft.potassium_crystal_fragment", "Crystallized Potassium Fragment", "结晶钾碎片");
        both("block.abyssalcraft.potassium_crystal_cluster", "Potassium Crystal Cluster", "结晶钾簇");
        both("item.abyssalcraft.nitrate_crystal", "Crystallized Nitrate", "结晶硝酸");
        both("item.abyssalcraft.nitrate_crystal_shard", "Crystallized Nitrate Shard", "结晶硝酸碎屑");
        both("item.abyssalcraft.nitrate_crystal_fragment", "Crystallized Nitrate Fragment", "结晶硝酸碎片");
        both("block.abyssalcraft.nitrate_crystal_cluster", "Nitrate Crystal Cluster", "结晶硝酸簇");
        both("item.abyssalcraft.methane_crystal", "Crystallized Methane", "结晶甲烷");
        both("item.abyssalcraft.methane_crystal_shard", "Crystallized Methane Shard", "结晶甲烷碎屑");
        both("item.abyssalcraft.methane_crystal_fragment", "Crystallized Methane Fragment", "结晶甲烷碎片");
        both("block.abyssalcraft.methane_crystal_cluster", "Methane Crystal Cluster", "结晶甲烷簇");
        both("item.abyssalcraft.redstone_crystal", "Crystallized Redstone", "结晶红石");
        both("item.abyssalcraft.redstone_crystal_shard", "Crystallized Redstone Shard", "结晶红石碎屑");
        both("item.abyssalcraft.redstone_crystal_fragment", "Crystallized Redstone Fragment", "结晶红石碎片");
        both("block.abyssalcraft.redstone_crystal_cluster", "Redstone Crystal Cluster", "结晶红石簇");
        both("item.abyssalcraft.abyssalnite_crystal", "Crystallized Abyssalnite", "结晶渊素");
        both("item.abyssalcraft.abyssalnite_crystal_shard", "Crystallized Abyssalnite Shard", "结晶渊素碎屑");
        both("item.abyssalcraft.abyssalnite_crystal_fragment", "Crystallized Abyssalnite Fragment", "结晶渊素碎片");
        both("block.abyssalcraft.abyssalnite_crystal_cluster", "Abyssalnite Crystal Cluster", "结晶渊素簇");
        both("item.abyssalcraft.coralium_crystal", "Crystallized Coralium", "结晶珊瑚");
        both("item.abyssalcraft.coralium_crystal_shard", "Crystallized Coralium Shard", "结晶珊瑚碎屑");
        both("item.abyssalcraft.coralium_crystal_fragment", "Crystallized Coralium Fragment", "结晶珊瑚碎片");
        both("block.abyssalcraft.coralium_crystal_cluster", "Coralium Crystal Cluster", "结晶珊瑚簇");
        both("item.abyssalcraft.dreadium_crystal", "Crystallized Dreadium", "结晶惧质");
        both("item.abyssalcraft.dreadium_crystal_shard", "Crystallized Dreadium Shard", "结晶惧质碎屑");
        both("item.abyssalcraft.dreadium_crystal_fragment", "Crystallized Dreadium Fragment", "结晶惧质碎片");
        both("block.abyssalcraft.dreadium_crystal_cluster", "Dreadium Crystal Cluster", "结晶惧质簇");
        both("item.abyssalcraft.blaze_crystal", "Crystallized Blaze", "结晶烈焰");
        both("item.abyssalcraft.blaze_crystal_shard", "Crystallized Blaze Shard", "结晶烈焰碎屑");
        both("item.abyssalcraft.blaze_crystal_fragment", "Crystallized Blaze Fragment", "结晶烈焰碎片");
        both("block.abyssalcraft.blaze_crystal_cluster", "Blaze Crystal Cluster", "结晶烈焰簇");
        both("item.abyssalcraft.silicon_crystal", "Crystallized Silicon", "结晶硅");
        both("item.abyssalcraft.silicon_crystal_shard", "Crystallized Silicon Shard", "结晶硅碎屑");
        both("item.abyssalcraft.silicon_crystal_fragment", "Crystallized Silicon Fragment", "结晶硅碎片");
        both("block.abyssalcraft.silicon_crystal_cluster", "Silicon Crystal Cluster", "结晶硅簇");
        both("item.abyssalcraft.magnesium_crystal", "Crystallized Magnesium", "结晶镁");
        both("item.abyssalcraft.magnesium_crystal_shard", "Crystallized Magnesium Shard", "结晶镁碎屑");
        both("item.abyssalcraft.magnesium_crystal_fragment", "Crystallized Magnesium Fragment", "结晶镁碎片");
        both("block.abyssalcraft.magnesium_crystal_cluster", "Magnesium Crystal Cluster", "结晶镁簇");
        both("item.abyssalcraft.aluminium_crystal", "Crystallized Aluminium", "结晶铝");
        both("item.abyssalcraft.aluminium_crystal_shard", "Crystallized Aluminium Shard", "结晶铝碎屑");
        both("item.abyssalcraft.aluminium_crystal_fragment", "Crystallized Aluminium Fragment", "结晶铝碎片");
        both("block.abyssalcraft.aluminium_crystal_cluster", "Aluminium Crystal Cluster", "结晶铝簇");
        both("item.abyssalcraft.silica_crystal", "Crystallized Silica", "结晶二氧化硅");
        both("item.abyssalcraft.silica_crystal_shard", "Crystallized Silica Shard", "结晶二氧化硅碎屑");
        both("item.abyssalcraft.silica_crystal_fragment", "Crystallized Silica Fragment", "结晶二氧化硅碎片");
        both("block.abyssalcraft.silica_crystal_cluster", "Silica Crystal Cluster", "结晶二氧化硅簇");
        both("item.abyssalcraft.alumina_crystal", "Crystallized Alumina", "结晶氧化铝");
        both("item.abyssalcraft.alumina_crystal_shard", "Crystallized Alumina Shard", "结晶氧化铝碎屑");
        both("item.abyssalcraft.alumina_crystal_fragment", "Crystallized Alumina Fragment", "结晶氧化铝碎片");
        both("block.abyssalcraft.alumina_crystal_cluster", "Alumina Crystal Cluster", "结晶氧化铝簇");
        both("item.abyssalcraft.magnesia_crystal", "Crystallized Magnesia", "结晶氧化镁");
        both("item.abyssalcraft.magnesia_crystal_shard", "Crystallized Magnesia Shard", "结晶氧化镁碎屑");
        both("item.abyssalcraft.magnesia_crystal_fragment", "Crystallized Magnesia Fragment", "结晶氧化镁碎片");
        both("block.abyssalcraft.magnesia_crystal_cluster", "Magnesia Crystal Cluster", "结晶氧化镁簇");
        both("item.abyssalcraft.zinc_crystal", "Crystallized Zinc", "结晶锌");
        both("item.abyssalcraft.zinc_crystal_shard", "Crystallized Zinc Shard", "结晶锌碎屑");
        both("item.abyssalcraft.zinc_crystal_fragment", "Crystallized Zinc Fragment", "结晶锌碎片");
        both("block.abyssalcraft.zinc_crystal_cluster", "Zinc Crystal Cluster", "结晶锌簇");
        both("item.abyssalcraft.calcium_crystal", "Crystallized Calcium", "结晶钙");
        both("item.abyssalcraft.calcium_crystal_shard", "Crystallized Calcium Shard", "结晶钙碎屑");
        both("item.abyssalcraft.calcium_crystal_fragment", "Crystallized Calcium Fragment", "结晶钙碎片");
        both("block.abyssalcraft.calcium_crystal_cluster", "Calcium Crystal Cluster", "结晶钙簇");
        both("item.abyssalcraft.beryllium_crystal", "Crystallized Beryllium", "结晶铍");
        both("item.abyssalcraft.beryllium_crystal_shard", "Crystallized Beryllium Shard", "结晶铍碎屑");
        both("item.abyssalcraft.beryllium_crystal_fragment", "Crystallized Beryllium Fragment", "结晶铍碎片");
        both("block.abyssalcraft.beryllium_crystal_cluster", "Beryllium Crystal Cluster", "结晶铍簇");
        both("item.abyssalcraft.beryl_crystal", "Crystallized Beryl", "结晶绿柱石");
        both("item.abyssalcraft.beryl_crystal_shard", "Crystallized Beryl Shard", "结晶绿柱石碎屑");
        both("item.abyssalcraft.beryl_crystal_fragment", "Crystallized Beryl Fragment", "结晶绿柱石碎片");
        both("block.abyssalcraft.beryl_crystal_cluster", "Beryl Crystal Cluster", "结晶绿柱石簇");
        both("item.abyssalcraft.ccluster2", "Coralium Gem Cluster 2", "珊瑚宝石簇 2");
        both("item.abyssalcraft.ccluster3", "Coralium Gem Cluster 3", "珊瑚宝石簇 3");
        both("item.abyssalcraft.ccluster4", "Coralium Gem Cluster 4", "珊瑚宝石簇 4");
        both("item.abyssalcraft.ccluster5", "Coralium Gem Cluster 5", "珊瑚宝石簇 5");
        both("item.abyssalcraft.ccluster6", "Coralium Gem Cluster 6", "珊瑚宝石簇 6");
        both("item.abyssalcraft.ccluster7", "Coralium Gem Cluster 7", "珊瑚宝石簇 7");
        both("item.abyssalcraft.ccluster8", "Coralium Gem Cluster 8", "珊瑚宝石簇 8");
        both("item.abyssalcraft.ccluster9", "Coralium Gem Cluster 9", "珊瑚宝石簇 9");
        both("item.abyssalcraft.nugget_abyssalnite", "Abyssalnite Nugget", "渊素粒");
        both("item.abyssalcraft.nugget_coralium", "Refined Coralium Nugget", "精炼珊瑚粒");
        both("item.abyssalcraft.nugget_dreadium", "Dreadium Nugget", "惧质粒");
        both("item.abyssalcraft.nugget_ethaxium", "Ethaxium Nugget", "魂素粒");
        both("item.abyssalcraft.skin_abyssalwasteland", "Skin of The Abyssal Wasteland", "深渊荒原兽皮");
        both("item.abyssalcraft.skin_dreadlands", "Skin of The Dreadlands", "恐惧之地兽皮");
        both("item.abyssalcraft.skin_omothol", "Skin of Omothol", "奥穆索兽皮");
        both("item.abyssalcraft.shoggoth_flesh_overworld", "Shoggoth Flesh", "修格斯腐肉");
        both("item.abyssalcraft.shoggoth_flesh_abyssalwasteland", "Abyssal Shoggoth Flesh", "深渊修格斯腐肉");
        both("item.abyssalcraft.shoggoth_flesh_dreadlands", "Dreaded Shoggoth Flesh", "恐惧修格斯腐肉");
        both("item.abyssalcraft.shoggoth_flesh_omothol", "Omothol Shoggoth Flesh", "奥穆索修格斯腐肉");
        both("item.abyssalcraft.shoggoth_flesh_darkrealm", "Shadow Shoggoth Flesh", "阴影修格斯腐肉");
        both("block.abyssalcraft.liquid_antimatter", "Liquid Antimatter", "液态反物质");
        both("block.abyssalcraft.cracked_dark_ethaxium_brick", "Cracked Dark Ethaxium Bricks", "裂纹黑暗魂素砖");
        both("fluid_type.abyssalcraft.liquid_antimatter", "Liquid Antimatter", "液态反物质");
        both("item.abyssalcraft.coralium_antidote", "Coralium Plague Antidote", "珊瑚瘟疫解毒剂");
        both("item.abyssalcraft.dread_antidote", "Dread Plague Antidote", "恐惧瘟疫解毒剂");
        both("jei.abyssalcraft.category.anvil", "Anvil Forging", "铁砧锻造");
        both("jei.abyssalcraft.anvil.cost", "Forging Cost: %s", "锻造花费：%s 级");
        both("jei.abyssalcraft.rending.energy", "Energy %s", "能量 %s");
        both("jei.abyssalcraft.rending.essence_aw",
                "Drain Coralium plague carriers in the Abyssal Wasteland.",
                "在荒原之海吸取珊瑚瘟疫载体。");
        both("jei.abyssalcraft.rending.essence_dl",
                "Drain Dread plague carriers in the Dreadlands.",
                "在恐惧之地吸取恐惧瘟疫载体。");
        both("jei.abyssalcraft.rending.essence_omt",
                "Drain the inhabitants of Omothol (shadows excluded).",
                "吸取奥莫托的居民（阴影除外）。");
        both("jei.abyssalcraft.rending.shadowgem",
                "Drain shadow creatures anywhere. Uses twice the energy.",
                "在任何维度吸取阴影生物，所需能量翻倍。");
        // ---- 撕裂之杖家族 ----
        both("item.abyssalcraft.staff_of_rending", "Staff of Rending", "撕裂之杖");
        both("item.abyssalcraft.abyssal_wasteland_staff_of_rending",
                "Abyssal Wasteland Staff of Rending", "荒原之海撕裂之杖");
        both("item.abyssalcraft.dreadlands_staff_of_rending",
                "Dreadlands Staff of Rending", "恐惧之地撕裂之杖");
        both("item.abyssalcraft.omothol_staff_of_rending",
                "Omothol Staff of Rending", "奥莫托撕裂之杖");
        both("item.abyssalcraft.abyssal_wasteland_essence",
                "Abyssal Wasteland Essence", "荒原之海精华");
        both("item.abyssalcraft.dreadlands_essence", "Dreadlands Essence", "恐惧之地精华");
        both("item.abyssalcraft.omothol_essence", "Omothol Essence", "奥莫托精华");
        both("tooltip.drainstaff.energy.abyssal", "Abyssal Wasteland Energy", "荒原之海能量");
        both("tooltip.drainstaff.energy.dread", "Dreadlands Energy", "恐惧之地能量");
        both("tooltip.drainstaff.energy.omothol", "Omothol Energy", "奥莫托能量");
        both("tooltip.drainstaff.energy.shadow", "Shadow Energy", "阴影能量");
        both("jei.abyssalcraft.ritual.any_dimension", "Any dimension", "任意维度");
        both("jei.abyssalcraft.book.necronomicon", "Necronomicon", "死灵之书");
        both("jei.abyssalcraft.book.abyssalnomicon", "Abyssalnomicon", "深渊之书");
        both("jei.abyssalcraft.spell.target.self", "Self", "自身");
        both("jei.abyssalcraft.spell.target.entity", "Entity", "实体");
        both("jei.abyssalcraft.spell.target.block", "Block", "方块");
        both("jei.abyssalcraft.spell.target.area", "Area", "区域");
        both("jei.abyssalcraft.rending_pedestal.info",
                "Place an item that stores PE in the front slot; the pedestal pushes 20 PE per tick into it.",
                "把可存 PE 的物品放进正面槽位，基座每 tick 灌入 20 PE。");
        both("jei.abyssalcraft.state_transformer.info",
                "Stores the 7x7 grid into a Soul Tablet (or restores it). Toggle the mode with the button in the GUI.",
                "把 7×7 网格压进灵魂石板，或从石板还原；方向由界面按钮切换。");
        both("jei.abyssalcraft.energy_container.info",
                "Left slot charges an item from the internal buffer, right slot drains an item back into it.",
                "左槽用内部缓冲给物品充电，右槽把物品里的 PE 抽回缓冲。");
        both("jei.abyssalcraft.energy_depositioner.info",
                "Presses PE into the item in the input slot; a full item is pushed to the output slot.",
                "把 PE 压进输入槽的物品，充满后自动推到输出槽。");
        both("jei.abyssalcraft.research_table.info",
                "Opens your knowledge progress: points per branch and unlocked entries.",
                "查看知识进度：各分支点数与已解锁条目。");
        both("jei.abyssalcraft.multi_block.info",
                "The core of a Place of Power. Build the frame around a Monolith Stone, then right-click it with the Necronomicon.",
                "能量之地的核心。围着独石摆好框架，手持死灵之书右键即可成型。");
        both("ac.structure.totempole", "Totem Pole", "图腾柱");
        both("ac.structure.totempole.description",
                "Now you just need a campfire, some instruments and a jingle dress!",
                "现在你只需要一堆篝火、一些乐器和一件叮当作响的衣服！");
        both("ac.structure.totempole.blocks",
                "3x Statue (any);1x Monolith Stone",
                "3 尊雕像（任意）；1 块独石");
        both("ac.structure.basic", "Place of Power", "能量之地");
        both("ac.structure.basic.description",
                "Four statues around a monolith, ringed by pillars and Monolith Stone. Statues inside gain range.",
                "四尊雕像环绕独石，外圈是独石柱与独石。结构内的雕像获得范围增幅。");
        both("ac.structure.basic.blocks",
                "9x Monolith Stone (base); 5x Monolith Stone + 4x Monolith Stone Pillar (middle); 1x Monolith Stone + 4x Cthulhu Statue (top)",
                "底层 9 块独石；中层中央与四向共 5 块独石 + 四角 4 根独石柱；顶层中央 1 块独石 + 四向 4 尊雕像");
    }

    private void both(String key, String english, String chineseText) {
        add(key, chinese ? chineseText : english);
    }

    /**
     * 药水物品名。1.21 的药水名由「物品前缀 + 药水注册名」拼成，四个前缀分别是
     * {@code item.minecraft.potion.effect.}、{@code item.minecraft.splash_potion.effect.}、
     * {@code item.minecraft.lingering_potion.effect.}、{@code item.minecraft.tipped_arrow.effect.}；
     * 原作 {@code en_us.lang} 里 {@code potion.effect.Cplague} / {@code splash_potion.effect.Cplague} /
     * {@code lingering_potion.effect.Cplague} / {@code tipped_arrow.effect.Cplague} 四组一一对应。
     */
    private void potionType(String id, String english, String chineseText) {
        both("item.minecraft.potion.effect." + id, english, chineseText);
        both("item.minecraft.splash_potion.effect." + id, "Splash " + english, "喷溅型" + chineseText);
        both("item.minecraft.lingering_potion.effect." + id, "Lingering " + english, "滞留型" + chineseText);
        both("item.minecraft.tipped_arrow.effect." + id,
                english.replace("Potion of ", "Arrow of "),
                String.valueOf(chineseText).replace("药水", "之箭"));
    }

    /**
     * 死灵之书的全部文案（原作 {@code en_us.lang} / {@code zh_cn.lang} 里所有 {@code necronomicon.*} 键，
     * 共 371 条：目录名、章节标题、每页正文、页内使用的 UI 词条）。
     * <p>
     * 这些键在原作 lang 里是整段整段的散文，直接写进 Java 会撞上单个 class 的常量池上限，
     * 所以数据放在 {@code assets/abyssalcraft/lang/necronomicon_extra.json}（{@code en_us} / {@code zh_cn}
     * 两张表），这里读出来逐条灌进语言文件。
     */
    private void necronomiconPages() {
        String resource = "/assets/abyssalcraft/lang/necronomicon_extra.json";
        try (var in = ACLanguageProvider.class.getResourceAsStream(resource)) {
            if (in == null) {
                throw new IllegalStateException("找不到书文本资源 " + resource);
            }
            var root = com.google.gson.JsonParser.parseReader(
                    new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
            var table = root.getAsJsonObject(chinese ? "zh_cn" : "en_us");
            for (var entry : table.entrySet()) {
                add(entry.getKey(), entry.getValue().getAsString());
            }
        } catch (java.io.IOException e) {
            throw new RuntimeException(e);
        }
        // 未解锁内容显示的「不可读」提示（原作 NecronomiconText.LABEL_TEST，两种语言一致）
        both("necronomicon.text.test", "...What's this?", "...What's this?");
        // 原作标了 ALWAYS_LOCKED 的「知识」末页正文本身就是一段阿克罗语，创造模式解锁后要能正常显示
        both("necronomicon.text.aklo",
                "Y' llll lw'nafh stell'bsna ehyeoroi. Ehye kadishtu nilgh'ri, ah'n'ghft throd. "
                        + "Ph'nglui mglw'nafh Cthulhu R'lyeh wgah'nagl fhtagn.",
                "Y' llll lw'nafh stell'bsna ehyeoroi. Ehye kadishtu nilgh'ri, ah'n'ghft throd. "
                        + "Ph'nglui mglw'nafh Cthulhu R'lyeh wgah'nagl fhtagn.");
    }

    /**
     * 原作 {@code en_us.lang} / {@code zh_cn.lang} 里所有 Boss 与实体台词，逐字对照搬运
     * （对应原作 {@code SpecialTextUtil} 的全部调用点）。
     */
    private void bossDialogs() {
        // ---- 扎哈尔：创造模式反应
        both("message.jzahar.creative.1",
                "%s, you do realize I could simply switch your Gamemode and slaughter you right now? I'm that kind of Entity.",
                "%s，你可否意识到现在我就可以轻松地切换你的游戏模式并杀死你？我就是那样的实体。");
        both("message.jzahar.creative.2",
                "But yeah... that would technically be cheating, so I'll just stick to the \"rules\" and do nothing.",
                "但是没错……严格上来说那是作弊，所以我还是会坚守“规则”，不做任何事情。");
        both("message.jzahar.fourthwall", "Whoops, I slipped!", "哎哟，我手滑了！");

        // ---- 扎哈尔：驱逐其它 Boss
        both("message.jzahar.banish.vanilla",
                "I never asked to be within the same dimension as you. Begone, foul beast!",
                "我从未想过和你待在同一个维度里。滚开，恶心的怪物！");
        both("message.jzahar.banish.ac",
                "Ahem... I thought I gave you an assignment aeons ago, did it ever occur to you that it was permanent?",
                "呃哼……我想起我在亿万年前曾给过你一个任务，你可曾想过那个任务是永久的？");
        both("message.jzahar.banish.jzh",
                "There can only be ONE! *Creates sword out of thin air*",
                "只能有一个！*凭空创造出剑来*");
        both("message.jzahar.banish.other",
                "I don't believe we've been acquainted, I'm the one that banishes you from this dimension.",
                "我不相信我们相互熟识，我会将你逐出这个维度。");

        // ---- 扎哈尔：死亡演出（deathTicks 20/80/140/200/280/360/420/480/540/600/660/760/800）
        both("message.jzahar.death.1", "Impossible, you can't defeat me, I AM A GOD!",
                "不可能，你无法击败我，我可是神啊！");
        both("message.jzahar.death.2", "Oh, look, it's saying the line!", "哦，看，它在念台词呢！");
        both("message.jzahar.death.3", "Indeed.", "的确。");
        both("message.jzahar.death.4", "...Wait, why does it say 'simulacra' next to my name?",
                "...等等，为什么上面在我名字旁边写了“投影”二字？");
        both("message.jzahar.death.5",
                "You're a simulacra of me. A mere fragment, an electron in comparison to my whole being.",
                "你是我的一个投影，只不过是一个碎片，对比全貌不过是一个电子而已。");
        both("message.jzahar.death.6", "You're very fond of that demeaning comparison, aren't you?",
                "你很热衷于那种贬低式的对比，是不是？");
        both("message.jzahar.death.7",
                "Indeed. It's bloated ego is more pathetic than I ever was, making the insult greater.",
                "的确，它那膨胀的自负比我任意时刻都要可悲，让这羞辱更加深刻。");
        both("message.jzahar.death.8", "HEY, I'M STILL HERE, DON'T IGNORE ME.", "喂，我还在这呢，别无视我。");
        both("message.jzahar.death.9", "Yeah, yeah. Good for you, cute little giga-ego deviation.",
                "彳亍口巴，随你怎么着了。可爱的小自负狂。");
        both("message.jzahar.death.10", "%s, it's about to collapse on itself, you should make some distance.",
                "%s，这玩意要自己塌缩掉了，你该离远点。");
        both("message.jzahar.death.11",
                "You could even harvest something from the remains, like your past self has.",
                "你甚至可以从残骸中获取一些东西，就如你曾做过的一样。");
        both("message.jzahar.death.12", "Great, now it'll have the key... AND access to the gate.",
                "很好，现在它将会得到匙...以及触及得到门扉。");
        both("message.jzahar.death.13",
                "Yes... and in the next dream, it will all happen again, with the next simulacra deviating yet again.",
                "是的...而且在下一个梦境中，这些还会再发生一次，还包括下一个投影偏执狂。");

        // ---- 扎哈尔：复苏 / 腐化 / 净化仪式
        both("message.jzahar.respawn", "I sense time was turned back. Did you fail to defeat me, %s?",
                "我发现时间倒流了。你是不是没能打败我，%s？");
        both("message.jzahar.corrupting",
                "Behold, as the darkness consumes the Overworld! Bit by bit, this world will crumble.",
                "看啊，乘此黑暗吞噬主界之时！寸进蚕食间，这个世界终将崩溃消亡。");
        both("message.jzahar.cleansing",
                "Undoing my malice on your \u00a7obeloved\u00a7r world? What a shame.",
                "消解我对你\u00a7o至爱\u00a7r的世界施加的恶意？真可惜。");

        // ---- 阿索拉（Oblivionaire 说话）
        both("message.asorah.spawn", "Haha, foolish human, I AM UNLEASHED!", "哈哈，愚蠢的人类，我解放了！");
        both("message.asorah.death.1", "Asorah? ... Asorah?!", "阿索拉？……阿索拉？！");
        both("message.asorah.death.2", "YOU, you will pay for this mortal!", "你，你这个凡人将为此付出代价！");
        both("message.asorah.death.3",
                "Besides, you'll never get past The Dreadlands. Have fun digging your own grave.",
                "而且，你将永远无法通过恐惧之地。尽情地自掘坟墓吧。");

        // ---- 查伽洛斯
        both("message.chagaroth.death.1", "Here, have your key back, transmute it for a working one.",
                "这里，拿回你的钥匙，去把它转化为可用的。");
        both("message.chagaroth.death.2", "The chest behind me holds \"The Legendary Treasure of The Dreadlands\",",
                "在我后面的箱子里保存着“恐惧之地的传奇宝藏”，");
        both("message.chagaroth.death.3", "left by the ones who ran the mine before I came into the picture.",
                "是在我出现之前的挖矿者所遗留的。");
        both("message.chagaroth.death.4",
                "Don't get your hopes up, I bet it's just a block of dirt or something.",
                "不要抱太大的希望，我打赌这只不过是一块泥土或者别的什么东西。");
        both("message.dreadaltartop.enter", "Click on the top block to enter the lair of Cha'garoth",
                "点击顶部的方块来进入查伽洛斯巢穴");
        both("message.dreadaltartop.spawn",
                "Ah, I seem to have a visitor. Dreadguards, please devour our guest, if you may.",
                "啊，我似乎有一位来客。恐惧守卫，如果可以的话请吞灭我们的客人吧。");
        both("message.dreadaltar.error.1", "That only works in the Dreadlands", "只能在恐惧之地起作用");
        both("message.dreadaltar.error.2", "You need to be within the Dreadlands Mountains",
                "你需要在恐惧之地的山脉之中");
        both("message.dreadaltar.error.3", "That still only works in the Dreadlands", "这依旧只能在恐惧之地中使用");

        // ---- 萨克索斯
        both("message.sacthoth.spawn.1", "I am unleashed! Feel the wrath of The Dark Realm, mortal.",
                "我解放了！凡人，感受黑暗领域的愤怒吧。");
        both("message.sacthoth.spawn.2", "But first, watch the explosion.", "但首先，观看这爆炸吧。");
        both("message.sacthoth.damage.explosion",
                "I'm not saying you \u00a7ocan't\u00a7r blow me up, it just won't work.",
                "我并未说你\u00a7o不能\u00a7r用爆炸攻击我，只是你这么做根本没用。");
        both("message.sacthoth.damage.projectile", "Ha, your projectiles can't harm me.",
                "哈，你的弹射物伤不了我。");

        // ---- 残魂（交易与嘲讽）
        both("message.remnant.busy", "Sorry, I'm currently busy with a customer, come back later.",
                "对不起，我正在招待一个客人，等会回来。");
        both("message.remnant.insult.0", "%s, you speak Aklo just as well as modders speak 1.8.",
                "%s，你说Aklo就像Mod制作者说1.8一样。");
        both("message.remnant.insult.1", "You know nothing, %s.", "你一无所知，%s。");
        both("message.remnant.insult.2", "You're worthless without a Necronomicon, %s.",
                "没有了死灵之书，你毫无价值，%s。");

        // ---- 死灵之书 / 传送门 / 仪式与祭坛提示
        both("message.necronomicon.nope",
                "It appears that you don't own this book. Ever thought about not trying to read it?",
                "似乎你并非这本书的主人。你可曾想过不去尝试读它？");
        both("message.portalplacer.error.1",
                "You feel a presence of denial, J'zahar does not approve.",
                "你感到一股拒绝的存在，扎哈尔并不赞成。");
        both("message.portalplacer.error.2", "Nothing happened...", "什么也没发生...");
        both("tooltip.tiereditem.tier", "Tier %s", "等级 %s");
        both("message.ritual.missingsacrifice", "This ritual requires a sacrifice", "这个仪式需要一个祭品");
        both("message.ritual.massenchanttamper",
                "One of the books has been tampered with in an anvil, replace it to perform the ritual.",
                "其中一本书在铁砧上被动过手脚，替换它才能进行仪式。");
        both("message.ritual.notsamechunk",
                "All blocks need to be in the same chunk. The highlighted are not.",
                "所有方块都需要在同一个区块内。高亮的方块并不在同一区块。");
        both("message.spiritaltar.1", "These are the current paths", "这些是当前的路径");
        both("message.spiritaltar.2", "Searching for nearby containers", "正在寻找附近的容器");
        both("message.spiritaltar.3", "Summoned spirits", "已召唤灵魂");
        both("message.spiritaltar.4", "Banished spirits", "已驱逐灵魂");
        both("message.spiritaltar.5", "Cleared all paths", "已清除所有路径");
        // 灵魂石板（原作 ItemSpiritTablet，内部名 configurator）
        both("message.configurator.1",
                "Block with Inventory discovered! Entry side set to the side you clicked at.",
                "已发现有物品栏的方块！入口被设定至你点击的一侧。");
        both("message.configurator.2", "Position added to path", "位置已添加至路径");
        both("message.configurator.3", "Configuration set for block!", "已为方块设定配置！");
        both("message.configurator.4", "Configurations cleared for block!", "已清除方块的配置！");
        both("message.configurator.5", "Cleared path!", "已清除路径！");
        both("message.configurator.error.1",
                "You can't create a configuration without a path!",
                "你不能在没有路径的情况下创建配置！");
        both("message.configurator.error.2",
                "Desination block doesn't have an inventory!",
                "目标方块没有物品栏！");
        both("message.configurator.error.3",
                "This Block doesn't support configurations!",
                "该方块不支持配置！");
        both("message.configurator.error.4",
                "You're not allowed to interact with this block!",
                "你不能和这个方块互动！");
        both("tooltip.staff.mode.1", "Mode", "模式");
        both("tooltip.staff.mode.2", "Press %s to change mode", "按下 %s 以改变模式");
        both("tooltip.configurator.1",
                "Press %s to open the filter inventory",
                "按下 %s 以打开过滤面板");
        both("tooltip.configurator.2",
                "Press %s to clear the current path",
                "按下 %s 以清除当前的路径");
        both("tooltip.configurator.1.hint", "Right-click air", "右键空气");
        both("tooltip.configurator.2.hint", "Sneak + right-click air", "潜行+右键空气");
        both("tooltip.configurator.mode.0", "Set Path", "设定路径");
        both("tooltip.configurator.mode.1", "Apply Configuration", "应用配置");
        both("tooltip.configurator.mode.2", "Clear Configurations", "清除配置");
        both("tooltip.configurator.filter.0", "Filter by subtype", "根据子类型过滤");
        both("tooltip.configurator.filter.1", "Filter by NBT", "根据NBT过滤");
        both("key.abyssalcraft.category", "AbyssalCraft", "深渊国度");
        both("key.configurator_mode.desc", "Change Spirit Tablet mode", "改变灵魂石板的模式");
        both("key.configurator_filter.desc", "Open Spirit Tablet filter panel", "打开灵魂石板的过滤面板");
        both("key.configurator_path.desc", "Clear Spirit Tablet path", "清空灵魂石板的路径");
    }

    private static String englishDeity(com.shinoow.abyssalcraft.api.energy.DeityType deity) {
        return switch (deity) {
            case CTHULHU -> "Cthulhu";
            case HASTUR -> "Hastur";
            case JZAHAR -> "J'zahar";
            case AZATHOTH -> "Azathoth";
            case NYARLATHOTEP -> "Nyarlathotep";
            case YOGSOTHOTH -> "Yog-Sothoth";
            case SHUBNIGGURATH -> "Shub-Niggurath";
        };
    }

    private static String englishSuffix(com.shinoow.abyssalcraft.api.energy.AmplifierType amplifier) {
        if (amplifier == null) {
            return "";
        }
        return switch (amplifier) {
            case RANGE -> " (Range)";
            case DURATION -> " (Duration)";
            case POWER -> " (Power)";
        };
    }

    private static String chineseSuffix(com.shinoow.abyssalcraft.api.energy.AmplifierType amplifier) {
        if (amplifier == null) {
            return "";
        }
        return switch (amplifier) {
            case RANGE -> "（范围）";
            case DURATION -> "（连续）";
            case POWER -> "（能量）";
        };
    }

    private void research(String name, String english, String chineseName, String englishDesc, String chineseDesc) {
        both("ac.research." + name, english, chineseName);
        both("ac.research." + name + ".description", englishDesc, chineseDesc);
    }


    private void block(Supplier<? extends Block> block, String english, String chineseName) {
        addBlock(block, chinese ? chineseName : english);
    }

    /** 仪式名与描述：整表来自原作 lang 的 {@code ac.ritual.*}。 */
    private void ritualTranslations() {
        for (String[] entry : ACRitualLang.ENTRIES) {
            add(entry[0], chinese ? entry[2] : entry[1]);
        }
    }

    /** 恐惧木栅栏。 */
    private void dreadwoodFence() {
        block(com.shinoow.abyssalcraft.registry.ACBlocks.DREADWOOD_FENCE, "Dreadwood Fence", "\u6050\u60e7\u6728\u6805\u680f");
    }

    /** 暗地橡木门（深渊要塞木门）。 */
    private void darklandsOakDoor() {
        block(com.shinoow.abyssalcraft.registry.ACBlocks.DARKLANDS_OAK_DOOR, "Darklands Oak Door", "\u6697\u5730\u6a61\u6728\u95e8");
    }

    /** 直接按注册名写语言条目（第三批建材批量生成用）。 */
    private void addBlockByKey(String name, String en, String cn) {
        for (var entry : ACBlocks.BLOCKS.getEntries()) {
            if (entry.getId().getPath().equals(name)) {
                add(entry.value().getDescriptionId(), chinese ? cn : en);
                return;
            }
        }
    }
}

