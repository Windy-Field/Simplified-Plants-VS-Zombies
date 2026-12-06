package pvz.game;

import java.util.ArrayList;
import java.util.List;

/**
 * 战斗事件发布主题（观察者模式 Subject）
 *
 * 维护所有已注册的战斗观察者，并在关键节点广播通知，避免行为系统直接修改画面或播放通关音乐
 */
public class BattleEventBus {
    /** 已登记的战斗观察者列表 */
    private final List<BattleEventListener> listeners = new ArrayList<BattleEventListener>();

    /**
     * 注册一个战斗事件观察者
     *
     * 参数：listener 是要登记的观察者
     */
    public void attach(BattleEventListener listener) {
        if (listener == null) {
            return;
        }
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    /**
     * 注销一个战斗事件观察者
     *
     * 参数：listener 是要移除的观察者
     */
    public void detach(BattleEventListener listener) {
        listeners.remove(listener);
    }

    /**
     * 通知所有观察者：敌方僵尸已突破防线
     *
     * 参数：state 是当前游戏状态
     */
    public void notifyZombieBreached(GameState state) {
        for (int index = 0; index < listeners.size(); index = index + 1) {
            listeners.get(index).onZombieBreached(state);
        }
    }

    /**
     * 通知所有观察者：第一只僵尸已经出场
     *
     * 参数：state 是当前游戏状态
     */
    public void notifyFirstZombieSpawned(GameState state) {
        for (int index = 0; index < listeners.size(); index = index + 1) {
            listeners.get(index).onFirstZombieSpawned(state);
        }
    }

    /**
     * 通知所有观察者：已经进入最后一波进攻
     *
     * 参数：state 是当前游戏状态
     */
    public void notifyFinalWaveReached(GameState state) {
        for (int index = 0; index < listeners.size(); index = index + 1) {
            listeners.get(index).onFinalWaveReached(state);
        }
    }

    /**
     * 通知所有观察者：本关已经胜利
     *
     * 参数：state 是当前游戏状态
     */
    public void notifyLevelVictory(GameState state) {
        for (int index = 0; index < listeners.size(); index = index + 1) {
            listeners.get(index).onLevelVictory(state);
        }
    }
}
