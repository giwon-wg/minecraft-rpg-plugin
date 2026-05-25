package test.test.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import test.test.bank.BankInventory;
import test.test.bank.BankManager;
import test.test.bank.BankNpcManager;
import org.bukkit.inventory.EquipmentSlot;

public class BankNpcListener implements Listener {

    private final BankNpcManager bankNpcManager;
    private final BankManager bankManager;

    public BankNpcListener(BankNpcManager bankNpcManager, BankManager bankManager) {
        this.bankNpcManager = bankNpcManager;
        this.bankManager = bankManager;
    }

    @EventHandler
    public void onBankNpcClick(PlayerInteractEntityEvent event) {

        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        if (!bankNpcManager.isBankNpc(event.getRightClicked())) {
            return;
        }

        event.setCancelled(true);
        BankInventory.open(event.getPlayer(), bankManager);
    }

    @EventHandler
    public void onBankNpcDamage(EntityDamageEvent event) {
        if (!bankNpcManager.isBankNpc(event.getEntity())) {
            return;
        }

        event.setCancelled(true);
    }
}