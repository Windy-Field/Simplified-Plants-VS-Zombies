package pvz.audio;

/**
 * 完整音频服务组合接口
 *
 * 组合短音效、背景音乐与音量设置接口，方便总控生命周期统一释放音频资源
 */
public interface AudioService extends SoundPlayer, MusicPlayer, AudioSettings {
    /**
     * 停止所有音频输出并释放资源
     */
    void stopAll();
}
