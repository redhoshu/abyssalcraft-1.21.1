package com.shinoow.abyssalcraft.api.ritual;

import com.shinoow.abyssalcraft.api.knowledge.IResearchItem;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * 死灵之书仪式（原作 {@code NecronomiconRitual}）。
 * <p>
 * 数据部分与原作一致：书等级、限定维度、PE 消耗、八基座供品、祭品（摆在祭坛上的那件东西）、
 * 知识门槛；效果部分用 {@link RitualAction} 表达，避免为每条仪式写一个子类。
 * <p>
 * 匹配语义照抄原作 {@code RitualRegistry#areRitualsSame}：
 * <ul>
 *   <li>维度必须相同（未限定维度则任意）；</li>
 *   <li>手持书的等级 ≥ 仪式等级；</li>
 *   <li>供品无序比对、忽略空基座、数量必须严格相等；</li>
 *   <li>祭品按物品比对（可选按 NBT）；仪式不要求祭品时要求祭坛为空。</li>
 * </ul>
 */
public class NecronomiconRitual {

    /** 上界版死灵之书（原作 {@code ItemNecronomicon("necronomicon", 0)}）。 */
    public static final int BOOK_NECRONOMICON = 0;
    /** 荒原之海版（{@code necronomicon_abyssal_wasteland}）。 */
    public static final int BOOK_ABYSSAL_WASTELAND = 1;
    /** 恐惧之地版（{@code necronomicon_dreadlands}）。 */
    public static final int BOOK_DREADLANDS = 2;
    /** 奥穆索版（{@code necronomicon_omothol}）。 */
    public static final int BOOK_OMOTHOL = 3;
    /** 深渊法典（{@code abyssalnomicon}）。 */
    public static final int BOOK_ABYSSALNOMICON = 4;

    private final ResourceLocation id;
    private final String name;
    private final int bookType;
    private final ResourceLocation dimension;
    private final float requiredEnergy;
    private final List<Offering> offerings;
    private final List<String> sacrifices;
    private final boolean anySacrifice;
    private final boolean sacrificeNbtSensitive;
    @Nullable
    private final IResearchItem research;
    private final RitualAction action;
    /** 原作 {@code getRitualParticle}：仪式进行时基座上显示的粒子类型，默认 ITEM。 */
    private RitualParticle particle = RitualParticle.ITEM;
    /** 原作 {@code canCompleteRitual}：开坛前对「祭坛物品 + 基座供品」的额外条件（可为空）。 */
    @Nullable
    private java.util.function.BiPredicate<ItemStack, List<ItemStack>> precondition;

    /**
     * 原作 {@code canCompleteRitual} 里需要看世界的那一类条件（净化/治疫/清理/侵染四条环境仪式：
     * 祭坛附近必须是特定群系）。参数是仪式所在地与祭坛位置。
     */
    @Nullable
    private java.util.function.BiPredicate<net.minecraft.server.level.ServerLevel, net.minecraft.core.BlockPos> worldCondition;
    private java.util.function.Predicate<net.minecraft.server.level.ServerPlayer> playerCondition;

    /**
     * 活体祭品（本移植新增，原作只有摆在祭坛上的物品祭品）：实体 id → 需要几只。
     * 目前仅「自由的卷轴」使用：4 只鸡 + 4 只猪。
     */
    private java.util.Map<String, Integer> sacrificeMobs = java.util.Map.of();

    public RitualParticle getRitualParticle() {
        return this.particle;
    }

    public NecronomiconRitual setRitualParticle(RitualParticle particle) {
        this.particle = particle == null ? RitualParticle.ITEM : particle;
        return this;
    }

    public NecronomiconRitual(ResourceLocation id, int bookType, @Nullable ResourceLocation dimension,
                              float requiredEnergy, List<Offering> offerings, List<String> sacrifices,
                              boolean anySacrifice, boolean sacrificeNbtSensitive,
                              @Nullable IResearchItem research, RitualAction action) {
        this(id, "ac.ritual." + id.getPath(), bookType, dimension, requiredEnergy, offerings, sacrifices,
                anySacrifice, sacrificeNbtSensitive, research, action);
    }

    /**
     * 完整构造，允许单独给出翻译键（原作仪式名是 camelCase，而 1.21 的 {@link ResourceLocation}
     * 路径只允许小写，两者必须分开）。
     */
    public NecronomiconRitual(ResourceLocation id, String unlocalizedName, int bookType,
                              @Nullable ResourceLocation dimension, float requiredEnergy,
                              List<Offering> offerings, List<String> sacrifices, boolean anySacrifice,
                              boolean sacrificeNbtSensitive, @Nullable IResearchItem research, RitualAction action) {
        this.id = id;
        this.name = unlocalizedName;
        this.bookType = bookType;
        this.dimension = dimension;
        this.requiredEnergy = requiredEnergy;
        this.offerings = List.copyOf(offerings);
        this.sacrifices = List.copyOf(sacrifices);
        this.anySacrifice = anySacrifice;
        this.sacrificeNbtSensitive = sacrificeNbtSensitive;
        this.research = research;
        this.action = action;
    }

    public ResourceLocation getId() {
        return id;
    }

    public String getUnlocalizedName() {
        return name;
    }

    public int getBookType() {
        return bookType;
    }

    /** {@code null} 表示任何维度都能做。 */
    @Nullable
    public ResourceLocation getDimension() {
        return dimension;
    }

    public float getRequiredEnergy() {
        return requiredEnergy;
    }

    public List<Offering> getOfferings() {
        return offerings;
    }

    /** 祭坛上可接受的祭品 id；空列表表示「祭坛必须空着」。 */
    public List<String> getSacrifices() {
        return sacrifices;
    }

    /** 祭坛上必须放点东西，但放什么都行（原作群附魔仪式）。 */
    public boolean isAnySacrifice() {
        return anySacrifice;
    }

    public boolean isSacrificeNbtSensitive() {
        return sacrificeNbtSensitive;
    }

    @Nullable
    public IResearchItem getResearchItem() {
        return research;
    }

    public RitualAction getAction() {
        return action;
    }

    /**
     * 设置开坛前置条件（原作 {@code canCompleteRitual}）：参数是祭坛上的物品与八基座供品，
     * 返回 false 时祭坛会提示并拒绝启动，PE 不扣。
     */
    public NecronomiconRitual withPrecondition(
            java.util.function.BiPredicate<ItemStack, List<ItemStack>> precondition) {
        this.precondition = precondition;
        return this;
    }

    @Nullable
    public java.util.function.BiPredicate<ItemStack, List<ItemStack>> getPrecondition() {
        return precondition;
    }

    /** 设置「要看世界」的前置条件（群系之类），false 时祭坛拒绝启动、PE 不扣。 */
    public NecronomiconRitual withWorldCondition(
            java.util.function.BiPredicate<net.minecraft.server.level.ServerLevel, net.minecraft.core.BlockPos> condition) {
        this.worldCondition = condition;
        return this;
    }

    @Nullable
    public java.util.function.BiPredicate<net.minecraft.server.level.ServerLevel, net.minecraft.core.BlockPos>
            getWorldCondition() {
        return worldCondition;
    }

    /**
     * 设置「要看玩家」的前置条件（原作 {@code canCompleteRitual} 里带 {@code EntityPlayer} 的那些，
     * 例如房屋仪式要求玩家处于珊瑚ium 瘟疫状态）。false 时祭坛拒绝启动，PE 与供品都不扣。
     */
    public NecronomiconRitual withPlayerCondition(
            java.util.function.Predicate<net.minecraft.server.level.ServerPlayer> condition) {
        this.playerCondition = condition;
        return this;
    }

    @Nullable
    public java.util.function.Predicate<net.minecraft.server.level.ServerPlayer> getPlayerCondition() {
        return playerCondition;
    }

    /**
     * 声明活体祭品（本移植新增）：开坛时会在祭坛周围 8 格内检查并当场献祭掉这些生物。
     * 不足时仪式不会启动，PE 与供品都不扣。
     */
    public NecronomiconRitual withSacrificeMobs(java.util.Map<String, Integer> mobs) {
        this.sacrificeMobs = java.util.Map.copyOf(mobs);
        return this;
    }

    /** 活体祭品清单：实体 id → 数量；空表示不需要活体献祭。 */
    public java.util.Map<String, Integer> getSacrificeMobs() {
        return sacrificeMobs;
    }

    public boolean canPerformIn(ResourceLocation currentDimension) {
        return dimension == null || dimension.equals(currentDimension);
    }

    /** 书等级够不够（高等级书可以代做低等级仪式，和原作一致）。 */
    public boolean acceptsBook(int heldBookType) {
        return heldBookType >= bookType;
    }

    /** 完整匹配：维度 + 书等级 + 八基座供品 + 祭坛祭品。 */
    public boolean matches(ResourceLocation currentDimension, int heldBookType,
                           List<ItemStack> pedestals, ItemStack sacrifice) {
        return matchesInternal(currentDimension, heldBookType, pedestals, sacrifice, false);
    }

    /**
     * 忽略祭品再匹配一次，用于「只差祭品」的提示（原作 {@code message.ritual.missingsacrifice}）。
     * 只有该仪式确实需要祭品、且维度/书等级/八基座供品都匹配时才成立。
     */
    public boolean matchesIgnoringSacrifice(ResourceLocation currentDimension, int heldBookType,
                                            List<ItemStack> pedestals) {
        if (!needsSacrifice()) {
            return false;
        }
        return matchesInternal(currentDimension, heldBookType, pedestals, ItemStack.EMPTY, true);
    }

    /** 该仪式是否要求在祭坛上摆祭品。 */
    public boolean needsSacrifice() {
        return anySacrifice || !sacrifices.isEmpty();
    }

    private boolean matchesInternal(ResourceLocation currentDimension, int heldBookType,
                                    List<ItemStack> pedestals, ItemStack sacrifice, boolean ignoreSacrifice) {
        if (!acceptsBook(heldBookType) || !canPerformIn(currentDimension)) {
            return false;
        }
        List<ItemStack> present = new ArrayList<>();
        for (ItemStack stack : pedestals) {
            if (!stack.isEmpty()) {
                present.add(stack);
            }
        }
        for (Offering offering : offerings) {
            if (offering.isEmpty()) {
                continue;
            }
            for (int n = 0; n < Math.max(1, offering.count()); n++) {
                boolean found = false;
                for (ItemStack stack : present) {
                    if (offering.matches(stack)) {
                        present.remove(stack);
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    return false;
                }
            }
        }
        // 供品必须「不多不少」：多余的东西留在基座上就不成立。
        return present.isEmpty() && (ignoreSacrifice || matchesSacrifice(sacrifice));
    }

    private boolean matchesSacrifice(ItemStack sacrifice) {
        if (anySacrifice) {
            return !sacrifice.isEmpty();
        }
        if (sacrifices.isEmpty()) {
            return sacrifice.isEmpty();
        }
        if (sacrifice.isEmpty()) {
            return false;
        }
        String key = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(sacrifice.getItem()).toString();
        return sacrifices.contains(key);
    }
}
