package test.test.dungeon;

public class DungeonExpCalculator {

    public int calculateFirstPortalExp(int floor) {
        return 20 + (floor * 5);
    }

    public int calculateFirstMonsterKillExp(int floor) {
        return 30 + (floor * 3);
    }
}