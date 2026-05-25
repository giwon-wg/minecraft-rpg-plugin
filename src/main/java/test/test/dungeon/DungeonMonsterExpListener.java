package test.test.dungeon;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public class DungeonMonsterExpListener implements Listener {

    private final JavaPlugin plugin;
    private final DungeonSessionManager sessionManager;
    private final MonsterCodexManager monsterCodexManager;
    private final DungeonExpCalculator expCalculator;

    public DungeonMonsterExpListener(
            JavaPlugin plugin,
            DungeonSessionManager sessionManager,
            MonsterCodexManager monsterCodexManager,
            DungeonExpCalculator expCalculator
    ) {
        this.plugin = plugin;
        this.sessionManager = sessionManager;
        this.monsterCodexManager = monsterCodexManager;
        this.expCalculator = expCalculator;
    }

    @EventHandler
    public void onMonsterKill(EntityDeathEvent event) {
        Player killer = event.getEntity().getKiller();

        if (killer == null) {
            return;
        }

        DungeonSession session = sessionManager.getSession(killer.getUniqueId());

        if (session == null) {
            return;
        }

        // 던전 안에서는 바닐라 경험치 제거
        event.setDroppedExp(0);

        DungeonFloorState floorState = session.getCurrentFloorState(killer.getUniqueId());

        // 포탈 조건용 처치 수는 반복 처치여도 증가
        floorState.increaseMonsterKillCount();
        announcePortalUnlockIfNeeded(session, floorState);

        String monsterId = resolveMonsterId(event.getEntity());

        boolean firstKill = monsterCodexManager.recordFirstKillIfAbsent(killer, monsterId);

        if (!firstKill) {
            return;
        }

        int exp = expCalculator.calculateFirstMonsterKillExp(floorState.getFloor());
        killer.giveExp(exp);

        String monsterName = getMonsterDisplayName(monsterId);

        killer.sendMessage("§a새로운 몬스터를 처음 처치했습니다: §f" + monsterName);
        killer.sendMessage("§e도감 경험치 +" + exp);
    }

    private void announcePortalUnlockIfNeeded(DungeonSession session, DungeonFloorState floorState) {
        if (!floorState.canActivatePortal()) {
            return;
        }

        if (!floorState.markPortalUnlockAnnounced()) {
            return;
        }

        if (floorState.isPortalActivated()) {
            return;
        }

        session.broadcastFloor(floorState.getFloor(), "§b포탈 활성화 조건을 달성했습니다!");
        session.broadcastFloor(floorState.getFloor(), "§e포탈에 들어가면 다음 층으로 이동할 수 있습니다.");
    }

    private String resolveMonsterId(Entity entity) {
        NamespacedKey customMonsterKey = new NamespacedKey(plugin, "custom_monster");

        String customMonsterId = entity.getPersistentDataContainer().get(
                customMonsterKey,
                PersistentDataType.STRING
        );

        if (customMonsterId != null && !customMonsterId.isBlank()) {
            return customMonsterId;
        }

        return entity.getType().name();
    }

    private String getMonsterDisplayName(String monsterId) {
        return switch (monsterId) {
            case "ZOMBIE" -> "좀비";
            case "SKELETON" -> "스켈레톤";
            case "CREEPER" -> "크리퍼";
            case "SPIDER" -> "거미";
            case "CAVE_SPIDER" -> "동굴 거미";
            case "ENDERMAN" -> "엔더맨";
            case "WITCH" -> "마녀";
            case "SLIME" -> "슬라임";
            case "HUSK" -> "허스크";
            case "DROWNED" -> "드라운드";
            case "STRAY" -> "스트레이";
            case "WITHER_SKELETON" -> "위더 스켈레톤";
            case "BLAZE" -> "블레이즈";
            case "MAGMA_CUBE" -> "마그마 큐브";
            case "PILLAGER" -> "약탈자";
            case "VINDICATOR" -> "변명자";
            case "EVOKER" -> "소환사";
            case "RAVAGER" -> "파괴수";
            case "PHANTOM" -> "팬텀";
            case "GUARDIAN" -> "가디언";
            case "ELDER_GUARDIAN" -> "엘더 가디언";
            case "WARDEN" -> "워든";

            // 나중에 커스텀 몬스터 추가 대비
            case "GOBLIN" -> "고블린";
            case "ORC" -> "오크";
            case "BONE_SOLDIER" -> "해골 병사";

            default -> monsterId;
        };
    }
}