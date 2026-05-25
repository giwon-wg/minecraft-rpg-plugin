package test.test.listener;

import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import test.test.shop.MonsterShop;
import test.test.shop.ShopLocationManager;

public class ShopOpenListener implements Listener {

    private final ShopLocationManager shopLocationManager;

    public ShopOpenListener(ShopLocationManager shopLocationManager) {
        this.shopLocationManager = shopLocationManager;
    }

    @EventHandler
    public void onShopOpen(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        if (event.getClickedBlock() == null) {
            return;
        }

        if (event.getClickedBlock().getType() != Material.EMERALD_BLOCK) {
            return;
        }

        if (!shopLocationManager.isShopBlock(event.getClickedBlock())) {
            return;
        }

        event.setCancelled(true);

        MonsterShop.open(event.getPlayer());
    }
}