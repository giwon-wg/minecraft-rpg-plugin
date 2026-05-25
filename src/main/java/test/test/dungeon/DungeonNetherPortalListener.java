package test.test.dungeon;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DungeonNetherPortalListener implements Listener {

    private final DungeonSessionManager sessionManager;
    private final DungeonLocationManager locationManager;
    private final DungeonEntranceService entranceService;
    private final DungeonPortalService portalService;

    private final Map<UUID, Long> portalCooldowns = new HashMap<>();

    public DungeonNetherPortalListener(
            DungeonSessionManager sessionManager,
            DungeonLocationManager locationManager,
            DungeonEntranceService entranceService,
            DungeonPortalService portalService
    ) {
        this.sessionManager = sessionManager;
        this.locationManager = locationManager;
        this.entranceService = entranceService;
        this.portalService = portalService;
    }

    @EventHandler
    public void onNetherPortal(PlayerPortalEvent event) {
        if (event.getCause() != PlayerTeleportEvent.TeleportCause.NETHER_PORTAL) {
            return;
        }

        Player player = event.getPlayer();
        UUID playerId = player.getUniqueId();

        // 포탈 안에 서 있으면 이벤트가 여러 번 발생할 수 있어서 쿨타임 처리
        long now = System.currentTimeMillis();
        long lastUsed = portalCooldowns.getOrDefault(playerId, 0L);

        if (now - lastUsed < 2000) {
            event.setCancelled(true);
            return;
        }

        // 1. 던전 안에 있는 상태면, 모든 지옥문을 다음 층 포탈로 처리
        if (sessionManager.isInDungeon(playerId)) {
            event.setCancelled(true);
            portalCooldowns.put(playerId, now);

            portalService.usePortal(player);
            return;
        }

        // 2. 던전 밖이면, 등록된 마을 입구 포탈 근처인지 확인
        if (locationManager.isNearEntrancePortal(event.getFrom())) {
            event.setCancelled(true);
            portalCooldowns.put(playerId, now);

            entranceService.enterDungeon(player);
            return;
        }

        // 3. 그 외 지옥문은 일반 네더 이동 그대로 허용
    }
}