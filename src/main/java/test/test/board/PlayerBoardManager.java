package test.test.board;

import io.papermc.paper.scoreboard.numbers.NumberFormat;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.ScoreboardManager;
import test.test.bank.BankManager;
import test.test.item.CurrencyItem;

public class PlayerBoardManager {

    private static final String OBJECTIVE_NAME = "test_status";

    public static void update(Player player, BankManager bankManager) {
        ScoreboardManager manager = Bukkit.getScoreboardManager();

        if (manager == null) {
            return;
        }

        Scoreboard board = manager.getNewScoreboard();

        Objective objective = board.registerNewObjective(
                OBJECTIVE_NAME,
                "dummy",
                "§6재화 정보"
        );

        objective.setDisplaySlot(DisplaySlot.SIDEBAR);
        objective.numberFormat(NumberFormat.blank());

        int bankBalance = bankManager.getBalance(player);
        int inventoryMoney = CurrencyItem.getTotalCopper(player);

        objective.getScore("§7────────").setScore(4);
        objective.getScore("§f은행: " + CurrencyItem.formatCopper(bankBalance)).setScore(3);
        objective.getScore("§f소지: " + CurrencyItem.formatCopper(inventoryMoney)).setScore(2);
        objective.getScore("§7──────── ").setScore(1);

        player.setScoreboard(board);
    }
}