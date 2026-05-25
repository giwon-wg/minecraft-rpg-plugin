package test.test.listener;

import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import test.test.bank.BankInventory;
import test.test.bank.BankManager;
import test.test.board.PlayerBoardManager;
import test.test.item.CurrencyItem;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class BankClickListener implements Listener {

    private final BankManager bankManager;
    private final JavaPlugin plugin;
    private final Set<UUID> withdrawingPlayers = new HashSet<>();

    public BankClickListener(BankManager bankManager, JavaPlugin plugin) {
        this.bankManager = bankManager;
        this.plugin = plugin;
    }

    @EventHandler
    public void onBankClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        if (!(event.getView().getTopInventory().getHolder() instanceof BankInventory.Holder)) {
            return;
        }

        event.setCancelled(true);

        if (event.getClickedInventory() == null) {
            return;
        }

        if (event.getClickedInventory() != event.getView().getTopInventory()) {
            return;
        }

        if (event.getSlot() == BankInventory.DEPOSIT_ALL_SLOT) {
            handleDepositAll(player);
            return;
        }

        if (event.getSlot() == BankInventory.WITHDRAW_ALL_SLOT) {
            handleWithdrawAll(player);
        }
    }

    private void handleDepositAll(Player player) {
        int totalCopper = CurrencyItem.getTotalCopper(player);

        if (totalCopper <= 0) {
            player.sendMessage("입금할 화폐가 없습니다.");
            return;
        }

        int removedCopper = CurrencyItem.removeAllCurrency(player);
        bankManager.deposit(player, removedCopper);

        PlayerBoardManager.update(player, bankManager);

        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.2f);

        player.sendMessage("은행에 입금했습니다.");
        player.sendMessage("입금액: " + CurrencyItem.formatCopper(removedCopper));
        player.sendMessage("현재 잔고: " + CurrencyItem.formatCopper(bankManager.getBalance(player)));

        player.closeInventory();
    }

    private void handleWithdrawAll(Player player) {
        UUID uuid = player.getUniqueId();

        if (withdrawingPlayers.contains(uuid)) {
            return;
        }

        withdrawingPlayers.add(uuid);

        Bukkit.getScheduler().runTaskLater(plugin, () -> withdrawingPlayers.remove(uuid), 2L);

        int balance = bankManager.getBalance(player);

        if (balance <= 0) {
            player.sendMessage("출금할 잔고가 없습니다.");
            return;
        }

        List<ItemStack> rewardItems = CurrencyItem.createByCopperAmount(balance);

        if (!canFitByEmptySlots(player, rewardItems.size())) {
            player.sendMessage("인벤토리 공간이 부족해서 출금할 수 없습니다.");
            player.sendMessage("필요한 빈 칸: " + rewardItems.size() + "칸");
            return;
        }

        boolean success = bankManager.withdraw(player, balance);

        if (!success) {
            player.sendMessage("출금 처리 중 문제가 발생했습니다.");
            return;
        }

        for (ItemStack rewardItem : rewardItems) {
            player.getInventory().addItem(rewardItem);
        }

        PlayerBoardManager.update(player, bankManager);

        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.4f);

        player.sendMessage("은행에서 출금했습니다.");
        player.sendMessage("출금액: " + CurrencyItem.formatCopper(balance));
        player.sendMessage("현재 잔고: " + CurrencyItem.formatCopper(bankManager.getBalance(player)));

        player.closeInventory();
    }

    private boolean canFitByEmptySlots(Player player, int requiredSlots) {
        int emptySlots = 0;

        for (ItemStack item : player.getInventory().getStorageContents()) {
            if (item == null) {
                emptySlots++;
            }
        }

        return emptySlots >= requiredSlots;
    }

    @EventHandler
    public void onBankDrag(InventoryDragEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof BankInventory.Holder)) {
            return;
        }

        int topInventorySize = event.getView().getTopInventory().getSize();

        for (int rawSlot : event.getRawSlots()) {
            if (rawSlot < topInventorySize) {
                event.setCancelled(true);
                return;
            }
        }
    }
}