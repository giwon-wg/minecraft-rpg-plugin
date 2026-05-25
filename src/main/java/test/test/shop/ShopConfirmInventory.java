package test.test.shop;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class ShopConfirmInventory {

    public static final int CONFIRM_SLOT = 11;
    public static final int PRODUCT_SLOT = 13;
    public static final int CANCEL_SLOT = 15;

    public static void open(Player player, ShopProduct product) {
        Holder holder = new Holder(product);
        Inventory inventory = holder.getInventory();

        fillBackground(inventory);

        inventory.setItem(CONFIRM_SLOT, createConfirmButton(product));
        inventory.setItem(PRODUCT_SLOT, product.createDisplayItem());
        inventory.setItem(CANCEL_SLOT, createCancelButton());

        player.openInventory(inventory);
    }

    private static void fillBackground(Inventory inventory) {
        ItemStack background = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);

        ItemMeta meta = background.getItemMeta();
        meta.setDisplayName(" ");
        background.setItemMeta(meta);

        for (int i = 0; i < inventory.getSize(); i++) {
            inventory.setItem(i, background);
        }
    }

    private static ItemStack createConfirmButton(ShopProduct product) {
        ItemStack item = new ItemStack(Material.EMERALD_BLOCK);

        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName("§a구매 확정");
        meta.setLore(List.of(
                "§7이 아이템을 구매합니다.",
                "",
                "§f상품: " + product.getDisplayName(),
                "§e가격: 몬스터 코인 " + product.getCost() + "개",
                "",
                "§a클릭하여 구매"
        ));

        item.setItemMeta(meta);
        return item;
    }

    private static ItemStack createCancelButton() {
        ItemStack item = new ItemStack(Material.BARRIER);

        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName("§c구매 취소");
        meta.setLore(List.of(
                "§7구매하지 않고 상점으로 돌아갑니다.",
                "",
                "§c클릭하여 취소"
        ));

        item.setItemMeta(meta);
        return item;
    }

    public static class Holder implements InventoryHolder {

        private final Inventory inventory;
        private final ShopProduct product;

        public Holder(ShopProduct product) {
            this.product = product;
            this.inventory = Bukkit.createInventory(this, 27, Component.text("구매 확인"));
        }

        public ShopProduct getProduct() {
            return product;
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }
}