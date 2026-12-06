package pvz.game;

import java.awt.Graphics2D;

/**
 * 游戏画面状态接口（状态模式）
 *
 * 每个游戏画面（主菜单、选关、图鉴、开局演出、选卡、战斗、胜负结算）各自实现自己的
 * 定时推进、输入响应、绘制和音乐同步逻辑，消除 Game 中的大段画面分支判断
 */
public interface GameScreenHandler {
    /**
     * 返回该处理器对应的画面编号
     *
     * 返回：GameScreen 中定义的常量编号
     */
    int screenId();

    /**
     * 推进当前画面的每帧逻辑
     *
     * 参数：session 是游戏会话协调器；realElapsed 是本帧经过的真实毫秒数
     */
    void tick(GameSession session, long realElapsed);

    /**
     * 处理当前画面内的左键点击
     *
     * 参数：session 是游戏会话协调器；x 和 y 是点击坐标；clickCount 是连击次数
     */
    void onLeftClick(GameSession session, int x, int y, int clickCount);

    /**
     * 处理当前画面内的右键点击
     *
     * 参数：session 是游戏会话协调器
     */
    void onRightClick(GameSession session);

    /**
     * 处理当前画面内的按键输入
     *
     * 参数：session 是游戏会话协调器；keyCode 是按键编码
     * 返回：已消费该按键返回真，未处理返回假
     */
    boolean onKeyPressed(GameSession session, int keyCode);

    /**
     * 绘制当前画面主体内容
     *
     * 参数：session 是游戏会话协调器；painter 是画笔；developerMode 表示是否显示调试叠层
     */
    void render(GameSession session, Graphics2D painter, boolean developerMode);

    /**
     * 同步当前画面对应的背景音乐与倒计时提示音
     *
     * 参数：session 是游戏会话协调器
     */
    void syncMusic(GameSession session);
}
