package test.test;

import org.bukkit.plugin.java.JavaPlugin;
import test.test.command.HelloCommand;
import test.test.command.HealCommand;
import test.test.command.SetShopCommand;
import test.test.dungeon.*;
import test.test.listener.PlayerJoinListener;
import test.test.listener.MobKillListener;
import test.test.listener.ShopClickListener;
import test.test.listener.ShopOpenListener;
import test.test.shop.ShopLocationManager;
import test.test.listener.ShopProtectListener;
import test.test.shop.ShopConfig;
import test.test.command.ReloadCommand;
import test.test.reward.MonsterRewardConfig;
import test.test.item.MagicStone;
import test.test.item.CurrencyItem;
import test.test.command.SpawnExchangeCommand;
import test.test.exchange.ExchangeNpcManager;
import test.test.listener.ExchangeNpcListener;
import test.test.listener.MagicStoneExchangeClickListener;
import test.test.bank.BankManager;
import test.test.bank.BankNpcManager;
import test.test.command.SpawnBankCommand;
import test.test.listener.BankClickListener;
import test.test.listener.BankNpcListener;
import test.test.item.MagicStoneConfig;
import test.test.dungeon.DungeonNetherPortalListener;

import java.util.Objects;


public final class Test extends JavaPlugin {

    @Override
    public void onEnable() {
        getLogger().info("Test 플러그인이 활성화되었습니다!");

        saveDefaultConfig();
        getConfig().options().copyDefaults(true);
        saveConfig();

        DungeonSessionManager dungeonSessionManager = new DungeonSessionManager();
        DungeonExpCalculator dungeonExpCalculator = new DungeonExpCalculator();

        DungeonPortalService dungeonPortalService = new DungeonPortalService(
                dungeonSessionManager,
                dungeonExpCalculator
        );
        DungeonExitService dungeonExitService = new DungeonExitService(dungeonSessionManager);
        DungeonLocationManager dungeonLocationManager = new DungeonLocationManager(this);

        DungeonEntranceService dungeonEntranceService = new DungeonEntranceService(
                dungeonSessionManager,
                dungeonLocationManager
        );

        ShopConfig.init(this); // 상점 정보
        MonsterRewardConfig.init(this); // 몬스터 드랍
        MagicStone.init(this); // 마석 정보
        MagicStoneConfig.init(this); // 마석 확률 및 판매가
        CurrencyItem.init(this); // 실물 화폐
        BankManager bankManager = new BankManager(this); // 은행 정보
        BankNpcManager bankNpcManager = new BankNpcManager(this); // 은행 npc

        ShopLocationManager shopLocationManager = new ShopLocationManager(this);
        ExchangeNpcManager exchangeNpcManager = new ExchangeNpcManager(this);

        MonsterCodexManager monsterCodexManager =
                new MonsterCodexManager(this);

        Objects.requireNonNull(getCommand("dungeon")).setExecutor(
                new DungeonCommand(
                        dungeonSessionManager,
                        dungeonPortalService,
                        dungeonLocationManager
                )
        );



        getCommand("hello").setExecutor(new HelloCommand()); // 테스트
        getCommand("heal").setExecutor(new HealCommand()); // 체력, 배고품 컨트롤
        getCommand("setshop").setExecutor(new SetShopCommand(shopLocationManager)); // 상점 지정 명령어
        getCommand("testreload").setExecutor(new ReloadCommand(this)); // config 재설정
        getCommand("spawnexchange").setExecutor(new SpawnExchangeCommand(exchangeNpcManager)); // 마석 npc
        getCommand("spawnbank").setExecutor(new SpawnBankCommand(bankNpcManager)); // 은행 npc

        getServer().getPluginManager().registerEvents(new PlayerJoinListener(bankManager), this); // 환영 인사 및 초기 아이템 지급
        getServer().getPluginManager().registerEvents(new MobKillListener(), this); // 몬스터 처치 보상
        getServer().getPluginManager().registerEvents(new ShopOpenListener(shopLocationManager), this); // 상점 열기
        getServer().getPluginManager().registerEvents(new ShopClickListener(bankManager), this); // 상점 거래
        getServer().getPluginManager().registerEvents(new ShopProtectListener(shopLocationManager), this); // 상점 지정되면 파괴불가
        getServer().getPluginManager().registerEvents(new ExchangeNpcListener(exchangeNpcManager), this);
        getServer().getPluginManager().registerEvents(new MagicStoneExchangeClickListener(bankManager), this);
        getServer().getPluginManager().registerEvents(new BankNpcListener(bankNpcManager, bankManager), this);
        getServer().getPluginManager().registerEvents(new BankClickListener(bankManager, this), this);
        getServer().getPluginManager().registerEvents(
                new DungeonMonsterExpListener(
                        this,
                        dungeonSessionManager,
                        monsterCodexManager,
                        dungeonExpCalculator
                ),
                this
        ); // 던전 로직
        
        getServer().getPluginManager().registerEvents(
                new DungeonPortalClickListener(dungeonPortalService),
                this
        ); // 던전 포탈 로직

        getServer().getPluginManager().registerEvents(
                new ReturnStoneUseListener(dungeonSessionManager, dungeonExitService),
                this
        ); // 던전 귀환

        getServer().getPluginManager().registerEvents(
                new DungeonNetherPortalListener(
                        dungeonSessionManager,
                        dungeonLocationManager,
                        dungeonEntranceService,
                        dungeonPortalService
                ),
                this
        ); // 던전 지옥문식 포탈

    }

    @Override
    public void onDisable() {
        getLogger().info("Test 플러그인이 비활성화되었습니다!");
    }
}