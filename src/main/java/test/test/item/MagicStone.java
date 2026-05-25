package test.test.item;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public class MagicStone {

    private static NamespacedKey magicStoneKey;
    private static NamespacedKey gradeKey;

    public static void init(JavaPlugin plugin) {
        magicStoneKey = new NamespacedKey(plugin, "magic_stone");
        gradeKey = new NamespacedKey(plugin, "magic_stone_grade");
    }

    public static ItemStack create(MagicStoneGrade grade, int amount) {
        ItemStack item = new ItemStack(grade.getMaterial(), amount);

        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(MagicStoneConfig.getDisplayName(grade));
        meta.setLore(List.of(
                "§7몬스터에게서 얻은 마력이 담긴 결정입니다.",
                "§e기초 재료로 사용되며, 화폐로 교환할 수도 있습니다.",
                "",
                "§f판매가: " + formatCopper(MagicStoneConfig.getSellPriceCopper(grade))
        ));

        meta.getPersistentDataContainer().set(magicStoneKey, PersistentDataType.INTEGER, 1);
        meta.getPersistentDataContainer().set(gradeKey, PersistentDataType.STRING, grade.name());

        item.setItemMeta(meta);
        return item;
    }

    public static boolean isMagicStone(ItemStack item) {
        if (item == null) {
            return false;
        }

        if (!item.hasItemMeta()) {
            return false;
        }

        ItemMeta meta = item.getItemMeta();

        return meta.getPersistentDataContainer().has(magicStoneKey, PersistentDataType.INTEGER);
    }

    public static MagicStoneGrade getGrade(ItemStack item) {
        if (!isMagicStone(item)) {
            return null;
        }

        String gradeName = item.getItemMeta()
                .getPersistentDataContainer()
                .get(gradeKey, PersistentDataType.STRING);

        if (gradeName == null) {
            return null;
        }

        try {
            return MagicStoneGrade.valueOf(gradeName);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static String formatCopper(int copper) {
        int gold = copper / 10000;
        int remainAfterGold = copper % 10000;

        int silver = remainAfterGold / 100;
        int copperRemain = remainAfterGold % 100;

        StringBuilder builder = new StringBuilder();

        if (gold > 0) {
            builder.append("§6금화 ").append(gold).append("개 ");
        }

        if (silver > 0) {
            builder.append("§f은화 ").append(silver).append("개 ");
        }

        if (copperRemain > 0 || builder.isEmpty()) {
            builder.append("§c동화 ").append(copperRemain).append("개");
        }

        return builder.toString();
    }
}