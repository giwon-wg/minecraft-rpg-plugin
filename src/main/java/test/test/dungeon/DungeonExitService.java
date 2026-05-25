package test.test.dungeon;

import org.bukkit.Location;
import org.bukkit.entity.Player;

public class DungeonExitService {

    private final DungeonSessionManager sessionManager;

    public DungeonExitService(DungeonSessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    public void exitDungeon(Player player) {
        DungeonSession session = sessionManager.getSession(player.getUniqueId());

        if (session == null) {
            player.sendMessage("§c현재 던전 안에 있지 않습니다.");
            return;
        }

        Location returnLocation = session.getReturnLocation(player.getUniqueId());

        sessionManager.leave(player);

        if (returnLocation != null) {
            player.teleport(returnLocation);
        }

        player.sendMessage("§a던전에서 탈출했습니다.");
        player.sendMessage("§7획득한 보상은 이후 정산 시스템에서 확정 처리됩니다.");
    }
}