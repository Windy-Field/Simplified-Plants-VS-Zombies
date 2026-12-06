package pvz.game;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import pvz.audio.SoundEffect;
import pvz.world.Layout;

/**
 * 主菜单画面状态处理器
 *
 * 处理点击冒险模式按钮后的闪烁跳转延迟、图鉴入口点击以及主菜单背景音乐
 */
public class MenuScreenHandler implements GameScreenHandler {
    /** 返回主菜单画面编号 */
    public int screenId() {
        return GameScreen.MENU;
    }

    /**
     * 推进主菜单延迟跳转计时，点击冒险模式后等待菜单闪烁结束进入选关页
     *
     * 参数：session 是游戏会话协调器；realElapsed 是真实经过毫秒数
     */
    public void tick(GameSession session, long realElapsed) {
        GameState state = session.state();
        state.time = state.time + realElapsed;
        if (state.startingMenu && state.time - state.screenStart > Layout.MENU_START_DELAY) {
            state.startingMenu = false;
            session.openLevelSelection();
        }
    }

    /**
     * 分派主菜单上的图鉴入口和冒险模式入口点击
     *
     * 参数：session 是游戏会话协调器；x 和 y 是点击坐标；clickCount 是连击次数
     */
    public void onLeftClick(GameSession session, int x, int y, int clickCount) {
        GameState state = session.state();
        Rectangle book = new Rectangle(Layout.ALMANAC_BUTTON_LEFT, Layout.ALMANAC_BUTTON_TOP,
            Layout.ALMANAC_BUTTON_WIDTH, Layout.ALMANAC_BUTTON_HEIGHT);
        if (book.contains(x, y)) {
            state.startingMenu = false;
            session.almanac().open(state.time);
            state.screen = GameScreen.ALMANAC;
            state.audio.playEffect(SoundEffect.TAP);
            session.syncMusic();
            session.requestRepaint();
            return;
        }
        Rectangle option = new Rectangle(Layout.MENU_BUTTON_LEFT, Layout.MENU_BUTTON_TOP,
            Layout.MENU_BUTTON_WIDTH, Layout.MENU_BUTTON_HEIGHT);
        if (option.contains(x, y)) {
            state.audio.playEffect(SoundEffect.GRAVE_BUTTON);
            state.audio.playEffect(SoundEffect.EVIL_LAUGH);
            if (session.isTestMode()) {
                session.openLevelSelection();
                return;
            }
            state.startingMenu = true;
            state.screenStart = state.time;
        }
    }

    /** 主菜单右键无特殊行为 */
    public void onRightClick(GameSession session) {
    }

    /** 主菜单无专属按键逻辑 */
    public boolean onKeyPressed(GameSession session, int keyCode) {
        return false;
    }

    /**
     * 绘制主菜单画面
     *
     * 参数：session 是游戏会话协调器；painter 是画笔；developerMode 表示是否调试模式
     */
    public void render(GameSession session, Graphics2D painter, boolean developerMode) {
        GameState state = session.state();
        session.renderer().draw(painter, state.screen, state.time, state, developerMode);
    }

    /**
     * 播放主菜单背景音乐
     *
     * 参数：session 是游戏会话协调器
     */
    public void syncMusic(GameSession session) {
        session.state().audio.playMusic(SoundEffect.BGM_MENU);
    }
}
