package test.test.item;

import org.bukkit.Material;

public enum MagicStoneGrade {

    LOWEST(
            "LOWEST",
            "§7최하급 마석",
            Material.GRAY_DYE,
            5,
            60.0
    ),

    LOW(
            "LOW",
            "§f하급 마석",
            Material.WHITE_DYE,
            20,
            25.0
    ),

    MIDDLE(
            "MIDDLE",
            "§a중급 마석",
            Material.LIME_DYE,
            100,
            11.0
    ),

    HIGH(
            "HIGH",
            "§9상급 마석",
            Material.LAPIS_LAZULI,
            500,
            3.5
    ),

    HIGHEST(
            "HIGHEST",
            "§5최상급 마석",
            Material.AMETHYST_SHARD,
            10000,
            0.5
    );

    private final String configKey;
    private final String defaultDisplayName;
    private final Material material;
    private final int defaultSellPriceCopper;
    private final double defaultChance;

    MagicStoneGrade(
            String configKey,
            String defaultDisplayName,
            Material material,
            int defaultSellPriceCopper,
            double defaultChance
    ) {
        this.configKey = configKey;
        this.defaultDisplayName = defaultDisplayName;
        this.material = material;
        this.defaultSellPriceCopper = defaultSellPriceCopper;
        this.defaultChance = defaultChance;
    }

    public String getConfigKey() {
        return configKey;
    }

    public String getDefaultDisplayName() {
        return defaultDisplayName;
    }

    public Material getMaterial() {
        return material;
    }

    public int getDefaultSellPriceCopper() {
        return defaultSellPriceCopper;
    }

    public double getDefaultChance() {
        return defaultChance;
    }
}