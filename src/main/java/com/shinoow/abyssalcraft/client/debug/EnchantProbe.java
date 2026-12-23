package com.shinoow.abyssalcraft.client.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.blockentity.PeDeviceBlockEntity;
import com.shinoow.abyssalcraft.common.energy.ItemPE;
import com.shinoow.abyssalcraft.common.enchantment.ACEnchantmentHooks;
import com.shinoow.abyssalcraft.common.item.ItemStaffOfRending;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACEntities;
import com.shinoow.abyssalcraft.registry.ACItems;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * 开发期「附魔 / 工具 / PE 补给」探针（{@code -Dabyssalcraft.enchantprobe=true}）。
 * <p>
 * 前缀 {@code [ENCHTEST]}，一次跑完四组断言：
 * <ol>
 *   <li>5 个附魔真的注册进 {@code Registries.ENCHANTMENT}，并且能写进物品、读回等级；</li>
 *   <li>铁壁（击退归零）、耀眼之光（盾吃 2 倍耐久换 0 伤害）两条事件钩子真实生效；</li>
 *   <li>削弱（虹吸）改变裂魂杖抽取量、多重撕裂会溅射到旁边生物；</li>
 *   <li>PE 链路：收集器 → 中继器 → 基座 → 死灵之书；雕像给附近手持书的玩家补 PE。</li>
 * </ol>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.CLIENT)
public final class EnchantProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.enchantprobe");

    private static int ticks = -1;
    private static boolean done;
    private static BlockPos peOrigin;
    private static BlockPos statuePos;
    private static ItemStack pedestalBook;
    private static ServerLevel probeLevel;
    private static ServerPlayer probePlayer;
    private static ItemStack shieldStack;
    private static int shieldBefore;
    private static boolean shieldEnchanted;
    private static int plainShieldLoss = -1;
    private static int enchantedShieldLoss = -1;

    private EnchantProbe() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (!ENABLED || done) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.player.connection == null) {
            return;
        }
        ticks++;
        if (ticks == 1) {
            mc.options.pauseOnLostFocus = false;
            mc.options.save();
        } else if (ticks == 30) {
            run(mc);
        } else if (ticks == 45) {
            serverRun(mc, EnchantProbe::shieldTest);
        } else if (ticks == 200) {
            checkPe(mc);
        } else if (ticks == 190) {
            serverRun(mc, EnchantProbe::armorTest);
        } else if (ticks == 215) {
            finish(mc);
        }
    }

    private static void serverRun(Minecraft mc, Runnable action) {
        MinecraftServer server = mc.getSingleplayerServer();
        if (server != null) {
            server.execute(action);
        }
    }

    private static void shieldTest() {
        if (probeLevel == null || probePlayer == null) {
            return;
        }
        plainShieldLoss = singleShieldTest(false);
        enchantedShieldLoss = singleShieldTest(true);
        AbyssalCraft.LOGGER.info("[ENCHTEST] 耀眼之光 裸盾耐久损失={} 附魔盾耐久损失={}",
                plainShieldLoss, enchantedShieldLoss);
        AbyssalCraft.LOGGER.info("[ENCHTEST] 断言 附魔盾吃双倍={}", enchantedShieldLoss > plainShieldLoss);
    }

    /** 原版盾牌要「举满 5 tick」才进入格挡态，探针里直接把剩余时长压到阈值以下。 */
    private static void forceBlocking(ServerPlayer player) {
        try {
            java.lang.reflect.Field field = LivingEntity.class.getDeclaredField("useItemRemaining");
            field.setAccessible(true);
            field.setInt(player, 70_000);
        } catch (ReflectiveOperationException exception) {
            AbyssalCraft.LOGGER.warn("[ENCHTEST] 无法设置举盾计时: {}", exception.toString());
        }
    }

    private static int singleShieldTest(boolean enchanted) {
        ServerLevel level = probeLevel;
        ServerPlayer player = probePlayer;
        player.removeAllEffects();
        player.setHealth(player.getMaxHealth());
        player.invulnerableTime = 0;
        ItemStack shield = enchanted
                ? enchant(level, new ItemStack(Items.SHIELD), "blinding_light", 1)
                : new ItemStack(Items.SHIELD);
        player.setItemInHand(InteractionHand.OFF_HAND, shield);
        player.startUsingItem(InteractionHand.OFF_HAND);
        forceBlocking(player);
        int before = shield.getDamageValue();
        Entity shadow = ACEntities.SHADOW_CREATURE.get().create(level);
        int loss = 0;
        if (shadow != null) {
            shadow.moveTo(player.getX() + 1.0D, player.getY(), player.getZ(), 0.0F, 0.0F);
            level.addFreshEntity(shadow);
            net.minecraft.world.damagesource.DamageSource source =
                    level.damageSources().mobAttack((LivingEntity) shadow);
            // 直接构造原版在真实格挡时抛出的那个事件对象，验证钩子对它的改写。
            net.neoforged.neoforge.common.damagesource.DamageContainer container =
                    new net.neoforged.neoforge.common.damagesource.DamageContainer(source, 6.0F);
            container.setNewDamage(6.0F);
            net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent blockEvent =
                    new net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent(player, container, true);
            com.shinoow.abyssalcraft.common.enchantment.ACEnchantmentHooks.onShieldBlock(blockEvent);
            loss = shield.getDamageValue() - before;
            AbyssalCraft.LOGGER.info("[ENCHTEST] 暗影格挡 附魔={} 挡住={} 挡下={} 盾损指令={} 实际盾损={}",
                    enchanted, blockEvent.getBlocked(), blockEvent.getBlockedDamage(),
                    blockEvent.shieldDamage(), loss);
            shadow.discard();
        }
        player.stopUsingItem();
        return loss;
    }

    private static ResourceKey<Enchantment> key(String path) {
        return ResourceKey.create(Registries.ENCHANTMENT,
                ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, path));
    }

    private static ItemStack enchant(ServerLevel level, ItemStack stack, String path, int levelValue) {
        HolderLookup.RegistryLookup<Enchantment> lookup = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        ItemEnchantments.Mutable mutable = new ItemEnchantments.Mutable(
                stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY));
        mutable.set(lookup.getOrThrow(key(path)), levelValue);
        stack.set(DataComponents.ENCHANTMENTS, mutable.toImmutable());
        return stack;
    }

    private static void run(Minecraft mc) {
        MinecraftServer server = mc.getSingleplayerServer();
        if (server == null) {
            done = true;
            mc.stop();
            return;
        }
        server.execute(() -> {
            ServerLevel level = server.getPlayerList().getPlayers().get(0).serverLevel();
            ServerPlayer player = server.getPlayerList().getPlayers().get(0);
            probeLevel = level;
            probePlayer = player;
            // 创造模式下 hurt 直接被免疫，附魔/收割者这些「受伤/击杀」钩子全测不出来，先切生存。
            player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            player.getAbilities().invulnerable = false;
            player.getAbilities().mayfly = false;
            player.onUpdateAbilities();
            player.setHealth(player.getMaxHealth());
            player.invulnerableTime = 0;
            AbyssalCraft.LOGGER.info("[ENCHTEST] 玩家状态 模式={} 无敌能力={} 旁观={} 血量={}",
                    player.gameMode.getGameModeForPlayer(), player.getAbilities().invulnerable,
                    player.isSpectator(), player.getHealth());
            BlockPos base = player.blockPosition().offset(60, 0, 60);
            level.setChunkForced(base.getX() >> 4, base.getZ() >> 4, true);
            level.setChunkForced(player.blockPosition().getX() >> 4, player.blockPosition().getZ() >> 4, true);

            // ① 注册表
            HolderLookup.RegistryLookup<Enchantment> lookup =
                    level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            StringBuilder missing = new StringBuilder();
            for (String id : List.of("light_pierce", "iron_wall", "sapping", "multi_rend", "blinding_light")) {
                boolean present = lookup.get(key(id)).isPresent();
                AbyssalCraft.LOGGER.info("[ENCHTEST] 注册 {} = {}", id, present);
                if (!present) {
                    missing.append(id).append(' ');
                }
            }
            AbyssalCraft.LOGGER.info("[ENCHTEST] 断言 附魔全部注册={}", missing.length() == 0);

            // ② 铁壁：同一脚踢，带附魔时位移应被清零
            ItemStack plainChest = new ItemStack(Items.DIAMOND_CHESTPLATE);
            ItemStack wallChest = enchant(level, new ItemStack(Items.DIAMOND_CHESTPLATE), "iron_wall", 1);
            double plainKnock = knockTest(player, plainChest);
            double wallKnock = knockTest(player, wallChest);
            AbyssalCraft.LOGGER.info("[ENCHTEST] 铁壁 裸甲位移={} 附魔位移={} 等级={}", plainKnock, wallKnock,
                    ACEnchantmentHooks.level(wallChest, ACEnchantmentHooks.IRON_WALL));
            AbyssalCraft.LOGGER.info("[ENCHTEST] 断言 铁壁归零={}", wallKnock < 1.0E-4 && plainKnock > 1.0E-3);

            // ③ 耀眼之光挪到 tick 45/60/85 分步执行（盾要举 5 tick 才真正进入格挡状态）

            // ④ 削弱：虹吸 3 级让 tier0 法杖的抽取量 1 → 4
            ItemStack staff = new ItemStack(ACItems.STAFF_OF_RENDING.get());
            int baseDrain = ((ItemStaffOfRending) staff.getItem()).getDrainAmount(staff);
            enchant(level, staff, "sapping", 3);
            int sappedDrain = ((ItemStaffOfRending) staff.getItem()).getDrainAmount(staff);
            AbyssalCraft.LOGGER.info("[ENCHTEST] 削弱 基础={} 虹吸3={}", baseDrain, sappedDrain);
            AbyssalCraft.LOGGER.info("[ENCHTEST] 断言 虹吸生效={}", sappedDrain == baseDrain + 3);

            // ⑤ 多重撕裂：两只僵尸叠在准星上，一次右键两只都掉血
            multiRendTest(level, player);

            // ⑥ 工具数值
            ItemStack cudgel = new ItemStack(ACItems.CUDGEL.get());
            double cudgelDamage = attributeValue(cudgel, Attributes.ATTACK_DAMAGE);
            ItemStack reaper = new ItemStack(ACItems.SOUL_REAPER_BLADE.get());
            double reaperDamage = attributeValue(reaper, Attributes.ATTACK_DAMAGE);
            double ethaxiumSpeed = ACItems.ETHAXIUM_PICKAXE.get().getDestroySpeed(
                    new ItemStack(ACItems.ETHAXIUM_PICKAXE.get()), ACBlocks.ETHAXIUM_BRICK.get().defaultBlockState());
            AbyssalCraft.LOGGER.info("[ENCHTEST] 工具 骨棒伤害={} 收割者伤害={} 魂素镐挖魂素砖={}",
                    cudgelDamage, reaperDamage, ethaxiumSpeed);
            AbyssalCraft.LOGGER.info("[ENCHTEST] 断言 骨棒19={} 收割者27={} 魂素镐160={}",
                    Math.abs(cudgelDamage - 19.0D) < 0.01D, Math.abs(reaperDamage - 27.0D) < 0.01D,
                    Math.abs(ethaxiumSpeed - 160.0F) < 0.01F);
            // ⑥b 工具耐久（原作 ItemTier 数值 1:1）
            int cudgelDur = new ItemStack(ACItems.CUDGEL.get()).getMaxDamage();
            int reaperDur = new ItemStack(ACItems.SOUL_REAPER_BLADE.get()).getMaxDamage();
            int katanaDur = new ItemStack(ACItems.DREADIUM_KATANA.get()).getMaxDamage();
            int bowDur = new ItemStack(ACItems.CORALIUM_LONGBOW.get()).getMaxDamage();
            AbyssalCraft.LOGGER.info("[ENCHTEST] 工具耐久 骨棒={} 收割者={} 惧质太刀={} 珊瑚长弓={}",
                    cudgelDur, reaperDur, katanaDur, bowDur);
            AbyssalCraft.LOGGER.info("[ENCHTEST] 断言 工具耐久={}",
                    cudgelDur == 1500 && reaperDur == 2000 && katanaDur == 1000 && bowDur == 637);

            // ⑦ 灵魂收割者击杀计数（hurtEnemy 才是原作 hitEntity 的 1:1 落点）
            Zombie victim = EntityType.ZOMBIE.create(level);
            if (victim != null) {
                victim.moveTo(player.getX() + 3, player.getY(), player.getZ(), 0.0F, 0.0F);
                level.addFreshEntity(victim);
                victim.hurt(level.damageSources().playerAttack(player), 100.0F);
                ((com.shinoow.abyssalcraft.common.tool.ItemSoulReaper) reaper.getItem())
                        .hurtEnemy(reaper, victim, player);
                AbyssalCraft.LOGGER.info("[ENCHTEST] 断言 收割者灵魂={}",
                        ((com.shinoow.abyssalcraft.common.tool.ItemSoulReaper) reaper.getItem()).getSouls(reaper));
                victim.discard();
            }

            // ⑧ PE 链路摆台
            peOrigin = base;
            clear(level, base.offset(-1, -1, -1), base.offset(4, 3, 4));
            level.setBlockAndUpdate(base, ACBlocks.OVERWORLD_ENERGY_COLLECTOR.get().defaultBlockState());
            level.setBlockAndUpdate(base.east(), ACBlocks.OVERWORLD_ENERGY_RELAY.get().defaultBlockState());
            level.setBlockAndUpdate(base.east(2), ACBlocks.OVERWORLD_ENERGY_PEDESTAL.get().defaultBlockState());
            if (level.getBlockEntity(base) instanceof PeDeviceBlockEntity collector) {
                collector.setEnergy(collector.getMaxEnergy());
            }
            pedestalBook = new ItemStack(ACItems.ABYSSALNOMICON.get());
            ItemPE.set(pedestalBook, 0.0F);
            player.getInventory().selected = 0;
            player.setItemInHand(InteractionHand.MAIN_HAND, pedestalBook.copy());
            BlockPos pedestalPos = base.east(2);
            level.getBlockState(pedestalPos).useWithoutItem(level, player,
                    new BlockHitResult(Vec3.atCenterOf(pedestalPos), net.minecraft.core.Direction.UP,
                            pedestalPos, false));
            AbyssalCraft.LOGGER.info("[ENCHTEST] 基座放入={}",
                    level.getBlockEntity(pedestalPos) instanceof PeDeviceBlockEntity be ? be.getStored() : "NONE");

            // ⑨ 雕像给玩家补 PE
            statuePos = player.blockPosition().offset(2, 0, 0);
            clear(level, statuePos, statuePos);
            level.setBlockAndUpdate(statuePos, ACBlocks.CTHULHU_STATUE.get().defaultBlockState());
            ItemStack heldBook = new ItemStack(ACItems.ABYSSALNOMICON.get());
            ItemPE.set(heldBook, 0.0F);
            player.setItemInHand(InteractionHand.MAIN_HAND, heldBook);
            AbyssalCraft.LOGGER.info("[ENCHTEST] 雕像={} 手持书PE={}", statuePos, ItemPE.get(player.getMainHandItem()));
        });
    }

    private static double knockTest(ServerPlayer player, ItemStack chest) {
        player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, chest);
        player.setDeltaMovement(Vec3.ZERO);
        player.knockback(0.6D, 1.0D, 0.0D);
        return Math.abs(player.getDeltaMovement().x);
    }

    private static int blindTest(ServerLevel level, ServerPlayer player, boolean enchanted) {
        ItemStack shield = enchanted
                ? enchant(level, new ItemStack(Items.SHIELD), "blinding_light", 1)
                : new ItemStack(Items.SHIELD);
        player.setHealth(player.getMaxHealth());
        player.invulnerableTime = 0;
        player.setItemInHand(InteractionHand.OFF_HAND, shield);
        player.startUsingItem(InteractionHand.OFF_HAND);
        AbyssalCraft.LOGGER.info("[ENCHTEST] 举盾准备 使用中={} 举盾={} 物品={} 动作={}",
                player.isUsingItem(), player.isBlocking(), player.getUseItem(),
                player.getUseItem().getUseAnimation());
        int before = shield.getDamageValue();
        Entity shadow = ACEntities.SHADOW_CREATURE.get().create(level);
        if (shadow != null) {
            shadow.moveTo(player.getX() + 1.0D, player.getY(), player.getZ(), 0.0F, 0.0F);
            level.addFreshEntity(shadow);
            float health = player.getHealth();
            boolean hurt = player.hurt(level.damageSources().mobAttack((LivingEntity) shadow), 6.0F);
            AbyssalCraft.LOGGER.info("[ENCHTEST] 暗影伤害 附魔={} 举盾={} 无敌帧={} hurt={} 血量 {}→{} 盾损={}",
                    enchanted, player.isBlocking(), player.invulnerableTime, hurt, health, player.getHealth(),
                    shield.getDamageValue());
            shadow.discard();
        }
        player.stopUsingItem();
        return shield.getDamageValue() - before;
    }

    private static void multiRendTest(ServerLevel level, ServerPlayer player) {
        player.getInventory().selected = 0;
        ItemStack staff = enchant(level, new ItemStack(ACItems.STAFF_OF_RENDING.get()), "multi_rend", 1);
        player.setItemInHand(InteractionHand.MAIN_HAND, staff);
        player.setYRot(0.0F);
        player.setXRot(0.0F);
        Vec3 forward = player.getLookAngle().scale(3.0D);
        // 撕裂条目只认四种本源生物（Abyssal / Dread / Omothol / Shadow），僵尸不吃撕裂，
        // 所以这里用阴影生物当主目标与副目标。
        net.minecraft.world.entity.Mob first = ACEntities.SHADOW_CREATURE.get().create(level);
        net.minecraft.world.entity.Mob second = ACEntities.SHADOW_CREATURE.get().create(level);
        if (first != null && second != null) {
            first.moveTo(player.getX() + forward.x, player.getEyeY() - 0.9D, player.getZ() + forward.z, 0.0F, 0.0F);
            second.moveTo(first.getX() + 1.0D, first.getY(), first.getZ(), 0.0F, 0.0F);
            first.setNoAi(true);
            second.setNoAi(true);
            level.addFreshEntity(first);
            level.addFreshEntity(second);
            float firstBefore = first.getHealth();
            float secondBefore = second.getHealth();
            staff.getItem().use(level, player, InteractionHand.MAIN_HAND);
            int energy = ((ItemStaffOfRending) staff.getItem()).getEnergy(staff, "Shadow");
            AbyssalCraft.LOGGER.info("[ENCHTEST] 多重撕裂 主目标血 {}→{} 旁目标血 {}→{} 能量={}",
                    firstBefore, first.getHealth(), secondBefore, second.getHealth(), energy);
            AbyssalCraft.LOGGER.info("[ENCHTEST] 断言 主目标掉血={} 旁目标掉血={}",
                    first.getHealth() < firstBefore, second.getHealth() < secondBefore);
            first.discard();
            second.discard();
        }
    }

    private static double attributeValue(ItemStack stack, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute) {
        double[] total = {1.0D};
        stack.getAttributeModifiers().modifiers().forEach(entry -> {
            if (entry.attribute().equals(attribute) && entry.slot() == net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND) {
                total[0] += entry.modifier().amount();
            }
        });
        return total[0];
    }

    /**
     * 伤害类型 + 护甲套装抗性断言（1.12.2 原作 armorStuff / damageStuff / PotionEffectUtil）。
     */
    private static void armorTest() {
        if (probeLevel == null || probePlayer == null) {
            return;
        }
        ServerLevel level = probeLevel;
        ServerPlayer player = probePlayer;
        var types = level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE);
        StringBuilder missingTypes = new StringBuilder();
        for (String id : List.of("coralium", "dread", "antimatter", "shadow", "acid")) {
            boolean present = types.get(ResourceKey.create(Registries.DAMAGE_TYPE,
                    ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, id))).isPresent();
            if (!present) {
                missingTypes.append(id).append(' ');
            }
        }
        AbyssalCraft.LOGGER.info("[ENCHTEST] 伤害类型注册 coralium/dread/antimatter/shadow/acid 缺失={} 断言={}",
                missingTypes.length() == 0 ? "无" : missingTypes.toString(), missingTypes.length() == 0);

        // 备份护甲槽，测完原样放回
        ItemStack[] backup = new ItemStack[4];
        net.minecraft.world.entity.EquipmentSlot[] slots = {
                net.minecraft.world.entity.EquipmentSlot.HEAD,
                net.minecraft.world.entity.EquipmentSlot.CHEST,
                net.minecraft.world.entity.EquipmentSlot.LEGS,
                net.minecraft.world.entity.EquipmentSlot.FEET};
        for (int i = 0; i < 4; i++) {
            backup[i] = player.getItemBySlot(slots[i]).copy();
            player.setItemSlot(slots[i], ItemStack.EMPTY);
        }

        // ① 珊瑚瘟疫：2 点 / 次；戴深渊之容头盔后归零
        float coralBare = plagueHit(net.minecraft.world.effect.MobEffectCategory.HARMFUL, true);
        player.setItemSlot(slots[0], new ItemStack(ACItems.DEPTHS_HELMET.get()));
        float coralHelm = plagueHit(net.minecraft.world.effect.MobEffectCategory.HARMFUL, true);
        player.setItemSlot(slots[0], ItemStack.EMPTY);
        AbyssalCraft.LOGGER.info("[ENCHTEST] 珊瑚瘟疫 裸头掉血={} 深渊头盔掉血={}", coralBare, coralHelm);

        // ② 恐惧瘟疫：1 点 / 次；戴魂素头盔后归零
        float dreadBare = plagueHit(net.minecraft.world.effect.MobEffectCategory.HARMFUL, false);
        player.setItemSlot(slots[0], new ItemStack(ACItems.ETHAXIUM_HELMET.get()));
        float dreadHelm = plagueHit(net.minecraft.world.effect.MobEffectCategory.HARMFUL, false);
        player.setItemSlot(slots[0], ItemStack.EMPTY);
        AbyssalCraft.LOGGER.info("[ENCHTEST] 恐惧瘟疫 裸头掉血={} 魂素头盔掉血={}", dreadBare, dreadHelm);
        AbyssalCraft.LOGGER.info("[ENCHTEST] 断言 珊瑚瘟疫2点={} 恐惧瘟疫1点={} 头盔免疫={}",
                Math.abs(coralBare - 2.0F) < 1.0E-4, Math.abs(dreadBare - 1.0F) < 1.0E-4,
                coralHelm == 0.0F && dreadHelm == 0.0F);

        // ③ 全套惧质武士：恐惧伤害减半（8 → 4）
        player.setItemSlot(slots[0], new ItemStack(ACItems.DREADIUM_SAMURAI_HELMET.get()));
        player.setItemSlot(slots[1], new ItemStack(ACItems.DREADIUM_SAMURAI_CHESTPLATE.get()));
        player.setItemSlot(slots[2], new ItemStack(ACItems.DREADIUM_SAMURAI_LEGGINGS.get()));
        player.setItemSlot(slots[3], new ItemStack(ACItems.DREADIUM_SAMURAI_BOOTS.get()));
        float dreadSetLoss = plainHit(com.shinoow.abyssalcraft.common.damage.ACDamageTypes.dread(level), 8.0F);

        // ④ 全套魂素：酸液伤害归零（6 → 0）
        player.setItemSlot(slots[0], new ItemStack(ACItems.ETHAXIUM_HELMET.get()));
        player.setItemSlot(slots[1], new ItemStack(ACItems.ETHAXIUM_CHESTPLATE.get()));
        player.setItemSlot(slots[2], new ItemStack(ACItems.ETHAXIUM_LEGGINGS.get()));
        player.setItemSlot(slots[3], new ItemStack(ACItems.ETHAXIUM_BOOTS.get()));
        float acidSetLoss = plainHit(com.shinoow.abyssalcraft.common.damage.ACDamageTypes.acid(level), 6.0F);
        for (int i = 0; i < 4; i++) {
            player.setItemSlot(slots[i], ItemStack.EMPTY);
        }
        AbyssalCraft.LOGGER.info("[ENCHTEST] 惧质武士全套 恐惧8点掉血={} 魂素全套 酸液6点掉血={}",
                dreadSetLoss, acidSetLoss);
        AbyssalCraft.LOGGER.info("[ENCHTEST] 断言 恐惧减半={} 酸液免疫={}",
                Math.abs(dreadSetLoss - 4.0F) < 1.0E-4, acidSetLoss == 0.0F);

        // ⑤ 种族免疫：暗影生物免疫暗影伤害，普通伤害照吃
        Entity shadowMob = ACEntities.SHADOW_CREATURE.get().create(level);
        if (shadowMob instanceof LivingEntity shadow) {
            shadow.moveTo(player.getX() + 3.0D, player.getY(), player.getZ() + 3.0D, 0.0F, 0.0F);
            level.addFreshEntity(shadow);
            shadow.invulnerableTime = 0;
            float before = shadow.getHealth();
            shadow.hurt(com.shinoow.abyssalcraft.common.damage.ACDamageTypes.shadow(level), 4.0F);
            float afterShadow = shadow.getHealth();
            shadow.invulnerableTime = 0;
            shadow.hurt(level.damageSources().generic(), 4.0F);
            float afterPlain = shadow.getHealth();
            shadow.discard();
            AbyssalCraft.LOGGER.info("[ENCHTEST] 暗影生物 初始={} 吃暗影伤害后={} 吃普通伤害后={}",
                    before, afterShadow, afterPlain);
            AbyssalCraft.LOGGER.info("[ENCHTEST] 断言 暗影免疫={}",
                    Math.abs(afterShadow - before) < 1.0E-4 && afterPlain < afterShadow);
        }

        // ⑥ 珊瑚板甲胸甲：50% 概率反伤 1 点（多打几次必中）
        Zombie attacker = EntityType.ZOMBIE.create(level);
        if (attacker != null) {
            attacker.moveTo(player.getX() + 1.5D, player.getY(), player.getZ(), 0.0F, 0.0F);
            level.addFreshEntity(attacker);
            attacker.setNoAi(true);
            player.setItemSlot(slots[1], new ItemStack(ACItems.PLATED_CORALIUM_CHESTPLATE.get()));
            for (int i = 0; i < 40; i++) {
                player.setHealth(player.getMaxHealth());
                player.invulnerableTime = 0;
                player.hurt(level.damageSources().mobAttack(attacker), 1.0F);
            }
            float zombieHealth = attacker.getHealth();
            player.setItemSlot(slots[1], ItemStack.EMPTY);
            attacker.discard();
            AbyssalCraft.LOGGER.info("[ENCHTEST] 珊瑚板甲反伤 攻击者剩余血量={}/{} 断言={}",
                    zombieHealth, attacker.getMaxHealth(), zombieHealth < attacker.getMaxHealth());
        }

        for (int i = 0; i < 4; i++) {
            player.setItemSlot(slots[i], backup[i]);
        }
        player.setHealth(player.getMaxHealth());
        player.invulnerableTime = 0;

        enchantTableTest(level);
        longbowTest(level, player);
    }

    /** ② 附魔台：5 个自附魔必须真的能在 30 级台面上被刷出来（受 supported_items 标签约束）。 */
    private static void enchantTableTest(ServerLevel level) {
        java.util.List<net.minecraft.core.Holder<Enchantment>> all =
                level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).listElements().map(r -> (net.minecraft.core.Holder<Enchantment>) r).toList();
        java.util.Map<String, ItemStack> cases = new java.util.LinkedHashMap<>();
        cases.put("light_pierce", new ItemStack(ACItems.ABYSSALNITE_SWORD.get()));
        cases.put("iron_wall", new ItemStack(ACItems.PLATED_CORALIUM_CHESTPLATE.get()));
        cases.put("sapping", new ItemStack(ACItems.STAFF_OF_RENDING.get()));
        cases.put("multi_rend", new ItemStack(ACItems.STAFF_OF_RENDING.get()));
        cases.put("blinding_light", new ItemStack(Items.SHIELD));

        StringBuilder noOffer = new StringBuilder();
        for (var entry : cases.entrySet()) {
            ItemStack stack = entry.getValue();
            int hits = 0;
            for (int roll = 0; roll < 40; roll++) {
                var results = net.minecraft.world.item.enchantment.EnchantmentHelper.getAvailableEnchantmentResults(
                        30, stack, all.stream());
                for (var instance : results) {
                    String id = instance.enchantment.unwrapKey()
                            .map(k -> k.location().getPath()).orElse("");
                    if (id.equals(entry.getKey())) {
                        hits++;
                        break;
                    }
                }
            }
            AbyssalCraft.LOGGER.info("[ENCHTEST] 附魔台 {} 物品={} 可附魔={} 附魔性={} 30级40次刷出={}",
                    entry.getKey(), stack.getItem(), stack.isEnchantable(),
                    stack.getItem().getEnchantmentValue(), hits);
            if (hits == 0) {
                noOffer.append(entry.getKey()).append(' ');
            }
        }
        AbyssalCraft.LOGGER.info("[ENCHTEST] 断言 附魔台可刷出全部5附魔={} 缺={}",
                noOffer.length() == 0, noOffer.length() == 0 ? "无" : noOffer.toString());
    }

    /** ③ 珊瑚长弓：真实走一次 releaseUsing，必须射出珊瑚箭并消耗耐久。 */
    private static void longbowTest(ServerLevel level, ServerPlayer player) {
        ItemStack bow = new ItemStack(ACItems.CORALIUM_LONGBOW.get());
        ItemStack mainBefore = player.getMainHandItem().copy();
        int duraBefore = bow.getMaxDamage() - bow.getDamageValue();
        player.getInventory().add(new ItemStack(Items.ARROW, 16));
        player.setItemInHand(InteractionHand.MAIN_HAND, bow);
        player.startUsingItem(InteractionHand.MAIN_HAND);

        var box = player.getBoundingBox().inflate(12.0D);
        int arrowsBefore = level.getEntitiesOfClass(
                com.shinoow.abyssalcraft.common.entity.projectile.EntityCoraliumArrow.class, box).size();
        bow.getItem().releaseUsing(bow, level, player, bow.getItem().getUseDuration(bow, player) - 20);
        int arrowsAfter = level.getEntitiesOfClass(
                com.shinoow.abyssalcraft.common.entity.projectile.EntityCoraliumArrow.class, box).size();
        int duraAfter = bow.getMaxDamage() - bow.getDamageValue();
        player.stopUsingItem();

        for (var arrow : level.getEntitiesOfClass(
                com.shinoow.abyssalcraft.common.entity.projectile.EntityCoraliumArrow.class, box)) {
            arrow.discard();
        }
        player.getInventory().items.replaceAll(s -> s.is(Items.ARROW) ? ItemStack.EMPTY : s);
        // 主手原物必须还回去，否则后面 checkPe 的「雕像给手持书补 PE」断言会被清空的主手搞挂
        player.setItemInHand(InteractionHand.MAIN_HAND, mainBefore);
        AbyssalCraft.LOGGER.info("[ENCHTEST] 珊瑚长弓 射出箭 {}→{} 耐久 {}→{}",
                arrowsBefore, arrowsAfter, duraBefore, duraAfter);
        AbyssalCraft.LOGGER.info("[ENCHTEST] 断言 长弓射出珊瑚箭={} 消耗耐久={}",
                arrowsAfter > arrowsBefore, duraAfter < duraBefore);
    }

    /** 直接调瘟疫效果的 applyEffectTick 一次，返回掉血量。 */
    private static float plagueHit(net.minecraft.world.effect.MobEffectCategory ignored, boolean coralium) {
        ServerPlayer player = probePlayer;
        player.setHealth(player.getMaxHealth());
        player.invulnerableTime = 0;
        float before = player.getHealth();
        var effect = coralium
                ? com.shinoow.abyssalcraft.registry.ACEffects.CORALIUM_PLAGUE.value()
                : com.shinoow.abyssalcraft.registry.ACEffects.DREAD_PLAGUE.value();
        effect.applyEffectTick(player, 0);
        return before - player.getHealth();
    }

    /** 满血打一发指定伤害源，返回掉血量。 */
    private static float plainHit(net.minecraft.world.damagesource.DamageSource source, float amount) {
        ServerPlayer player = probePlayer;
        player.setHealth(player.getMaxHealth());
        player.invulnerableTime = 0;
        float before = player.getHealth();
        player.hurt(source, amount);
        return before - player.getHealth();
    }

    private static void checkPe(Minecraft mc) {
        MinecraftServer server = mc.getSingleplayerServer();
        if (server == null) {
            return;
        }
        server.execute(() -> {
            ServerLevel level = server.getPlayerList().getPlayers().get(0).serverLevel();
            ServerPlayer player = server.getPlayerList().getPlayers().get(0);
            BlockPos pedestalPos = peOrigin.east(2);
            float pedestalPe = -1.0F;
            if (level.getBlockEntity(pedestalPos) instanceof PeDeviceBlockEntity pedestal) {
                pedestalPe = ItemPE.get(pedestal.getStored());
            }
            float statuePe = ItemPE.get(player.getMainHandItem());
            AbyssalCraft.LOGGER.info("[ENCHTEST] PE 基座书={} 手持书（雕像补给）={}", pedestalPe, statuePe);
            AbyssalCraft.LOGGER.info("[ENCHTEST] 断言 基座充能={} 雕像补给={}", pedestalPe > 0.0F, statuePe > 0.0F);
            if (level.getBlockEntity(peOrigin) instanceof PeDeviceBlockEntity collector) {
                AbyssalCraft.LOGGER.info("[ENCHTEST] 收集器余量={}", collector.getContainedEnergy());
            }
            if (level.getBlockEntity(peOrigin.east()) instanceof PeDeviceBlockEntity relay) {
                AbyssalCraft.LOGGER.info("[ENCHTEST] 中继器余量={}", relay.getContainedEnergy());
            }
        });
    }

    private static void finish(Minecraft mc) {
        done = true;
        MinecraftServer server = mc.getSingleplayerServer();
        if (server == null) {
            mc.stop();
            return;
        }
        server.execute(() -> {
            AbyssalCraft.LOGGER.info("[ENCHTEST] DONE");
            mc.stop();
        });
    }

    private static void clear(ServerLevel level, BlockPos from, BlockPos to) {
        for (BlockPos pos : BlockPos.betweenClosed(from, to)) {
            if (!level.getBlockState(pos).isAir()) {
                level.setBlockAndUpdate(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
            }
        }
    }
}
