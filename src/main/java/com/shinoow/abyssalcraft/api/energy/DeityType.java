package com.shinoow.abyssalcraft.api.energy;

/**
 * 神祇类型（原作 {@code EnergyEnum.DeityType}）。
 * <p>
 * 符咒上的神祇决定它能驱动哪一尊雕像；神祇与雕像一致时增幅数值更高。
 */
public enum DeityType {

    CTHULHU("cthulhu", "克苏鲁"),
    HASTUR("hastur", "哈斯塔"),
    JZAHAR("jzahar", "扎哈尔"),
    AZATHOTH("azathoth", "阿撒托斯"),
    NYARLATHOTEP("nyarlathotep", "奈亚拉托提普"),
    YOGSOTHOTH("yogsothoth", "犹格·索托斯"),
    SHUBNIGGURATH("shubniggurath", "莎布·尼古拉丝");

    private final String unlocalizedName;
    private final String chineseName;

    DeityType(String unlocalizedName, String chineseName) {
        this.unlocalizedName = unlocalizedName;
        this.chineseName = chineseName;
    }

    public String getUnlocalizedName() {
        return unlocalizedName;
    }

    public String getChineseName() {
        return chineseName;
    }

    /** 语言键，例如 {@code ac.deity.cthulhu}。 */
    public String getTranslationKey() {
        return "ac.deity." + unlocalizedName;
    }
}
