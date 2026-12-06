package pvz.game;

import java.nio.file.Files;
import pvz.plant.PlantActions;
import pvz.world.Assets;

/**
 * 游戏会话协调器
 *
 * 将 Game 内部子系统封装成受控接口提供给画面状态和点击责任链使用，
 * 避免各画面处理器直接依赖 Swing 窗口控件或相互交叉引用
 */
public class GameSession {
    /** 游戏主面板，仅用于转交窗口级操作（加载关卡、打开编辑器、重绘和返回选关） */
    private final Game game;

    /** 图片与动画资源 */
    private final Assets assets;

    /** 本局所有运行状态 */
    private final GameState state;

    /** 主画面绘图器 */
    private final GameRenderer renderer;

    /** 选关页面管理器 */
    private final LevelSelection levelSelection;

    /** 图鉴页面管理器 */
    private final Almanac almanac;

    /** 音量设置弹窗 */
    private final SettingsDialog settingsDialog;

    /** 植物行为调度入口 */
    private final PlantActions plantActions;

    /**
     * 创建游戏会话协调器
     *
     * 参数：game 是所属游戏面板；assets 提供素材；state 是游戏状态；
     *       renderer 是主渲染器；levelSelection 是选关界面；almanac 是图鉴；
     *       settingsDialog 是设置弹窗；plantActions 是植物行为入口
     */
    public GameSession(Game game, Assets assets, GameState state, GameRenderer renderer,
            LevelSelection levelSelection, Almanac almanac, SettingsDialog settingsDialog,
            PlantActions plantActions) {
        this.game = game;
        this.assets = assets;
        this.state = state;
        this.renderer = renderer;
        this.levelSelection = levelSelection;
        this.almanac = almanac;
        this.settingsDialog = settingsDialog;
        this.plantActions = plantActions;
    }

    /** 返回图片和动画资源 */
    public Assets assets() {
        return assets;
    }

    /** 返回当前游戏状态 */
    public GameState state() {
        return state;
    }

    /** 返回主画面绘图器 */
    public GameRenderer renderer() {
        return renderer;
    }

    /** 返回选关页面管理器 */
    public LevelSelection levelSelection() {
        return levelSelection;
    }

    /** 返回图鉴管理器 */
    public Almanac almanac() {
        return almanac;
    }

    /** 返回设置弹窗控制器 */
    public SettingsDialog settingsDialog() {
        return settingsDialog;
    }

    /** 返回植物行为调度器 */
    public PlantActions plantActions() {
        return plantActions;
    }

    /** 返回是否处于测试模式 */
    public boolean isTestMode() {
        return game.isTestMode();
    }

    /** 载入当前编号的关卡 */
    public void loadLevel() {
        game.loadLevel();
    }

    /** 打开选关界面 */
    public void openLevelSelection() {
        game.openLevelSelection();
    }

    /** 返回选关界面并清理当前局状态 */
    public void returnToLevelSelection() {
        game.returnToLevelSelection();
    }

    /** 进入开局演出第二段（镜头回移并倒计时） */
    public void beginIntroReturn() {
        game.beginIntroReturn();
    }

    /** 正式进入战斗阶段 */
    public void startPlay() {
        game.startPlay();
    }

    /** 在开局演出的选卡阶段自动飞入必选卡片 */
    public void launchRequiredCards() {
        game.launchRequiredCards();
    }

    /** 打开指定关卡的编辑器窗口 */
    public void openEditor(int level) {
        game.openEditor(level);
    }

    /** 按游戏毫秒数推进战斗步长 */
    public void advancePlayBy(long elapsed) {
        game.advancePlayBy(elapsed);
    }

    /** 通关后存在下一关则进入下一关，否则回到主菜单并重置默认关卡号 */
    public void goToNextLevelOrMenu() {
        if (Files.exists(assets.levelPath(state.levelNumber))) {
            game.loadLevel();
            return;
        }
        state.screen = GameScreen.MENU;
        state.levelNumber = 0;
        game.syncMusic();
    }

    /** 同步当前画面的背景音乐 */
    public void syncMusic() {
        game.syncMusic();
    }

    /** 请求 Swing 面板重绘 */
    public void requestRepaint() {
        game.repaint();
    }
}
