package pvz;

import java.awt.Graphics2D;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import pvz.audio.AudioManager;
import pvz.audio.AudioService;
import pvz.audio.AudioSettings;
import pvz.audio.MusicPlayer;
import pvz.audio.SoundEffect;
import pvz.audio.SoundPlayer;
import pvz.game.BattleContext;
import pvz.game.BattleEventBus;
import pvz.game.BattleEventListener;
import pvz.game.ClickHandler;
import pvz.game.CurrentScreenClickHandler;
import pvz.game.Game;
import pvz.game.GameBattleContext;
import pvz.game.GameScreen;
import pvz.game.GameScreenHandler;
import pvz.game.GameSession;
import pvz.game.GameState;
import pvz.game.LevelSelection;
import pvz.game.ReturnSelectionClickHandler;
import pvz.game.SettingsDialog;
import pvz.game.SettingsEntryClickHandler;
import pvz.game.SettingsOverlayClickHandler;
import pvz.level.Level;
import pvz.level.LevelLoader;
import pvz.level.LevelRepository;
import pvz.plant.Plant;
import pvz.plant.PlantActions;
import pvz.plant.PlantBehavior;
import pvz.plant.PlantBehaviorRegistry;
import pvz.plant.PlantFactory;
import pvz.world.Assets;
import pvz.world.Bullet;
import pvz.world.BulletCatalog;
import pvz.world.BulletDefinition;
import pvz.world.Car;
import pvz.world.GameEntity;
import pvz.world.Layout;
import pvz.zombie.ArmorMaterial;
import pvz.zombie.Zombie;
import pvz.zombie.ZombieActions;
import pvz.zombie.ZombieBehavior;
import pvz.zombie.ZombieBehaviorRegistry;
import pvz.zombie.ZombieFactory;

/**
 * 面向对象设计原则与架构模式验证测试
 *
 * 检验 SOLID、组合复用、迪米特法则以及策略、工厂、状态、观察者、责任链模式是否正确落地
 */
public class OopArchitectureTest {
    /**
     * 执行全部面向对象架构验证
     *
     * 参数：assets 是已加载的游戏素材；project 是素材目录路径
     */
    public static void run(Assets assets, Path project) {
        checkAudioAndRepositoryContracts(assets);
        checkBulletCatalogAndEntityReap(assets);
        checkPlantStrategyAndOpenClosed(assets);
        checkZombieStrategyAndArmorMaterial(assets);
        checkObserverEventBus(assets);
        checkClickChainAndStateScreen(assets);
        System.out.println("PASS: OOP architecture (SOLID, Strategy, Factory, State, Observer, Chain)");
    }

    /** 验证音频接口隔离与关卡仓储依赖倒置 */
    private static void checkAudioAndRepositoryContracts(Assets assets) {
        AudioManager audioManager = new AudioManager(null, false);
        check(audioManager instanceof SoundPlayer, "AudioManager 未实现 SoundPlayer 接口");
        check(audioManager instanceof MusicPlayer, "AudioManager 未实现 MusicPlayer 接口");
        check(audioManager instanceof AudioSettings, "AudioManager 未实现 AudioSettings 接口");
        check(audioManager instanceof AudioService, "AudioManager 未实现 AudioService 接口");

        AudioSettings settings = audioManager;
        settings.setMusicVolume(42);
        check(settings.getMusicVolume() == 42, "通过 AudioSettings 修改音量失败");

        LevelRepository realLoader = new LevelLoader(assets);
        check(!realLoader.levelNumbers().isEmpty(), "关卡仓储未能列出有效关卡");

        StubLevelRepository stubRepo = new StubLevelRepository();
        LevelSelection selection = new LevelSelection(assets, stubRepo);
        selection.open(0);
        check(selection.selectedLevel() == 0, "LevelSelection 未正确使用注入的 LevelRepository");
    }

    /** 验证子弹资料注册表与 GameEntity 多态回收 */
    private static void checkBulletCatalogAndEntityReap(Assets assets) {
        BulletDefinition customBullet = new BulletDefinition(
            "CustomPea", 75, true, "PeaNormalExplode", SoundEffect.FIRE_PEA);
        BulletCatalog.register(customBullet);
        try {
            BulletDefinition resolved = BulletCatalog.definitionOf("CustomPea");
            check(resolved.damage == 75 && resolved.ice
                && SoundEffect.FIRE_PEA.equals(resolved.transformSound),
                "BulletCatalog 自定义子弹注册未生效");
        } finally {
            BulletCatalog.unregister("CustomPea");
        }

        BulletDefinition originalPea = BulletCatalog.definitionOf("PeaNormal");
        BulletCatalog.register(new BulletDefinition(
            "PeaNormal", 75, true, "PeaNormalExplode", SoundEffect.FIRE_PEA));
        try {
            Bullet bullet = new Bullet("PeaNormal", 100, 100, 2, 100, assets);
            check(bullet.damage == 75 && bullet.ice, "Bullet 未读取 BulletCatalog 中的配置属性");
        } finally {
            BulletCatalog.register(originalPea);
        }

        GameState state = new GameState();
        Plant plant = PlantFactory.create("Peashooter",
            Layout.columnCenter(1), Layout.rowBottom(1), 1, 1, assets, 100L, true);
        Car car = new Car(1);
        check(plant instanceof GameEntity && car instanceof GameEntity,
            "Plant 与 Car 必须实现统一的 GameEntity 契约");
        plant.alive = false;
        car.alive = false;
        state.plants.add(plant);
        state.cars.add(car);
        state.reapDeadObjects();
        check(state.plants.isEmpty() && state.cars.isEmpty(),
            "reapDeadObjects 应通过 GameEntity 统一回收植物与小推车");
    }

    /** 验证植物策略注册与开闭原则 */
    private static void checkPlantStrategyAndOpenClosed(Assets assets) {
        PlantBehavior originalBehavior = PlantBehaviorRegistry.behaviorFor("Peashooter");
        CountingPlantBehavior customBehavior = new CountingPlantBehavior();
        PlantBehaviorRegistry.register("Peashooter", customBehavior);
        try {
            GameState state = new GameState();
            state.time = 500L;
            Plant plant = PlantFactory.create("Peashooter",
                Layout.columnCenter(2), Layout.rowBottom(2), 2, 2, assets, 100L, true);
            check(customBehavior.placedCount == 1, "PlantFactory 创建植物时未触发策略 onPlaced");
            state.plants.add(plant);
            PlantActions actions = new PlantActions(assets, state);
            actions.updateAll();
            check(customBehavior.updateCount == 1, "PlantActions 未通过多态委派给新注册策略");
        } finally {
            PlantBehaviorRegistry.register("Peashooter", originalBehavior);
        }
    }

    /** 验证僵尸策略注册、工厂创建与防具材质数据驱动音效 */
    private static void checkZombieStrategyAndArmorMaterial(Assets assets) {
        ZombieBehavior originalBehavior = ZombieBehaviorRegistry.behaviorFor("Zombie");
        CountingZombieBehavior customBehavior = new CountingZombieBehavior();
        ZombieBehaviorRegistry.register("Zombie", customBehavior);
        try {
            GameState state = new GameState();
            state.time = 500L;
            Zombie zombie = ZombieFactory.create("Zombie", 2, Layout.rowBottom(2), assets, 100L);
            state.zombies.add(zombie);
            ZombieActions actions = new ZombieActions(assets, state);
            actions.updateAll();
            check(customBehavior.specialCount == 1, "ZombieActions 未多态调用自定义僵尸策略");
        } finally {
            ZombieBehaviorRegistry.register("Zombie", originalBehavior);
        }

        Zombie cone = ZombieFactory.create("ConeheadZombie", 0, Layout.rowBottom(0), assets, 100L);
        Zombie bucket = ZombieFactory.create("BucketheadZombie", 0, Layout.rowBottom(0), assets, 100L);
        Zombie football = ZombieFactory.create("FootballZombie", 0, Layout.rowBottom(0), assets, 100L);
        check(cone.armorMaterial() == ArmorMaterial.PLASTIC, "路障僵尸防具材质应为 PLASTIC");
        check(bucket.armorMaterial() == ArmorMaterial.METAL, "铁桶僵尸防具材质应为 METAL");
        check(football.armorMaterial() == ArmorMaterial.METAL, "橄榄球僵尸防具材质应为 METAL");

        Random random = new Random(0L);
        String coneSound = SoundEffect.hitSoundFor(cone, random);
        check(SoundEffect.PLASTIC_HIT.equals(coneSound), "塑料防具受击音效不正确");
    }

    /** 验证战斗事件总线与观察者模式 */
    private static void checkObserverEventBus(Assets assets) {
        GameState state = new GameState();
        state.screen = GameScreen.PLAY;
        state.time = 1000L;

        RecordingBattleObserver observer = new RecordingBattleObserver();
        BattleEventBus bus = new BattleEventBus();
        bus.attach(observer);

        BattleContext context = new GameBattleContext(assets, state, bus);
        Zombie zombie = ZombieFactory.create("Zombie", 2, Layout.rowBottom(2), assets, 100L);
        zombie.x = -500;
        context.addZombie(zombie);

        ZombieActions actions = new ZombieActions(context);
        actions.updateAll();
        check(observer.breachCount == 1, "僵尸突破防线时未通知观察者");
    }

    /** 验证点击处理责任链在弹窗打开时拦截向后继传播 */
    private static void checkClickChainAndStateScreen(Assets assets) {
        Game game = new Game(assets, 0, false, false);
        SettingsDialog dialog = readSettingsDialog(game);
        GameState state = readGameState(game);
        dialog.open();

        RecordingScreenHandler screenHandler = new RecordingScreenHandler();
        java.util.Map<Integer, GameScreenHandler> handlers =
            new java.util.HashMap<Integer, GameScreenHandler>();
        handlers.put(Integer.valueOf(state.screen), screenHandler);

        ClickHandler overlay = new SettingsOverlayClickHandler();
        ClickHandler entry = new SettingsEntryClickHandler();
        ClickHandler back = new ReturnSelectionClickHandler();
        ClickHandler current = new CurrentScreenClickHandler(handlers);
        overlay.setSuccessor(entry);
        entry.setSuccessor(back);
        back.setSuccessor(current);

        GameSession session = new GameSession(game, assets, state, null, null, null, dialog, null);
        overlay.handle(session, 10, 10, 1);
        check(screenHandler.clickCount == 0, "设置弹窗打开时点击责任链不应传到底层画面处理器");
        game.stop();
    }

    /** 通过反射读取 Game 内部的 SettingsDialog 用于责任链集成测试 */
    private static SettingsDialog readSettingsDialog(Game game) {
        try {
            java.lang.reflect.Field field = Game.class.getDeclaredField("settingsDialog");
            field.setAccessible(true);
            return (SettingsDialog) field.get(game);
        } catch (Exception exception) {
            throw new IllegalStateException("无法读取 settingsDialog", exception);
        }
    }

    /** 通过反射读取 Game 内部的 GameState 用于责任链集成测试 */
    private static GameState readGameState(Game game) {
        try {
            java.lang.reflect.Field field = Game.class.getDeclaredField("state");
            field.setAccessible(true);
            return (GameState) field.get(game);
        } catch (Exception exception) {
            throw new IllegalStateException("无法读取 state", exception);
        }
    }

    /** 断言工具，条件不成立时抛出带明确说明的异常 */
    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }

    /** 关卡仓储桩实现，验证 LevelSelection 对抽象仓储接口的依赖倒置 */
    private static class StubLevelRepository implements LevelRepository {
        /** 返回仅包含第 0 关的编号列表 */
        public List<Integer> levelNumbers() {
            List<Integer> numbers = new ArrayList<Integer>();
            numbers.add(Integer.valueOf(0));
            return numbers;
        }

        /** 返回一个最小可用的关卡配置对象 */
        public Level load(int levelNumber) {
            return new Level();
        }
    }

    /** 计数用自定义植物行为策略 */
    private static class CountingPlantBehavior implements PlantBehavior {
        int placedCount;
        int updateCount;

        /** 记录植物放置事件 */
        public void onPlaced(Plant plant, Assets assets, long time) {
            placedCount = placedCount + 1;
        }

        /** 记录植物每帧更新事件 */
        public void update(Plant plant, BattleContext context) {
            updateCount = updateCount + 1;
        }
    }

    /** 计数用自定义僵尸行为策略 */
    private static class CountingZombieBehavior implements ZombieBehavior {
        int specialCount;

        /** 不启用标准受伤阶段 */
        public boolean usesStandardDamageStates() {
            return false;
        }

        /** 不需要脚底对齐 */
        public boolean alignFeetOnSpawn() {
            return false;
        }

        /** 返回僵尸自身名字 */
        public String stateAnimation(Zombie zombie, boolean fighting) {
            return zombie.name;
        }

        /** 返回僵尸自身名字 */
        public String collisionAnimation(Zombie zombie) {
            return zombie.name;
        }

        /** 返回普通死亡动画名 */
        public String deathAnimation(Zombie zombie, Assets assets, boolean explosion) {
            return "ZombieDie";
        }

        /** 记录特殊动作调用并占满本帧 */
        public boolean updateSpecialAction(Zombie zombie, BattleContext context) {
            specialCount = specialCount + 1;
            return true;
        }

        /** 无触碰前抢先动作 */
        public boolean handlePreActionTrigger(Zombie zombie, BattleContext context) {
            return false;
        }

        /** 无攻击动作 */
        public void performAttack(Zombie zombie, Plant prey, Zombie opponent, BattleContext context) {
        }

        /** 无特殊重击响应 */
        public void onInstantHit(Zombie zombie, BattleContext context, boolean explosion) {
        }

        /** 直接标记死亡 */
        public void startDeath(Zombie zombie, BattleContext context, boolean explosion) {
            zombie.alive = false;
        }

        /** 无收尾效果 */
        public void onDeathAnimationFinished(Zombie zombie, BattleContext context) {
        }
    }

    /** 记录战斗事件通知次数的测试观察者 */
    private static class RecordingBattleObserver implements BattleEventListener {
        int breachCount;

        /** 记录僵尸越界事件 */
        public void onZombieBreached(GameState state) {
            breachCount = breachCount + 1;
        }

        /** 忽略首只僵尸通知 */
        public void onFirstZombieSpawned(GameState state) {
        }

        /** 忽略最后一波通知 */
        public void onFinalWaveReached(GameState state) {
        }

        /** 忽略胜利通知 */
        public void onLevelVictory(GameState state) {
        }
    }

    /** 记录点击是否传到画面状态层的测试处理器 */
    private static class RecordingScreenHandler implements GameScreenHandler {
        int clickCount;

        /** 返回主菜单编号 */
        public int screenId() {
            return GameScreen.MENU;
        }

        /** 空实现 */
        public void tick(GameSession session, long realElapsed) {
        }

        /** 统计收到的左键点击次数 */
        public void onLeftClick(GameSession session, int x, int y, int count) {
            clickCount = clickCount + 1;
        }

        /** 空实现 */
        public void onRightClick(GameSession session) {
        }

        /** 空实现 */
        public boolean onKeyPressed(GameSession session, int keyCode) {
            return false;
        }

        /** 空实现 */
        public void render(GameSession session, Graphics2D painter, boolean developerMode) {
        }

        /** 空实现 */
        public void syncMusic(GameSession session) {
        }
    }
}
