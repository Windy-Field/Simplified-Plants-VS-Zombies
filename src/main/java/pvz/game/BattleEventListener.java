package pvz.game;

/**
 * 战斗事件观察者接口
 *
 * 用于接收僵尸越界、首只僵尸登场、最后一波和关卡通关通知，实现战斗实体与界面流转的解耦
 */
public interface BattleEventListener {
    /**
     * 当敌方僵尸突破草坪左边界进入屋子时触发
     *
     * 参数：state 是当前游戏状态
     */
    void onZombieBreached(GameState state);

    /**
     * 当本关第一只僵尸出场时触发
     *
     * 参数：state 是当前游戏状态
     */
    void onFirstZombieSpawned(GameState state);

    /**
     * 当本关进入最后一波僵尸进攻阶段时触发
     *
     * 参数：state 是当前游戏状态
     */
    void onFinalWaveReached(GameState state);

    /**
     * 当本关全部僵尸被消灭且场上特效结束后触发
     *
     * 参数：state 是当前游戏状态
     */
    void onLevelVictory(GameState state);
}
