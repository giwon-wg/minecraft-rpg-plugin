package test.test.exchange;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import test.test.item.CurrencyItem;

import java.util.List;

public class MagicStoneExchangeInventory {

    public static final int SELL_ALL_SLOT = 13;

    public static void open(Player player) {
        Holder holder = new Holder();
        Inventory inventory = holder.getInventory();

        fillBackground(inventory);
        inventory.setItem(SELL_ALL_SLOT, createSellAllButton(player));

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

    private static ItemStack createSellAllButton(Player player) {
        int totalCopper = MagicStoneExchangeService.calculateSellCopper(player);

        ItemStack item = new ItemStack(Material.AMETHYST_SHARD);

        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName("§d마석 전체 판매");
        meta.setLore(List.of(
                "§7인벤토리에 있는 모든 마석을 판매합니다.",
                "",
                "§f예상 판매 금액:",
                CurrencyItem.formatCopper(totalCopper),
                "",
                "§a클릭해서 판매"
        ));

        item.setItemMeta(meta);
        return item;
    }

    public static class Holder implements InventoryHolder {

        private final Inventory inventory;

        public Holder() {
            this.inventory = Bukkit.createInventory(this, 27, Component.text("마석 거래소"));
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }
}