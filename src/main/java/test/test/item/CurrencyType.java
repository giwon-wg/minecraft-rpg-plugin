package test.test.item;

import org.bukkit.Material;

public enum CurrencyType {

    COPPER(
            "copper",
            "§c동화",
            Material.COPPER_INGOT,
            1
    ),

    SILVER(
            "silver",
            "§f은화",
            Material.IRON_NUGGET,
            100
    ),

    GOLD(
            "gold",
            "§6금화",
            Material.GOLD_NUGGET,
            10000
    );

    private final String key;
    private final String displayName;
    private final Material material;
    private final int copperValue;

    CurrencyType(String key, String displayName, Material material, int copperValue) {
        this.key = key;
        this.displayName = displayName;
        this.material = material;
        this.copperValue = copperValue;
    }

    public String getKey() {
        return key;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Material getMaterial() {
        return material;
    }

    public int getCopperValue() {
        return copperValue;
    }
}