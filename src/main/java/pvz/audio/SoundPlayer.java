package pvz.audio;

/**
 * 短音效播放接口
 *
 * 将短音效触发能力从完整的音频管理器中拆出，遵循接口隔离原则
 */
public interface SoundPlayer {
    /**
     * 播放一次短音效
     *
     * 参数：effectName 是音效名
     */
    void playEffect(String effectName);

    /**
     * 从一组候选音效中随机挑选一个播放
     *
     * 参数：candidates 是候选音效名数组
     */
    void playRandomEffect(String[] candidates);
}
