package test.test.dungeon;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class DungeonSession {

    private final UUID sessionId;

    // 현재 던전에 들어와 있는 플레이어
    private final Set<UUID> players = new HashSet<>();

    // 플레이어별 현재 층 / 귀환 위치
    private final Map<UUID, DungeonPlayerState> playerStates = new HashMap<>();

    // 층별 공용 상태
    private final Map<Integer, DungeonFloorState> floorStates = new HashMap<>();

    public DungeonSession(UUID sessionId) {
        this.sessionId = sessionId;
        getFloorState(1);
    }

    public UUID getSessionId() {
        return sessionId;
    }

    public Set<UUID> getPlayers() {
        return players;
    }

    public void addPlayer(UUID playerId, Location returnLocation) {
        players.add(playerId);

        playerStates.put(
                playerId,
                new DungeonPlayerState(playerId, returnLocation)
        );

        getFloorState(1);
    }

    public void removePlayer(UUID playerId) {
        players.remove(playerId);
        playerStates.remove(playerId);
    }

    public boolean hasPlayer(UUID playerId) {
        return players.contains(playerId);
    }

    public boolean isEmpty() {
        return players.isEmpty();
    }

    public DungeonPlayerState getPlayerState(UUID playerId) {
        return playerStates.get(playerId);
    }

    public int getCurrentFloor(UUID playerId) {
        DungeonPlayerState state = playerStates.get(playerId);

        if (state == null) {
            return 1;
        }

        return state.getCurrentFloor();
    }

    public DungeonFloorState getCurrentFloorState(UUID playerId) {
        int currentFloor = getCurrentFloor(playerId);
        return getFloorState(currentFloor);
    }

    public DungeonFloorState getFloorState(int floor) {
        return floorStates.computeIfAbsent(
                floor,
                value -> new DungeonFloorState(
                        value,
                        DungeonFloorType.fromFloor(value)
                )
        );
    }

    public DungeonFloorState moveNextFloor(UUID playerId) {
        DungeonPlayerState state = playerStates.get(playerId);

        if (state == null) {
            return null;
        }

        state.moveNextFloor();

        return getFloorState(state.getCurrentFloor());
    }

    public DungeonFloorState moveToFloor(UUID playerId, int floor) {
        DungeonPlayerState state = playerStates.get(playerId);

        if (state == null) {
            return null;
        }

        state.moveToFloor(floor);

        return getFloorState(floor);
    }

    public Location getReturnLocation(UUID playerId) {
        DungeonPlayerState state = playerStates.get(playerId);

        if (state == null) {
            return null;
        }

        return state.getReturnLocation();
    }

    public void broadcast(String message) {
        for (UUID playerId : players) {
            Player player = Bukkit.getPlayer(playerId);

            if (player != null && player.isOnline()) {
                player.sendMessage(message);
            }
        }
    }

    public void broadcastFloor(int floor, String message) {
        for (UUID playerId : players) {
            DungeonPlayerState state = playerStates.get(playerId);

            if (state == null || state.getCurrentFloor() != floor) {
                continue;
            }

            Player player = Bukkit.getPlayer(playerId);

            if (player != null && player.isOnline()) {
                player.sendMessage(message);
            }
        }
    }
}