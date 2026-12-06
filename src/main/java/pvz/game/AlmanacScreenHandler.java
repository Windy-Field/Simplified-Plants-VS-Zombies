package pvz.game;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import pvz.audio.SoundEffect;

/**
 * 植物与僵尸图鉴画面状态处理器
 *
 * 推进图鉴展示动画，并响应鼠标点击和按键切换、翻页或返回主菜单
 */
public class AlmanacScreenHandler implements GameScreenHandler {
    /** 返回图鉴画面编号 */
    public int screenId() {
        return GameScreen.ALMANAC;
    }

    /**
     * 按真实时间推进图鉴里的动态图帧播放
     *
     * 参数：session 是游戏会话协调器；realElapsed 是真实经过毫秒数
     */
    public void tick(GameSession session, long realElapsed) {
        GameState state = session.state();
        state.time = state.time + realElapsed;
    }

    /**
     * 处理图鉴页内的鼠标点击
     *
     * 参数：session 是游戏会话协调器；x 和 y 是点击坐标；clickCount 是连击次数
     */
    public void onLeftClick(GameSession session, int x, int y, int clickCount) {
        GameState state = session.state();
        if (session.almanac().click(x, y, state.time)) {
            state.screen = GameScreen.MENU;
        }
        state.audio.playEffect(SoundEffect.TAP);
        session.syncMusic();
        session.requestRepaint();
    }

    /** 图鉴右键无特殊行为 */
    public void onRightClick(GameSession session) {
    }

    /**
     * 处理图鉴页内的键盘导航和返回操作
     *
     * 参数：session 是游戏会话协调器；keyCode 是按键编码
     * 返回：消费图鉴按键事件并返回真
     */
    public boolean onKeyPressed(GameSession session, int keyCode) {
        GameState state = session.state();
        if (session.almanac().keyPressed(keyCode, state.time)) {
            state.screen = GameScreen.MENU;
        }
        state.audio.playEffect(SoundEffect.TAP);
        session.syncMusic();
        session.requestRepaint();
        return true;
    }

    /**
     * 绘制图鉴界面
     *
     * 参数：session 是游戏会话协调器；painter 是画笔；developerMode 表示是否调试模式
     */
    public void render(GameSession session, Graphics2D painter, boolean developerMode) {
        painter.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        session.almanac().draw(painter, session.state().time);
    }

    /**
     * 播放图鉴专属背景音乐
     *
     * 参数：session 是游戏会话协调器
     */
    public void syncMusic(GameSession session) {
        session.state().audio.playMusic(SoundEffect.BGM_ALMANAC);
    }
}
