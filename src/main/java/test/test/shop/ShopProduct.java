package test.test.shop;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;
import java.util.List;
import test.test.item.CurrencyItem;

public enum ShopProduct {

    BEGINNER_SWORD(
            "beginner_sword",
            10,
            Material.IRON_SWORD,
            "§f초보자 검",
            3,
            List.of("§7처음 모험을 시작하는 자를 위한 검입니다.")
    ),

    BREAD_BUNDLE(
            "bread_bundle",
            12,
            Material.BREAD,
            "§f빵 16개",
            2,
            List.of("§7든든한 모험용 식량입니다.")
    ),

    SHIELD(
            "shield",
            14,
            Material.SHIELD,
            "§f낡은 방패",
            5,
            List.of("§7몬스터의 공격을 막는 기본 방패입니다.")
    ),

    BOW(
            "bow",
            16,
            Material.BOW,
            "§f초보자 활",
            7,
            List.of("§7원거리 전투를 시작하기 위한 활입니다.")
    );

    private final String configKey;
    private final int slot;
    private final Material material;
    private final String displayName;
    private final int defaultCost;
    private final List<String> description;

    ShopProduct(String configKey, int slot, Material material, String displayName, int defaultCost, List<String> description) {
        this.configKey = configKey;
        this.slot = slot;
        this.material = material;
        this.displayName = displayName;
        this.defaultCost = defaultCost;
        this.description = description;
    }

    public String getConfigKey() {
        return configKey;
    }

    public int getSlot() {
        return slot;
    }

    public int getDefaultCost() {
        return defaultCost;
    }

    public int getCost() {
        return ShopConfig.getPrice(this);
    }

    public String getDisplayName() {
        return displayName;
    }

    public ItemStack createDisplayItem() {
        ItemStack item = new ItemStack(material);

        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(displayName);

        List<String> lore = new java.util.ArrayList<>(description);
        lore.add("");
        lore.add("§e가격: " + CurrencyItem.formatCopper(getCost()));
        lore.add("§a클릭해서 구매");

        meta.setLore(lore);
        item.setItemMeta(meta);

        return item;
    }

    public ItemStack createRewardItem() {
        ItemStack item;

        if (this == BREAD_BUNDLE) {
            item = new ItemStack(Material.BREAD, 16);
        } else {
            item = new ItemStack(material, 1);
        }

        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(displayName);
        meta.setLore(List.of("§7몬스터 코인 상점에서 구매한 아이템입니다."));
        item.setItemMeta(meta);

        return item;
    }

    public static ShopProduct findBySlot(int slot) {
        return Arrays.stream(values())
                .filter(product -> product.slot == slot)
                .findFirst()
                .orElse(null);
    }
}