package test.test.listener;

import org.bukkit.Sound;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;
import test.test.bank.BankManager;
import test.test.board.PlayerBoardManager;
import test.test.item.CurrencyItem;
import test.test.shop.MonsterShop;
import test.test.shop.ShopConfirmInventory;
import test.test.shop.ShopProduct;

public class ShopClickListener implements Listener {

    private final BankManager bankManager;

    public ShopClickListener(BankManager bankManager) {
        this.bankManager = bankManager;
    }

    @EventHandler
    public void onShopClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        if (event.getView().getTopInventory().getHolder() instanceof MonsterShop.Holder) {
            handleShopClick(event, player);
            return;
        }

        if (event.getView().getTopInventory().getHolder() instanceof ShopConfirmInventory.Holder holder) {
            handleConfirmClick(event, player, holder);
        }
    }

    private void handleShopClick(InventoryClickEvent event, Player player) {
        event.setCancelled(true);

        if (event.getClickedInventory() == null) {
            return;
        }

        if (event.getClickedInventory() != event.getView().getTopInventory()) {
            return;
        }

        ShopProduct product = ShopProduct.findBySlot(event.getSlot());

        if (product == null) {
            return;
        }

        ShopConfirmInventory.open(player, product);
    }

    private void handleConfirmClick(InventoryClickEvent event, Player player, ShopConfirmInventory.Holder holder) {
        event.setCancelled(true);

        if (event.getClickedInventory() == null) {
            return;
        }

        if (event.getClickedInventory() != event.getView().getTopInventory()) {
            return;
        }

        int slot = event.getSlot();

        if (slot == ShopConfirmInventory.CANCEL_SLOT) {
            MonsterShop.open(player);
            return;
        }

        if (slot != ShopConfirmInventory.CONFIRM_SLOT) {
            return;
        }

        ShopProduct product = holder.getProduct();
        int cost = product.getCost();

        int balance = bankManager.getBalance(player);

        if (balance < cost) {
            player.sendMessage("은행 잔고가 부족합니다.");
            player.sendMessage("필요 금액: " + CurrencyItem.formatCopper(cost));
            player.sendMessage("현재 잔고: " + CurrencyItem.formatCopper(balance));
            MonsterShop.open(player);
            return;
        }

        ItemStack rewardItem = product.createRewardItem();

        if (player.getInventory().firstEmpty() == -1) {
            player.sendMessage("인벤토리에 빈 공간이 없습니다.");
            return;
        }

        boolean success = bankManager.withdraw(player, cost);

        if (!success) {
            player.sendMessage("결제 처리 중 문제가 발생했습니다.");
            return;
        }

        player.getInventory().addItem(rewardItem);

        PlayerBoardManager.update(player, bankManager);

        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.5f);
        player.spawnParticle(Particle.HAPPY_VILLAGER, player.getLocation().add(0, 1, 0), 10);

        player.sendMessage(product.getDisplayName() + "§f을(를) 구매했습니다.");
        player.sendMessage("사용 금액: " + CurrencyItem.formatCopper(cost));
        player.sendMessage("남은 은행 잔고: " + CurrencyItem.formatCopper(bankManager.getBalance(player)));

        player.closeInventory();
    }

    @EventHandler
    public void onShopDrag(InventoryDragEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof MonsterShop.Holder)
                && !(event.getView().getTopInventory().getHolder() instanceof ShopConfirmInventory.Holder)) {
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