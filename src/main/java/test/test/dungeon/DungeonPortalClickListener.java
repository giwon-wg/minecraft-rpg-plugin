package test.test.dungeon;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

public class DungeonPortalClickListener implements Listener {

    private final DungeonPortalService portalService;

    public DungeonPortalClickListener(DungeonPortalService portalService) {
        this.portalService = portalService;
    }

    @EventHandler
    public void onPortalClick(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Block clickedBlock = event.getClickedBlock();

        if (clickedBlock == null) {
            return;
        }

        if (!isDungeonPortalBlock(clickedBlock.getType())) {
            return;
        }

        event.setCancelled(true);

        Player player = event.getPlayer();
        portalService.usePortal(player);
    }

    private boolean isDungeonPortalBlock(Material material) {
        return material == Material.END_PORTAL_FRAME;
    }
}