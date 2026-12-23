package com.shinoow.abyssalcraft.registry;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.entity.projectile.EntityAcidProjectile;
import com.shinoow.abyssalcraft.common.entity.projectile.EntityCoraliumArrow;
import com.shinoow.abyssalcraft.common.entity.projectile.EntityDreadSlug;
import com.shinoow.abyssalcraft.common.entity.projectile.EntityDreadedCharge;
import com.shinoow.abyssalcraft.common.entity.projectile.EntityInkProjectile;
import com.shinoow.abyssalcraft.common.entity.misc.EntityBlackHole;
import com.shinoow.abyssalcraft.common.entity.misc.EntityImplosion;
import com.shinoow.abyssalcraft.common.entity.misc.EntityPortal;
import com.shinoow.abyssalcraft.common.entity.misc.EntitySinglePortal;
import com.shinoow.abyssalcraft.common.entity.misc.EntityCompassTentacle;
import com.shinoow.abyssalcraft.common.entity.misc.EntityPSDLTracker;
import com.shinoow.abyssalcraft.common.entity.misc.EntityGatekeeperEssence;
import com.shinoow.abyssalcraft.common.entity.misc.EntitySpiritItem;
import com.shinoow.abyssalcraft.common.entity.misc.EntityODBPrimed;
import com.shinoow.abyssalcraft.common.entity.misc.EntityODBcPrimed;
import com.shinoow.abyssalcraft.common.entity.EntityAbyssalZombie;
import com.shinoow.abyssalcraft.common.entity.anti.EntityAntiAbyssalZombie;
import com.shinoow.abyssalcraft.common.entity.anti.EntityAntiBat;
import com.shinoow.abyssalcraft.common.entity.anti.EntityAntiChicken;
import com.shinoow.abyssalcraft.common.entity.anti.EntityAntiCow;
import com.shinoow.abyssalcraft.common.entity.anti.EntityAntiCreeper;
import com.shinoow.abyssalcraft.common.entity.anti.EntityAntiGhoul;
import com.shinoow.abyssalcraft.common.entity.anti.EntityAntiPig;
import com.shinoow.abyssalcraft.common.entity.anti.EntityAntiPlayer;
import com.shinoow.abyssalcraft.common.entity.anti.EntityAntiSkeleton;
import com.shinoow.abyssalcraft.common.entity.anti.EntityAntiSpider;
import com.shinoow.abyssalcraft.common.entity.anti.EntityAntiZombie;
import com.shinoow.abyssalcraft.common.entity.shadow.EntityShadowCreature;
import com.shinoow.abyssalcraft.common.entity.shadow.EntityShadowMonster;
import com.shinoow.abyssalcraft.common.entity.shadow.EntityShadowBeast;
import com.shinoow.abyssalcraft.common.entity.EntityShubOffspring;
import com.shinoow.abyssalcraft.common.entity.EntitySkeletonGoliath;
import com.shinoow.abyssalcraft.common.entity.dread.EntityDreadling;
import com.shinoow.abyssalcraft.common.entity.dread.EntityDreadSpawn;
import com.shinoow.abyssalcraft.common.entity.dread.EntityGreaterDreadSpawn;
import com.shinoow.abyssalcraft.common.entity.dread.EntityLesserDreadbeast;
import com.shinoow.abyssalcraft.common.entity.dread.EntityDreadguard;
import com.shinoow.abyssalcraft.common.entity.shoggoth.EntityShoggoth;
import com.shinoow.abyssalcraft.common.entity.shoggoth.EntityLesserShoggoth;
import com.shinoow.abyssalcraft.common.entity.shoggoth.EntityGreaterShoggoth;
import com.shinoow.abyssalcraft.common.entity.EntityCoraliumSquid;
import com.shinoow.abyssalcraft.common.entity.EntityGatekeeperMinion;
import com.shinoow.abyssalcraft.common.entity.EntityDragonMinion;
import com.shinoow.abyssalcraft.common.entity.remnant.EntityRemnant;
import com.shinoow.abyssalcraft.common.entity.boss.EntityChagaroth;
import com.shinoow.abyssalcraft.common.entity.boss.EntityChagarothFist;
import com.shinoow.abyssalcraft.common.entity.boss.EntityChagarothSpawn;
import com.shinoow.abyssalcraft.common.entity.boss.EntityJzahar;
import com.shinoow.abyssalcraft.common.entity.boss.EntitySacthoth;
import com.shinoow.abyssalcraft.common.entity.boss.EntityDragonBoss;
import com.shinoow.abyssalcraft.common.entity.demon.EntityDemonChicken;
import com.shinoow.abyssalcraft.common.entity.demon.EntityDemonCow;
import com.shinoow.abyssalcraft.common.entity.demon.EntityDemonPig;
import com.shinoow.abyssalcraft.common.entity.demon.EntityDemonSheep;
import com.shinoow.abyssalcraft.common.entity.demon.EntityEvilChicken;
import com.shinoow.abyssalcraft.common.entity.demon.EntityEvilCow;
import com.shinoow.abyssalcraft.common.entity.demon.EntityEvilPig;
import com.shinoow.abyssalcraft.common.entity.demon.EntityEvilSheep;
import com.shinoow.abyssalcraft.common.entity.ghoul.EntityDepthsGhoul;
import com.shinoow.abyssalcraft.common.entity.ghoul.EntityDreadedGhoul;
import com.shinoow.abyssalcraft.common.entity.ghoul.EntityGhoul;
import com.shinoow.abyssalcraft.common.entity.ghoul.EntityOmotholGhoul;
import com.shinoow.abyssalcraft.common.entity.ghoul.EntityShadowGhoul;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 生物注册表。
 * <p>
 * 原版 76 个实体类位于 {@code common/entity}（约 15.6K 行），注册在 {@code init/EntityHandler}。
 * 1.21.1 变化点：{@code EntityType.Builder} 必须传 {@code MobCategory}，
 * 属性用 {@code AttributeSupplier}，体型改由 {@code EntityType#sized} 固定（1.12 里是构造器 setSize）。
 */
public final class ACEntities {

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, AbyssalCraft.MOD_ID);

    /** 食尸鬼：0.9 × 1.7，与原作 {@code EntityGhoulBase} 的 setSize 一致。 */
    public static final DeferredHolder<EntityType<?>, EntityType<EntityGhoul>> GHOUL =
            ENTITIES.register("ghoul", () -> EntityType.Builder
                    .of(EntityGhoul::new, MobCategory.MONSTER)
                    .sized(0.9F, 1.7F)
                    .clientTrackingRange(8)
                    .build("ghoul"));

    /** 深渊食尸鬼：同体型，随类型换贴图。 */
    public static final DeferredHolder<EntityType<?>, EntityType<EntityDepthsGhoul>> DEPTHS_GHOUL =
            ENTITIES.register("depths_ghoul", () -> EntityType.Builder
                    .of(EntityDepthsGhoul::new, MobCategory.MONSTER)
                    .sized(0.9F, 1.7F)
                    .clientTrackingRange(8)
                    .build("depths_ghoul"));

    /** 恐惧食尸鬼。 */
    public static final DeferredHolder<EntityType<?>, EntityType<EntityDreadedGhoul>> DREADED_GHOUL =
            ENTITIES.register("dreaded_ghoul", () -> EntityType.Builder
                    .of(EntityDreadedGhoul::new, MobCategory.MONSTER)
                    .sized(0.9F, 1.7F)
                    .clientTrackingRange(8)
                    .build("dreaded_ghoul"));

    /** 奥莫索食尸鬼：原作构造器里 setSize(1.3F, 2.7F)。 */
    public static final DeferredHolder<EntityType<?>, EntityType<EntityOmotholGhoul>> OMOTHOL_GHOUL =
            ENTITIES.register("omothol_ghoul", () -> EntityType.Builder
                    .of(EntityOmotholGhoul::new, MobCategory.MONSTER)
                    .sized(1.3F, 2.7F)
                    .clientTrackingRange(8)
                    .build("omothol_ghoul"));

    /** 暗影食尸鬼。 */
    public static final DeferredHolder<EntityType<?>, EntityType<EntityShadowGhoul>> SHADOW_GHOUL =
            ENTITIES.register("shadow_ghoul", () -> EntityType.Builder
                    .of(EntityShadowGhoul::new, MobCategory.MONSTER)
                    .sized(0.9F, 1.7F)
                    .clientTrackingRange(8)
                    .build("shadow_ghoul"));

    /** 深渊僵尸：沿用原版僵尸体型 0.6 × 1.95。 */
    public static final DeferredHolder<EntityType<?>, EntityType<EntityAbyssalZombie>> ABYSSAL_ZOMBIE =
            ENTITIES.register("abyssal_zombie", () -> EntityType.Builder
                    .of(EntityAbyssalZombie::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(8)
                    .build("abyssal_zombie"));

    /** 反物质四兄弟：反食尸鬼 / 反僵尸 / 反深渊僵尸 / 反骷髅。 */
    public static final DeferredHolder<EntityType<?>, EntityType<EntityAntiGhoul>> ANTI_GHOUL =
            ENTITIES.register("anti_ghoul", () -> EntityType.Builder
                    .of(EntityAntiGhoul::new, MobCategory.MONSTER)
                    .sized(0.9F, 1.7F)
                    .clientTrackingRange(8)
                    .build("anti_ghoul"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityAntiZombie>> ANTI_ZOMBIE =
            ENTITIES.register("anti_zombie", () -> EntityType.Builder
                    .of(EntityAntiZombie::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(8)
                    .build("anti_zombie"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityAntiAbyssalZombie>> ANTI_ABYSSAL_ZOMBIE =
            ENTITIES.register("anti_abyssal_zombie", () -> EntityType.Builder
                    .of(EntityAntiAbyssalZombie::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(8)
                    .build("anti_abyssal_zombie"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityAntiSkeleton>> ANTI_SKELETON =
            ENTITIES.register("anti_skeleton", () -> EntityType.Builder
                    .of(EntityAntiSkeleton::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(8)
                    .build("anti_skeleton"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityAntiCow>> ANTI_COW =
            ENTITIES.register("anti_cow", () -> EntityType.Builder
                    .of(EntityAntiCow::new, MobCategory.CREATURE)
                    .sized(0.9F, 1.3F)
                    .clientTrackingRange(10)
                    .build("anti_cow"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityAntiPig>> ANTI_PIG =
            ENTITIES.register("anti_pig", () -> EntityType.Builder
                    .of(EntityAntiPig::new, MobCategory.CREATURE)
                    .sized(0.9F, 0.9F)
                    .clientTrackingRange(10)
                    .build("anti_pig"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityAntiChicken>> ANTI_CHICKEN =
            ENTITIES.register("anti_chicken", () -> EntityType.Builder
                    .of(EntityAntiChicken::new, MobCategory.CREATURE)
                    .sized(0.3F, 0.7F)
                    .clientTrackingRange(10)
                    .build("anti_chicken"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityAntiBat>> ANTI_BAT =
            ENTITIES.register("anti_bat", () -> EntityType.Builder
                    .of(EntityAntiBat::new, MobCategory.AMBIENT)
                    .sized(0.5F, 0.9F)
                    .clientTrackingRange(5)
                    .build("anti_bat"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityAntiSpider>> ANTI_SPIDER =
            ENTITIES.register("anti_spider", () -> EntityType.Builder
                    .of(EntityAntiSpider::new, MobCategory.MONSTER)
                    .sized(1.4F, 0.9F)
                    .clientTrackingRange(8)
                    .build("anti_spider"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityAntiCreeper>> ANTI_CREEPER =
            ENTITIES.register("anti_creeper", () -> EntityType.Builder
                    .of(EntityAntiCreeper::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(8)
                    .build("anti_creeper"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityAntiPlayer>> ANTI_PLAYER =
            ENTITIES.register("anti_player", () -> EntityType.Builder
                    .of(EntityAntiPlayer::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(10)
                    .build("anti_player"));


    public static final DeferredHolder<EntityType<?>, EntityType<EntityDemonCow>> DEMON_COW =
            ENTITIES.register("demon_cow", () -> EntityType.Builder
                    .of(EntityDemonCow::new, MobCategory.MONSTER)
                    .sized(0.9F, 1.3F)
                    .fireImmune()
                    .clientTrackingRange(10)
                    .build("demon_cow"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityDemonPig>> DEMON_PIG =
            ENTITIES.register("demon_pig", () -> EntityType.Builder
                    .of(EntityDemonPig::new, MobCategory.MONSTER)
                    .sized(0.9F, 0.9F)
                    .fireImmune()
                    .clientTrackingRange(10)
                    .build("demon_pig"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityDemonChicken>> DEMON_CHICKEN =
            ENTITIES.register("demon_chicken", () -> EntityType.Builder
                    .of(EntityDemonChicken::new, MobCategory.MONSTER)
                    .sized(0.3F, 0.7F)
                    .fireImmune()
                    .clientTrackingRange(10)
                    .build("demon_chicken"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityDemonSheep>> DEMON_SHEEP =
            ENTITIES.register("demon_sheep", () -> EntityType.Builder
                    .of(EntityDemonSheep::new, MobCategory.MONSTER)
                    .sized(0.9F, 1.3F)
                    .fireImmune()
                    .clientTrackingRange(10)
                    .build("demon_sheep"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityEvilCow>> EVIL_COW =
            ENTITIES.register("evil_cow", () -> EntityType.Builder
                    .of(EntityEvilCow::new, MobCategory.MONSTER)
                    .sized(0.9F, 1.3F)
                    
                    .clientTrackingRange(10)
                    .build("evil_cow"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityEvilPig>> EVIL_PIG =
            ENTITIES.register("evil_pig", () -> EntityType.Builder
                    .of(EntityEvilPig::new, MobCategory.MONSTER)
                    .sized(0.9F, 0.9F)
                    
                    .clientTrackingRange(10)
                    .build("evil_pig"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityEvilChicken>> EVIL_CHICKEN =
            ENTITIES.register("evil_chicken", () -> EntityType.Builder
                    .of(EntityEvilChicken::new, MobCategory.MONSTER)
                    .sized(0.3F, 0.7F)
                    
                    .clientTrackingRange(10)
                    .build("evil_chicken"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityEvilSheep>> EVIL_SHEEP =
            ENTITIES.register("evil_sheep", () -> EntityType.Builder
                    .of(EntityEvilSheep::new, MobCategory.MONSTER)
                    .sized(0.9F, 1.3F)
                    
                    .clientTrackingRange(10)
                    .build("evil_sheep"));


    public static final DeferredHolder<EntityType<?>, EntityType<EntityShadowCreature>> SHADOW_CREATURE =
            ENTITIES.register("shadow_creature", () -> EntityType.Builder
                    .of(EntityShadowCreature::new, MobCategory.MONSTER)
                    .sized(0.5F, 1.0F)
                    .fireImmune()
                    .clientTrackingRange(10)
                    .build("shadow_creature"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityShadowMonster>> SHADOW_MONSTER =
            ENTITIES.register("shadow_monster", () -> EntityType.Builder
                    .of(EntityShadowMonster::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.8F)
                    .fireImmune()
                    .clientTrackingRange(10)
                    .build("shadow_monster"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityShadowBeast>> SHADOW_BEAST =
            ENTITIES.register("shadow_beast", () -> EntityType.Builder
                    .of(EntityShadowBeast::new, MobCategory.MONSTER)
                    .sized(1.0F, 2.8F)
                    .fireImmune()
                    .clientTrackingRange(10)
                    .build("shadow_beast"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityShubOffspring>> SHUB_OFFSPRING =
            ENTITIES.register("shub_offspring", () -> EntityType.Builder
                    .of(EntityShubOffspring::new, MobCategory.MONSTER)
                    .sized(1.0F, 2.9F)
                    
                    .clientTrackingRange(10)
                    .build("shub_offspring"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntitySkeletonGoliath>> SKELETON_GOLIATH =
            ENTITIES.register("skeleton_goliath", () -> EntityType.Builder
                    .of(EntitySkeletonGoliath::new, MobCategory.MONSTER)
                    .sized(1.0F, 4.5F)
                    
                    .clientTrackingRange(10)
                    .build("skeleton_goliath"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityDreadling>> DREADLING =
            ENTITIES.register("dreadling", () -> EntityType.Builder
                    .of(EntityDreadling::new, MobCategory.MONSTER)
                    .sized(0.8F, 1.5F)
                    .fireImmune()
                    .clientTrackingRange(10)
                    .build("dreadling"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityDreadSpawn>> DREAD_SPAWN =
            ENTITIES.register("dread_spawn", () -> EntityType.Builder
                    .of(EntityDreadSpawn::new, MobCategory.MONSTER)
                    .sized(0.6F, 0.6F)
                    .fireImmune()
                    .clientTrackingRange(10)
                    .build("dread_spawn"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityGreaterDreadSpawn>> GREATER_DREAD_SPAWN =
            ENTITIES.register("greater_dread_spawn", () -> EntityType.Builder
                    .of(EntityGreaterDreadSpawn::new, MobCategory.MONSTER)
                    .sized(1.2F, 1.2F)
                    .fireImmune()
                    .clientTrackingRange(10)
                    .build("greater_dread_spawn"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityLesserDreadbeast>> LESSER_DREADBEAST =
            ENTITIES.register("lesser_dreadbeast", () -> EntityType.Builder
                    .of(EntityLesserDreadbeast::new, MobCategory.MONSTER)
                    .sized(1.8F, 1.8F)
                    .fireImmune()
                    .clientTrackingRange(10)
                    .build("lesser_dreadbeast"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityDreadguard>> DREADGUARD =
            ENTITIES.register("dreadguard", () -> EntityType.Builder
                    .of(EntityDreadguard::new, MobCategory.MONSTER)
                    .sized(1.0F, 3.0F)
                    .fireImmune()
                    .clientTrackingRange(10)
                    .build("dreadguard"));


    public static final DeferredHolder<EntityType<?>, EntityType<EntityShoggoth>> SHOGGOTH =
            ENTITIES.register("shoggoth", () -> EntityType.Builder
                    .of(EntityShoggoth::new, MobCategory.MONSTER)
                    .sized(1.2F, 1.8F)
                    
                    .clientTrackingRange(10)
                    .build("shoggoth"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityLesserShoggoth>> LESSER_SHOGGOTH =
            ENTITIES.register("lesser_shoggoth", () -> EntityType.Builder
                    .of(EntityLesserShoggoth::new, MobCategory.MONSTER)
                    .sized(0.9F, 1.3F)
                    
                    .clientTrackingRange(10)
                    .build("lesser_shoggoth"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityGreaterShoggoth>> GREATER_SHOGGOTH =
            ENTITIES.register("greater_shoggoth", () -> EntityType.Builder
                    .of(EntityGreaterShoggoth::new, MobCategory.MONSTER)
                    .sized(1.8F, 2.6F)
                    
                    .clientTrackingRange(10)
                    .build("greater_shoggoth"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityCoraliumSquid>> CORALIUM_SQUID =
            ENTITIES.register("coralium_squid", () -> EntityType.Builder
                    .of(EntityCoraliumSquid::new, MobCategory.WATER_CREATURE)
                    .sized(0.8F, 0.8F)
                    
                    .clientTrackingRange(10)
                    .build("coralium_squid"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityGatekeeperMinion>> GATEKEEPER_MINION =
            ENTITIES.register("gatekeeper_minion", () -> EntityType.Builder
                    .of(EntityGatekeeperMinion::new, MobCategory.MONSTER)
                    .sized(0.8F, 2.7F)
                    
                    .clientTrackingRange(10)
                    .build("gatekeeper_minion"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityDragonMinion>> DRAGON_MINION =
            ENTITIES.register("dragon_minion", () -> EntityType.Builder
                    .of(EntityDragonMinion::new, MobCategory.MONSTER)
                    .sized(8.0F, 3.0F)
                    
                    .clientTrackingRange(10)
                    .build("dragon_minion"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityRemnant>> REMNANT =
            ENTITIES.register("remnant", () -> EntityType.Builder
                    .of(EntityRemnant::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F)
                    
                    .clientTrackingRange(10)
                    .build("remnant"));

    // 原作 EntityRemnantTrader 存在但注册与渲染都被注释掉了（init/EntityHandler.java:180、ClientProxy.java:146），
    // 1.12.2 里玩家根本见不到它；本移植此前把它当成第 64 个实体注册并给了刷怪蛋，属于自造内容，已移除。

    /** 萨克索斯：原作构造器写 2.0×4.8，但 {@code onLivingUpdate()} 每 tick 再用
     *  {@code setSize(2.25F, 4.5F)} 覆盖，实际生效的是 2.25×4.5，这里直接按生效值建。 */
    public static final DeferredHolder<EntityType<?>, EntityType<EntityChagaroth>> CHAGAROTH =
            ENTITIES.register("chagaroth", () -> EntityType.Builder
                    .of(EntityChagaroth::new, MobCategory.MONSTER)
                    .sized(2.25F, 4.5F)
                    .fireImmune()
                    .clientTrackingRange(10)
                    .build("chagaroth"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityChagarothFist>> CHAGAROTH_FIST =
            ENTITIES.register("chagaroth_fist", () -> EntityType.Builder
                    .of(EntityChagarothFist::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.8F)
                    .fireImmune()
                    .clientTrackingRange(10)
                    .build("chagaroth_fist"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityChagarothSpawn>> CHAGAROTH_SPAWN =
            ENTITIES.register("chagaroth_spawn", () -> EntityType.Builder
                    .of(EntityChagarothSpawn::new, MobCategory.MONSTER)
                    .sized(0.6F, 0.6F)
                    .fireImmune()
                    .clientTrackingRange(10)
                    .build("chagaroth_spawn"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityJzahar>> JZAHAR =
            ENTITIES.register("jzahar", () -> EntityType.Builder
                    .of(EntityJzahar::new, MobCategory.MONSTER)
                    .sized(1.5F, 5.7F)
                    
                    .clientTrackingRange(10)
                    .build("jzahar"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntitySacthoth>> SACTHOTH =
            ENTITIES.register("sacthoth", () -> EntityType.Builder
                    .of(EntitySacthoth::new, MobCategory.MONSTER)
                    .sized(1.2F, 3.8F)
                    .fireImmune()
                    .clientTrackingRange(10)
                    .build("sacthoth"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityDragonBoss>> DRAGON_BOSS =
            ENTITIES.register("dragon_boss", () -> EntityType.Builder
                    .of(EntityDragonBoss::new, MobCategory.MONSTER)
                    .sized(24.0F, 12.0F)
                    .fireImmune()
                    .clientTrackingRange(10)
                    .build("dragon_boss"));


    public static final DeferredHolder<EntityType<?>, EntityType<EntityAcidProjectile>> ACID_PROJECTILE =
            ENTITIES.register("acid_projectile", () -> EntityType.Builder.<EntityAcidProjectile>of(EntityAcidProjectile::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(8)
                    .updateInterval(10)
                    .build("acid_projectile"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityCoraliumArrow>> CORALIUM_ARROW =
            ENTITIES.register("coralium_arrow", () -> EntityType.Builder.<EntityCoraliumArrow>of(EntityCoraliumArrow::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(8)
                    .updateInterval(10)
                    .build("coralium_arrow"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityDreadSlug>> DREAD_SLUG =
            ENTITIES.register("dread_slug", () -> EntityType.Builder.<EntityDreadSlug>of(EntityDreadSlug::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(8)
                    .updateInterval(10)
                    .build("dread_slug"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityDreadedCharge>> DREADED_CHARGE =
            ENTITIES.register("dreaded_charge", () -> EntityType.Builder.<EntityDreadedCharge>of(EntityDreadedCharge::new, MobCategory.MISC)
                    .sized(1.0F, 1.0F)
                    .clientTrackingRange(8)
                    .updateInterval(10)
                    .build("dreaded_charge"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityInkProjectile>> INK_PROJECTILE =
            ENTITIES.register("ink_projectile", () -> EntityType.Builder.<EntityInkProjectile>of(EntityInkProjectile::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(8)
                    .updateInterval(10)
                    .build("ink_projectile"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityBlackHole>> BLACK_HOLE =
            ENTITIES.register("black_hole", () -> EntityType.Builder.<EntityBlackHole>of(EntityBlackHole::new, MobCategory.MISC)
                    .sized(2.0F, 2.0F)
                    .clientTrackingRange(8)
                    .updateInterval(10)
                    .build("black_hole"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityImplosion>> IMPLOSION =
            ENTITIES.register("implosion", () -> EntityType.Builder.<EntityImplosion>of(EntityImplosion::new, MobCategory.MISC)
                    .sized(2.0F, 2.0F)
                    .clientTrackingRange(8)
                    .updateInterval(10)
                    .build("implosion"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityPortal>> PORTAL =
            ENTITIES.register("portal", () -> EntityType.Builder.<EntityPortal>of(EntityPortal::new, MobCategory.MISC)
                    .sized(1.0F, 2.0F)
                    .clientTrackingRange(8)
                    .updateInterval(10)
                    .build("portal"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntitySinglePortal>> SINGLE_PORTAL =
            ENTITIES.register("single_portal", () -> EntityType.Builder.<EntitySinglePortal>of(EntitySinglePortal::new, MobCategory.MISC)
                    .sized(1.0F, 2.0F)
                    .clientTrackingRange(8)
                    .updateInterval(10)
                    .build("single_portal"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityCompassTentacle>> COMPASS_TENTACLE =
            ENTITIES.register("compass_tentacle", () -> EntityType.Builder.<EntityCompassTentacle>of(EntityCompassTentacle::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(8)
                    .updateInterval(10)
                    .build("compass_tentacle"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityPSDLTracker>> PSDL_TRACKER =
            ENTITIES.register("psdl_tracker", () -> EntityType.Builder.<EntityPSDLTracker>of(EntityPSDLTracker::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(8)
                    .updateInterval(10)
                    .build("psdl_tracker"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityGatekeeperEssence>> GATEKEEPER_ESSENCE =
            ENTITIES.register("gatekeeper_essence", () -> EntityType.Builder.<EntityGatekeeperEssence>of(EntityGatekeeperEssence::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(8)
                    .updateInterval(10)
                    .build("gatekeeper_essence"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntitySpiritItem>> SPIRIT_ITEM =
            ENTITIES.register("spirit_item", () -> EntityType.Builder.<EntitySpiritItem>of(EntitySpiritItem::new, MobCategory.MISC)
                    .sized(0.1F, 0.1F)
                    .clientTrackingRange(8)
                    .updateInterval(10)
                    .build("spirit_item"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityODBPrimed>> ODB_PRIMED =
            ENTITIES.register("odb_primed", () -> EntityType.Builder.<EntityODBPrimed>of(EntityODBPrimed::new, MobCategory.MISC)
                    .sized(0.98F, 0.98F).fireImmune()
                    .clientTrackingRange(8)
                    .updateInterval(10)
                    .build("odb_primed"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityODBcPrimed>> ODBC_PRIMED =
            ENTITIES.register("odbc_primed", () -> EntityType.Builder.<EntityODBcPrimed>of(EntityODBcPrimed::new, MobCategory.MISC)
                    .sized(0.98F, 0.98F).fireImmune()
                    .clientTrackingRange(8)
                    .updateInterval(10)
                    .build("odbc_primed"));

    private ACEntities() {}
    public static void register(IEventBus modBus) {
        ENTITIES.register(modBus);
        modBus.addListener(ACEntities::registerAttributes);
    }

    private static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(GHOUL.get(), EntityGhoul.createAttributes().build());
        event.put(DEPTHS_GHOUL.get(), EntityDepthsGhoul.createAttributes().build());
        event.put(DREADED_GHOUL.get(), EntityDreadedGhoul.createAttributes().build());
        event.put(OMOTHOL_GHOUL.get(), EntityOmotholGhoul.createAttributes().build());
        event.put(SHADOW_GHOUL.get(), EntityShadowGhoul.createAttributes().build());
        event.put(ABYSSAL_ZOMBIE.get(), EntityAbyssalZombie.createAttributes().build());
        event.put(ANTI_GHOUL.get(), EntityAntiGhoul.createAttributes().build());
        event.put(ANTI_ZOMBIE.get(), EntityAntiZombie.createAttributes().build());
        event.put(ANTI_ABYSSAL_ZOMBIE.get(), EntityAntiAbyssalZombie.createAttributes().build());
        event.put(ANTI_SKELETON.get(), EntityAntiSkeleton.createAttributes().build());
        event.put(ANTI_COW.get(), EntityAntiCow.createAttributes().build());
        event.put(ANTI_PIG.get(), EntityAntiPig.createAttributes().build());
        event.put(ANTI_CHICKEN.get(), EntityAntiChicken.createAttributes().build());
        event.put(ANTI_BAT.get(), EntityAntiBat.createAttributes().build());
        event.put(ANTI_SPIDER.get(), EntityAntiSpider.createAttributes().build());
        event.put(ANTI_CREEPER.get(), EntityAntiCreeper.createAttributes().build());
        event.put(ANTI_PLAYER.get(), EntityAntiPlayer.createAttributes().build());
        event.put(DEMON_COW.get(), EntityDemonCow.createAttributes().build());
        event.put(DEMON_PIG.get(), EntityDemonPig.createAttributes().build());
        event.put(DEMON_CHICKEN.get(), EntityDemonChicken.createAttributes().build());
        event.put(DEMON_SHEEP.get(), EntityDemonSheep.createAttributes().build());
        event.put(EVIL_COW.get(), EntityEvilCow.createAttributes().build());
        event.put(EVIL_PIG.get(), EntityEvilPig.createAttributes().build());
        event.put(EVIL_CHICKEN.get(), EntityEvilChicken.createAttributes().build());
        event.put(EVIL_SHEEP.get(), EntityEvilSheep.createAttributes().build());
        event.put(SHADOW_CREATURE.get(), EntityShadowCreature.createAttributes().build());
        event.put(SHADOW_MONSTER.get(), EntityShadowMonster.createAttributes().build());
        event.put(SHADOW_BEAST.get(), EntityShadowBeast.createAttributes().build());
        event.put(SHUB_OFFSPRING.get(), EntityShubOffspring.createAttributes().build());
        event.put(SKELETON_GOLIATH.get(), EntitySkeletonGoliath.createAttributes().build());
        event.put(DREADLING.get(), EntityDreadling.createAttributes().build());
        event.put(DREAD_SPAWN.get(), EntityDreadSpawn.createAttributes().build());
        event.put(GREATER_DREAD_SPAWN.get(), EntityGreaterDreadSpawn.createAttributes().build());
        event.put(LESSER_DREADBEAST.get(), EntityLesserDreadbeast.createAttributes().build());
        event.put(DREADGUARD.get(), EntityDreadguard.createAttributes().build());
        event.put(SHOGGOTH.get(), EntityShoggoth.createAttributes().build());
        event.put(LESSER_SHOGGOTH.get(), EntityLesserShoggoth.createAttributes().build());
        event.put(GREATER_SHOGGOTH.get(), EntityGreaterShoggoth.createAttributes().build());
        event.put(CORALIUM_SQUID.get(), net.minecraft.world.entity.animal.Squid.createAttributes().build());
        event.put(GATEKEEPER_MINION.get(), EntityGatekeeperMinion.createAttributes().build());
        event.put(DRAGON_MINION.get(), EntityDragonMinion.createAttributes().build());
        event.put(REMNANT.get(), EntityRemnant.createAttributes().build());
        event.put(CHAGAROTH.get(), EntityChagaroth.createAttributes().build());
        event.put(CHAGAROTH_FIST.get(), EntityChagarothFist.createAttributes().build());
        event.put(CHAGAROTH_SPAWN.get(), EntityChagarothSpawn.createAttributes().build());
        event.put(JZAHAR.get(), EntityJzahar.createAttributes().build());
        event.put(SACTHOTH.get(), EntitySacthoth.createAttributes().build());
        event.put(DRAGON_BOSS.get(), EntityDragonBoss.createAttributes().build());



    }
}
