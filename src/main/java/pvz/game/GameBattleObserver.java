package pvz.game;

import pvz.audio.SoundEffect;

/**
 * 默认的游戏战斗事件观察者
 *
 * 响应僵尸越界、出场警报和关卡胜利事件，集中负责画面切换与对应音效播放
 */
public class GameBattleObserver implements BattleEventListener {
    /**
     * 僵尸进入房屋时切换失败画面并播放惊叫和失败音乐
     *
     * 参数：state 是当前游戏状态
     */
    public void onZombieBreached(GameState state) {
        if (state.screen != GameScreen.LOSS) {
            state.audio.stopMusic();
            state.audio.playEffect(SoundEffect.SCREAM);
            state.audio.playEffect(SoundEffect.LOSE_MUSIC);
        }
        state.screen = GameScreen.LOSS;
        state.screenStart = state.time;
    }

    /**
     * 首只僵尸出场时播放警报音效
     *
     * 参数：state 是当前游戏状态
     */
    public void onFirstZombieSpawned(GameState state) {
        state.audio.playEffect(SoundEffect.AWOOGA);
    }

    /**
     * 最后一波僵尸来袭时播放警报音效
     *
     * 参数：state 是当前游戏状态
     */
    public void onFinalWaveReached(GameState state) {
        state.audio.playEffect(SoundEffect.FINAL_WAVE);
    }

    /**
     * 关卡胜利时推进下一关编号、切换胜利画面并播放胜利音乐
     *
     * 参数：state 是当前游戏状态
     */
    public void onLevelVictory(GameState state) {
        state.levelNumber = state.levelNumber + 1;
        state.screen = GameScreen.VICTORY;
        state.screenStart = state.time;
        state.audio.stopMusic();
        state.audio.playEffect(SoundEffect.WIN_MUSIC);
    }
}
