package test.test.listener;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import test.test.bank.BankManager;
import test.test.board.PlayerBoardManager;

public class PlayerJoinListener implements Listener {

    private final BankManager bankManager;

    public PlayerJoinListener(BankManager bankManager) {
        this.bankManager = bankManager;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        player.sendMessage("서버에 접속했습니다. 환영합니다!");

        if (!player.hasPlayedBefore()) {
            player.sendMessage("첫 접속 보상으로 빵 16개와 나무 검을 지급했습니다!");

            player.getInventory().addItem(new ItemStack(Material.BREAD, 16));
            player.getInventory().addItem(new ItemStack(Material.WOODEN_SWORD, 1));
        }

        PlayerBoardManager.update(player, bankManager);
    }
}