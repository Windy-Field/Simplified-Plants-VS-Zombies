package pvz.game;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import pvz.audio.SoundEffect;

/**
 * 关卡选择画面状态处理器
 *
 * 将鼠标点击和方向键操作委托给 LevelSelection，并根据返回动作启动关卡、打开编辑器或返回菜单
 */
public class LevelSelectScreenHandler implements GameScreenHandler {
    /** 返回选关画面编号 */
    public int screenId() {
        return GameScreen.LEVEL_SELECT;
    }

    /**
     * 推进选关界面的时钟用于封面与弹窗动画同步
     *
     * 参数：session 是游戏会话协调器；realElapsed 是真实经过毫秒数
     */
    public void tick(GameSession session, long realElapsed) {
        GameState state = session.state();
        state.time = state.time + realElapsed;
    }

    /**
     * 处理选关页面的鼠标单击或双击
     *
     * 参数：session 是游戏会话协调器；x 和 y 是点击坐标；clickCount 是连击次数
     */
    public void onLeftClick(GameSession session, int x, int y, int clickCount) {
        String action = session.levelSelection().click(x, y, clickCount);
        applySelectionAction(session, action);
        session.syncMusic();
        session.requestRepaint();
    }

    /** 选关页面右键无特殊行为 */
    public void onRightClick(GameSession session) {
    }

    /**
     * 处理选关页面的键盘方向选择、回车开打和退出返回
     *
     * 参数：session 是游戏会话协调器；keyCode 是按键编码
     * 返回：总是消费选关界面的键盘事件
     */
    public boolean onKeyPressed(GameSession session, int keyCode) {
        String action = session.levelSelection().keyPressed(keyCode);
        applySelectionAction(session, action);
        session.syncMusic();
        session.requestRepaint();
        return true;
    }

    /**
     * 绘制选关界面
     *
     * 参数：session 是游戏会话协调器；painter 是画笔；developerMode 表示是否调试模式
     */
    public void render(GameSession session, Graphics2D painter, boolean developerMode) {
        painter.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        session.levelSelection().draw(painter);
    }

    /**
     * 选关页面沿用主菜单背景音乐
     *
     * 参数：session 是游戏会话协调器
     */
    public void syncMusic(GameSession session) {
        session.state().audio.playMusic(SoundEffect.BGM_MENU);
    }

    /**
     * 执行选关界面的动作指令
     *
     * 参数：session 是游戏会话协调器；action 是选关界面返回的动作字符串
     */
    private static void applySelectionAction(GameSession session, String action) {
        GameState state = session.state();
        if (action.equals("back")) {
            state.audio.playEffect(SoundEffect.BUTTON_CLICK);
            state.screen = GameScreen.MENU;
            session.syncMusic();
        } else if (action.equals("edit")) {
            state.audio.playEffect(SoundEffect.BUTTON_CLICK);
            int level = session.levelSelection().selectedLevel();
            if (level >= 0) {
                session.openEditor(level);
            }
        } else if (action.equals("start")) {
            state.audio.playEffect(SoundEffect.BUTTON_CLICK);
            int level = session.levelSelection().selectedLevel();
            if (level >= 0) {
                state.levelNumber = level;
                session.loadLevel();
            }
        }
    }
}
