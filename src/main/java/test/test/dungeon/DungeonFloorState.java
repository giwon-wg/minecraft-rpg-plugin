package test.test.dungeon;

import java.util.UUID;

public class DungeonFloorState {

    private static final int REQUIRED_KILLS_FOR_PORTAL = 5;

    private final int floor;
    private final DungeonFloorType floorType;

    private int monsterKillCount;

    private boolean portalActivated;
    private boolean portalUnlockAnnounced;
    private UUID firstPortalActivator;

    public DungeonFloorState(int floor, DungeonFloorType floorType) {
        this.floor = floor;
        this.floorType = floorType;
        this.monsterKillCount = 0;
        this.portalActivated = false;
        this.portalUnlockAnnounced = false;
    }

    public int getFloor() {
        return floor;
    }

    public DungeonFloorType getFloorType() {
        return floorType;
    }

    public int getMonsterKillCount() {
        return monsterKillCount;
    }

    public int getRequiredKillsForPortal() {
        if (floorType == DungeonFloorType.LOGIC) {
            return 0;
        }

        return REQUIRED_KILLS_FOR_PORTAL;
    }

    public void increaseMonsterKillCount() {
        this.monsterKillCount++;
    }

    public boolean canActivatePortal() {
        if (floorType == DungeonFloorType.LOGIC) {
            return true;
        }

        return monsterKillCount >= REQUIRED_KILLS_FOR_PORTAL;
    }

    public boolean isPortalActivated() {
        return portalActivated;
    }

    public UUID getFirstPortalActivator() {
        return firstPortalActivator;
    }

    public boolean activatePortal(UUID playerId) {
        if (portalActivated) {
            return false;
        }

        this.portalActivated = true;
        this.firstPortalActivator = playerId;
        return true;
    }

    public boolean markPortalUnlockAnnounced() {
        if (portalUnlockAnnounced) {
            return false;
        }

        this.portalUnlockAnnounced = true;
        return true;
    }
}