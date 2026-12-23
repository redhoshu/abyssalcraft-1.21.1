package com.shinoow.abyssalcraft.common.structure;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.api.energy.structure.IPlaceOfPower;
import com.shinoow.abyssalcraft.api.energy.structure.StructureHandler;

/**
 * 内置能量之地列表（原作 {@code common/structures/pe}）。
 * <p>
 * 结构与方块绑定，必须在注册完成后再构造，所以由主类在 {@code FMLCommonSetupEvent} 里调用。
 */
public final class ACStructures {

    public static final IPlaceOfPower BASIC = new BasicStructure();
    public static final IPlaceOfPower ARCHWAY = new ArchwayStructure();
    public static final IPlaceOfPower TOTEMPOLE = new TotemPoleStructure();
    public static final IPlaceOfPower RITUAL_ALTAR = new RitualAltarStructure();

    private ACStructures() {}

    public static void init() {
        StructureHandler.instance().register(BASIC);
        StructureHandler.instance().register(ARCHWAY);
        StructureHandler.instance().register(TOTEMPOLE);
        RitualAltarStructure.bootstrap();
        StructureHandler.instance().register(RITUAL_ALTAR);
        AbyssalCraft.LOGGER.info("[AbyssalCraft] 已注册 {} 个能量之地", StructureHandler.instance().getAll().size());
    }
}
