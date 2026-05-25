package test.test.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import test.test.bank.BankNpcManager;

public class SpawnBankCommand implements CommandExecutor {

    private final BankNpcManager bankNpcManager;

    public SpawnBankCommand(BankNpcManager bankNpcManager) {
        this.bankNpcManager = bankNpcManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!(sender instanceof Player player)) {
            sender.sendMessage("이 명령어는 플레이어만 사용할 수 있습니다.");
            return true;
        }

        if (!player.hasPermission("test.admin.spawnbank")) {
            player.sendMessage("은행 NPC를 생성할 권한이 없습니다.");
            return true;
        }

        bankNpcManager.spawn(player);
        player.sendMessage("은행 NPC를 생성했습니다.");

        return true;
    }
}