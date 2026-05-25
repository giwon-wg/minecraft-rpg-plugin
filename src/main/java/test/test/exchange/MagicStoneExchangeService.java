package test.test.exchange;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import test.test.item.MagicStone;
import test.test.item.MagicStoneGrade;
import test.test.item.MagicStoneConfig;

import java.util.List;

public class MagicStoneExchangeService {

    public static int calculateSellCopper(Player player) {
        int total = 0;

        for (ItemStack item : player.getInventory().getStorageContents()) {
            MagicStoneGrade grade = MagicStone.getGrade(item);

            if (grade == null) {
                continue;
            }

            total += MagicStoneConfig.getSellPriceCopper(grade) * item.getAmount();
        }

        return total;
    }

    public static int removeAllMagicStones(Player player) {
        int total = 0;

        PlayerInventory inventory = player.getInventory();
        ItemStack[] storageContents = inventory.getStorageContents();

        for (int i = 0; i < storageContents.length; i++) {
            ItemStack item = storageContents[i];
            MagicStoneGrade grade = MagicStone.getGrade(item);

            if (grade == null) {
                continue;
            }

            total += MagicStoneConfig.getSellPriceCopper(grade) * item.getAmount();
            inventory.setItem(i, null);
        }

        return total;
    }

    public static boolean hasEmptySlots(Player player, List<ItemStack> rewardItems) {
        int emptySlotCount = 0;

        for (ItemStack item : player.getInventory().getStorageContents()) {
            if (item == null) {
                emptySlotCount++;
            }
        }

        return emptySlotCount >= rewardItems.size();
    }
}