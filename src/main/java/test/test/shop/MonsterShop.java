package test.test.shop;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public class MonsterShop {

    public static void open(Player player) {
        Holder holder = new Holder();
        Inventory inventory = holder.getInventory();

        for (ShopProduct product : ShopProduct.values()) {
            inventory.setItem(product.getSlot(), product.createDisplayItem());
        }

        player.openInventory(inventory);
    }

    public static class Holder implements InventoryHolder {

        private final Inventory inventory;

        public Holder() {
            this.inventory = Bukkit.createInventory(this, 27, Component.text("몬스터 상점"));
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }
}