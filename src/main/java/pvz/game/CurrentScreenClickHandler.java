package pvz.game;

import java.util.Map;

/**
 * 当前画面点击兜底处理者
 *
 * 将前面全局按钮未拦截的点击，按当前画面编号分派给对应的 GameScreenHandler
 */
public class CurrentScreenClickHandler extends ClickHandler {
    /** 画面编号到画面状态处理器的映射 */
    private final Map<Integer, GameScreenHandler> screenHandlers;

    /**
     * 创建当前画面点击分派节点
     *
     * 参数：handlers 是画面编号与处理器的映射表
     */
    public CurrentScreenClickHandler(Map<Integer, GameScreenHandler> handlers) {
        screenHandlers = handlers;
    }

    /**
     * 根据当前画面查找对应处理器并执行左键点击逻辑
     *
     * 参数：session 是游戏会话协调器；x 和 y 是点击坐标；clickCount 是连击次数
     * 返回：找到对应处理器并执行后返回真
     */
    protected boolean tryHandle(GameSession session, int x, int y, int clickCount) {
        GameScreenHandler handler = screenHandlers.get(Integer.valueOf(session.state().screen));
        if (handler == null) {
            return false;
        }
        handler.onLeftClick(session, x, y, clickCount);
        return true;
    }
}
