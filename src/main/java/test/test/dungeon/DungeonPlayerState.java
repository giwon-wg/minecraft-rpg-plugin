package test.test.dungeon;

import org.bukkit.Location;

import java.util.UUID;

public class DungeonPlayerState {

    private final UUID playerId;
    private int currentFloor;
    private final Location returnLocation;

    public DungeonPlayerState(UUID playerId, Location returnLocation) {
        this.playerId = playerId;
        this.currentFloor = 1;
        this.returnLocation = returnLocation.clone();
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public int getCurrentFloor() {
        return currentFloor;
    }

    public void moveNextFloor() {
        this.currentFloor++;
    }

    public void moveToFloor(int floor) {
        this.currentFloor = floor;
    }

    public Location getReturnLocation() {
        return returnLocation.clone();
    }
}