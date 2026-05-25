package test.test.dungeon;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class DungeonSessionManager {

    private final DungeonSession globalSession =
            new DungeonSession(UUID.randomUUID());

    public DungeonSession enter(Player player) {
        return enter(player, player.getLocation());
    }

    public DungeonSession enter(Player player, Location returnLocation) {
        UUID playerId = player.getUniqueId();

        if (globalSession.hasPlayer(playerId)) {
            return globalSession;
        }

        globalSession.addPlayer(playerId, returnLocation);
        return globalSession;
    }

    public void leave(Player player) {
        UUID playerId = player.getUniqueId();

        if (!globalSession.hasPlayer(playerId)) {
            return;
        }

        globalSession.removePlayer(playerId);
    }

    public DungeonSession getSession(UUID playerId) {
        if (!globalSession.hasPlayer(playerId)) {
            return null;
        }

        return globalSession;
    }

    public boolean isInDungeon(UUID playerId) {
        return globalSession.hasPlayer(playerId);
    }

    public List<Player> getOnlinePlayersInDungeon() {
        List<Player> players = new ArrayList<>();

        for (UUID playerId : globalSession.getPlayers()) {
            Player player = Bukkit.getPlayer(playerId);

            if (player != null && player.isOnline()) {
                players.add(player);
            }
        }

        return players;
    }
}