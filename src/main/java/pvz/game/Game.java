package pvz.game;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import pvz.audio.AudioManager;
import pvz.audio.SoundEffect;
import pvz.editor.LevelEditor;
import pvz.level.Level;
import pvz.level.LevelLoader;
import pvz.level.LevelRepository;
import pvz.plant.Cards;
import pvz.plant.Plant;
import pvz.plant.PlantActions;
import pvz.world.Assets;
import pvz.world.Car;
import pvz.world.Layout;

/**
 * 游戏主面板与生命周期总控
 *
 * 将各画面逻辑委托给 GameScreenHandler 状态机，将左键点击委托给 ClickHandler 责任链，
 * 将战斗全局事件通过 BattleEventBus 广播给观察者，自己只负责驱动主循环与组装子系统
 */
public class Game extends JPanel {
    /** 提供图片素材 */
    private final Assets assets;

    /** 这一局的所有数据 */
    private final GameState state = new GameState();

    /** 负责把 state 画出来 */
    private final GameRenderer renderer;

    /** 是否在这个试玩窗口显示开发者调试信息 */
    private final boolean developerMode;

    /** 战斗事件总线，向观察者广播胜利、失败和波次警报 */
    private final BattleEventBus battleEventBus = new BattleEventBus();

    /** 负责出怪、传送带、天空阳光和通关判断 */
    private final LevelSystem levelSystem;

    /** 负责僵尸、子弹、阳光、小推车和特效的更新 */
    private final CombatSystem combatSystem;

    /** 负责读取关卡配置的仓储接口 */
    private final LevelRepository levelLoader;

    /** 选关页独立管理布局和封面，避免把界面资料放进战斗状态 */
    private final LevelSelection levelSelection;

    /** 图鉴单独管理浏览与动画，不把展示状态混入植物和僵尸的战斗对象 */
    private final Almanac almanac;

    /** 音量设置面板与入口按钮管理器 */
    private final SettingsDialog settingsDialog;

    /** 保存从当前游戏打开的编辑器，重复点击时恢复原窗口 */
    private LevelEditor editorWindow;

    /** 编辑器试玩返回时恢复这局游戏的选关页 */
    private final Game selectionOwner;

    /** 负责场上每一株植物每一帧的行为 */
    private final PlantActions plantActions;

    /** 是否处于测试模式（测试时跳过选卡动画，立即更新状态） */
    private final boolean testMode;

    /** 开局演出画面状态处理器 */
    private final IntroScreenHandler introHandler = new IntroScreenHandler();

    /** 选卡画面状态处理器 */
    private final ChooserScreenHandler chooserHandler = new ChooserScreenHandler();

    /** 画面编号到状态处理器的映射表 */
    private final Map<Integer, GameScreenHandler> screenHandlers =
        new HashMap<Integer, GameScreenHandler>();

    /** 左键点击处理责任链头节点 */
    private final ClickHandler clickChain;

    /** 提供给各状态处理器和点击节点使用的会话协调器 */
    private final GameSession session;

    /** 战斗中不足一个固定步长的游戏时间，留到下一次刷新 */
    private long pendingPlayTime;

    /** 每 16 毫秒推进一帧的计时器 */
    private final Timer timer;

    /**
     * 创建游戏画面，并决定是否自动推进和显示开发者调试信息
     *
     * 参数：assets 提供素材；firstLevel 是起始关卡；
     * runTimer 表示是否自动推进；showDeveloperInfo 表示是否显示调试叠层
     */
    public Game(Assets assets, int firstLevel, boolean runTimer,
            boolean showDeveloperInfo) {
        this(assets, firstLevel, runTimer, showDeveloperInfo, null, null);
    }

    /** 参数与普通构造方法相同，sourceEditor 是试玩来源，selectionOwner 是需返回的原游戏 */
    public Game(Assets assets, int firstLevel, boolean runTimer,
            boolean showDeveloperInfo, LevelEditor sourceEditor, Game selectionOwner) {
        this.assets = assets;
        editorWindow = sourceEditor;
        this.selectionOwner = selectionOwner;
        renderer = new GameRenderer(assets);
        developerMode = showDeveloperInfo;
        levelLoader = new LevelLoader(assets);
        levelSelection = new LevelSelection(assets, levelLoader);
        almanac = new Almanac(assets);
        settingsDialog = new SettingsDialog(assets);

        battleEventBus.attach(new GameBattleObserver());
        BattleContext battleContext = new GameBattleContext(assets, state, battleEventBus);
        plantActions = new PlantActions(battleContext);
        levelSystem = new LevelSystem(state, assets, new Random(), battleEventBus);
        combatSystem = new CombatSystem(battleContext);

        testMode = !runTimer;
        state.audio = new AudioManager(assets.audioDirectory(), !testMode);
        state.levelNumber = firstLevel;
        state.time = System.currentTimeMillis();
        state.lastRealTime = state.time;

        session = new GameSession(this, assets, state, renderer,
            levelSelection, almanac, settingsDialog, plantActions);
        registerScreenHandlers();
        clickChain = buildClickChain();
        syncMusic();

        setPreferredSize(new Dimension(Layout.WINDOW_WIDTH, Layout.WINDOW_HEIGHT));
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);

        timer = new Timer(Layout.FIXED_STEP_MS, new FrameListener());
        if (runTimer) {
            timer.start();
        }

        addMouseListener(new GameMouseListener());
        addMouseMotionListener(new PointerListener());
        addKeyListener(new SelectionKeyListener());
    }

    /** 注册全部游戏画面编号对应的状态处理器 */
    private void registerScreenHandlers() {
        registerScreenHandler(new MenuScreenHandler());
        registerScreenHandler(new LevelSelectScreenHandler());
        registerScreenHandler(new AlmanacScreenHandler());
        registerScreenHandler(introHandler);
        registerScreenHandler(chooserHandler);
        registerScreenHandler(new PlayScreenHandler());
        registerScreenHandler(new EndingScreenHandler(GameScreen.VICTORY));
        registerScreenHandler(new EndingScreenHandler(GameScreen.LOSS));
    }

    /** 登记单个画面处理器 */
    private void registerScreenHandler(GameScreenHandler handler) {
        screenHandlers.put(Integer.valueOf(handler.screenId()), handler);
    }

    /** 组装左键点击处理的责任链：设置弹窗遮罩 -> 设置入口 -> 返回选关 -> 当前画面 */
    private ClickHandler buildClickChain() {
        ClickHandler overlay = new SettingsOverlayClickHandler();
        ClickHandler settingsEntry = new SettingsEntryClickHandler();
        ClickHandler returnSelection = new ReturnSelectionClickHandler();
        ClickHandler currentScreen = new CurrentScreenClickHandler(screenHandlers);
        overlay.setSuccessor(settingsEntry);
        settingsEntry.setSuccessor(returnSelection);
        returnSelection.setSuccessor(currentScreen);
        return overlay;
    }

    /** 按当前画面编号查找对应状态处理器 */
    private GameScreenHandler currentHandler() {
        return screenHandlers.get(Integer.valueOf(state.screen));
    }

    /** 用具名计时回调推进游戏，避免构造方法里嵌入事件逻辑 */
    private class FrameListener implements ActionListener {
        /** 参数 event 是计时通知，固定入口保证每帧走同一套更新 */
        public void actionPerformed(ActionEvent event) {
            tick();
        }
    }

    /** 集中处理鼠标按键，右键委派给当前画面，左键交由责任链处理 */
    private class GameMouseListener extends MouseAdapter {
        /** 参数 event 提供按钮和坐标；先获取焦点，让键盘选关立即可用 */
        public void mousePressed(MouseEvent event) {
            requestFocusInWindow();
            if (settingsDialog.isOpen()) {
                if (event.getButton() == MouseEvent.BUTTON1) {
                    settingsDialog.mousePressed(event.getX(), event.getY(), state.audio);
                    repaint();
                }
                return;
            }
            if (event.getButton() == MouseEvent.BUTTON3) {
                GameScreenHandler handler = currentHandler();
                if (handler != null) {
                    handler.onRightClick(session);
                }
            } else if (event.getButton() == MouseEvent.BUTTON1) {
                handleClick(event.getX(), event.getY(), event.getClickCount());
            }
        }

        /** 松开鼠标时结束设置界面的滑块拖动并触发试听 */
        public void mouseReleased(MouseEvent event) {
            if (settingsDialog.isOpen()) {
                settingsDialog.mouseReleased(state.audio);
                repaint();
            }
        }
    }

    /** 移动和拖动复用同一位置记录，保证植物预览跟随鼠标 */
    private class PointerListener extends MouseMotionAdapter {
        /** 参数 event 是鼠标位置，供绘图器读取而不直接绘制 */
        public void mouseMoved(MouseEvent event) {
            state.mouseX = event.getX();
            state.mouseY = event.getY();
        }

        /** 参数 event 是拖动位置，若设置弹窗打开则同步调整音量滑块 */
        public void mouseDragged(MouseEvent event) {
            mouseMoved(event);
            if (settingsDialog.isOpen()) {
                settingsDialog.mouseDragged(event.getX(), event.getY(), state.audio);
                repaint();
            }
        }
    }

    /** 处理全局设置、静音快捷键，其余按键交给当前画面状态处理器 */
    private class SelectionKeyListener extends KeyAdapter {
        /** 参数 event 提供键码；导航后请求重绘，使键盘选中反馈立即出现 */
        public void keyPressed(KeyEvent event) {
            if (settingsDialog.isOpen()) {
                settingsDialog.keyPressed(event.getKeyCode(), state.audio);
                event.consume();
                repaint();
                return;
            }
            if (event.getKeyCode() == KeyEvent.VK_O
                    && SettingsDialog.entryButtonBounds(state.screen) != null) {
                state.audio.playEffect(SoundEffect.BUTTON_CLICK);
                settingsDialog.open();
                event.consume();
                repaint();
                return;
            }
            if (event.getKeyCode() == KeyEvent.VK_M) {
                state.audio.toggleMute();
                repaint();
                return;
            }
            GameScreenHandler handler = currentHandler();
            if (handler != null && handler.onKeyPressed(session, event.getKeyCode())) {
                event.consume();
                return;
            }
            if (event.getKeyCode() == KeyEvent.VK_ESCAPE
                    && GameScreen.canReturnToSelection(state.screen)) {
                state.audio.playEffect(SoundEffect.BUTTON_CLICK);
                returnToLevelSelection();
            }
        }
    }

    /**
     * 推进一次界面刷新：先读取真实耗时，再委派给当前画面状态处理器，最后同步音乐并请求重绘
     */
    private void tick() {
        if (settingsDialog.isOpen()) {
            state.lastRealTime = System.currentTimeMillis();
            repaint();
            return;
        }
        long realElapsed = elapsedSinceLastFrame();
        GameScreenHandler handler = currentHandler();
        if (handler != null) {
            handler.tick(session, realElapsed);
        }
        syncMusic();
        repaint();
    }

    /**
     * 读取这一帧真实经过的时间并限制上限
     *
     * 返回：经过的毫秒数，最多不超过 MAX_FRAME_ELAPSED
     */
    private long elapsedSinceLastFrame() {
        long realNow = System.currentTimeMillis();
        long realElapsed = realNow - state.lastRealTime;
        state.lastRealTime = realNow;

        if (realElapsed < 0) {
            realElapsed = 0;
        }
        if (realElapsed > Layout.MAX_FRAME_ELAPSED) {
            realElapsed = Layout.MAX_FRAME_ELAPSED;
        }
        return realElapsed;
    }

    /** 供会话协调器读取测试模式状态，保持对测试反射修改的实时可见性 */
    boolean isTestMode() {
        return testMode;
    }

    /** 供测试和兼容路径更新飞行卡片 */
    private void updateFlyingCards() {
        chooserHandler.updateFlyingCards(state);
    }

    /** 读取当前关卡，把场地清空并重新摆好卡片和僵尸出场表 */
    public void loadLevel() {
        Level level = levelLoader.load(state.levelNumber);

        state.backgroundIndex = level.backgroundIndex;
        state.background = assets.frame("Background", level.backgroundIndex);
        state.barType = level.barType;
        state.sunValue = level.initialSun;
        state.skySunInterval = level.skySunInterval;

        state.clearField();
        state.schedule.addAll(level.spawns);
        state.pool.addAll(level.cardPool);
        if (level.isNormalMode()) {
            state.bannedPlants.addAll(level.bannedPlants);
            state.requiredPlants.addAll(level.requiredPlants);
            state.maxCards = level.maxCards;
        }

        for (int row = 0; row < Layout.ROW_COUNT; row = row + 1) {
            state.cars.add(new Car(row));
            for (int column = 0; column < Layout.COLUMN_COUNT; column = column + 1) {
                boolean reserved = state.barType == Layout.BAR_BOWLING && column >= 3;
                state.occupied[row][column] = reserved;
            }
        }

        startIntro();
    }

    /** 开出关卡时让必选植物飞进卡槽 */
    void launchRequiredCards() {
        chooserHandler.launchRequiredCards(state, testMode);
    }

    /** 真正开始打关卡：正常模式先按选好的卡摆出卡槽，然后切到游戏画面 */
    void startPlay() {
        pendingPlayTime = 0;
        state.cards.clear();
        if (state.barType == Layout.BAR_NORMAL) {
            state.cards.addAll(Cards.staticBar(state.selected));
        }
        state.introZombies.clear();
        state.introChooser = false;
        state.introChooserExiting = false;
        state.introReturning = false;
        state.cameraOffset = Layout.CAMERA_LEFT_OFFSET;
        state.screen = GameScreen.PLAY;
        state.playStart = state.time;
        state.lastSkySun = state.time;
        state.lastCardTime = state.time - Layout.CONVEYOR_CARD_INTERVAL - 1;
        syncMusic();
    }

    /** 开始开局演出第一段：把镜头推到右边扫一遍僵尸 */
    private void startIntro() {
        if (testMode) {
            if (state.barType == Layout.BAR_NORMAL) {
                state.screen = GameScreen.CHOOSE;
                launchRequiredCards();
                syncMusic();
            } else {
                startPlay();
            }
            return;
        }

        state.introReturning = false;
        state.introChooser = false;
        state.screen = GameScreen.INTRO;
        syncMusic();

        state.cards.clear();
        buildIntroZombies();
        state.cameraOffset = Layout.CAMERA_LEFT_OFFSET;
        state.introStart = state.time;
    }

    /** 开始开局演出第二段：镜头移回草坪，然后倒计时三秒 */
    void beginIntroReturn() {
        state.cards.clear();
        if (state.barType == Layout.BAR_NORMAL) {
            state.cards.addAll(Cards.staticBar(state.selected));
        }
        state.introChooser = false;
        state.introChooserExiting = false;
        state.introReturning = true;
        state.introReturnStart = state.time;
        state.screen = GameScreen.INTRO;
    }

    /** 供测试和开场演出复用生成展示僵尸 */
    private void buildIntroZombies() {
        introHandler.buildIntroZombies(assets, state);
    }

    /** 供测试推进第二段开局演出 */
    private void updateIntroReturn() {
        introHandler.updateIntroReturn(session);
    }

    /**
     * 处理一次左键点击
     *
     * 参数：x 和 y 是点击位置
     */
    public void click(int x, int y) {
        handleClick(x, y, 1);
    }

    /**
     * 将左键点击交给点击责任链依次处理
     *
     * 参数：x 和 y 是点击位置；clickCount 是连击次数
     */
    private void handleClick(int x, int y, int clickCount) {
        clickChain.handle(session, x, y, clickCount);
    }

    /**
     * 在事件线程中打开或恢复指定关卡的编辑器窗口
     *
     * 参数：level 是要打开的关卡编号
     */
    void openEditor(int level) {
        SwingUtilities.invokeLater(new OpenEditorTask(level));
    }

    /** 在事件线程中创建或恢复同一个编辑器，连续点击也不会重复创建窗口 */
    private class OpenEditorTask implements Runnable {
        private final int level;

        /** 参数 level 是点击编辑按钮时选中的关卡，保存下来避免使用上一局的编号 */
        OpenEditorTask(int level) {
            this.level = level;
        }

        /** 创建时载入选中的关卡，已打开时仅恢复窗口，保留编辑器中尚未保存的内容 */
        public void run() {
            if (editorWindow == null || !editorWindow.isDisplayable()) {
                Path levelDirectory = assets.levelPath(0).getParent();
                Path assetRoot = levelDirectory.getParent();
                editorWindow = LevelEditor.createWindow(assets, assetRoot, level, Game.this);
            }
            editorWindow.setState(JFrame.NORMAL);
            editorWindow.setVisible(true);
            editorWindow.toFront();
            editorWindow.requestFocus();
        }
    }

    /** 进入选关时重新读取封面，编辑器保存过的关卡无需重启游戏就能展示 */
    void openLevelSelection() {
        levelSelection.open(state.levelNumber);
        state.startingMenu = false;
        state.screen = GameScreen.LEVEL_SELECT;
        syncMusic();
    }

    /** 放弃当前战斗后回到选关，清空对象和动画状态，重选当前关卡时从头开始 */
    void returnToLevelSelection() {
        if (selectionOwner != null) {
            stop();
            Window preview = SwingUtilities.getWindowAncestor(this);
            if (preview != null) {
                preview.dispose();
            }
            selectionOwner.state.levelNumber = state.levelNumber;
            selectionOwner.returnToLevelSelection();
            Window original = SwingUtilities.getWindowAncestor(selectionOwner);
            if (original instanceof JFrame) {
                JFrame frame = (JFrame) original;
                frame.setState(JFrame.NORMAL);
            }
            if (original != null) {
                original.setVisible(true);
                original.toFront();
            }
            selectionOwner.requestFocusInWindow();
            return;
        }
        state.clearField();
        state.introZombies.clear();
        state.introChooser = false;
        state.introChooserExiting = false;
        state.introReturning = false;
        pendingPlayTime = 0;
        openLevelSelection();
        repaint();
    }

    /**
     * 把战斗推进到指定的游戏时间，不依赖真实时钟
     *
     * 参数：elapsed 是本次需要增加的游戏毫秒数
     */
    public void step(long elapsed) {
        if (state.screen == GameScreen.PLAY) {
            long targetTime = state.playStart + elapsed;
            long remaining = targetTime - state.time - pendingPlayTime;
            advancePlayBy(remaining);
        }
    }

    /**
     * 把游戏时间积攒起来，按固定的小步推进战斗
     *
     * 参数：elapsed 是本次增加的游戏毫秒数
     */
    void advancePlayBy(long elapsed) {
        if (elapsed <= 0) {
            return;
        }
        pendingPlayTime = pendingPlayTime + elapsed;
        while (pendingPlayTime >= Layout.FIXED_STEP_MS && state.screen == GameScreen.PLAY) {
            pendingPlayTime = pendingPlayTime - Layout.FIXED_STEP_MS;
            state.time = state.time + Layout.FIXED_STEP_MS;
            updateLevel();
        }
    }

    /** 推进关卡一帧：出僵尸、出卡、掉阳光，然后更新所有物体，最后回收死掉的并检查通关 */
    private void updateLevel() {
        levelSystem.updateSpawnsAndDrops();

        plantActions.updateAll();
        combatSystem.updateAll();

        state.reapDeadObjects();

        if (levelSystem.isVictoryReady()) {
            battleEventBus.notifyLevelVictory(state);
        }
    }

    /** 按当前画面状态处理器同步背景音乐 */
    void syncMusic() {
        GameScreenHandler handler = currentHandler();
        if (handler != null) {
            handler.syncMusic(session);
        }
    }

    /**
     * 把画面画出来，委派给当前画面处理器并叠加通用设置入口和弹窗
     */
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D painter = (Graphics2D) graphics.create();
        GameScreenHandler handler = currentHandler();
        if (handler != null) {
            handler.render(session, painter, developerMode);
        }
        settingsDialog.drawEntryButton(painter, state.screen);
        if (settingsDialog.isOpen()) {
            settingsDialog.drawOverlay(painter, state.audio, state.mouseX, state.mouseY);
        }
        painter.dispose();
    }

    /** 返回本关的卡槽模式，供无需窗口的测试核对 */
    public int getBarType() {
        return state.barType;
    }

    /** 返回当前画面编号，供菜单到选关再到关卡的流程验证 */
    public int getScreen() {
        return state.screen;
    }

    /** 返回当前关卡编号，供选关结果验证而不暴露可写状态 */
    public int getLevelNumber() {
        return state.levelNumber;
    }

    /** 停掉这一局并释放音频线程 */
    public void stop() {
        timer.stop();
        state.audio.stopAll();
    }

    /** 查询这一局是不是还在跑 */
    public boolean isRunning() {
        return timer.isRunning();
    }

    /** 返回已经种下的植物数量，供测试核对 */
    public int getPlantCount() {
        int count = 0;
        for (Plant plant : state.plants) {
            if (plant.alive) {
                count = count + 1;
            }
        }
        return count;
    }

    /** 返回此刻还在场上的僵尸数量，供测试核对 */
    public int getZombieCount() {
        return state.zombies.size();
    }

    /**
     * 返回指定僵尸的横坐标，供自检核对不同推进方式的结果
     *
     * 参数：index 是僵尸在出场列表中的位置
     * 返回：该僵尸图片左边缘的横坐标
     */
    public double getZombieX(int index) {
        return state.zombies.get(index).x;
    }

    /** 返回当前卡槽里的卡片数量，供测试核对 */
    public int getCardCount() {
        return state.cards.size();
    }
}
