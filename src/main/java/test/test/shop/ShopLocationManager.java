package test.test.shop;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.plugin.java.JavaPlugin;

public class ShopLocationManager {

    private final JavaPlugin plugin;

    public ShopLocationManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void setShopBlock(Location location) {
        plugin.getConfig().set("shop.world", location.getWorld().getName());
        plugin.getConfig().set("shop.x", location.getBlockX());
        plugin.getConfig().set("shop.y", location.getBlockY());
        plugin.getConfig().set("shop.z", location.getBlockZ());

        plugin.saveConfig();
    }

    public boolean isShopBlock(Block block) {
        if (!plugin.getConfig().contains("shop.world")) {
            return false;
        }

        String world = plugin.getConfig().getString("shop.world");
        int x = plugin.getConfig().getInt("shop.x");
        int y = plugin.getConfig().getInt("shop.y");
        int z = plugin.getConfig().getInt("shop.z");

        return block.getWorld().getName().equals(world)
                && block.getX() == x
                && block.getY() == y
                && block.getZ() == z;
    }

    public void clearShopBlock() {
        plugin.getConfig().set("shop", null);
        plugin.saveConfig();
    }
}