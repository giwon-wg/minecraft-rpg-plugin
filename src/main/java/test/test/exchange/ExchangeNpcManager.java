package test.test.exchange;

import net.kyori.adventure.text.Component;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public class ExchangeNpcManager {

    private final NamespacedKey exchangeNpcKey;

    public ExchangeNpcManager(JavaPlugin plugin) {
        this.exchangeNpcKey = new NamespacedKey(plugin, "magic_stone_exchange_npc");
    }

    public void spawn(Player player) {
        Villager villager = (Villager) player.getWorld().spawnEntity(player.getLocation(), EntityType.VILLAGER);

        villager.customName(Component.text("마석 거래상"));
        villager.setCustomNameVisible(true);
        villager.setAI(false);
        villager.setSilent(true);
        villager.setInvulnerable(true);
        villager.setRemoveWhenFarAway(false);
        villager.setProfession(Villager.Profession.CLERIC);

        villager.getPersistentDataContainer().set(exchangeNpcKey, PersistentDataType.INTEGER, 1);
    }

    public boolean isExchangeNpc(Entity entity) {
        return entity.getPersistentDataContainer().has(exchangeNpcKey, PersistentDataType.INTEGER);
    }
}