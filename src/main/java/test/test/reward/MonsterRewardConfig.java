package test.test.reward;

import org.bukkit.entity.EntityType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.ThreadLocalRandom;

public class MonsterRewardConfig {

    private static JavaPlugin plugin;

    public static void init(JavaPlugin javaPlugin) {
        plugin = javaPlugin;
    }

    public static int getRandomCoinAmount(EntityType entityType) {
        String path = "monster-rewards." + entityType.name();

        boolean enabled = plugin.getConfig().getBoolean(path + ".enabled", false);

        if (!enabled) {
            return 0;
        }

        double chance = plugin.getConfig().getDouble(path + ".chance", 100.0);
        double roll = ThreadLocalRandom.current().nextDouble(100.0);

        if (roll >= chance) {
            return 0;
        }

        int min = plugin.getConfig().getInt(path + ".coin-min", 0);
        int max = plugin.getConfig().getInt(path + ".coin-max", min);

        if (min <= 0 || max <= 0) {
            return 0;
        }

        if (max < min) {
            int temp = min;
            min = max;
            max = temp;
        }

        return ThreadLocalRandom.current().nextInt(min, max + 1);
    }

    public static String getDisplayName(EntityType entityType) {
        String path = "monster-rewards." + entityType.name() + ".display-name";
        return plugin.getConfig().getString(path, entityType.name());
    }
}