package test.test.bank;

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

public class BankInventory {

    public static final int BALANCE_SLOT = 11;
    public static final int DEPOSIT_ALL_SLOT = 13;
    public static final int WITHDRAW_ALL_SLOT = 15;

    public static void open(Player player, BankManager bankManager) {
        Holder holder = new Holder();
        Inventory inventory = holder.getInventory();

        fillBackground(inventory);

        inventory.setItem(BALANCE_SLOT, createBalanceItem(player, bankManager));
        inventory.setItem(DEPOSIT_ALL_SLOT, createDepositAllItem(player));
        inventory.setItem(WITHDRAW_ALL_SLOT, createWithdrawAllItem(player, bankManager));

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

    private static ItemStack createBalanceItem(Player player, BankManager bankManager) {
        ItemStack item = new ItemStack(Material.GOLD_INGOT);

        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName("§6은행 잔고");
        meta.setLore(List.of(
                "§7은행에 안전하게 보관 중인 금액입니다.",
                "",
                "§f현재 잔고:",
                CurrencyItem.formatCopper(bankManager.getBalance(player))
        ));

        item.setItemMeta(meta);
        return item;
    }

    private static ItemStack createDepositAllItem(Player player) {
        int inventoryMoney = CurrencyItem.getTotalCopper(player);

        ItemStack item = new ItemStack(Material.CHEST);

        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName("§a전체 입금");
        meta.setLore(List.of(
                "§7인벤토리에 있는 동화, 은화, 금화를",
                "§7전부 은행에 입금합니다.",
                "",
                "§f입금 가능 금액:",
                CurrencyItem.formatCopper(inventoryMoney),
                "",
                "§a클릭해서 입금"
        ));

        item.setItemMeta(meta);
        return item;
    }

    private static ItemStack createWithdrawAllItem(Player player, BankManager bankManager) {
        int balance = bankManager.getBalance(player);

        ItemStack item = new ItemStack(Material.ENDER_CHEST);

        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName("§e전체 출금");
        meta.setLore(List.of(
                "§7은행에 보관 중인 금액을",
                "§7전부 인벤토리 화폐로 출금합니다.",
                "",
                "§f출금 가능 금액:",
                CurrencyItem.formatCopper(balance),
                "",
                "§e클릭해서 출금"
        ));

        item.setItemMeta(meta);
        return item;
    }

    public static class Holder implements InventoryHolder {

        private final Inventory inventory;

        public Holder() {
            this.inventory = Bukkit.createInventory(this, 27, Component.text("은행"));
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }
}