package test.test.dungeon;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public class ReturnStoneUseListener implements Listener {

    private final DungeonSessionManager sessionManager;
    private final DungeonExitService exitService;

    public ReturnStoneUseListener(
            DungeonSessionManager sessionManager,
            DungeonExitService exitService
    ) {
        this.sessionManager = sessionManager;
        this.exitService = exitService;
    }

    @EventHandler
    public void onUseReturnStone(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        Action action = event.getAction();

        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Player player = event.getPlayer();

        if (!sessionManager.isInDungeon(player.getUniqueId())) {
            return;
        }

        ItemStack item = event.getItem();

        if (item == null || item.getType() != Material.AMETHYST_SHARD) {
            return;
        }

        event.setCancelled(true);

        item.setAmount(item.getAmount() - 1);

        exitService.exitDungeon(player);
    }
}