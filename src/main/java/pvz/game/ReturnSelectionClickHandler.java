package pvz.game;

import java.awt.Rectangle;
import pvz.audio.SoundEffect;
import pvz.world.Layout;

/**
 * 关卡内左上角“返回选关”按钮点击处理者
 *
 * 在允许返回选关的画面中，检查点击是否落在返回按钮区域并执行退回
 */
public class ReturnSelectionClickHandler extends ClickHandler {
    /**
     * 检查并响应返回选关按钮点击
     *
     * 参数：session 是游戏会话协调器；x 和 y 是点击坐标；clickCount 是连击次数
     * 返回：点中返回选关按钮返回真
     */
    protected boolean tryHandle(GameSession session, int x, int y, int clickCount) {
        GameState state = session.state();
        if (!GameScreen.canReturnToSelection(state.screen)) {
            return false;
        }
        Rectangle button = new Rectangle(Layout.RETURN_SELECTION_LEFT,
            Layout.RETURN_SELECTION_TOP, Layout.RETURN_SELECTION_WIDTH,
            Layout.RETURN_SELECTION_HEIGHT);
        if (button.contains(x, y)) {
            state.audio.playEffect(SoundEffect.BUTTON_CLICK);
            session.returnToLevelSelection();
            return true;
        }
        return false;
    }
}
