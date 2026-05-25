package test.test.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public class ReloadCommand implements CommandExecutor {

    private final JavaPlugin plugin;

    public ReloadCommand(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!sender.hasPermission("test.admin.reload")) {
            sender.sendMessage("설정을 다시 불러올 권한이 없습니다.");
            return true;
        }

        plugin.reloadConfig();

        sender.sendMessage("설정을 다시 불러왔습니다.");
        sender.sendMessage("상점 가격이 config.yml 기준으로 갱신되었습니다.");

        return true;
    }
}