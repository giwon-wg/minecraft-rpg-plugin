package test.test.dungeon;

import org.bukkit.entity.Player;

import java.util.UUID;

public class DungeonPortalService {

    private final DungeonSessionManager sessionManager;
    private final DungeonExpCalculator expCalculator;

    public DungeonPortalService(
            DungeonSessionManager sessionManager,
            DungeonExpCalculator expCalculator
    ) {
        this.sessionManager = sessionManager;
        this.expCalculator = expCalculator;
    }

    public void activatePortal(Player player) {
        DungeonSession session = sessionManager.getSession(player.getUniqueId());

        if (session == null) {
            player.sendMessage("§c던전 안에서만 포탈을 활성화할 수 있습니다.");
            return;
        }

        DungeonFloorState floorState = session.getCurrentFloorState(player.getUniqueId());

        if (floorState.isPortalActivated()) {
            player.sendMessage("§7이미 활성화된 포탈입니다.");
            return;
        }

        if (!floorState.canActivatePortal()) {
            int currentKills = floorState.getMonsterKillCount();
            int requiredKills = floorState.getRequiredKillsForPortal();

            player.sendMessage("§c아직 포탈을 활성화할 수 없습니다.");
            player.sendMessage("§7현재 처치 수: " + currentKills + " / " + requiredKills);
            return;
        }

        activatePortalInternal(player, session, floorState);
    }

    public void usePortal(Player player) {
        DungeonSession session = sessionManager.getSession(player.getUniqueId());

        if (session == null) {
            player.sendMessage("§c던전 안에서만 포탈을 사용할 수 있습니다.");
            return;
        }

        UUID playerId = player.getUniqueId();
        DungeonFloorState floorState = session.getCurrentFloorState(playerId);

        if (!floorState.canActivatePortal()) {
            int currentKills = floorState.getMonsterKillCount();
            int requiredKills = floorState.getRequiredKillsForPortal();

            player.sendMessage("§c아직 포탈이 반응하지 않습니다.");
            player.sendMessage("§7현재 처치 수: " + currentKills + " / " + requiredKills);
            return;
        }

        if (!floorState.isPortalActivated()) {
            activatePortalInternal(player, session, floorState);
        }

        moveToNextFloor(player, session);
    }

    public void moveNextFloor(Player player) {
        DungeonSession session = sessionManager.getSession(player.getUniqueId());

        if (session == null) {
            player.sendMessage("§c던전 안에서만 다음 층으로 이동할 수 있습니다.");
            return;
        }

        DungeonFloorState floorState = session.getCurrentFloorState(player.getUniqueId());

        if (!floorState.isPortalActivated()) {
            player.sendMessage("§c아직 포탈이 활성화되지 않았습니다.");
            return;
        }

        moveToNextFloor(player, session);
    }

    private void activatePortalInternal(
            Player player,
            DungeonSession session,
            DungeonFloorState floorState
    ) {
        boolean firstActivated = floorState.activatePortal(player.getUniqueId());

        if (!firstActivated) {
            return;
        }

        int bonusExp = expCalculator.calculateFirstPortalExp(floorState.getFloor());
        player.giveExp(bonusExp);

        session.broadcastFloor(
                floorState.getFloor(),
                "§b" + player.getName() + "님이 "
                        + floorState.getFloor()
                        + "층 포탈을 최초 활성화했습니다!"
        );

        player.sendMessage("§a포탈 최초 활성화 보너스 경험치 +" + bonusExp);
    }

    private void moveToNextFloor(Player player, DungeonSession session) {
        DungeonFloorState nextFloorState = session.moveNextFloor(player.getUniqueId());

        if (nextFloorState == null) {
            player.sendMessage("§c층 이동 중 문제가 발생했습니다.");
            return;
        }

        player.sendMessage("§6==============================");
        player.sendMessage("§a던전 " + nextFloorState.getFloor() + "층에 도달했습니다.");
        player.sendMessage("§f층 타입: §e" + nextFloorState.getFloorType());
        player.sendMessage("§6==============================");

        player.sendMessage("§7" + getPortalHint(nextFloorState.getFloor(), nextFloorState));
    }

    private String getPortalHint(int floor, DungeonFloorState floorState) {
        if (floor == 1) {
            return "몬스터를 "
                    + floorState.getRequiredKillsForPortal()
                    + "마리 처치하면 포탈이 반응합니다.";
        }

        if (floor == 2) {
            return "이 층의 몬스터를 처치하며 포탈의 단서를 찾아야 합니다.";
        }

        return "현재 층의 포탈 활성화 방식은 알려진 것이 없습니다.";
    }
}