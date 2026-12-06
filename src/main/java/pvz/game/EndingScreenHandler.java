package pvz.game;

import java.awt.Graphics2D;
import pvz.world.Layout;

/**
 * 胜利与失败结算画面状态处理器
 *
 * 在结算图展示固定时长后，胜利时尝试进入下一关，失败时回到主菜单
 */
public class EndingScreenHandler implements GameScreenHandler {
    /** 当前处理器负责的结束画面编号（胜利或失败） */
    private final int screenId;

    /**
     * 创建胜利或失败结束画面处理器
     *
     * 参数：screenId 应为 GameScreen.VICTORY 或 GameScreen.LOSS
     */
    public EndingScreenHandler(int screenId) {
        this.screenId = screenId;
    }

    /** 返回负责的画面编号 */
    public int screenId() {
        return screenId;
    }

    /**
     * 累计展示时间，超时后进入下一关或返回主菜单
     *
     * 参数：session 是游戏会话协调器；realElapsed 是真实经过毫秒数
     */
    public void tick(GameSession session, long realElapsed) {
        GameState state = session.state();
        state.time = state.time + realElapsed;
        if (state.time - state.screenStart > Layout.ENDING_SCREEN_DURATION) {
            if (screenId == GameScreen.VICTORY) {
                session.goToNextLevelOrMenu();
            } else {
                state.screen = GameScreen.MENU;
            }
        }
    }

    /** 结算展示期间不响应左键点击 */
    public void onLeftClick(GameSession session, int x, int y, int clickCount) {
    }

    /** 结算展示期间不响应右键点击 */
    public void onRightClick(GameSession session) {
    }

    /** 结算展示期间不处理专属按键 */
    public boolean onKeyPressed(GameSession session, int keyCode) {
        return false;
    }

    /**
     * 绘制胜利或失败全屏结算画面
     *
     * 参数：session 是游戏会话协调器；painter 是画笔；developerMode 表示是否调试模式
     */
    public void render(GameSession session, Graphics2D painter, boolean developerMode) {
        GameState state = session.state();
        session.renderer().draw(painter, state.screen, state.time, state, developerMode);
    }

    /**
     * 结算画面保持背景音乐关闭
     *
     * 参数：session 是游戏会话协调器
     */
    public void syncMusic(GameSession session) {
        session.state().audio.stopMusic();
    }
}
