package pvz.game;

import java.awt.Rectangle;
import pvz.audio.SoundEffect;

/**
 * 角落设置入口按钮点击处理者
 *
 * 检查当前画面是否存在设置按钮且被命中，命中时打开音量设置弹窗
 */
public class SettingsEntryClickHandler extends ClickHandler {
    /**
     * 检查并打开音量设置弹窗
     *
     * 参数：session 是游戏会话协调器；x 和 y 是点击坐标；clickCount 是连击次数
     * 返回：点中设置入口按钮返回真
     */
    protected boolean tryHandle(GameSession session, int x, int y, int clickCount) {
        GameState state = session.state();
        Rectangle settingsButton = SettingsDialog.entryButtonBounds(state.screen);
        if (settingsButton != null && settingsButton.contains(x, y)) {
            state.audio.playEffect(SoundEffect.BUTTON_CLICK);
            session.settingsDialog().open();
            session.requestRepaint();
            return true;
        }
        return false;
    }
}
