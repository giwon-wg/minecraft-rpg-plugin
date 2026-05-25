package test.test.item;

import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.ThreadLocalRandom;

public class MagicStoneConfig {

    private static JavaPlugin plugin;

    public static void init(JavaPlugin javaPlugin) {
        plugin = javaPlugin;
    }

    public static String getDisplayName(MagicStoneGrade grade) {
        String path = "magic-stones." + grade.getConfigKey() + ".display-name";
        return plugin.getConfig().getString(path, grade.getDefaultDisplayName());
    }

    public static int getSellPriceCopper(MagicStoneGrade grade) {
        String path = "magic-stones." + grade.getConfigKey() + ".sell-price-copper";
        return plugin.getConfig().getInt(path, grade.getDefaultSellPriceCopper());
    }

    public static double getChance(MagicStoneGrade grade) {
        String path = "magic-stones." + grade.getConfigKey() + ".chance";
        return plugin.getConfig().getDouble(path, grade.getDefaultChance());
    }

    public static MagicStoneGrade rollGrade() {
        double totalChance = 0.0;

        for (MagicStoneGrade grade : MagicStoneGrade.values()) {
            totalChance += Math.max(0.0, getChance(grade));
        }

        if (totalChance <= 0) {
            return null;
        }

        double roll = ThreadLocalRandom.current().nextDouble(totalChance);
        double current = 0.0;

        for (MagicStoneGrade grade : MagicStoneGrade.values()) {
            current += Math.max(0.0, getChance(grade));

            if (roll < current) {
                return grade;
            }
        }

        return MagicStoneGrade.LOWEST;
    }
}