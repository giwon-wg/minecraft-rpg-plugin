package test.test.listener;

import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;
import test.test.exchange.MagicStoneExchangeInventory;
import test.test.exchange.MagicStoneExchangeService;
import test.test.item.CurrencyItem;
import test.test.bank.BankManager;
import test.test.board.PlayerBoardManager;
import java.util.List;

public class MagicStoneExchangeClickListener implements Listener {

    private final BankManager bankManager;

    public MagicStoneExchangeClickListener(BankManager bankManager) {
        this.bankManager = bankManager;
    }

    @EventHandler
    public void onExchangeClick(InventoryClickEvent event) {

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        if (!(event.getView().getTopInventory().getHolder() instanceof MagicStoneExchangeInventory.Holder)) {
            return;
        }

        event.setCancelled(true);

        if (event.getClickedInventory() == null) {
            return;
        }

        if (event.getClickedInventory() != event.getView().getTopInventory()) {
            return;
        }

        if (event.getSlot() != MagicStoneExchangeInventory.SELL_ALL_SLOT) {
            return;
        }

        int totalCopper = MagicStoneExchangeService.calculateSellCopper(player);

        if (totalCopper <= 0) {
            player.sendMessage("판매할 마석이 없습니다.");
            return;
        }

        List<ItemStack> rewardItems = CurrencyItem.createByCopperAmount(totalCopper);

        if (!MagicStoneExchangeService.hasEmptySlots(player, rewardItems)) {
            player.sendMessage("인벤토리 공간이 부족합니다. 빈 칸이 최소 " + rewardItems.size() + "칸 필요합니다.");
            return;
        }

        int removedCopper = MagicStoneExchangeService.removeAllMagicStones(player);

        for (ItemStack rewardItem : CurrencyItem.createByCopperAmount(removedCopper)) {
            player.getInventory().addItem(rewardItem);
        }

        PlayerBoardManager.update(player, bankManager);

        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.3f);
        player.sendMessage("마석을 판매했습니다.");
        player.sendMessage("획득 금액: " + CurrencyItem.formatCopper(removedCopper));

        player.closeInventory();
    }

    @EventHandler
    public void onExchangeDrag(InventoryDragEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof MagicStoneExchangeInventory.Holder)) {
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