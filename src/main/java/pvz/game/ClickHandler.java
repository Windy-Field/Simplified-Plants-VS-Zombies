package pvz.game;

/**
 * 鼠标左键点击处理者抽象基类（责任链模式）
 *
 * 将设置弹窗拦截、设置入口、返回选关按钮以及当前画面点击分派串成责任链，
 * 每个节点只判断是否属于自己处理的区域，不属于则转发给下一节点
 */
public abstract class ClickHandler {
    /** 责任链中的下一位处理者 */
    protected ClickHandler successor;

    /**
     * 指定责任链中的下一位处理者
     *
     * 参数：next 是后继处理者
     * 返回：返回传入的后继节点便于链式组装
     */
    public ClickHandler setSuccessor(ClickHandler next) {
        successor = next;
        return next;
    }

    /**
     * 处理一次左键点击；当前节点不处理时交给后继节点
     *
     * 参数：session 是游戏会话协调器；x 和 y 是点击坐标；clickCount 是连击次数
     * 返回：已被处理返回真
     */
    public boolean handle(GameSession session, int x, int y, int clickCount) {
        if (tryHandle(session, x, y, clickCount)) {
            return true;
        }
        if (successor != null) {
            return successor.handle(session, x, y, clickCount);
        }
        return false;
    }

    /**
     * 由具体处理者实现的点击尝试逻辑
     *
     * 参数：session 是游戏会话协调器；x 和 y 是点击坐标；clickCount 是连击次数
     * 返回：本节点已经处理并消费了此次点击时返回真，否则返回假交给下一节点
     */
    protected abstract boolean tryHandle(GameSession session, int x, int y, int clickCount);
}
