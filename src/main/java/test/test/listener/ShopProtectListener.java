package test.test.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import test.test.shop.ShopLocationManager;

public class ShopProtectListener implements Listener {

    private final ShopLocationManager shopLocationManager;

    public ShopProtectListener(ShopLocationManager shopLocationManager) {
        this.shopLocationManager = shopLocationManager;
    }

    @EventHandler
    public void onShopBlockBreak(BlockBreakEvent event) {
        if (!shopLocationManager.isShopBlock(event.getBlock())) {
            return;
        }

        if (!event.getPlayer().hasPermission("test.admin.breakshop")) {
            event.setCancelled(true);
            event.getPlayer().sendMessage("이 블록은 상점 블록이라 부술 수 없습니다.");
            return;
        }

        shopLocationManager.clearShopBlock();
        event.getPlayer().sendMessage("상점 블록 등록이 해제되었습니다.");
    }
}