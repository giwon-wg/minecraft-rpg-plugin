package test.test.shop;

import org.bukkit.plugin.java.JavaPlugin;

public class ShopConfig {

    private static JavaPlugin plugin;

    public static void init(JavaPlugin javaPlugin) {
        plugin = javaPlugin;
    }

    public static int getPrice(ShopProduct product) {
        String path = "shop-products." + product.getConfigKey() + ".price";
        return plugin.getConfig().getInt(path, product.getDefaultCost());
    }
}