package test.test.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import test.test.exchange.ExchangeNpcManager;

public class SpawnExchangeCommand implements CommandExecutor {

    private final ExchangeNpcManager exchangeNpcManager;

    public SpawnExchangeCommand(ExchangeNpcManager exchangeNpcManager) {
        this.exchangeNpcManager = exchangeNpcManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!(sender instanceof Player player)) {
            sender.sendMessage("이 명령어는 플레이어만 사용할 수 있습니다.");
            return true;
        }

        if (!player.hasPermission("test.admin.spawnexchange")) {
            player.sendMessage("마석 거래상 NPC를 생성할 권한이 없습니다.");
            return true;
        }

        exchangeNpcManager.spawn(player);
        player.sendMessage("마석 거래상 NPC를 생성했습니다.");

        return true;
    }
}