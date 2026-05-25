package test.test.command;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class HealCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!sender.hasPermission("test.heal")) {
            sender.sendMessage("이 명령어를 사용할 권한이 없습니다.");
            return true;
        }

        if (args.length == 0) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("콘솔에서는 /heal <닉네임> 형태로 사용해야 합니다.");
                return true;
            }

            heal(player);
            player.sendMessage("체력과 배고픔이 회복되었습니다!");
            return true;
        }

        if (args.length == 1) {
            Player target = Bukkit.getPlayer(args[0]);

            if (target == null) {
                sender.sendMessage("해당 플레이어를 찾을 수 없습니다.");
                return true;
            }

            heal(target);

            sender.sendMessage(target.getName() + "님의 체력과 배고픔을 회복시켰습니다.");
            target.sendMessage("체력과 배고픔이 회복되었습니다!");

            return true;
        }

        sender.sendMessage("사용법: /heal 또는 /heal <닉네임>");
        return true;
    }

    private void heal(Player player) {
        player.setHealth(player.getMaxHealth());
        player.setFoodLevel(20);
    }
}