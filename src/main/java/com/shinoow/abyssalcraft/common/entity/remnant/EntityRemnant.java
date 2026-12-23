package com.shinoow.abyssalcraft.common.entity.remnant;

import com.shinoow.abyssalcraft.api.entity.IOmotholEntity;
import com.shinoow.abyssalcraft.common.entity.base.EntityACMonster;
import com.shinoow.abyssalcraft.common.util.BossDialog;
import com.shinoow.abyssalcraft.common.util.NecronomiconHelper;
import com.shinoow.abyssalcraft.registry.ACItems;
import com.shinoow.abyssalcraft.registry.ACSounds;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.neoforged.neoforge.common.IShearable;

/**
 * 残骸（原作 {@code remnant}）：0.6×1.95、50 血、10 攻、移速 0.3。
 * <p>
 * 数据、AI、交易、剪毛全部对齐 1.12.2 的 {@code EntityRemnant}：
 * <ul>
 *   <li>职业只有 0–6 七种（{@code rand.nextInt(7)}），7 种职业各有一套交易表，铁匠（3）按原作
 *       的 switch 贯穿额外继承屠夫（4）的表；</li>
 *   <li>第一次打开交易界面时，从洗完牌的候选表里<b>只取 1 条</b>（原作 {@code addDefaultEquipmentAndRecipies(1)}），
 *       之后每轮补货再往里加 1 条；</li>
 *   <li>谈成最后一条交易后 40 tick 补货，补货时给断货的非石板碎片交易加库存、给残骸挂 200 tick 再生；</li>
 *   <li>发怒是 600 tick 的计时器，打它 10% 概率喊人；</li>
 *   <li>能用剪刀剪（1–3 个邪术鳞，剪刀磨 5 点耐久，只能剪一次）。</li>
 * </ul>
 */
public class EntityRemnant extends EntityACMonster implements IOmotholEntity,
        net.minecraft.world.item.trading.Merchant, IShearable {

    private static final EntityDataAccessor<Integer> DATA_PROFESSION =
            SynchedEntityData.defineId(EntityRemnant.class, EntityDataSerializers.INT);

    /** 发怒剩余 tick（原作 {@code timer}，发怒时置 600）。 */
    private int angerTimer;
    @Nullable
    private LivingEntity enemy;

    /** 收进来的扎哈尔代币（原作 {@code wealth} / NBT {@code Money}）。 */
    private int wealth;
    /** 是否已经被剪过毛（原作 {@code sheared}）。 */
    private boolean sheared;

    /** 补货倒计时（原作 {@code timeUntilReset}）。 */
    private int timeUntilReset;
    /** 是否需要在倒计时结束时重新铺交易表（原作 {@code needsInitilization}）。 */
    private boolean needsInitilization;

    /** 当前正在和谁交易（原作 {@code tradingPlayer}）。 */
    @Nullable
    private Player tradingPlayer;
    /** 交易表（原作 {@code tradingList}）：第一次打开时只铺 1 条，之后每轮补货加 1 条。 */
    @Nullable
    private MerchantOffers offers;
    /** 原作 {@code field_82191_bN}：交易表越大，稀有交易概率越被压。 */
    private float probabilityBias;

    public EntityRemnant(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 20;
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 0.35D, false));
        this.goalSelector.addGoal(4, new OpenDoorGoal(this, true));
        this.goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, 0.35D));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.35D));
        this.goalSelector.addGoal(8, new com.shinoow.abyssalcraft.common.entity.goal.WorshipGoal(this));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return baseAttributes()
                .add(Attributes.MAX_HEALTH, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 100D : 50.0D)
                .add(Attributes.ATTACK_DAMAGE, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 20D : 10.0D)
                // 原作没写移速，落回 0.7
                .add(Attributes.MOVEMENT_SPEED, 0.7D)
                .add(Attributes.FOLLOW_RANGE, 64.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.2D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_PROFESSION, 0);
    }

    public int getProfession() {
        return this.entityData.get(DATA_PROFESSION);
    }

    public void setProfession(int profession) {
        this.entityData.set(DATA_PROFESSION, profession);
    }

    /**
     * 残骸商人的战利品表按职业选（原作 {@code EntityRemnant#getLootTable}）：
     * 0 无业 → {@code remnant}，1 图书管理员，2 祭司，3 铁匠，4 屠夫，5 银行家，6 大师铁匠，其余 → {@code remnant}。
     */
    @Override
    protected net.minecraft.resources.ResourceKey<net.minecraft.world.level.storage.loot.LootTable> getDefaultLootTable() {
        String name = switch (this.getProfession()) {
            case 1 -> "remnant_librarian";
            case 2 -> "remnant_priest";
            case 3 -> "remnant_blacksmith";
            case 4 -> "remnant_butcher";
            case 5 -> "remnant_banker";
            case 6 -> "remnant_master_blacksmith";
            default -> "remnant";
        };
        return net.minecraft.resources.ResourceKey.create(
                net.minecraft.core.registries.Registries.LOOT_TABLE,
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                        com.shinoow.abyssalcraft.AbyssalCraft.MOD_ID, "entities/" + name));
    }

    // ------------------------------------------------------------------ 发怒

    /** 原作 {@code isAngry()}：发怒就是「计时器还大于 0」。 */
    public boolean isAngry() {
        return this.angerTimer > 0;
    }

    /** 原作 {@code setAngry()}：600 tick。 */
    public void setAngry() {
        this.angerTimer = 600;
    }

    /** 原作给普通残骸用的单参版本：只在情绪层面发怒并连锁。 */
    public void enrage(boolean call) {
        this.enrage(call, this.getTarget());
    }

    /**
     * 原作 {@code enrage(boolean, EntityLivingBase)}：
     * 先锁目标，再选 {@code call} 时把 16 格内同伴一起拉下水（音量大到 3.0），最后进入发怒状态。
     */
    public void enrage(boolean call, @Nullable LivingEntity foe) {
        if (foe != null && foe.isAlive() && foe != this) {
            this.enemy = foe;
            this.setTarget(foe);
        }
        if (call) {
            for (EntityRemnant other : this.level().getEntitiesOfClass(EntityRemnant.class,
                    this.getBoundingBox().inflate(16.0D))) {
                if (other != this) {
                    other.enrage(false, this.getTarget());
                }
            }
            if (!this.level().isClientSide) {
                this.playSound(ACSounds.REMNANT_SCREAM.get(), 3.0F, 1.0F);
            }
        }
        this.setAngry();
    }

    /**
     * 原作 {@code attackEntityFrom} 的发怒链条：换目标 → 连锁发怒；没发怒就先发怒，
     * 已经发怒的每次挨打有 10% 概率喊人。
     */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.getEntity() instanceof LivingEntity attacker && !(attacker instanceof EntityRemnant)) {
            if (this.getTarget() != attacker) {
                this.setTarget(attacker);
                this.enrage(true, attacker);
            }
            if (!this.isAngry()) {
                this.enrage(true);
            } else {
                this.enrage(this.getRandom().nextInt(10) == 0);
            }
        }
        return super.hurt(source, amount);
    }

    /** 原作 {@code attackEntityAsMob}：挥双手。 */
    @Override
    public boolean doHurtTarget(Entity target) {
        this.swing(InteractionHand.MAIN_HAND);
        this.swing(InteractionHand.OFF_HAND);
        return super.doHurtTarget(target);
    }

    /** 原作 {@code isPotionApplicable}：免疫中毒。 */
    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        if (effect.getEffect().is(MobEffects.POISON)) {
            return false;
        }
        return super.canBeAffected(effect);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }
        // 原作 onLivingUpdate：发怒计时器递减，归零就脱战
        if (this.isAngry()) {
            this.angerTimer--;
            if (this.angerTimer <= 0) {
                this.angerTimer = 0;
                this.setTarget(null);
            }
        }
        if (this.isAngry() && this.getTarget() == null && this.enemy != null && this.enemy.isAlive()
                && this.distanceToSqr(this.enemy) < 256.0D) {
            this.setTarget(this.enemy);
        }
        // 原作 updateAITasks 的补货分支
        if (this.getTradingPlayer() == null && this.timeUntilReset > 0) {
            if (--this.timeUntilReset <= 0) {
                if (this.needsInitilization) {
                    if (this.offers != null && this.offers.size() > 1) {
                        for (int i = 0; i < this.offers.size(); i++) {
                            MerchantOffer offer = this.offers.get(i);
                            if (offer.isOutOfStock()
                                    && !offer.getResult().is(ACItems.SPIRIT_TABLET_SHARD.get())) {
                                int bonus = this.getRandom().nextInt(6) + this.getRandom().nextInt(6) + 2;
                                this.offers.set(i, growMaxUses(offer, bonus));
                            }
                        }
                    }
                    this.addDefaultEquipmentAndRecipies(1);
                    this.needsInitilization = false;
                }
                this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 0));
            }
        }
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false; // 原作 canDespawn() = false
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType reason, @Nullable SpawnGroupData data) {
        data = super.finalizeSpawn(level, difficulty, reason, data);
        this.setProfession(this.getRandom().nextInt(7)); // 原作 applyRandomTrade: rand.nextInt(7)
        return data;
    }

    // ------------------------------------------------------------------ 音效

    /** 祭司（职业 2）念诵，其余职业静默。 */
    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return this.getProfession() == 2 && this.getRandom().nextBoolean() ? ACSounds.REMNANT_CHANT.get() : null;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ACSounds.SHADOW_DEATH.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        this.playSound(SoundEvents.SPIDER_STEP, 0.15F, 1.0F);
    }

    // ------------------------------------------------------------------ 存档

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Profession", this.getProfession());
        tag.putInt("Money", this.wealth);
        tag.putInt("AngerTimer", this.angerTimer);
        tag.putBoolean("Sheared", this.sheared);
        if (this.offers != null) {
            MerchantOffers.CODEC.encodeStart(NbtOps.INSTANCE, this.offers)
                    .result().ifPresent(t -> tag.put("Offers", t));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setProfession(tag.getInt("Profession"));
        this.wealth = tag.getInt("Money");
        this.angerTimer = tag.getInt("AngerTimer");
        this.sheared = tag.getBoolean("Sheared");
        if (tag.contains("Offers")) {
            MerchantOffers.CODEC.parse(NbtOps.INSTANCE, tag.get("Offers")).result().ifPresent(loaded -> {
                loaded.removeIf(offer -> offer.getResult().isEmpty());
                this.offers = loaded;
            });
        }
    }

    // ---------------------------------------------------------------- 剪毛

    /** 原作 {@code isShearable}：没被剪过就能剪。 */
    @Override
    public boolean isShearable(Player player, ItemStack stack, Level level, BlockPos pos) {
        return this.isAlive() && !this.sheared;
    }

    /**
     * 原作 {@code onSheared}：1–3 个邪术鳞，播羊剪毛 + 物品损坏两声，剪刀磨 5 点耐久，之后再也剪不了。
     * <p>1.21 里 {@code ShearsItem} 自己会磨 1 点，这里补 4 点凑满原作的 5 点。
     */
    @Override
    public List<ItemStack> onSheared(Player player, ItemStack stack, Level level, BlockPos pos) {
        List<ItemStack> drops = new ArrayList<>();
        int count = 1 + this.getRandom().nextInt(3);
        for (int i = 0; i < count; i++) {
            drops.add(new ItemStack(ACItems.ELDRITCH_SCALE.get()));
        }
        this.playSound(SoundEvents.SHEEP_SHEAR, 1.0F, 1.0F);
        this.playSound(SoundEvents.ITEM_BREAK, 1.0F, 1.0F);
        if (!level.isClientSide) {
            if (player != null) {
                stack.hurtAndBreak(4, player, LivingEntity.getSlotForHand(player.getUsedItemHand()));
            }
            this.sheared = true;
        }
        return drops;
    }

    // ---------------------------------------------------------------- 交互

    /**
     * 原作 {@code processInteract}：
     * <ul>
     *   <li>拿着死灵之书 → 开交易界面；已经被别的玩家占着 → 提示「正忙」</li>
     *   <li>没有死灵之书 → 随机挑一句「奥克洛语」嘲讽，16 格内所有玩家都能听到：
     *       有书的玩家看到的是正经翻译，没书的玩家只看到一串咒骂</li>
     * </ul>
     */
    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!this.isAlive() || player.isShiftKeyDown() || this.isAngry()) {
            return InteractionResult.PASS;
        }
        if (this.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (NecronomiconHelper.has(player)) {
            if (this.getTradingPlayer() == null) {
                if (player instanceof ServerPlayer serverPlayer) {
                    this.openTradingScreen(serverPlayer, this.getName(), 1);
                }
                return InteractionResult.SUCCESS;
            }
            if (this.getTradingPlayer() != player) {
                player.displayClientMessage(Component.translatable("message.remnant.busy"), false);
            }
            return InteractionResult.CONSUME;
        }
        this.insult(player);
        return InteractionResult.CONSUME;
    }

    /** 原作 {@code insult}：0–2 三句，说话人就是残骸自己（带自定义名的会显示它自己的名字）。 */
    private void insult(Player target) {
        if (!(this.level() instanceof ServerLevel server)) {
            return;
        }
        int which = this.getRandom().nextInt(3);
        String spokenName = this.getName().getString();
        String gibberish = switch (which) {
            case 0 -> "%s, Aklo g'ai ftrr nfto lagln f'tifh mtli ot aishgft 'ai.";
            case 1 -> "%s ukhoyah g'ka-dish-tu.";
            default -> "%s go-tha ukhoyah Necronomicon g'mnahn'.";
        };
        String translated = Component.translatable("message.remnant.insult." + which).getString();
        for (Player nearby : server.getEntitiesOfClass(Player.class, target.getBoundingBox().inflate(16.0D))) {
            if (!(nearby instanceof ServerPlayer serverPlayer)) {
                continue;
            }
            String pattern = NecronomiconHelper.has(nearby) ? translated : gibberish;
            BossDialog.sayTo(serverPlayer, spokenName,
                    Component.literal(pattern.replace("%s", nearby.getName().getString())));
        }
    }

    // ------------------------------------------------------------------ 交易（原作 EntityRemnant implements IMerchant）

    @Override
    public void setTradingPlayer(@Nullable Player player) {
        this.tradingPlayer = player;
    }

    @Override
    @Nullable
    public Player getTradingPlayer() {
        return this.tradingPlayer;
    }

    /** 原作 {@code getRecipes}：第一次拿表时只铺 1 条，之后靠补货一条一条加。 */
    @Override
    public MerchantOffers getOffers() {
        if (this.offers == null) {
            this.offers = new MerchantOffers();
            this.addDefaultEquipmentAndRecipies(1);
        }
        return this.offers;
    }

    @Override
    public void overrideOffers(MerchantOffers offers) {
        this.offers = offers;
    }

    /**
     * 原作 {@code useRecipe}：
     * <ul>
     *   <li>基础 +1 次库存；卖工具/护甲再 +3（等于一次交易吃掉 4 次库存）；卖石板碎片再 +1；</li>
     *   <li>买死灵之书/撕裂之杖不消耗库存（原作 {@code compensateToolUses}）；</li>
     *   <li>代币进货就记进 {@code wealth}；</li>
     *   <li>成交的是最后一条交易 → 40 tick 后补货。</li>
     * </ul>
     */
    @Override
    public void notifyTrade(MerchantOffer offer) {
        ItemStack sold = offer.getResult();
        ItemStack paid = offer.getCostA();
        boolean freeOfCharge = isNecronomicon(paid) || paid.is(ACItems.STAFF_OF_RENDING.get());
        if (!freeOfCharge) {
            offer.increaseUses();
        }
        Item item = sold.getItem();
        if (item instanceof TieredItem || item instanceof ArmorItem || item instanceof DiggerItem) {
            offer.increaseUses();
            offer.increaseUses();
            offer.increaseUses();
        }
        if (sold.is(ACItems.SPIRIT_TABLET_SHARD.get())) {
            offer.increaseUses();
        }
        if (paid.is(ACItems.COIN.get())) {
            this.wealth += paid.getCount();
        }
        if (!this.level().isClientSide) {
            this.playSound(ACSounds.REMNANT_YES.get(), this.getSoundVolume(), this.getVoicePitch());
        }
        if (this.offers != null && !this.offers.isEmpty()
                && sameIds(offer, this.offers.get(this.offers.size() - 1))) {
            this.timeUntilReset = 40;
            this.needsInitilization = true;
        }
    }

    @Override
    public void notifyTradeUpdated(ItemStack stack) {
        // 残骸不会因为交易而改变手持物，原作也是空实现。
    }

    @Override
    public int getVillagerXp() {
        return 0;
    }

    @Override
    public void overrideXp(int xp) {
        // 残骸没有经验条。
    }

    @Override
    public boolean showProgressBar() {
        return false;
    }

    @Override
    public SoundEvent getNotifyTradeSound() {
        return ACSounds.REMNANT_YES.get();
    }

    @Override
    public boolean isClientSide() {
        return this.level().isClientSide();
    }

    // -------------------------------------------------------- 交易表（原作 addDefaultEquipmentAndRecipies）

    /** 原作 {@code adjustProbability}：交易表越大，稀有交易越难出（超过 0.9 会反弹回去）。 */
    private float adjustProbability(float probability) {
        float f = probability + this.probabilityBias;
        return f > 0.9F ? 0.9F - (f - 0.9F) : f;
    }

    /**
     * 原作 {@code addDefaultEquipmentAndRecipies(int)}：
     * 按职业铺候选表 → 洗牌 → 取前 {@code count} 条塞进正式表（去重规则同原作）。
     */
    private void addDefaultEquipmentAndRecipies(int count) {
        this.probabilityBias = this.offers != null ? Mth.sqrt(this.offers.size()) * 0.2F : 0.0F;
        List<MerchantOffer> candidates = new ArrayList<>();
        RandomSource rand = this.getRandom();

        switch (this.getProfession()) {
            case 0 -> {
                // 无业/农夫
                addItemTrade(candidates, Items.WHEAT, rand, adjustProbability(0.9F));
                addItemTrade(candidates, Items.WHITE_WOOL, rand, adjustProbability(0.5F));
                addItemTrade(candidates, Items.CHICKEN, rand, adjustProbability(0.5F));
                addItemTrade(candidates, Items.COOKED_COD, rand, adjustProbability(0.4F));
                addCoinTrade(candidates, Items.BREAD, rand, adjustProbability(0.9F));
                addCoinTrade(candidates, Items.MELON_SLICE, rand, adjustProbability(0.3F));
                addCoinTrade(candidates, Items.APPLE, rand, adjustProbability(0.3F));
                addCoinTrade(candidates, Items.COOKIE, rand, adjustProbability(0.3F));
                addCoinTrade(candidates, Items.SHEARS, rand, adjustProbability(0.3F));
                addCoinTrade(candidates, Items.FLINT_AND_STEEL, rand, adjustProbability(0.3F));
                addCoinTrade(candidates, Items.ARROW, rand, adjustProbability(0.5F));
                if (rand.nextFloat() < adjustProbability(0.5F)) {
                    candidates.add(offer3(new ItemStack(Items.GRAVEL, 10), token(1),
                            new ItemStack(Items.FLINT, 4 + rand.nextInt(2))));
                }
            }
            case 1 -> {
                // 图书管理员
                addItemTrade(candidates, Items.PAPER, rand, adjustProbability(0.8F));
                addItemTrade(candidates, Items.BOOK, rand, adjustProbability(0.8F));
                addItemTrade(candidates, Items.WRITTEN_BOOK, rand, adjustProbability(0.3F));
                addCoinTrade(candidates, Items.BOOKSHELF, rand, adjustProbability(0.8F));
                addCoinTrade(candidates, Items.GLASS, rand, adjustProbability(0.2F));
                addCoinTrade(candidates, Items.COMPASS, rand, adjustProbability(0.2F));
                addCoinTrade(candidates, Items.CLOCK, rand, adjustProbability(0.2F));
                addCoinTrade(candidates, ACItems.NECRONOMICON.get(), rand, adjustProbability(0.3F));
                addCoinTrade(candidates, ACItems.NECRONOMICON_ABYSSAL_WASTELAND.get(), rand,
                        adjustProbability(0.2F));
                addCoinTrade(candidates, ACItems.NECRONOMICON_DREADLANDS.get(), rand, adjustProbability(0.1F));
                if (rand.nextFloat() < adjustProbability(0.1F)) {
                    int price = 3 * (rand.nextInt(10) + 1) + 1;
                    candidates.add(offer3(new ItemStack(Items.BOOK), token(price),
                            new ItemStack(ACItems.BASIC_SCROLL.get())));
                }
                if (rand.nextFloat() < adjustProbability(0.1F)) {
                    int price = 3 * (rand.nextInt(10) + 1) + 1;
                    candidates.add(offer3(new ItemStack(ACItems.BASIC_SCROLL.get()), token(price),
                            new ItemStack(ACItems.LESSER_SCROLL.get())));
                }
                if (rand.nextFloat() < adjustProbability(0.1F)) {
                    int price = 3 * (rand.nextInt(10) + 1) + 1;
                    candidates.add(offer3(new ItemStack(ACItems.LESSER_SCROLL.get()), token(price),
                            new ItemStack(ACItems.MODERATE_SCROLL.get())));
                }
                if (rand.nextFloat() < adjustProbability(0.07F)) {
                    // 随机附魔书：随机挑一个附魔，等级取该附魔的 min..max（原作 MathHelper.getInt 两端都含），
                    // 价格 2 + nextInt(5 + 等级×10) + 3×等级
                    var all = this.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                            .listElements().toList();
                    if (!all.isEmpty()) {
                        Holder.Reference<Enchantment> enchantment = all.get(rand.nextInt(all.size()));
                        int min = enchantment.value().getMinLevel();
                        int max = enchantment.value().getMaxLevel();
                        int level = min >= max ? min : min + rand.nextInt(max - min + 1);
                        ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
                        EnchantmentHelper.updateEnchantments(book, mutable -> mutable.set(enchantment, level));
                        int price = 2 + rand.nextInt(5 + level * 10) + 3 * level;
                        candidates.add(offer3(new ItemStack(Items.BOOK), token(price), book));
                    }
                }
            }
            case 2 -> {
                // 祭司
                addCoinTrade(candidates, Items.ENDER_EYE, rand, adjustProbability(0.3F));
                addCoinTrade(candidates, Items.EXPERIENCE_BOTTLE, rand, adjustProbability(0.2F));
                addCoinTrade(candidates, Items.REDSTONE, rand, adjustProbability(0.4F));
                addCoinTrade(candidates, Items.GLOWSTONE, rand, adjustProbability(0.3F));
                addItemTrade(candidates, Items.ROTTEN_FLESH, rand, adjustProbability(0.7F));
                addItemTrade(candidates, ACItems.CORALIUM_PLAGUED_FLESH.get(), rand, adjustProbability(0.7F));
                addItemTrade(candidates, ACItems.DREAD_FRAGMENT.get(), rand, adjustProbability(0.7F));
                addItemTrade(candidates, ACItems.OMOTHOL_GHOUL_FLESH.get(), rand, adjustProbability(0.7F));
                addItemTrade(candidates, ACItems.ROTTEN_ANTI_FLESH.get(), rand, adjustProbability(0.3F));
                addCoinTrade(candidates, ACItems.RITUAL_CHARM.get(), rand, adjustProbability(0.4F));
                for (String charm : new String[] {"cthulhu_charm", "hastur_charm", "jzahar_charm", "azathoth_charm",
                        "nyarlathotep_charm", "yogsothoth_charm", "shubniggurath_charm"}) {
                    var holder = ACItems.deityCharmTable().get(charm);
                    if (holder != null) {
                        candidates.add(offer2(token(8), new ItemStack(holder.get())));
                    }
                }
                addCoinTrade(candidates, ACItems.STAFF_OF_RENDING.get(), rand, adjustProbability(0.1F));
                if (rand.nextFloat() < adjustProbability(0.1F)) {
                    candidates.add(offer3(new ItemStack(ACItems.GREATER_SCROLL.get()),
                            new ItemStack(ACItems.LIQUID_ANTIMATTER_BUCKET.get()),
                            new ItemStack(ACItems.ANTIMATTER_SCROLL.get())));
                }
                if (rand.nextFloat() < adjustProbability(0.1F)) {
                    candidates.add(offer3(new ItemStack(ACItems.GREATER_SCROLL.get()),
                            new ItemStack(ACItems.OBLIVION_CATALYST.get()),
                            new ItemStack(ACItems.OBLIVION_SCROLL.get())));
                }
                for (Item gear : new Item[] {ACItems.ETHAXIUM_SWORD.get(), ACItems.ETHAXIUM_CHESTPLATE.get(),
                        ACSwordAxePickShovelHelper.AXE, ACSwordAxePickShovelHelper.PICKAXE,
                        ACSwordAxePickShovelHelper.SHOVEL}) {
                    if (rand.nextFloat() < adjustProbability(0.05F)) {
                        ItemStack plain = new ItemStack(gear);
                        ItemStack enchanted = EnchantmentHelper.enchantItem(rand, plain.copy(),
                                5 + rand.nextInt(15), this.level().registryAccess(), Optional.empty());
                        candidates.add(offer3(plain, token(2 + rand.nextInt(3)), enchanted));
                    }
                }
            }
            case 3 -> {
                // 铁匠：原作 case 3 没有 break，直接贯穿到 case 4（屠夫），这是原作行为，照搬
                addItemTrade(candidates, Items.COAL, rand, adjustProbability(0.7F));
                addItemTrade(candidates, ACItems.ABYSSALNITE_INGOT.get(), rand, adjustProbability(0.5F));
                addItemTrade(candidates, ACItems.REFINED_CORALIUM_INGOT.get(), rand, adjustProbability(0.5F));
                addItemTrade(candidates, ACItems.DREADIUM_INGOT.get(), rand, adjustProbability(0.5F));
                addItemTrade(candidates, ACItems.ETHAXIUM_INGOT.get(), rand, adjustProbability(0.3F));
                addCoinTrade(candidates, ACItems.ETHAXIUM_SWORD.get(), rand, adjustProbability(0.5F));
                addCoinTrade(candidates, ACItems.ETHAXIUM_AXE.get(), rand, adjustProbability(0.3F));
                addCoinTrade(candidates, ACItems.ETHAXIUM_PICKAXE.get(), rand, adjustProbability(0.5F));
                addCoinTrade(candidates, ACItems.ETHAXIUM_SHOVEL.get(), rand, adjustProbability(0.2F));
                addCoinTrade(candidates, ACItems.ETHAXIUM_HOE.get(), rand, adjustProbability(0.2F));
                addCoinTrade(candidates, ACItems.ETHAXIUM_BOOTS.get(), rand, adjustProbability(0.1F));
                addCoinTrade(candidates, ACItems.ETHAXIUM_HELMET.get(), rand, adjustProbability(0.1F));
                addCoinTrade(candidates, ACItems.ETHAXIUM_CHESTPLATE.get(), rand, adjustProbability(0.1F));
                addCoinTrade(candidates, ACItems.ETHAXIUM_LEGGINGS.get(), rand, adjustProbability(0.1F));
                addCoinTrade(candidates, ACItems.SPIRIT_TABLET_SHARD.get(), rand, adjustProbability(0.2F));
                addItemTrade(candidates, Items.COAL, rand, adjustProbability(0.7F));
                addItemTrade(candidates, Items.PORKCHOP, rand, adjustProbability(0.5F));
                addItemTrade(candidates, Items.BEEF, rand, adjustProbability(0.5F));
                addItemTrade(candidates, Items.CHICKEN, rand, adjustProbability(0.5F));
                addCoinTrade(candidates, Items.COOKIE, rand, adjustProbability(0.4F));
                addCoinTrade(candidates, Items.GOLDEN_CARROT, rand, adjustProbability(0.1F));
                addCoinTrade(candidates, Items.PUMPKIN_PIE, rand, adjustProbability(0.3F));
                addCoinTrade(candidates, Items.RABBIT_STEW, rand, adjustProbability(0.3F));
                addCoinTrade(candidates, Items.CAKE, rand, adjustProbability(0.3F));
            }
            case 4 -> {
                // 屠夫
                addItemTrade(candidates, Items.COAL, rand, adjustProbability(0.7F));
                addItemTrade(candidates, Items.PORKCHOP, rand, adjustProbability(0.5F));
                addItemTrade(candidates, Items.BEEF, rand, adjustProbability(0.5F));
                addItemTrade(candidates, Items.CHICKEN, rand, adjustProbability(0.5F));
                addCoinTrade(candidates, Items.COOKIE, rand, adjustProbability(0.4F));
                addCoinTrade(candidates, Items.GOLDEN_CARROT, rand, adjustProbability(0.1F));
                addCoinTrade(candidates, Items.PUMPKIN_PIE, rand, adjustProbability(0.3F));
                addCoinTrade(candidates, Items.RABBIT_STEW, rand, adjustProbability(0.3F));
                addCoinTrade(candidates, Items.CAKE, rand, adjustProbability(0.3F));
            }
            case 5 -> {
                // 银行家：原作只有这一串固定兑换（源码里还留着 TODO: give banker trades!）
                candidates.add(offer2(new ItemStack(Items.IRON_INGOT, 3), coin(6)));
                candidates.add(offer2(new ItemStack(Items.IRON_INGOT, 6), coin(12)));
                candidates.add(offer2(new ItemStack(Items.GOLD_INGOT, 3), coin(12)));
                candidates.add(offer2(new ItemStack(Items.GOLD_INGOT, 6), coin(24)));
                candidates.add(offer2(new ItemStack(Items.EMERALD, 1), coin(8)));
                candidates.add(offer2(new ItemStack(Items.EMERALD, 2), coin(16)));
                candidates.add(offer2(new ItemStack(Items.DIAMOND, 1), coin(32)));
                candidates.add(offer2(new ItemStack(Items.DIAMOND, 2), coin(64)));
                candidates.add(offer2(coin(32), token(1)));
                candidates.add(offer2(coin(64), token(2)));
            }
            case 6 -> {
                // 大师铁匠
                addItemTrade(candidates, Items.COAL, rand, adjustProbability(0.7F));
                addItemTrade(candidates, ACItems.ABYSSALNITE_INGOT.get(), rand, adjustProbability(0.5F));
                addItemTrade(candidates, ACItems.REFINED_CORALIUM_INGOT.get(), rand, adjustProbability(0.5F));
                addItemTrade(candidates, ACItems.DREADIUM_INGOT.get(), rand, adjustProbability(0.5F));
                addItemTrade(candidates, ACItems.ETHAXIUM_INGOT.get(), rand, adjustProbability(0.3F));
                addCoinTrade(candidates, ACItems.ETHAXIUM_SWORD.get(), rand, adjustProbability(0.5F));
                addCoinTrade(candidates, ACItems.ETHAXIUM_AXE.get(), rand, adjustProbability(0.3F));
                addCoinTrade(candidates, ACItems.ETHAXIUM_PICKAXE.get(), rand, adjustProbability(0.5F));
                addCoinTrade(candidates, ACItems.ETHAXIUM_SHOVEL.get(), rand, adjustProbability(0.2F));
                addCoinTrade(candidates, ACItems.ETHAXIUM_HOE.get(), rand, adjustProbability(0.2F));
                addCoinTrade(candidates, ACItems.PLATED_CORALIUM_BOOTS.get(), rand, adjustProbability(0.2F));
                addCoinTrade(candidates, ACItems.DREADIUM_SAMURAI_BOOTS.get(), rand, adjustProbability(0.2F));
                addCoinTrade(candidates, ACItems.PLATED_CORALIUM_HELMET.get(), rand, adjustProbability(0.2F));
                addCoinTrade(candidates, ACItems.DREADIUM_SAMURAI_HELMET.get(), rand, adjustProbability(0.2F));
                addCoinTrade(candidates, ACItems.PLATED_CORALIUM_CHESTPLATE.get(), rand, adjustProbability(0.2F));
                addCoinTrade(candidates, ACItems.DREADIUM_SAMURAI_CHESTPLATE.get(), rand, adjustProbability(0.2F));
                addCoinTrade(candidates, ACItems.PLATED_CORALIUM_LEGGINGS.get(), rand, adjustProbability(0.2F));
                addCoinTrade(candidates, ACItems.DREADIUM_SAMURAI_LEGGINGS.get(), rand, adjustProbability(0.2F));
                addCoinTrade(candidates, ACItems.ETHAXIUM_BOOTS.get(), rand, adjustProbability(0.1F));
                addCoinTrade(candidates, ACItems.ETHAXIUM_HELMET.get(), rand, adjustProbability(0.1F));
                addCoinTrade(candidates, ACItems.ETHAXIUM_CHESTPLATE.get(), rand, adjustProbability(0.1F));
                addCoinTrade(candidates, ACItems.ETHAXIUM_LEGGINGS.get(), rand, adjustProbability(0.1F));
                addCoinTrade(candidates, ACItems.SPIRIT_TABLET_SHARD.get(), rand, adjustProbability(0.2F));
            }
            default -> {
                // 职业越界（原作 default 什么都不加，靠下面的「空表兜底」）
            }
        }

        if (candidates.isEmpty()) {
            addItemTrade(candidates, Items.GOLD_INGOT, rand, 1.0F);
        }

        Collections.shuffle(candidates, new java.util.Random(rand.nextLong()));

        if (this.offers == null) {
            this.offers = new MerchantOffers();
        }
        for (int i = 0; i < count && i < candidates.size(); i++) {
            addToListWithCheck(this.offers, candidates.get(i));
        }
    }

    /** 原作 {@code addToListWithCheck}：产空的不收，同 id 的能顶替就顶替，否则追加。 */
    private void addToListWithCheck(MerchantOffers list, MerchantOffer recipe) {
        if (recipe.getResult().isEmpty()) {
            return;
        }
        for (int i = 0; i < list.size(); i++) {
            MerchantOffer other = list.get(i);
            if (sameIds(recipe, other)) {
                if (hasSameItemsAs(recipe, other)) {
                    list.set(i, recipe);
                }
                return;
            }
        }
        list.add(recipe);
    }

    private static boolean sameIds(MerchantOffer a, MerchantOffer b) {
        if (!ItemStack.isSameItem(a.getCostA(), b.getCostA())
                || !ItemStack.isSameItem(a.getResult(), b.getResult())) {
            return false;
        }
        boolean aHasB = a.getItemCostB().isPresent();
        boolean bHasB = b.getItemCostB().isPresent();
        if (aHasB != bHasB) {
            return false;
        }
        return !aHasB || ItemStack.isSameItem(a.getCostB(), b.getCostB());
    }

    private static boolean hasSameItemsAs(MerchantOffer a, MerchantOffer b) {
        return sameIds(a, b) && (a.getCostA().getCount() < b.getCostA().getCount()
                || a.getItemCostB().isPresent() && a.getCostB().getCount() < b.getCostB().getCount());
    }

    /** 原作 {@code addItemTrade}：有 {@code probability} 概率收「玩家卖 → 1 代币」。 */
    private static void addItemTrade(List<MerchantOffer> list, Item item, RandomSource rand, float probability) {
        if (rand.nextFloat() < probability) {
            list.add(offer2(new ItemStack(item, quantity(item, rand)), token(1)));
        }
    }

    /** 原作 {@code addCoinTrade}：有 {@code probability} 概率收「代币 → 卖物品」，单价按 rarity 表。 */
    private static void addCoinTrade(List<MerchantOffer> list, Item item, RandomSource rand, float probability) {
        if (rand.nextFloat() < probability) {
            int rarity = rarity(item, rand);
            if (rarity < 0) {
                // 原作这一支会构造出 count <= 0 的产物（即空物品），这条交易实际不可用；照原样留空占位
                list.add(offer2(token(1), ItemStack.EMPTY));
            } else {
                int maxUses = item == ACItems.SPIRIT_TABLET_SHARD.get() ? 1 : 7;
                list.add(new MerchantOffer(new ItemCost(ACItems.TOKEN_OF_JZAHAR.get(), rarity),
                        new ItemStack(item), maxUses, 0, 0.0F));
            }
        }
    }

    private static int quantity(Item item, RandomSource rand) {
        int[] range = itemSelling().get(item);
        if (range == null) {
            return 1;
        }
        return range[0] >= range[1] ? range[0] : range[0] + rand.nextInt(range[1] - range[0]);
    }

    private static int rarity(Item item, RandomSource rand) {
        int[] range = coinSelling().get(item);
        if (range == null) {
            return 1;
        }
        return range[0] >= range[1] ? range[0] : range[0] + rand.nextInt(range[1] - range[0]);
    }

    private static ItemStack token(int count) {
        return new ItemStack(ACItems.TOKEN_OF_JZAHAR.get(), Math.max(1, count));
    }

    private static ItemStack coin(int count) {
        return new ItemStack(ACItems.COIN.get(), Math.max(1, count));
    }

    private static MerchantOffer offer2(ItemStack costA, ItemStack result) {
        int maxUses = result.is(ACItems.SPIRIT_TABLET_SHARD.get()) ? 1 : 7;
        return new MerchantOffer(new ItemCost(costA.getItem(), costA.getCount()), result, maxUses, 0, 0.0F);
    }

    private static MerchantOffer offer3(ItemStack costA, ItemStack costB, ItemStack result) {
        int maxUses = result.is(ACItems.SPIRIT_TABLET_SHARD.get()) ? 1 : 7;
        return new MerchantOffer(new ItemCost(costA.getItem(), costA.getCount()),
                Optional.of(new ItemCost(costB.getItem(), costB.getCount())), result, maxUses, 0, 0.0F);
    }

    private static boolean isNecronomicon(ItemStack stack) {
        return stack.is(ACItems.NECRONOMICON.get())
                || stack.is(ACItems.NECRONOMICON_ABYSSAL_WASTELAND.get())
                || stack.is(ACItems.NECRONOMICON_DREADLANDS.get())
                || stack.is(ACItems.NECRONOMICON_OMOTHOL.get())
                || stack.is(ACItems.ABYSSALNOMICON.get());
    }

    /** 原作 {@code growMaxUses}：补货时给断货交易加库存上限（保持已用次数）。 */
    private static MerchantOffer growMaxUses(MerchantOffer offer, int bonus) {
        MerchantOffer grown = new MerchantOffer(offer.getItemCostA(), offer.getItemCostB(),
                offer.getResult().copy(), offer.getMaxUses() + bonus, offer.getXp(), offer.getPriceMultiplier());
        for (int i = 0; i < offer.getUses(); i++) {
            grown.increaseUses();
        }
        return grown;
    }

    /** 原作静态表 {@code itemSellingList}：玩家卖这些物品时给多少。 */
    private static Map<Item, int[]> ITEM_SELLING;

    private static Map<Item, int[]> itemSelling() {
        if (ITEM_SELLING == null) {
            Map<Item, int[]> map = new HashMap<>();
            map.put(Items.COAL, new int[] {16, 24});
            map.put(ACItems.ABYSSALNITE_INGOT.get(), new int[] {8, 10});
            map.put(ACItems.REFINED_CORALIUM_INGOT.get(), new int[] {8, 10});
            map.put(ACItems.DREADIUM_INGOT.get(), new int[] {8, 10});
            map.put(ACItems.ETHAXIUM_INGOT.get(), new int[] {4, 6});
            map.put(Items.PAPER, new int[] {24, 36});
            map.put(Items.BOOK, new int[] {11, 13});
            map.put(Items.WRITTEN_BOOK, new int[] {1, 1});
            map.put(Items.ENDER_PEARL, new int[] {3, 4});
            map.put(Items.ENDER_EYE, new int[] {2, 3});
            map.put(Items.PORKCHOP, new int[] {14, 18});
            map.put(Items.BEEF, new int[] {14, 18});
            map.put(Items.CHICKEN, new int[] {14, 18});
            map.put(Items.COOKED_COD, new int[] {9, 13});
            map.put(Items.WHEAT_SEEDS, new int[] {34, 48});
            map.put(Items.MELON_SEEDS, new int[] {30, 38});
            map.put(Items.PUMPKIN_SEEDS, new int[] {30, 38});
            map.put(Items.WHEAT, new int[] {18, 22});
            map.put(Items.WHITE_WOOL, new int[] {14, 22});
            map.put(Items.ROTTEN_FLESH, new int[] {16, 28});
            map.put(ACItems.CORALIUM_PLAGUED_FLESH.get(), new int[] {16, 28});
            map.put(ACItems.DREAD_FRAGMENT.get(), new int[] {16, 28});
            map.put(ACItems.OMOTHOL_GHOUL_FLESH.get(), new int[] {32, 60});
            map.put(ACItems.ROTTEN_ANTI_FLESH.get(), new int[] {8, 14});
            ITEM_SELLING = map;
        }
        return ITEM_SELLING;
    }

    /** 原作静态表 {@code coinSellingList}：这些物品卖多少代币（负数即原作那批不可用的交易）。 */
    private static Map<Item, int[]> COIN_SELLING;

    private static Map<Item, int[]> coinSelling() {
        if (COIN_SELLING == null) {
            Map<Item, int[]> map = new HashMap<>();
            map.put(Items.FLINT_AND_STEEL, new int[] {3, 4});
            map.put(Items.SHEARS, new int[] {3, 4});
            map.put(ACItems.ETHAXIUM_SWORD.get(), new int[] {12, 14});
            map.put(ACItems.ETHAXIUM_AXE.get(), new int[] {9, 12});
            map.put(ACItems.ETHAXIUM_PICKAXE.get(), new int[] {10, 12});
            map.put(ACItems.ETHAXIUM_SHOVEL.get(), new int[] {7, 8});
            map.put(ACItems.ETHAXIUM_HOE.get(), new int[] {7, 8});
            map.put(ACItems.ETHAXIUM_BOOTS.get(), new int[] {5, 7});
            map.put(ACItems.ETHAXIUM_HELMET.get(), new int[] {5, 7});
            map.put(ACItems.ETHAXIUM_CHESTPLATE.get(), new int[] {11, 15});
            map.put(ACItems.ETHAXIUM_LEGGINGS.get(), new int[] {9, 11});
            map.put(Items.BREAD, new int[] {-4, -2});
            map.put(Items.MELON_SLICE, new int[] {-8, -4});
            map.put(Items.APPLE, new int[] {-8, -4});
            map.put(Items.COOKIE, new int[] {-10, -7});
            map.put(Items.GLASS, new int[] {-5, -3});
            map.put(Items.BOOKSHELF, new int[] {3, 4});
            map.put(Items.EXPERIENCE_BOTTLE, new int[] {-4, -1});
            map.put(Items.REDSTONE, new int[] {-4, -1});
            map.put(Items.COMPASS, new int[] {10, 12});
            map.put(Items.CLOCK, new int[] {10, 12});
            map.put(ACItems.NECRONOMICON.get(), new int[] {10, 12});
            map.put(ACItems.NECRONOMICON_ABYSSAL_WASTELAND.get(), new int[] {10, 12});
            map.put(ACItems.NECRONOMICON_DREADLANDS.get(), new int[] {10, 12});
            map.put(Items.GLOWSTONE, new int[] {-3, -1});
            map.put(Items.COOKED_CHICKEN, new int[] {-8, -6});
            map.put(Items.ENDER_EYE, new int[] {7, 11});
            map.put(Items.ARROW, new int[] {-12, -8});
            map.put(ACItems.PLATED_CORALIUM_BOOTS.get(), new int[] {4, 6});
            map.put(ACItems.DREADIUM_SAMURAI_BOOTS.get(), new int[] {7, 8});
            map.put(ACItems.PLATED_CORALIUM_HELMET.get(), new int[] {4, 6});
            map.put(ACItems.DREADIUM_SAMURAI_HELMET.get(), new int[] {7, 8});
            map.put(ACItems.PLATED_CORALIUM_CHESTPLATE.get(), new int[] {10, 14});
            map.put(ACItems.DREADIUM_SAMURAI_CHESTPLATE.get(), new int[] {16, 19});
            map.put(ACItems.PLATED_CORALIUM_LEGGINGS.get(), new int[] {8, 10});
            map.put(ACItems.DREADIUM_SAMURAI_LEGGINGS.get(), new int[] {11, 14});
            map.put(ACItems.STAFF_OF_RENDING.get(), new int[] {20, 25});
            map.put(ACItems.SPIRIT_TABLET_SHARD.get(), new int[] {64, 64});
            COIN_SELLING = map;
        }
        return COIN_SELLING;
    }

    /** 只是为了让祭司那五件附魔装备的数组字面量短一点。 */
    private static final class ACSwordAxePickShovelHelper {
        private static final Item AXE = ACItems.ETHAXIUM_AXE.get();
        private static final Item PICKAXE = ACItems.ETHAXIUM_PICKAXE.get();
        private static final Item SHOVEL = ACItems.ETHAXIUM_SHOVEL.get();
    }
}
