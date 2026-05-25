package test.test.dungeon;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MonsterCodexManager {

    private final File file;
    private final FileConfiguration config;

    public MonsterCodexManager(JavaPlugin plugin) {
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdirs();
        }

        // 기존 파일명을 유지하면 지금까지 테스트한 기록도 유지 가능
        this.file = new File(plugin.getDataFolder(), "monster-kill-records.yml");
        this.config = YamlConfiguration.loadConfiguration(file);
    }

    public boolean recordFirstKillIfAbsent(Player player, String monsterId) {
        UUID characterId = getCharacterId(player);
        String path = getMonsterRecordPath(characterId);

        List<String> killedMonsters = new ArrayList<>(config.getStringList(path));

        if (killedMonsters.contains(monsterId)) {
            return false;
        }

        killedMonsters.add(monsterId);
        config.set(path, killedMonsters);
        save();

        return true;
    }

    public boolean hasKilled(Player player, String monsterId) {
        UUID characterId = getCharacterId(player);
        String path = getMonsterRecordPath(characterId);

        return config.getStringList(path).contains(monsterId);
    }

    private UUID getCharacterId(Player player) {
        // 현재는 마크 플레이어 1명 = 캐릭터 1명으로 취급
        // 나중에 캐릭터 시스템이 생기면 여기서 characterId를 반환하도록 바꾸면 됨
        return player.getUniqueId();
    }

    private String getMonsterRecordPath(UUID characterId) {
        return "characters." + characterId + ".first-killed-monsters";
    }

    private void save() {
        try {
            config.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}