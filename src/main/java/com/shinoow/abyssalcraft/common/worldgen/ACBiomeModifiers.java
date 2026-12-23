package com.shinoow.abyssalcraft.common.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.config.ACConfig;
import com.shinoow.abyssalcraft.registry.ACEntities;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.List;

/**
 * 用配置驱动的刷怪注入，对齐原作 {@code EntityHandler} 里用
 * {@code evilAnimalSpawnWeight} / {@code demonAnimalSpawnWeight} / {@code darkOffspringSpawnWeight}
 * 注册刷怪的那几段。
 *
 * <p>1.21 的刷怪权重写在群系 JSON 里，读不到配置；这里做成 biome modifier，
 * 在群系加载时按配置现算权重（配置为 0 就完全不注入，等价原作 {@code if(weight > 0)}）。</p>
 */
public final class ACBiomeModifiers {

    public static final DeferredRegister<MapCodec<? extends BiomeModifier>> SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, AbyssalCraft.MOD_ID);

    public static final DeferredHolder<MapCodec<? extends BiomeModifier>, MapCodec<ConfigSpawnModifier>> CONFIG_SPAWNS =
            SERIALIZERS.register("config_spawns", () -> ConfigSpawnModifier.CODEC);

    public static void register(IEventBus modBus) {
        SERIALIZERS.register(modBus);
    }

    private ACBiomeModifiers() {}

    /** 配置驱动的刷怪注入器。 */
    public record ConfigSpawnModifier(Group group, HolderSet<Biome> biomes) implements BiomeModifier {

        /** 原作的四段刷怪注册。 */
        public enum Group implements StringRepresentable {
            /** 主世界邪恶动物（猪/牛/鸡/羊），权重 evilAnimalSpawnWeight。 */
            EVIL_ANIMAL("evil_animal"),
            /** 下界恶魔动物（猪/牛/鸡/羊），权重 demonAnimalSpawnWeight。 */
            DEMON_ANIMAL("demon_animal"),
            /** 森林里的黑暗子嗣，权重 darkOffspringSpawnWeight。 */
            DARK_OFFSPRING("dark_offspring"),
            /** 黑暗森林/黑森林里的黑暗子嗣，权重 ×2（原作明写翻倍）。 */
            DARK_OFFSPRING_DOUBLE("dark_offspring_double"),
            /** 深渊食尸鬼：按生物群系字典（水域/海滩/沼泽）刷，仅当配置开启。 */
            DEPTHS_GHOUL_DICT("depths_ghoul_dict"),
            /** 深渊食尸鬼：固定群系列表刷，仅当配置关闭字典模式。 */
            DEPTHS_GHOUL_FIXED("depths_ghoul_fixed"),
            /** 食尸鬼：平原/沙漠/针叶林/热带草原，原作固定注册。 */
            GHOUL("ghoul"),
            /** 深渊僵尸：按生物群系字典刷，仅当配置开启。 */
            ABYSSAL_ZOMBIE_DICT("abyssal_zombie_dict"),
            /** 深渊僵尸：固定群系列表刷，仅当配置关闭字典模式。 */
            ABYSSAL_ZOMBIE_FIXED("abyssal_zombie_fixed"),
            /** 净化刷怪模式的修格斯（小/普通/大，权重 3/3/1）。 */
            PURGE_LESSER_SHOGGOTH("purge_lesser_shoggoth"),
            PURGE_SHOGGOTH("purge_shoggoth"),
            PURGE_GREATER_SHOGGOTH("purge_greater_shoggoth"),
            /** 荒原系的幽魂龙仆从（原作 {@code !ACConfig.no_spectral_dragons} 时才注册）。 */
            DRAGON_MINION("dragon_minion");

            private final String name;

            Group(String name) {
                this.name = name;
            }

            @Override
            public String getSerializedName() {
                return name;
            }
        }

        public static final MapCodec<ConfigSpawnModifier> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                StringRepresentable.fromEnum(Group::values).fieldOf("group").forGetter(ConfigSpawnModifier::group),
                RegistryCodecs.homogeneousList(Registries.BIOME).fieldOf("biomes").forGetter(ConfigSpawnModifier::biomes)
        ).apply(instance, ConfigSpawnModifier::new));

        @Override
        public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
            if (phase != Phase.ADD || !biomes.contains(biome)) {
                return;
            }
            int weight = weight();
            if (weight <= 0) {
                return;
            }
            for (EntityType<?> type : entities()) {
                builder.getMobSpawnSettings().addSpawn(MobCategory.MONSTER,
                        new MobSpawnSettings.SpawnerData(type, weight, minCount(), maxCount()));
            }
        }

        /** 当前配置下的权重（含黑暗子嗣的 ×2 规则）。 */
        public int weight() {
            return switch (group) {
                case EVIL_ANIMAL -> ACConfig.evilAnimalSpawnWeight();
                case DEMON_ANIMAL -> ACConfig.demonAnimalSpawnWeight();
                case DARK_OFFSPRING -> ACConfig.darkOffspringSpawnWeight();
                case DARK_OFFSPRING_DOUBLE -> ACConfig.darkOffspringSpawnWeight() * 2;
                case DEPTHS_GHOUL_DICT -> ACConfig.depthsGhoulBiomeDictSpawn() ? 1 : 0;
                case DEPTHS_GHOUL_FIXED -> ACConfig.depthsGhoulBiomeDictSpawn() ? 0 : 1;
                case GHOUL -> 1;
                case ABYSSAL_ZOMBIE_DICT -> ACConfig.abyssalZombieBiomeDictSpawn() ? 10 : 0;
                case ABYSSAL_ZOMBIE_FIXED -> ACConfig.abyssalZombieBiomeDictSpawn() ? 0 : 10;
                case PURGE_LESSER_SHOGGOTH, PURGE_SHOGGOTH -> ACConfig.purgeMobSpawns() ? 3 : 0;
                case PURGE_GREATER_SHOGGOTH -> ACConfig.purgeMobSpawns() ? 1 : 0;
                case DRAGON_MINION -> ACConfig.noSpectralDragons() ? 0 : 1;
            };
        }

        /** 每组每次刷出的数量下限（原作 addSpawn 的 min/max）。 */
        private int minCount() {
            return switch (group) {
                case DRAGON_MINION -> 0;
                default -> 1;
            };
        }

        /** 每组每次刷出的数量上限（修格斯系原作是 1~1）。 */
        private int maxCount() {
            return switch (group) {
                case PURGE_LESSER_SHOGGOTH, PURGE_SHOGGOTH, PURGE_GREATER_SHOGGOTH, DRAGON_MINION -> 1;
                default -> 3;
            };
        }

        private List<EntityType<?>> entities() {
            return switch (group) {
                case EVIL_ANIMAL -> List.of(ACEntities.EVIL_PIG.get(), ACEntities.EVIL_COW.get(),
                        ACEntities.EVIL_CHICKEN.get(), ACEntities.EVIL_SHEEP.get());
                case DEMON_ANIMAL -> List.of(ACEntities.DEMON_PIG.get(), ACEntities.DEMON_COW.get(),
                        ACEntities.DEMON_CHICKEN.get(), ACEntities.DEMON_SHEEP.get());
                case DARK_OFFSPRING, DARK_OFFSPRING_DOUBLE -> List.of(ACEntities.SHUB_OFFSPRING.get());
                case DEPTHS_GHOUL_DICT, DEPTHS_GHOUL_FIXED -> List.of(ACEntities.DEPTHS_GHOUL.get());
                case GHOUL -> List.of(ACEntities.GHOUL.get());
                case ABYSSAL_ZOMBIE_DICT, ABYSSAL_ZOMBIE_FIXED -> List.of(ACEntities.ABYSSAL_ZOMBIE.get());
                case PURGE_LESSER_SHOGGOTH -> List.of(ACEntities.LESSER_SHOGGOTH.get());
                case PURGE_SHOGGOTH -> List.of(ACEntities.SHOGGOTH.get());
                case PURGE_GREATER_SHOGGOTH -> List.of(ACEntities.GREATER_SHOGGOTH.get());
                case DRAGON_MINION -> List.of(ACEntities.DRAGON_MINION.get());
            };
        }

        @Override
        public MapCodec<? extends BiomeModifier> codec() {
            return CODEC;
        }
    }
}
