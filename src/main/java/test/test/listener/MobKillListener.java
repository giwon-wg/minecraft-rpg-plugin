package test.test.listener;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Sound;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import test.test.item.MagicStone;
import test.test.item.MagicStoneGrade;
import test.test.reward.MonsterRewardConfig;
import test.test.item.MagicStoneConfig;

import java.util.concurrent.ThreadLocalRandom;

public class MobKillListener implements Listener {

    @EventHandler
    public void onMobKill(EntityDeathEvent event) {

        Player killer = event.getEntity().getKiller();

        if (killer == null) {
            return;
        }

        EntityType entityType = event.getEntityType();
        String monsterName = MonsterRewardConfig.getDisplayName(entityType);

        MagicStoneGrade grade = MagicStoneConfig.rollGrade();

        if (grade == null) {
            return;
        }

        killer.getInventory().addItem(MagicStone.create(grade, 1));

        killer.sendActionBar(
                Component.text(monsterName, NamedTextColor.GREEN)
                        .append(Component.text(" 처치! ", NamedTextColor.WHITE))
                        .append(Component.text(MagicStoneConfig.getDisplayName(grade), NamedTextColor.GOLD))
                        .append(Component.text(" 획득", NamedTextColor.WHITE))
        );

        killer.playSound(killer.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.2f);
    }
}