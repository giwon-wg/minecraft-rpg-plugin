package test.test.command;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import test.test.shop.ShopLocationManager;

public class SetShopCommand implements CommandExecutor {

    private final ShopLocationManager shopLocationManager;

    public SetShopCommand(ShopLocationManager shopLocationManager) {
        this.shopLocationManager = shopLocationManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!(sender instanceof Player player)) {
            sender.sendMessage("이 명령어는 플레이어만 사용할 수 있습니다.");
            return true;
        }

        if (!player.hasPermission("test.admin.setshop")) {
            player.sendMessage("상점 위치를 설정할 권한이 없습니다.");
            return true;
        }

        Block targetBlock = player.getTargetBlockExact(5);

        if (targetBlock == null) {
            player.sendMessage("5칸 이내의 블록을 바라보고 사용해주세요.");
            return true;
        }

        if (targetBlock.getType() != Material.EMERALD_BLOCK) {
            player.sendMessage("에메랄드 블록만 상점으로 등록할 수 있습니다.");
            return true;
        }

        shopLocationManager.setShopBlock(targetBlock.getLocation());

        player.sendMessage("상점 위치가 등록되었습니다.");
        player.sendMessage("위치: "
                + targetBlock.getWorld().getName() + " "
                + targetBlock.getX() + ", "
                + targetBlock.getY() + ", "
                + targetBlock.getZ());

        return true;
    }
}