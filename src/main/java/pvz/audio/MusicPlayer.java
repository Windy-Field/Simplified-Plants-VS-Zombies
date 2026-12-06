package pvz.audio;

/**
 * 背景音乐播放接口
 *
 * 只暴露切换和停止背景音乐的操作，避免画面控制器直接耦合短音效或音量细节
 */
public interface MusicPlayer {
    /**
     * 开始或切换背景音乐
     *
     * 参数：musicName 是目标背景音乐名称
     */
    void playMusic(String musicName);

    /**
     * 停止当前背景音乐
     */
    void stopMusic();
}
