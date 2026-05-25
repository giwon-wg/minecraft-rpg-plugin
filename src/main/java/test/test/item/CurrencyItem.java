package test.test.item;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

public class CurrencyItem {

    private static NamespacedKey currencyKey;
    private static NamespacedKey currencyTypeKey;

    public static void init(JavaPlugin plugin) {
        currencyKey = new NamespacedKey(plugin, "currency");
        currencyTypeKey = new NamespacedKey(plugin, "currency_type");
    }

    public static ItemStack create(CurrencyType type, int amount) {
        ItemStack item = new ItemStack(type.getMaterial(), amount);

        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(type.getDisplayName());

        meta.setLore(List.of(
                "§7실물 화폐입니다.",
                "§e은행에 입금하여 안전하게 보관할 수 있습니다."
        ));

        meta.getPersistentDataContainer().set(currencyKey, PersistentDataType.INTEGER, 1);
        meta.getPersistentDataContainer().set(currencyTypeKey, PersistentDataType.STRING, type.name());

        item.setItemMeta(meta);
        return item;
    }

    public static boolean isCurrency(ItemStack item) {
        if (item == null) {
            return false;
        }

        if (!item.hasItemMeta()) {
            return false;
        }

        ItemMeta meta = item.getItemMeta();

        return meta.getPersistentDataContainer().has(currencyKey, PersistentDataType.INTEGER);
    }

    public static CurrencyType getType(ItemStack item) {
        if (!isCurrency(item)) {
            return null;
        }

        String typeName = item.getItemMeta()
                .getPersistentDataContainer()
                .get(currencyTypeKey, PersistentDataType.STRING);

        if (typeName == null) {
            return null;
        }

        try {
            return CurrencyType.valueOf(typeName);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public static List<ItemStack> createByCopperAmount(int copperAmount) {
        List<ItemStack> items = new ArrayList<>();

        if (copperAmount <= 0) {
            return items;
        }

        int gold = copperAmount / CurrencyType.GOLD.getCopperValue();
        copperAmount %= CurrencyType.GOLD.getCopperValue();

        int silver = copperAmount / CurrencyType.SILVER.getCopperValue();
        copperAmount %= CurrencyType.SILVER.getCopperValue();

        int copper = copperAmount;

        addCurrencyStacks(items, CurrencyType.GOLD, gold);
        addCurrencyStacks(items, CurrencyType.SILVER, silver);
        addCurrencyStacks(items, CurrencyType.COPPER, copper);

        return items;
    }

    private static void addCurrencyStacks(List<ItemStack> items, CurrencyType type, int amount) {
        while (amount > 0) {
            int stackAmount = Math.min(amount, 64);
            items.add(create(type, stackAmount));
            amount -= stackAmount;
        }
    }

    public static String formatCopper(int copperAmount) {
        int gold = copperAmount / CurrencyType.GOLD.getCopperValue();
        copperAmount %= CurrencyType.GOLD.getCopperValue();

        int silver = copperAmount / CurrencyType.SILVER.getCopperValue();
        copperAmount %= CurrencyType.SILVER.getCopperValue();

        int copper = copperAmount;

        StringBuilder builder = new StringBuilder();

        if (gold > 0) {
            builder.append("§6금화 ").append(gold).append("개 ");
        }

        if (silver > 0) {
            builder.append("§f은화 ").append(silver).append("개 ");
        }

        if (copper > 0 || builder.isEmpty()) {
            builder.append("§c동화 ").append(copper).append("개");
        }

        return builder.toString();
    }

    public static int getTotalCopper(org.bukkit.entity.Player player) {
        int total = 0;

        for (ItemStack item : player.getInventory().getStorageContents()) {
            CurrencyType type = getType(item);

            if (type == null) {
                continue;
            }

            total += type.getCopperValue() * item.getAmount();
        }

        return total;
    }

    public static int removeAllCurrency(org.bukkit.entity.Player player) {
        int total = 0;

        org.bukkit.inventory.PlayerInventory inventory = player.getInventory();
        ItemStack[] contents = inventory.getStorageContents();

        for (int i = 0; i < contents.length; i++) {
            ItemStack item = contents[i];
            CurrencyType type = getType(item);

            if (type == null) {
                continue;
            }

            total += type.getCopperValue() * item.getAmount();
            inventory.setItem(i, null);
        }

        return total;
    }

    public static boolean canFitItems(org.bukkit.entity.Player player, List<ItemStack> items) {
        ItemStack[] contents = player.getInventory().getStorageContents();

        ItemStack[] simulatedContents = new ItemStack[contents.length];

        for (int i = 0; i < contents.length; i++) {
            if (contents[i] != null) {
                simulatedContents[i] = contents[i].clone();
            }
        }

        for (ItemStack rewardItem : items) {
            if (rewardItem == null) {
                continue;
            }

            int remaining = rewardItem.getAmount();
            int maxStackSize = rewardItem.getMaxStackSize();

            for (int i = 0; i < simulatedContents.length; i++) {
                ItemStack current = simulatedContents[i];

                if (current == null) {
                    int addAmount = Math.min(remaining, maxStackSize);

                    ItemStack clone = rewardItem.clone();
                    clone.setAmount(addAmount);
                    simulatedContents[i] = clone;

                    remaining -= addAmount;
                } else if (current.isSimilar(rewardItem)) {
                    int space = current.getMaxStackSize() - current.getAmount();

                    if (space > 0) {
                        int addAmount = Math.min(remaining, space);
                        current.setAmount(current.getAmount() + addAmount);
                        remaining -= addAmount;
                    }
                }

                if (remaining <= 0) {
                    break;
                }
            }

            if (remaining > 0) {
                return false;
            }
        }

        return true;
    }

}