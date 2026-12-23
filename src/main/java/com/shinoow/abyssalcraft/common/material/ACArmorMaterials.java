package com.shinoow.abyssalcraft.common.material;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.registry.ACItems;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 七套护甲材质，防御点 / 韧性 / 附魔取自原作 {@code AbyssalCraftAPI}：
 * 渊素 35 [3,6,8,3] 韧性 1、精炼珊瑚 37 [3,6,8,3] 1、珊瑚板 55 [4,7,9,4] 3、
 * 深海 33 [3,6,8,3] 1.5、惧质 40 [3,6,8,3] 1、惧质武士 45 [3,6,8,3] 1.5、
 * 魂素 50 [3,6,8,3] 2。
 * <p>
 * 1.21.1 的护甲层贴图走 {@code textures/models/armor/<name>_layer_1.png}（头盔/胸甲/靴子）
 * 与 {@code _layer_2.png}（护腿），对应原作 {@code textures/armor/<name>_1.png}/{@code _2.png}。
 */
public final class ACArmorMaterials {

    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, AbyssalCraft.MOD_ID);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> ABYSSALNITE =
            armor("abyssalnite", 35, 3, 6, 8, 3, 13, 1.0F,
                    () -> Ingredient.of(ACItems.ABYSSALNITE_INGOT.get()));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> REFINED_CORALIUM =
            armor("coralium", 37, 3, 6, 8, 3, 14, 1.0F,
                    () -> Ingredient.of(ACItems.REFINED_CORALIUM_INGOT.get()));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> PLATED_CORALIUM =
            armor("coraliump", 55, 4, 7, 9, 4, 14, 3.0F,
                    () -> Ingredient.of(ACItems.CORALIUM_PLATE.get()));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> DEPTHS =
            armor("depths", 33, 3, 6, 8, 3, 25, 1.5F,
                    () -> Ingredient.of(ACItems.CORALIUM_GEM_CLUSTERS.get(7).get()));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> DREADIUM =
            armor("dreadium", 40, 3, 6, 8, 3, 15, 1.0F,
                    () -> Ingredient.of(ACItems.DREADIUM_INGOT.get()));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> DREADIUM_SAMURAI =
            armor("dreadiums", 45, 3, 6, 8, 3, 20, 1.5F,
                    () -> Ingredient.of(ACItems.DREAD_PLATE.get()));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> ETHAXIUM =
            armor("ethaxium", 50, 3, 6, 8, 3, 25, 2.0F,
                    () -> Ingredient.of(ACItems.ETHAXIUM_INGOT.get()));

    private ACArmorMaterials() {}

    private static DeferredHolder<ArmorMaterial, ArmorMaterial> armor(
            String name, int durability, int boots, int legs, int chest, int helmet,
            int enchantment, float toughness, Supplier<Ingredient> repair) {
        Map<ArmorItem.Type, Integer> defense = Map.of(
                ArmorItem.Type.BOOTS, boots,
                ArmorItem.Type.LEGGINGS, legs,
                ArmorItem.Type.CHESTPLATE, chest,
                ArmorItem.Type.HELMET, helmet);
        return ARMOR_MATERIALS.register(name, () -> new ArmorMaterial(
                defense,
                enchantment,
                SoundEvents.ARMOR_EQUIP_IRON,
                repair,
                List.of(new ArmorMaterial.Layer(
                        ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, name))),
                toughness,
                0.0F));
    }

    public static void register(IEventBus modBus) {
        ARMOR_MATERIALS.register(modBus);
    }
}
