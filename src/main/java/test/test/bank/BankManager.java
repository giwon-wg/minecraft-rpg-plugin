package test.test.bank;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

public class BankManager {

    private final JavaPlugin plugin;
    private final File file;
    private final FileConfiguration config;

    public BankManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "bank.yml");

        if (!file.exists()) {
            try {
                plugin.getDataFolder().mkdirs();
                file.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("bank.yml 생성 실패");
            }
        }

        this.config = YamlConfiguration.loadConfiguration(file);
    }

    public int getBalance(Player player) {
        return getBalance(player.getUniqueId());
    }

    public int getBalance(UUID uuid) {
        return config.getInt("players." + uuid + ".balance-copper", 0);
    }

    public void deposit(Player player, int copperAmount) {
        if (copperAmount <= 0) {
            return;
        }

        UUID uuid = player.getUniqueId();
        int current = getBalance(uuid);

        config.set("players." + uuid + ".name", player.getName());
        config.set("players." + uuid + ".balance-copper", current + copperAmount);

        save();
    }

    private void save() {
        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("bank.yml 저장 실패");
        }
    }

    public boolean withdraw(Player player, int copperAmount) {
        if (copperAmount <= 0) {
            return false;
        }

        UUID uuid = player.getUniqueId();
        int current = getBalance(uuid);

        if (current < copperAmount) {
            return false;
        }

        config.set("players." + uuid + ".name", player.getName());
        config.set("players." + uuid + ".balance-copper", current - copperAmount);

        save();
        return true;
    }
}