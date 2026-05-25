package test.test.bank;

import net.kyori.adventure.text.Component;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public class BankNpcManager {

    private final NamespacedKey bankNpcKey;

    public BankNpcManager(JavaPlugin plugin) {
        this.bankNpcKey = new NamespacedKey(plugin, "bank_npc");
    }

    public void spawn(Player player) {
        Villager villager = (Villager) player.getWorld().spawnEntity(player.getLocation(), EntityType.VILLAGER);

        villager.customName(Component.text("은행원"));
        villager.setCustomNameVisible(true);
        villager.setAI(false);
        villager.setSilent(true);
        villager.setInvulnerable(true);
        villager.setRemoveWhenFarAway(false);
        villager.setProfession(Villager.Profession.LIBRARIAN);

        villager.getPersistentDataContainer().set(bankNpcKey, PersistentDataType.INTEGER, 1);
    }

    public boolean isBankNpc(Entity entity) {
        return entity.getPersistentDataContainer().has(bankNpcKey, PersistentDataType.INTEGER);
    }
}