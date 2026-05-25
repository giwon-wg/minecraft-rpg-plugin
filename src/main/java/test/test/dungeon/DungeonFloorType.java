package test.test.dungeon;

public enum DungeonFloorType {
    HUNTING,
    LOGIC;

    public static DungeonFloorType fromFloor(int floor) {
        if (floor % 5 == 0) {
            return LOGIC;
        }

        return HUNTING;
    }
}