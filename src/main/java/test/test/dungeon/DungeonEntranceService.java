package test.test.dungeon;

import org.bukkit.Location;
import org.bukkit.entity.Player;

public class DungeonEntranceService {

    private final DungeonSessionManager sessionManager;
    private final DungeonLocationManager locationManager;

    public DungeonEntranceService(
            DungeonSessionManager sessionManager,
            DungeonLocationManager locationManager
    ) {
        this.sessionManager = sessionManager;
        this.locationManager = locationManager;
    }

    public void enterDungeon(Player player) {
        if (sessionManager.isInDungeon(player.getUniqueId())) {
            player.sendMessage("§c이미 던전 안에 있습니다.");
            return;
        }

        Location dungeonSpawn = locationManager.getDungeonSpawn();

        if (dungeonSpawn == null) {
            player.sendMessage("§c던전 시작 위치가 설정되지 않았습니다.");
            player.sendMessage("§7관리자가 /dungeon setspawn 명령어로 위치를 설정해야 합니다.");
            return;
        }

        Location returnSpawn = locationManager.getReturnSpawn();

        if (returnSpawn == null) {
            player.sendMessage("§c던전 복귀 위치가 설정되지 않았습니다.");
            player.sendMessage("§7관리자가 /dungeon setreturn 명령어로 위치를 설정해야 합니다.");
            return;
        }

        DungeonSession session = sessionManager.enter(player, returnSpawn);

        player.teleport(dungeonSpawn);

        player.sendMessage("§5지옥문 너머로 끌려들어갑니다...");
        player.sendMessage("§a던전에 입장했습니다.");
        DungeonFloorState floorState = session.getCurrentFloorState(player.getUniqueId());

        player.sendMessage("§e현재 층: " + floorState.getFloor());
        player.sendMessage("§f층 타입: " + floorState.getFloorType());

        if (floorState.getFloorType() == DungeonFloorType.HUNTING) {
            player.sendMessage("§7몬스터를 "
                    + floorState.getRequiredKillsForPortal()
                    + "마리 처치하면 다음 층 포탈이 열립니다.");
        }

        player.sendMessage("§7귀환석을 사용하면 던전에서 탈출할 수 있습니다.");
    }
}