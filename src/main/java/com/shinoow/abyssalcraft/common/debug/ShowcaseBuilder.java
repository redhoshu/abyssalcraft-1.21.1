package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.item.ItemACArmor;
import com.shinoow.abyssalcraft.common.item.ItemScroll;
import com.shinoow.abyssalcraft.common.item.ItemStaffOfRending;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACEntities;
import com.shinoow.abyssalcraft.registry.ACItems;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 展示馆生成器：{@code -Dabyssalcraft.showcase=true} 启动专用服务器时，
 * 在全新超平坦世界里盖一座「物品长廊 + 实体广场」，摆好后自动存盘关服。
 * <p>
 * 产物是 {@code run/<level-name>} 目录，可直接丢进 {@code saves/} 当存档用。
 * 生物一律 {@code setNoAi(true)} + {@code Silent} + {@code Invulnerable} + {@code PersistenceRequired}，
 * 只当展品，不会乱跑、不会烧起来、也不会被刷掉。
 * <p>
 * 只在专用服务器侧跑，客户端不受影响。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.DEDICATED_SERVER)
public final class ShowcaseBuilder {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.showcase");

    private static boolean built;

    /** 摆放时留下的实体引用，存盘前逐个检查是被卸载到区块（正常）还是真被移除（异常）。 */
    private static final Map<String, Entity> PLACED = new LinkedHashMap<>();

    /** 每块展板宽度（列数）。 */
    private static final int COLS = 20;
    /** 每块展板高度（行数）。 */
    private static final int ROWS = 4;
    /** 相邻两块展板之间的间距（含走道）。 */
    private static final int BOARD_PITCH = 10;
    /** 第一块展板所在 z。 */
    private static final int FIRST_Z = 4;

    private ShowcaseBuilder() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED) {
            return;
        }
        MinecraftServer server = event.getServer();
        ServerLevel level = server.overworld();
        prepareRules(server, level);
        BlockPos spawn = new BlockPos(0, floorY(level) + 1, -4);
        level.setDefaultSpawnPos(spawn, 0.0F);
        server.setDefaultGameType(GameType.CREATIVE);

        // 先把展馆范围整片 forceload：没有玩家时区块不会进入 entity ticking 状态，
        // 新加的实体会停在「待插入」队列里，存盘时被静默丢掉（实测会丢 7 种）。
        for (int cx = -1; cx <= 7; cx++) {
            for (int cz = -1; cz <= 3; cz++) {
                level.setChunkForced(cx, cz, true);
            }
        }

        int placedItems = buildItemHall(level);
        int placedEntities = buildEntityPlaza(level);
        buildEntrance(level, placedItems, placedEntities);

        AbyssalCraft.LOGGER.info("[SHOWCASE] 物品 {} 件 / 实体 {} 种 已摆放，等待 4 秒让实体稳定后再存盘", placedItems, placedEntities);
        built = true;
    }

    /** 建馆后等 80 tick，把「摆完就立刻存盘」时还没落地的实体统计清楚，再存盘关服。 */
    @SubscribeEvent
    public static void onTick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) {
        if (!ENABLED || !built) {
            return;
        }
        MinecraftServer server = event.getServer();
        if (server.getTickCount() < 80) {
            return;
        }
        built = false;
        ServerLevel level = server.overworld();

        // 存盘前盘点：按类型统计还在场上的活体，找出「加了但没留下」的
        java.util.Set<String> alive = new java.util.HashSet<>();
        for (Entity e : level.getEntitiesOfClass(LivingEntity.class,
                new net.minecraft.world.phys.AABB(-64, -64, -64, 400, 300, 400))) {
            if (!(e instanceof net.minecraft.world.entity.decoration.ArmorStand)) {
                alive.add(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE
                        .getKey(e.getType()).toString());
            }
        }
        StringBuilder missing = new StringBuilder();
        for (var holder : ACEntities.ENTITIES.getEntries()) {
            Entity probe = holder.get().create(level);
            boolean living = probe instanceof LivingEntity;
            if (probe != null) {
                probe.discard();
            }
            if (living) {
                String key = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE
                        .getKey(holder.get()).toString();
                if (!alive.contains(key)) {
                    missing.append(key).append(' ');
                }
            }
        }
        AbyssalCraft.LOGGER.info("[SHOWCASE] 存盘前在场活体种类={} 未留下={}",
                alive.size(), missing.length() == 0 ? "无" : missing.toString());

        // 存盘前再清一次原版生物（世界生成阶段可能在广场外圈刷出牛羊鸡）
        purgeVanillaMobs(level, floorY(level) + 1, 44, -8);

        StringBuilder lost = new StringBuilder();
        for (var entry : PLACED.entrySet()) {
            Entity ent = entry.getValue();
            if (ent.isRemoved() && ent.getRemovalReason() != Entity.RemovalReason.UNLOADED_TO_CHUNK) {
                lost.append(entry.getKey()).append('=').append(ent.getRemovalReason()).append(' ');
            }
        }
        AbyssalCraft.LOGGER.info("[SHOWCASE] 真被移除的{}", lost.length() == 0 ? "无" : "有：" + lost);

        server.saveEverything(true, true, true);
        AbyssalCraft.LOGGER.info("[SHOWCASE] 存盘完成，关闭服务器");
        server.halt(false);
    }

    private static int floorY(ServerLevel level) {
        // 超平坦预设是 bedrock(1) + dirt(2) + grass_block(1)，地面方块顶面在 y=-61
        return level.getMinBuildHeight() + 3;
    }

    private static void prepareRules(MinecraftServer server, ServerLevel level) {
        GameRules rules = server.getGameRules();
        rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, server);
        rules.getRule(GameRules.RULE_DAYLIGHT).set(false, server);
        rules.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, server);
        rules.getRule(GameRules.RULE_DOFIRETICK).set(false, server);
        rules.getRule(GameRules.RULE_RANDOMTICKING).set(0, server);
        rules.getRule(GameRules.RULE_MOBGRIEFING).set(false, server);
        rules.getRule(GameRules.RULE_KEEPINVENTORY).set(true, server);
        rules.getRule(GameRules.RULE_DOENTITYDROPS).set(false, server);
        level.setDayTime(6000L);
        level.setWeatherParameters(6000, 0, false, false);
    }

    // ---------------------------------------------------------------- 物品长廊

    private static int buildItemHall(ServerLevel level) {
        int baseY = floorY(level) + 1;
        Map<String, List<Item>> groups = groupItems();
        int boardIndex = 0;
        int total = 0;

        for (Map.Entry<String, List<Item>> group : groups.entrySet()) {
            List<Item> items = group.getValue();
            if (items.isEmpty()) {
                continue;
            }
            int perBoard = COLS * ROWS;
            int boards = (items.size() + perBoard - 1) / perBoard;
            for (int b = 0; b < boards; b++) {
                int z = FIRST_Z + boardIndex * BOARD_PITCH;
                buildBoard(level, baseY, z);
                List<Item> slice = items.subList(b * perBoard, Math.min(items.size(), (b + 1) * perBoard));
                fillBoard(level, baseY, z, slice);
                String title = boards == 1
                        ? group.getKey()
                        : group.getKey() + "  " + (b + 1) + "/" + boards;
                title(level, new BlockPos(0, baseY + ROWS + 1, z + 1), title, 2.4F);
                sign(level, new BlockPos(-(COLS / 2) - 1, baseY, z + 2), group.getKey(),
                        slice.size() + " 件 · 第 " + (b + 1) + "/" + boards + " 板");
                total += slice.size();
                boardIndex++;
            }
        }
        return total;
    }

    /** 一块 20×4 的展板：背后是暗石砖墙，正面挂物品框。 */
    private static void buildBoard(ServerLevel level, int baseY, int z) {
        int half = COLS / 2;
        for (int x = -half; x < half; x++) {
            for (int y = 0; y < ROWS; y++) {
                level.setBlockAndUpdate(new BlockPos(x, baseY + y, z), ACBlocks.DARKSTONE_BRICK.get().defaultBlockState());
            }
            // 底座一行，视觉上把展板托住
            level.setBlockAndUpdate(new BlockPos(x, baseY - 1, z), ACBlocks.CHISELED_DARKSTONE_BRICK.get().defaultBlockState());
        }
        // 走道铺地：从墙前一直铺到下一块展板之前
        for (int x = -half - 1; x <= half; x++) {
            for (int dz = 1; dz <= BOARD_PITCH - 1; dz++) {
                BlockPos floor = new BlockPos(x, baseY - 1, z + dz);
                if (level.getBlockState(floor).isAir() || !level.getBlockState(floor).isSolid()) {
                    level.setBlockAndUpdate(floor, Blocks.POLISHED_DEEPSLATE.defaultBlockState());
                }
            }
        }
        // 两侧立柱 + 顶部灯带，纯装饰
        for (int y = 0; y < ROWS; y++) {
            level.setBlockAndUpdate(new BlockPos(-half - 1, baseY + y, z),
                    ACBlocks.GLOWING_DARKSTONE_BRICKS.get().defaultBlockState());
            level.setBlockAndUpdate(new BlockPos(half, baseY + y, z),
                    ACBlocks.GLOWING_DARKSTONE_BRICKS.get().defaultBlockState());
        }
    }

    private static void fillBoard(ServerLevel level, int baseY, int z, List<Item> items) {
        int half = COLS / 2;
        for (int i = 0; i < items.size(); i++) {
            int col = i % COLS;
            int row = i / COLS;
            int x = -half + col;
            // 物品框挂在墙的南面：占据墙前一格，朝向 SOUTH
            BlockPos air = new BlockPos(x, baseY + row, z + 1);
            ItemFrame frame = new ItemFrame(level, air, Direction.SOUTH);
            frame.setItem(new ItemStack(items.get(i)));
            frame.setPos(air.getX() + 0.5D, air.getY() + 0.5D, air.getZ() + 0.5D);
            level.addFreshEntity(frame);
        }
    }

    /** 按类型分组，顺序固定，方便按展板找东西。 */
    private static Map<String, List<Item>> groupItems() {
        Map<String, List<Item>> groups = new LinkedHashMap<>();
        groups.put("武器 Weapons", new ArrayList<>());
        groups.put("工具 Tools", new ArrayList<>());
        groups.put("护甲 Armor", new ArrayList<>());
        groups.put("法杖与法器 Staffs", new ArrayList<>());
        groups.put("卷轴 Scrolls", new ArrayList<>());
        groups.put("生成蛋 Spawn Eggs", new ArrayList<>());
        groups.put("方块 Blocks", new ArrayList<>());
        groups.put("材料与杂项 Misc", new ArrayList<>());

        List<Item> all = new ArrayList<>();
        for (var holder : ACItems.ITEMS.getEntries()) {
            Item item = holder.get();
            if (item != null) {
                all.add(item);
            }
        }
        all.sort(Comparator.comparing(item ->
                net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item).getPath()));

        for (Item item : all) {
            String key;
            if (item instanceof SwordItem) {
                key = "武器 Weapons";
            } else if (item instanceof PickaxeItem || item instanceof AxeItem || item instanceof ShovelItem
                    || item instanceof HoeItem || item instanceof DiggerItem) {
                key = "工具 Tools";
            } else if (item instanceof ItemACArmor || item instanceof ArmorItem) {
                key = "护甲 Armor";
            } else if (item instanceof ItemStaffOfRending) {
                key = "法杖与法器 Staffs";
            } else if (item instanceof ItemScroll) {
                key = "卷轴 Scrolls";
            } else if (item instanceof SpawnEggItem) {
                key = "生成蛋 Spawn Eggs";
            } else if (item instanceof BlockItem) {
                key = "方块 Blocks";
            } else {
                key = "材料与杂项 Misc";
            }
            groups.get(key).add(item);
        }
        return groups;
    }

    // ---------------------------------------------------------------- 实体广场

    private static int buildEntityPlaza(ServerLevel level) {
        int baseY = floorY(level) + 1;
        List<EntityType<?>> types = new ArrayList<>();
        for (var holder : ACEntities.ENTITIES.getEntries()) {
            EntityType<?> type = holder.get();
            if (type == null) {
                continue;
            }
            Entity probe = type.create(level);
            if (probe instanceof LivingEntity) {
                types.add(type);
            }
            if (probe != null) {
                probe.discard();
            }
        }
        types.sort(Comparator.comparing(type ->
                net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath()));

        int cols = 8;
        int spacing = 8;
        int originX = 44;
        int originZ = -8;

        // 先把广场范围内残留的原版生物清掉：超平坦世界仍可能在世界生成时刷出牛羊鸡，
        // 它们会跟「反物质」对应体湮灭，把展品炸掉。
        purgeVanillaMobs(level, baseY, originX, originZ);

        for (int i = 0; i < types.size(); i++) {
            int col = i % cols;
            int row = i / cols;
            int x = originX + col * spacing;
            int z = originZ + row * spacing;

            EntityType<?> type = types.get(i);
            // Jzahar 每 40 tick 驱逐 64 格内其它 Boss（原作行为，1:1 保留），
            // 所以给它单独一个远离其它展位的展台，否则会把查加罗斯/萨库斯/龙 Boss 直接清掉。
            boolean jzahar = type == ACEntities.JZAHAR.get();
            if (jzahar) {
                x = originX;
                z = originZ + 16 * spacing;
            }

            // 展台：一格暗石砖 + 周围一圈发光砖
            level.setBlockAndUpdate(new BlockPos(x, baseY - 1, z), ACBlocks.GLOWING_DARKSTONE_BRICKS.get().defaultBlockState());
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dz == 0) {
                        continue;
                    }
                    level.setBlockAndUpdate(new BlockPos(x + dx, baseY - 1, z + dz),
                            ACBlocks.DARKSTONE_BRICK.get().defaultBlockState());
                }
            }

            Entity entity = type.create(level);
            if (entity == null) {
                continue;
            }
            entity.moveTo(x + 0.5D, baseY, z + 0.5D, 0.0F, 0.0F);
            entity.setYRot(0.0F);
            entity.setYHeadRot(0.0F);
            entity.setSilent(true);
            entity.setInvulnerable(true);
            entity.setCustomName(Component.literal(
                    net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath())
                    .withStyle(ChatFormatting.AQUA));
            entity.setCustomNameVisible(true);
            if (entity instanceof Mob mob) {
                mob.setNoAi(true);
                mob.setPersistenceRequired();
                mob.setCanPickUpLoot(false);
            }
            boolean added = level.addFreshEntity(entity);
            PLACED.put(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(type).toString(), entity);
            if (!added || entity.isRemoved()) {
                AbyssalCraft.LOGGER.warn("[SHOWCASE] 添加失败/立即移除 {} added={} removed={} reason={}",
                        net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(type),
                        added, entity.isRemoved(), entity.getRemovalReason());
            }
        }
        title(level, new BlockPos(originX + 3 * spacing, baseY + 6, originZ - 4), "实体图鉴 Creatures", 4.0F);
        title(level, new BlockPos(originX, baseY + 6, originZ + 16 * spacing),
                "查扎哈尔 Jzahar（独占展位：会驱逐 64 格内其它 Boss）", 2.4F);
        return types.size();
    }

    /** 清掉广场范围内的原版生物，避免它们跟反物质/敌对展品互相打死。 */
    private static void purgeVanillaMobs(ServerLevel level, int baseY, int originX, int originZ) {
        int removed = 0;
        for (Entity entity : level.getEntitiesOfClass(LivingEntity.class,
                new net.minecraft.world.phys.AABB(originX - 24, baseY - 8, originZ - 24,
                        originX + 8 * 8 + 24, baseY + 24, originZ + 20 * 8 + 24))) {
            if (entity instanceof net.minecraft.world.entity.decoration.ArmorStand) {
                continue;
            }
            var id = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
            if (!"abyssalcraft".equals(id.getNamespace())) {
                entity.discard();
                removed++;
            }
        }
        if (removed > 0) {
            AbyssalCraft.LOGGER.info("[SHOWCASE] 清理原版生物 {} 只", removed);
        }
    }

    // ---------------------------------------------------------------- 入口

    private static void buildEntrance(ServerLevel level, int items, int entities) {
        int baseY = floorY(level) + 1;
        // 入口广场：石砖地面 + 一圈发光砖
        for (int x = -12; x <= 12; x++) {
            for (int z = -10; z <= 2; z++) {
                level.setBlockAndUpdate(new BlockPos(x, baseY - 1, z), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
            }
        }
        for (int x = -12; x <= 12; x++) {
            level.setBlockAndUpdate(new BlockPos(x, baseY - 1, -11), ACBlocks.GLOWING_DARKSTONE_BRICKS.get().defaultBlockState());
        }
        title(level, new BlockPos(0, baseY + 5, -10),
                "深渊国度 1.21.1 展示馆  ·  AbyssalCraft Showcase", 3.2F);
        title(level, new BlockPos(0, baseY + 3, -10),
                "物品 " + items + " 件（沿展板向南走）  ·  生物 " + entities + " 种（东侧广场）", 2.2F);
        title(level, new BlockPos(0, baseY + 1, -10),
                "所有生物的 AI 已关闭，仅作展示；创造模式，可随意飞", 1.8F);
    }

    /**
     * 悬浮标题：隐形、无重力的盔甲架 + 可见名牌。
     * <p>
     * 用盔甲架而不是 {@code TextDisplay}，是因为 1.21.1 的 TextDisplay 没有公开的 setText，
     * 只能从 NBT 反序列化，容易在版本细节上踩坑；盔甲架名牌是纯 API，稳定可预期。
     */
    private static void title(ServerLevel level, BlockPos pos, String text, float ignoredScale) {
        net.minecraft.world.entity.decoration.ArmorStand stand =
                new net.minecraft.world.entity.decoration.ArmorStand(level, pos.getX() + 0.5D,
                        pos.getY() + 0.5D, pos.getZ() + 0.5D);
        stand.setInvisible(true);
        stand.setNoGravity(true);
        stand.setSilent(true);
        stand.setInvulnerable(true);
        stand.setCustomName(Component.literal(text).withStyle(ChatFormatting.WHITE));
        stand.setCustomNameVisible(true);
        level.addFreshEntity(stand);
    }

    /** 展板下的立牌：写着分类名与件数。 */
    private static void sign(ServerLevel level, BlockPos pos, String line1, String line2) {
        level.setBlockAndUpdate(pos, Blocks.OAK_SIGN.defaultBlockState());
        if (level.getBlockEntity(pos) instanceof net.minecraft.world.level.block.entity.SignBlockEntity be) {
            be.setText(new net.minecraft.world.level.block.entity.SignText()
                    .setMessage(0, Component.literal(line1))
                    .setMessage(1, Component.literal(line2)), true);
            be.setChanged();
        }
    }
}
