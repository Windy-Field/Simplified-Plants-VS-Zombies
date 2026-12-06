package pvz.audio;

/**
 * 音频音量与静音设置接口
 *
 * 供设置弹窗等界面读取和修改音量状态，不暴露音频缓存或背景线程控制
 */
public interface AudioSettings {
    /** 返回当前是否已静音 */
    boolean isMuted();

    /**
     * 设置是否全局静音
     *
     * 参数：nextMuted 为真表示静音，为假表示取消静音
     */
    void setMuted(boolean nextMuted);

    /**
     * 切换静音状态
     *
     * 返回：切换后是否处于静音状态
     */
    boolean toggleMute();

    /** 返回当前音乐音量百分比（0 到 100） */
    int getMusicVolume();

    /**
     * 调整背景音乐音量
     *
     * 参数：volume 是目标音量百分比
     */
    void setMusicVolume(int volume);

    /** 返回当前短音效音量百分比（0 到 100） */
    int getEffectVolume();

    /**
     * 调整短音效音量
     *
     * 参数：volume 是目标音量百分比
     */
    void setEffectVolume(int volume);
}
