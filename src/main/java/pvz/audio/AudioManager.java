package pvz.audio;

import java.awt.GraphicsEnvironment;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineListener;
import javax.sound.sampled.SourceDataLine;

/**
 * 负责加载和播放游戏背景音乐与短音效
 *
 * 背景音乐使用后台线程流式循环播放，短音效把解码后的音频缓存进内存以降低卡顿
 * 在测试模式或无声卡环境中自动跳过硬件输出，同时保留切歌与音效触发记录供核对
 */
public class AudioManager implements AudioService {
    /** 音乐默认音量百分比（0 到 100） */
    public static final int DEFAULT_MUSIC_VOLUME = 75;

    /** 音效默认音量百分比（0 到 100） */
    public static final int DEFAULT_EFFECT_VOLUME = 90;

    /** 音量不为零时的最低增益（分贝），避免过小值溢出声卡范围 */
    private static final float MIN_GAIN_DB = -36.0f;

    /** 音乐最大增益（分贝） */
    private static final float MAX_MUSIC_GAIN_DB = 0.0f;

    /** 音效最大增益（分贝），略高于背景音乐以突出打击与提示音 */
    private static final float MAX_EFFECT_GAIN_DB = 2.0f;

    /** 同时播放的短音效数量上限，防止大量豌豆齐射时占满声卡通道 */
    private static final int MAX_CONCURRENT_CLIPS = 16;

    /** 相同高频短音效的最小触发间隔（毫秒），防止同一帧叠加爆音 */
    private static final long DEFAULT_THROTTLE_MS = 70L;

    /** 流式读取背景音乐的缓冲区字节数 */
    private static final int STREAM_BUFFER_BYTES = 8192;

    /** 音乐音频行的打开缓冲字节数，约 200 毫秒以兼顾起播迅速与不断音 */
    private static final int MUSIC_LINE_BUFFER_BYTES = 8820;

    /** 音乐线程单次写入音频行的分块大小，较小分块可以让切歌和起播更跟手 */
    private static final int MUSIC_WRITE_CHUNK_BYTES = 2048;

    /** 最多保留多少条音效触发记录，避免长时间游玩列表无限增长 */
    private static final int MAX_EVENT_HISTORY = 200;

    /** 存放 WAV 音频文件的目录 */
    private final Path audioDirectory;

    /** 是否允许真实输出到声卡（测试或无头模式下为假） */
    private final boolean playbackEnabled;

    /** 用于随机挑选同类音效 */
    private final Random random = new Random();

    /** 缓存已经读取的短音效音频数据 */
    private final Map<String, SoundData> cachedEffects = new HashMap<String, SoundData>();

    /** 记录每个音效上一次播放的系统时刻（毫秒） */
    private final Map<String, Long> lastPlayedAt = new HashMap<String, Long>();

    /** 按顺序记录最近触发过的音效名称，便于自动化测试验证 */
    private final List<String> playedEffects = new ArrayList<String>();

    /** 是否处于静音状态 */
    private boolean muted;

    /** 当前背景音乐音量百分比（0 到 100） */
    private int musicVolume = DEFAULT_MUSIC_VOLUME;

    /** 当前短音效音量百分比（0 到 100） */
    private int effectVolume = DEFAULT_EFFECT_VOLUME;

    /** 当前场景应当播放的背景音乐名称（静音时也会保留，取消静音后可恢复） */
    private String currentMusic;

    /** 正在输出背景音乐的音频行 */
    private SourceDataLine musicLine;

    /** 播放背景音乐的后台守护线程 */
    private Thread musicThread;

    /** 切歌版本号，每次切换或停止音乐都会递增，让旧线程自己退出 */
    private int musicGeneration;

    /** 当前正在播放中的短音效通道数量 */
    private int activeClips;

    /**
     * 创建音频管理器
     *
     * 参数：directory 是存放 WAV 文件的目录；enablePlayback 表示是否允许调用系统声卡
     */
    public AudioManager(Path directory, boolean enablePlayback) {
        audioDirectory = directory;
        boolean headless = GraphicsEnvironment.isHeadless();
        playbackEnabled = enablePlayback && !headless && directory != null
            && Files.isDirectory(directory);
    }

    /**
     * 开始或切换背景音乐；若已在播放同一首曲目则直接跳过，不从头打断
     *
     * 参数：musicName 是目标背景音乐名称（不含扩展名）
     */
    public synchronized void playMusic(String musicName) {
        if (musicName == null || musicName.isEmpty()) {
            stopMusic();
            return;
        }
        if (musicName.equals(currentMusic) && musicThread != null && musicThread.isAlive()) {
            return;
        }
        stopCurrentMusicLine();
        currentMusic = musicName;
        if (!playbackEnabled || muted || musicVolume <= 0) {
            return;
        }
        startMusicThread(musicName);
    }

    /**
     * 停止当前背景音乐并清空当前曲目记录
     */
    public synchronized void stopMusic() {
        stopCurrentMusicLine();
        currentMusic = null;
    }

    /**
     * 切换静音状态；关闭静音时会立即恢复当前场景应播的背景音乐
     *
     * 返回：切换后是否处于静音状态
     */
    public synchronized boolean toggleMute() {
        setMuted(!muted);
        return muted;
    }

    /**
     * 设置是否全局静音；取消静音且音乐音量大于零时会立即恢复当前场景背景音乐
     *
     * 参数：nextMuted 为真表示静音，为假表示取消静音
     */
    public synchronized void setMuted(boolean nextMuted) {
        muted = nextMuted;
        if (muted) {
            stopCurrentMusicLine();
        } else if (playbackEnabled && musicVolume > 0 && currentMusic != null) {
            startMusicThread(currentMusic);
        }
    }

    /** 返回当前音乐音量百分比（0 到 100） */
    public synchronized int getMusicVolume() {
        return musicVolume;
    }

    /** 返回当前音效音量百分比（0 到 100） */
    public synchronized int getEffectVolume() {
        return effectVolume;
    }

    /**
     * 调整背景音乐音量并立即应用到正在播放的音频行
     *
     * 参数：volume 是目标音量百分比，会自动限制在 0 到 100 之间
     */
    public synchronized void setMusicVolume(int volume) {
        musicVolume = clampVolume(volume);
        if (musicVolume <= 0) {
            stopCurrentMusicLine();
            return;
        }
        if (muted || !playbackEnabled) {
            return;
        }
        if (musicLine != null && musicLine.isOpen()) {
            float decibels = volumeToDecibels(musicVolume, MAX_MUSIC_GAIN_DB);
            applyGain(musicLine, decibels);
            return;
        }
        if (currentMusic != null) {
            startMusicThread(currentMusic);
        }
    }

    /**
     * 调整短音效音量
     *
     * 参数：volume 是目标音量百分比，会自动限制在 0 到 100 之间
     */
    public synchronized void setEffectVolume(int volume) {
        effectVolume = clampVolume(volume);
    }

    /** 把音量百分比限制在 0 到 100 之间 */
    private static int clampVolume(int volume) {
        if (volume < 0) {
            return 0;
        }
        if (volume > 100) {
            return 100;
        }
        return volume;
    }

    /** 按人耳听感把 0 到 100 的音量百分比换算为分贝增益 */
    private static float volumeToDecibels(int volumePercent, float maxDecibels) {
        if (volumePercent <= 0) {
            return MIN_GAIN_DB;
        }
        double ratio = volumePercent / 100.0;
        float decibels = (float) (20.0 * Math.log10(ratio)) + maxDecibels;
        if (decibels < MIN_GAIN_DB) {
            return MIN_GAIN_DB;
        }
        return decibels;
    }

    /**
     * 播放一次短音效
     *
     * 参数：effectName 是音效名（对应 WAV 文件名）
     */
    public void playEffect(String effectName) {
        if (effectName == null || effectName.isEmpty()) {
            return;
        }
        recordEffect(effectName);
        if (!playbackEnabled || isMuted() || getEffectVolume() <= 0) {
            return;
        }
        if (!canStartEffect(effectName)) {
            return;
        }
        SoundData data = loadEffectData(effectName);
        if (data == null) {
            return;
        }
        playClipAsync(data);
    }

    /**
     * 从一组候选音效中随机挑选一个播放
     *
     * 参数：candidates 是候选音效名数组
     */
    public void playRandomEffect(String[] candidates) {
        if (candidates == null || candidates.length == 0) {
            return;
        }
        String chosen = SoundEffect.pickRandom(candidates, random);
        playEffect(chosen);
    }

    /**
     * 返回当前是否已静音
     */
    public synchronized boolean isMuted() {
        return muted;
    }

    /**
     * 返回当前记录的背景音乐名称，未播放时返回 null
     */
    public synchronized String getCurrentMusic() {
        return currentMusic;
    }

    /**
     * 返回最近触发过的音效名称列表副本，供测试核对
     */
    public synchronized List<String> getPlayedEffects() {
        return new ArrayList<String>(playedEffects);
    }

    /**
     * 清空已记录的音效触发历史
     */
    public synchronized void clearHistory() {
        playedEffects.clear();
    }

    /**
     * 在窗口关闭或游戏停止时释放所有音频线程和缓存
     */
    public synchronized void stopAll() {
        stopMusic();
        cachedEffects.clear();
        lastPlayedAt.clear();
    }

    /** 把触发过的音效名记入历史列表，超出上限时丢弃最早的一条 */
    private synchronized void recordEffect(String effectName) {
        if (playedEffects.size() >= MAX_EVENT_HISTORY) {
            playedEffects.remove(0);
        }
        playedEffects.add(effectName);
    }

    /** 判断同一音效是否满足最小间隔且并发通道未满 */
    private synchronized boolean canStartEffect(String effectName) {
        if (activeClips >= MAX_CONCURRENT_CLIPS) {
            return false;
        }
        long now = System.currentTimeMillis();
        Long previous = lastPlayedAt.get(effectName);
        if (previous != null && now - previous.longValue() < DEFAULT_THROTTLE_MS) {
            return false;
        }
        lastPlayedAt.put(effectName, Long.valueOf(now));
        return true;
    }

    /** 在独立事件回调到来之前先加减并发计数，避免超限 */
    private synchronized void changeActiveClips(int delta) {
        activeClips = activeClips + delta;
        if (activeClips < 0) {
            activeClips = 0;
        }
    }

    /** 仅关闭当前音频行和后台线程，保留 currentMusic 以便取消静音后恢复 */
    private synchronized void stopCurrentMusicLine() {
        musicGeneration = musicGeneration + 1;
        if (musicLine != null) {
            musicLine.stop();
            musicLine.flush();
            musicLine.close();
            musicLine = null;
        }
        if (musicThread != null) {
            musicThread.interrupt();
            musicThread = null;
        }
    }

    /** 创建并启动新的背景音乐循环线程 */
    private synchronized void startMusicThread(String musicName) {
        int generation = musicGeneration;
        Path file = audioDirectory.resolve(musicName + ".wav");
        if (!Files.isRegularFile(file)) {
            return;
        }
        Thread thread = new Thread(new MusicLoopTask(file, generation), "PVZ-BGM-" + musicName);
        thread.setDaemon(true);
        musicThread = thread;
        thread.start();
    }

    /** 从磁盘读取并缓存短音效，后续再次播放无需重新打开文件 */
    private synchronized SoundData loadEffectData(String effectName) {
        SoundData existing = cachedEffects.get(effectName);
        if (existing != null) {
            return existing;
        }
        Path file = audioDirectory.resolve(effectName + ".wav");
        if (!Files.isRegularFile(file)) {
            return null;
        }
        try (AudioInputStream input = AudioSystem.getAudioInputStream(file.toFile())) {
            AudioFormat format = input.getFormat();
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] chunk = new byte[STREAM_BUFFER_BYTES];
            int bytesRead = input.read(chunk, 0, chunk.length);
            while (bytesRead > 0) {
                buffer.write(chunk, 0, bytesRead);
                bytesRead = input.read(chunk, 0, chunk.length);
            }
            SoundData loaded = new SoundData(format, buffer.toByteArray());
            cachedEffects.put(effectName, loaded);
            return loaded;
        } catch (Exception exception) {
            return null;
        }
    }

    /** 打开一个 Clip 通道并异步播放短音效 */
    private void playClipAsync(SoundData data) {
        Clip clip = null;
        try {
            ByteArrayInputStream bytes = new ByteArrayInputStream(data.pcmBytes);
            AudioInputStream stream = new AudioInputStream(
                bytes, data.format, data.pcmBytes.length / data.format.getFrameSize());
            clip = AudioSystem.getClip();
            clip.addLineListener(new ClipCloseListener(clip));
            clip.open(stream);
            float decibels = volumeToDecibels(getEffectVolume(), MAX_EFFECT_GAIN_DB);
            applyGain(clip, decibels);
            changeActiveClips(1);
            clip.start();
        } catch (Exception exception) {
            if (clip != null) {
                clip.close();
            }
        }
    }

    /** 按分贝调整音频行主音量；如果系统混音器不支持音量控制则静默忽略 */
    private static void applyGain(javax.sound.sampled.Line line, float decibels) {
        if (!line.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            return;
        }
        FloatControl control = (FloatControl) line.getControl(FloatControl.Type.MASTER_GAIN);
        float bounded = Math.max(control.getMinimum(), Math.min(control.getMaximum(), decibels));
        control.setValue(bounded);
    }

    /** 检查后台音乐线程是否仍应继续播放 */
    private synchronized boolean shouldKeepPlaying(int generation) {
        return playbackEnabled && !muted && musicVolume > 0 && generation == musicGeneration;
    }

    /** 登记并保存当前正在使用的音乐音频行，便于外部随时中断 */
    private synchronized void registerMusicLine(SourceDataLine line, int generation) {
        if (generation != musicGeneration) {
            line.close();
            return;
        }
        musicLine = line;
    }

    /** 线程退出时清空本代音乐音频行引用 */
    private synchronized void clearMusicLine(SourceDataLine line) {
        if (musicLine == line) {
            musicLine = null;
        }
    }

    /** 保存单个短音效的音频格式与原始 PCM 字节数组 */
    private static class SoundData {
        private final AudioFormat format;
        private final byte[] pcmBytes;

        /** 参数 format 是 PCM 格式，pcmBytes 是解码后的音频采样字节 */
        SoundData(AudioFormat format, byte[] pcmBytes) {
            this.format = format;
            this.pcmBytes = pcmBytes;
        }
    }

    /** 在短音效播放结束时关闭 Clip 并归还并发通道计数 */
    private class ClipCloseListener implements LineListener {
        private final Clip clip;

        /** 参数 clip 是当前绑定的短音效播放通道 */
        ClipCloseListener(Clip clip) {
            this.clip = clip;
        }

        /** 监听到停止事件后立即释放系统音频资源 */
        public void update(LineEvent event) {
            if (event.getType() == LineEvent.Type.STOP) {
                clip.close();
                changeActiveClips(-1);
            }
        }
    }

    /** 在后台线程中流式循环播放一首背景音乐，直到切歌或静音 */
    private class MusicLoopTask implements Runnable {
        private final Path file;
        private final int generation;

        /** 参数 file 是 WAV 文件路径，generation 用于识别本次播放是否已被新歌曲替代 */
        MusicLoopTask(Path file, int generation) {
            this.file = file;
            this.generation = generation;
        }

        /** 循环读取 WAV 音频流并写入 SourceDataLine */
        public void run() {
            SourceDataLine line = null;
            try {
                while (shouldKeepPlaying(generation)) {
                    try (AudioInputStream stream = AudioSystem.getAudioInputStream(file.toFile())) {
                        AudioFormat format = stream.getFormat();
                        if (line == null) {
                            DataLine.Info info = new DataLine.Info(SourceDataLine.class, format);
                            line = (SourceDataLine) AudioSystem.getLine(info);
                            line.open(format, MUSIC_LINE_BUFFER_BYTES);
                            float decibels = volumeToDecibels(getMusicVolume(), MAX_MUSIC_GAIN_DB);
                            applyGain(line, decibels);
                            registerMusicLine(line, generation);
                            line.start();
                        }
                        byte[] buffer = new byte[MUSIC_WRITE_CHUNK_BYTES];
                        int bytesRead = stream.read(buffer, 0, buffer.length);
                        while (bytesRead > 0 && shouldKeepPlaying(generation)) {
                            line.write(buffer, 0, bytesRead);
                            bytesRead = stream.read(buffer, 0, buffer.length);
                        }
                    }
                }
            } catch (IOException exception) {
                // 切歌或关闭音频流时可能抛出 IOException，按正常退出处理
            } catch (Exception exception) {
                // 声卡被占用或不受支持时静默结束背景音乐线程，不影响游戏运行
            } finally {
                if (line != null) {
                    clearMusicLine(line);
                    line.stop();
                    line.close();
                }
            }
        }
    }
}
