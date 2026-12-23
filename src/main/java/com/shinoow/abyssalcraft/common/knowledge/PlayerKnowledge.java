package com.shinoow.abyssalcraft.common.knowledge;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.shinoow.abyssalcraft.api.knowledge.IResearchItem;
import com.shinoow.abyssalcraft.api.knowledge.KnowledgeType;
import com.shinoow.abyssalcraft.api.knowledge.UnlockCondition;
import com.shinoow.abyssalcraft.api.knowledge.UnlockType;
import com.shinoow.abyssalcraft.registry.ACDataAttachments;
import java.util.ArrayList;import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

/**
 * 玩家的死灵之书知识数据（原作 {@code INecroDataCapability} / {@code NecroDataCapability}）。
 * <p>
 * 数据结构与原作一致：按 {@link UnlockType} 分类的触发器集合、已完成的研究 id 列表、
 * 五个分支各自的知识点、知识等级、以及「全解锁」开关。
 * <p>
 * 1.21.1 用 {@code AttachmentType} 承载：Codec 负责存档，StreamCodec 负责自动同步到客户端，
 * 所以书本 GUI 不需要额外的网络包，直接读本地玩家的附件即可。
 */
public final class PlayerKnowledge {

    private final EnumMap<UnlockType, Set<String>> triggers = new EnumMap<>(UnlockType.class);
    private final Set<ResourceLocation> completed = new LinkedHashSet<>();
    private final EnumMap<KnowledgeType, Integer> points = new EnumMap<>(KnowledgeType.class);
    private int level;
    private boolean unlockedAll;

    public PlayerKnowledge() {
        for (UnlockType type : UnlockType.values()) {
            triggers.put(type, new LinkedHashSet<>());
        }
        for (KnowledgeType type : KnowledgeType.values()) {
            points.put(type, 0);
        }
    }

    // ---------------------------------------------------------------- 触发器

    /** 记录一条触发，返回是否为新记录（调用方据此决定要不要同步）。 */
    public boolean trigger(UnlockType type, String key) {
        if (type == UnlockType.ALWAYS || type == UnlockType.IMPOSSIBLE) {
            return false;
        }
        if (key == null || key.isEmpty()) {
            return false;
        }
        // 原作 triggerEntityUnlock 只在 name 含 ":" 时才记录
        if (type == UnlockType.ENTITY && !key.contains(":")) {
            return false;
        }
        return triggers.get(type).add(key);
    }

    public boolean hasTrigger(UnlockType type, String key) {
        return triggers.get(type).contains(key);
    }

    public Set<String> getTriggers(UnlockType type) {
        return Set.copyOf(triggers.get(type));
    }

    // ---------------------------------------------------------------- 解锁判定

    public boolean isUnlocked(UnlockCondition condition, Player player) {
        if (condition.type() == UnlockType.IMPOSSIBLE) {
            return false;
        }
        // 原作 NecroDataCapability#isUnlocked：`type == -1 || hasAllKnowledge && type != 11`，
        // 即「全解锁」不放过强制多实体条件（type 11 = MandatoryMultiEntityCondition）。
        // 本仓把 type 4 与 type 11 都收进 ENTITY 类型，用 all: 前缀区分，这里要单独排除。
        boolean mandatoryMultiEntity = condition.type() == UnlockType.ENTITY && condition.key().startsWith("all:");
        if (condition.type() == UnlockType.ALWAYS) {
            return true;
        }
        if (unlockedAll && !mandatoryMultiEntity) {
            return true;
        }
        if (condition.type() == UnlockType.NECRONOMICON) {
            // 原作 NecronomiconCondition 的 type 是 -1，判定入口直接 `type == -1 → true`，
            // 也就是说「书卷条件」只是占位，并不检查玩家手里有没有那本书。照抄。
            return true;
        }
        if (condition.type() == UnlockType.BIOME) {
            // 原作 MultiBiomeCondition：命中任一子群系即可（本仓 darklands 拆成 4 个）。
            for (String biomeId : condition.keys()) {
                if (hasTrigger(UnlockType.BIOME, biomeId)) {
                    return true;
                }
            }
            return false;
        }
        if (condition.type() == UnlockType.ENTITY) {
            return matchesEntity(condition.key(), player);
        }
        return hasTrigger(condition.type(), condition.key());
    }

    public boolean isUnlocked(IResearchItem research, Player player) {
        if (canUnlock(research, player)) {
            complete(research.getID());
            return true;
        }
        return false;
    }

    /** 纯查询版本（不写入完成记录），客户端渲染必须用这个。 */
    public boolean canUnlock(IResearchItem research, Player player) {
        if (research.getRequiredLevel() == -2) {
            return false;
        }
        if (research.getRequiredLevel() == -1 || unlockedAll || completed.contains(research.getID())) {
            return true;
        }
        for (UnlockCondition condition : research.getUnlockConditions()) {
            if (!isUnlocked(condition, player)) {
                return false;
            }
        }
        return true;
    }

    public void complete(ResourceLocation id) {
        completed.add(id);
    }

    public boolean hasCompleted(ResourceLocation id) {
        return completed.contains(id);
    }

    public Set<ResourceLocation> getCompleted() {
        return Set.copyOf(completed);
    }

    // ---------------------------------------------------------------- 等级 / 知识点

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = Math.max(0, level);
    }

    public int getPoints(KnowledgeType type) {
        return points.getOrDefault(type, 0);
    }

    public void setPoints(KnowledgeType type, int value) {
        points.put(type, Math.max(0, value));
    }

    public void addPoints(KnowledgeType type, int value) {
        setPoints(type, getPoints(type) + value);
    }

    public boolean hasUnlockedAll() {
        return unlockedAll;
    }

    public void unlockAll(boolean unlock) {
        this.unlockedAll = unlock;
    }

    /** 原作里消耗点数跳过条件的入口，先给出接口供仪式/研究台调用。 */
    public boolean trySpendPoints(KnowledgeType type, int cost) {
        if (getPoints(type) < cost) {
            return false;
        }
        setPoints(type, getPoints(type) - cost);
        return true;
    }

    // ---------------------------------------------------------------- 存档 / 同步

    /**
     * 实体条件的四种写法（与原作的处理器一一对应）：
     * <ul>
     *   <li>{@code all:a,b,c} → 全部击杀（原作 type 11）</li>
     *   <li>{@code any:a,b,c} → 任一击杀（原作 type 4）</li>
     *   <li>{@code iface:tag} → 已记录实体里任一类型满足谓词（原作 type 6）</li>
     *   <li>裸 id → 单实体（原作 type 1）</li>
     * </ul>
     */
    private boolean matchesEntity(String key, Player player) {
        if (key.startsWith("all:")) {
            for (String id : key.substring(4).split(",")) {
                if (!hasTrigger(UnlockType.ENTITY, id)) {
                    return false;
                }
            }
            return true;
        }
        if (key.startsWith("any:")) {
            for (String id : key.substring(4).split(",")) {
                if (hasTrigger(UnlockType.ENTITY, id)) {
                    return true;
                }
            }
            return false;
        }
        if (key.startsWith("iface:")) {
            String tag = key.substring(6);
            for (String id : triggers.get(UnlockType.ENTITY)) {
                if (matchesEntityClass(tag, id, player)) {
                    return true;
                }
            }
            return false;
        }
        return hasTrigger(UnlockType.ENTITY, key);
    }

    private static boolean matchesEntityClass(String tag, String entityId, Player player) {
        ResourceLocation id = ResourceLocation.tryParse(entityId);
        if (id == null) {
            return false;
        }
        net.minecraft.world.entity.EntityType<?> type =
                net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.get(id);
        if (type == null) {
            return false;
        }
        // EntityType#getBaseClass 在 mod 实体上拿不到真实子类（Builder 没声明），只能实例化再判
        net.minecraft.world.entity.Entity probe = type.create(player.level());
        if (probe == null) {
            return false;
        }
        return switch (tag) {
            case "dread" -> probe instanceof com.shinoow.abyssalcraft.api.entity.IDreadEntity;
            case "anti" -> probe instanceof com.shinoow.abyssalcraft.api.entity.IAntiEntity;
            case "evil_animal" -> probe instanceof com.shinoow.abyssalcraft.common.entity.demon.EntityEvilAnimal;
            case "demon_animal" -> probe instanceof com.shinoow.abyssalcraft.common.entity.demon.EntityDemonAnimal;
            case "shoggoth" -> probe instanceof com.shinoow.abyssalcraft.api.entity.IShoggothEntity;
            default -> false;
        };
    }

    private record Data(Map<UnlockType, List<String>> triggers,
                        List<ResourceLocation> completed,
                        Map<KnowledgeType, Integer> points,
                        int level,
                        boolean unlockedAll) {

        static final Codec<Data> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.unboundedMap(UnlockType.CODEC, Codec.STRING.listOf())
                        .optionalFieldOf("triggers", Map.<UnlockType, List<String>>of()).forGetter(Data::triggers),
                ResourceLocation.CODEC.listOf()
                        .optionalFieldOf("completed", List.<ResourceLocation>of()).forGetter(Data::completed),
                Codec.unboundedMap(KnowledgeType.CODEC, Codec.INT)
                        .optionalFieldOf("points", Map.<KnowledgeType, Integer>of()).forGetter(Data::points),
                Codec.INT.optionalFieldOf("level", 0).forGetter(Data::level),
                Codec.BOOL.optionalFieldOf("unlocked_all", false).forGetter(Data::unlockedAll)
        ).apply(instance, Data::new));
    }

    public static final Codec<PlayerKnowledge> CODEC = Data.CODEC.xmap(PlayerKnowledge::fromData, PlayerKnowledge::toData);

    public static final StreamCodec<RegistryFriendlyByteBuf, PlayerKnowledge> STREAM_CODEC = StreamCodec.of(
            (buf, value) -> buf.writeNbt((CompoundTag) CODEC.encodeStart(NbtOps.INSTANCE, value).getOrThrow()),
            buf -> {
                CompoundTag tag = buf.readNbt();
                return tag == null ? new PlayerKnowledge() : CODEC.parse(NbtOps.INSTANCE, tag).getOrThrow();
            });

    private static PlayerKnowledge fromData(Data data) {
        PlayerKnowledge knowledge = new PlayerKnowledge();
        data.triggers().forEach((type, keys) -> knowledge.triggers.get(type).addAll(keys));
        knowledge.completed.addAll(data.completed());
        data.points().forEach(knowledge.points::put);
        knowledge.level = data.level();
        knowledge.unlockedAll = data.unlockedAll();
        return knowledge;
    }

    private static Data toData(PlayerKnowledge knowledge) {
        Map<UnlockType, List<String>> triggerMap = new EnumMap<>(UnlockType.class);
        knowledge.triggers.forEach((type, keys) -> triggerMap.put(type, new ArrayList<>(keys)));
        Map<KnowledgeType, Integer> pointMap = new EnumMap<>(KnowledgeType.class);
        pointMap.putAll(knowledge.points);
        return new Data(triggerMap, new ArrayList<>(knowledge.completed), pointMap, knowledge.level, knowledge.unlockedAll);
    }

    /** 待同步标记（原作 {@code syncTimer} 的那套延迟发包）。 */
    private transient boolean pendingSync;
    private transient int syncTimer;
    private transient int lastSyncMillis;

    /**
     * 标记这份数据需要同步。
     *
     * <p>原作不是改一次发一次：{@code KnowledgeEventHandler} 每 tick 累加 {@code syncTimer}，
     * 到了配置 {@code knowledgeSyncDelay}（默认 60 tick）才真正发包给客户端。</p>
     */
    public void sync(Player player) {
        if (player instanceof net.minecraft.server.level.ServerPlayer) {
            this.pendingSync = true;
            this.syncTimer = 0;
        }
    }

    /** 每 tick 调用；攒够 {@code knowledgeSyncDelay} 才真的把数据推给客户端。 */
    public void tickSync(Player player) {
        if (!(player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) || !this.pendingSync) {
            return;
        }
        int delay = com.shinoow.abyssalcraft.config.ACConfig.knowledgeSyncDelay();
        if (this.syncTimer < delay) {
            this.syncTimer++;
            return;
        }
        this.pendingSync = false;
        this.syncTimer = 0;
        this.lastSyncMillis = (int) (System.currentTimeMillis() & 0x7FFFFFFF);
        serverPlayer.syncData(ACDataAttachments.KNOWLEDGE);
    }

    /** 上次同步时间（毫秒，原作 {@code lastSyncTime}）。 */
    public int getLastSyncMillis() {
        return lastSyncMillis;
    }

    public static PlayerKnowledge of(Player player) {
        return player.getData(ACDataAttachments.KNOWLEDGE);
    }
}
