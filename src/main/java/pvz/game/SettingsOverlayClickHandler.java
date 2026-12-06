package pvz.game;

/**
 * 设置弹窗遮罩拦截处理者
 *
 * 当音量设置弹窗打开时，优先拦截并处理所有鼠标点击，阻止底层画面响应
 */
public class SettingsOverlayClickHandler extends ClickHandler {
    /**
     * 设置弹窗打开时交由 SettingsDialog 处理并消费本次点击
     *
     * 参数：session 是游戏会话协调器；x 和 y 是点击坐标；clickCount 是连击次数
     * 返回：弹窗处于打开状态时返回真
     */
    protected boolean tryHandle(GameSession session, int x, int y, int clickCount) {
        SettingsDialog dialog = session.settingsDialog();
        if (!dialog.isOpen()) {
            return false;
        }
        GameState state = session.state();
        dialog.mousePressed(x, y, state.audio);
        dialog.mouseReleased(state.audio);
        session.requestRepaint();
        return true;
    }
}
