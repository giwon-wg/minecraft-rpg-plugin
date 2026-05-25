package test.test.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import test.test.exchange.ExchangeNpcManager;
import test.test.exchange.MagicStoneExchangeInventory;

public class ExchangeNpcListener implements Listener {

    private final ExchangeNpcManager exchangeNpcManager;

    public ExchangeNpcListener(ExchangeNpcManager exchangeNpcManager) {
        this.exchangeNpcManager = exchangeNpcManager;
    }

    @EventHandler
    public void onExchangeNpcClick(PlayerInteractEntityEvent event) {
        if (!exchangeNpcManager.isExchangeNpc(event.getRightClicked())) {
            return;
        }

        event.setCancelled(true);
        MagicStoneExchangeInventory.open(event.getPlayer());
    }

    @EventHandler
    public void onExchangeNpcDamage(EntityDamageEvent event) {
        if (!exchangeNpcManager.isExchangeNpc(event.getEntity())) {
            return;
        }

        event.setCancelled(true);
    }
}