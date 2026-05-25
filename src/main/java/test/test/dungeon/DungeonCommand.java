package test.test.dungeon;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class DungeonCommand implements CommandExecutor {

    private final DungeonSessionManager sessionManager;
    private final DungeonPortalService portalService;
    private final DungeonLocationManager locationManager;

    public DungeonCommand(
            DungeonSessionManager sessionManager,
            DungeonPortalService portalService,
            DungeonLocationManager locationManager
    ) {
        this.sessionManager = sessionManager;
        this.portalService = portalService;
        this.locationManager = locationManager;
    }

    @Override
    public boolean onCommand(
            CommandSender sender,
            Command command,
            String label,
            String[] args
    ) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("플레이어만 사용할 수 있습니다.");
            return true;
        }

        if (args.length == 0) {
            sendHelp(player);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "setreturn" -> setReturnSpawn(player);
            case "enter" -> enterDungeon(player);
            case "leave" -> leaveDungeon(player);
            case "info" -> showInfo(player);
            case "portal" -> portalService.activatePortal(player);
            case "next" -> portalService.moveNextFloor(player);

            // 관리자용 위치 설정 명령어
            case "setentranceportal" -> setEntrancePortal(player);
            case "setspawn" -> setDungeonSpawn(player);

            default -> sendHelp(player);
        }

        return true;
    }

    private void enterDungeon(Player player) {
        if (!hasAdminPermission(player)) {
            player.sendMessage("§c이 명령어는 테스트/관리자용입니다.");
            return;
        }

        DungeonSession session = sessionManager.enter(player);

        player.sendMessage("§a던전에 입장했습니다. §7(테스트용)");
        DungeonFloorState floorState = session.getCurrentFloorState(player.getUniqueId());

        player.sendMessage("§e현재 층: " + floorState.getFloor());
        player.sendMessage("§f층 타입: " + floorState.getFloorType());

        if (floorState.getFloorType() == DungeonFloorType.HUNTING) {
            player.sendMessage("§7몬스터를 "
                    + floorState.getRequiredKillsForPortal()
                    + "마리 처치하면 포탈을 활성화할 수 있습니다.");
        }
    }

    private void leaveDungeon(Player player) {
        if (!sessionManager.isInDungeon(player.getUniqueId())) {
            player.sendMessage("§c현재 던전 안에 있지 않습니다.");
            return;
        }

        sessionManager.leave(player);
        player.sendMessage("§7던전에서 나왔습니다. §8(테스트용)");
    }

    private void showInfo(Player player) {
        DungeonSession session = sessionManager.getSession(player.getUniqueId());

        if (session == null) {
            player.sendMessage("§c현재 던전 안에 있지 않습니다.");
            return;
        }

        DungeonFloorState floorState = session.getCurrentFloorState(player.getUniqueId());

        player.sendMessage("§6===== 던전 정보 =====");
        player.sendMessage("§e현재 층: §f" + floorState.getFloor());
        player.sendMessage("§e층 타입: §f" + floorState.getFloorType());
        player.sendMessage("§e처치 수: §f"
                + floorState.getMonsterKillCount()
                + " / "
                + floorState.getRequiredKillsForPortal());
        player.sendMessage("§e포탈 활성화 여부: §f" + floorState.isPortalActivated());
    }

    private void setEntrancePortal(Player player) {
        if (!hasAdminPermission(player)) {
            player.sendMessage("§c던전 관리자 권한이 없습니다.");
            return;
        }

        locationManager.setEntrancePortal(player.getLocation());
        player.sendMessage("§a던전 입구 지옥문 위치를 설정했습니다.");
        player.sendMessage("§7이 위치 근처의 지옥문에 들어가면 던전에 입장합니다.");
    }

    private void setDungeonSpawn(Player player) {
        if (!hasAdminPermission(player)) {
            player.sendMessage("§c던전 관리자 권한이 없습니다.");
            return;
        }

        locationManager.setDungeonSpawn(player.getLocation());
        player.sendMessage("§a던전 시작 위치를 설정했습니다.");
        player.sendMessage("§7입구 지옥문을 통해 입장하면 이 위치로 이동합니다.");
    }

    private boolean hasAdminPermission(Player player) {
        return player.hasPermission("test.admin.dungeon");
    }

    private void sendHelp(Player player) {
        player.sendMessage("§6===== 던전 명령어 =====");

        player.sendMessage("§e/dungeon info §7- 현재 던전 정보");

        if (hasAdminPermission(player)) {
            player.sendMessage("§c===== 관리자/테스트용 =====");
            player.sendMessage("§c/dungeon setentranceportal §7- 던전 입구 지옥문 위치 설정");
            player.sendMessage("§c/dungeon setspawn §7- 던전 시작 위치 설정");
            player.sendMessage("§c/dungeon enter §7- 던전 입장 테스트");
            player.sendMessage("§c/dungeon portal §7- 포탈 활성화 테스트");
            player.sendMessage("§c/dungeon next §7- 다음 층 이동 테스트");
            player.sendMessage("§c/dungeon leave §7- 던전 퇴장 테스트");
            player.sendMessage("§c/dungeon setreturn §7- 던전 귀환 위치 설정");
        }
    }

    private void setReturnSpawn(Player player) {
        if (!hasAdminPermission(player)) {
            player.sendMessage("§c던전 관리자 권한이 없습니다.");
            return;
        }

        locationManager.setReturnSpawn(player.getLocation());
        player.sendMessage("§a던전 복귀 위치를 설정했습니다.");
        player.sendMessage("§7귀환석 사용 시 이 위치로 돌아옵니다.");
    }
}