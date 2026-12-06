package pvz.game;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import pvz.audio.AudioService;
import pvz.audio.AudioSettings;
import pvz.audio.SoundEffect;
import pvz.tools.TextDrawing;
import pvz.world.Assets;
import pvz.world.Layout;

/**
 * 游戏内音量设置界面与入口按钮管理
 *
 * 使用原版菜单石碑与石板按钮绘制弹窗，提供背景音乐音量滑块、音效音量滑块和静音开关
 * 打开期间会暂停游戏主循环推进，关闭后从原地继续
 */
public class SettingsDialog {
    /** 弹窗原始石碑尺寸，与 OptionsMenuBack 图片完全一致 */
    private static final int PANEL_WIDTH = 412;
    private static final int PANEL_HEIGHT = 483;
    private static final int PANEL_LEFT = (Layout.WINDOW_WIDTH - PANEL_WIDTH) / 2;
    private static final int PANEL_TOP = (Layout.WINDOW_HEIGHT - PANEL_HEIGHT) / 2;

    /** 音乐与音效滑轨位置及可拖动命中区间 */
    private static final Rectangle MUSIC_TRACK = new Rectangle(PANEL_LEFT + 82, PANEL_TOP + 200, 248, 12);
    private static final Rectangle EFFECT_TRACK = new Rectangle(PANEL_LEFT + 82, PANEL_TOP + 266, 248, 12);
    private static final int TRACK_HIT_PADDING = 14;
    private static final int KNOB_RADIUS = 10;

    /** 静音复选框及其整行点击范围 */
    private static final Rectangle MUTE_BOX = new Rectangle(PANEL_LEFT + 82, PANEL_TOP + 312, 22, 22);
    private static final Rectangle MUTE_ROW = new Rectangle(PANEL_LEFT + 82, PANEL_TOP + 306, 248, 34);

    /** 石碑底座上的返回游戏按钮 */
    private static final Rectangle CLOSE_BUTTON = new Rectangle(PANEL_LEFT + 46, PANEL_TOP + 394, 320, 68);

    /** 当前没有在拖动任何滑块、正在拖动音乐滑块或正在拖动音效滑块 */
    private static final int DRAG_NONE = 0;
    private static final int DRAG_MUSIC = 1;
    private static final int DRAG_EFFECT = 2;

    /** 弹窗内配色方案，呼应原版石碑和暖金文字风格 */
    private static final Color BACKDROP_MASK = new Color(0, 0, 0, 140);
    private static final Color TITLE_GOLD = new Color(255, 229, 138);
    private static final Color LABEL_LIGHT = new Color(240, 232, 210);
    private static final Color TRACK_BG = new Color(46, 48, 62);
    private static final Color TRACK_BORDER = new Color(24, 25, 34);
    private static final Color TRACK_FILL_MUSIC = new Color(92, 198, 78);
    private static final Color TRACK_FILL_EFFECT = new Color(235, 178, 56);
    private static final Color KNOB_FACE = new Color(246, 236, 198);
    private static final Color KNOB_EDGE = new Color(90, 66, 36);
    private static final Color CHECK_GREEN = new Color(92, 206, 78);
    private static final Color BUTTON_TEXT_COLOR = new Color(56, 214, 68);
    private static final Color BUTTON_SHADOW = new Color(20, 22, 32);

    /** 提供入口按钮、石碑背景和返回按钮素材 */
    private final Assets assets;

    /** 设置界面当前是否打开 */
    private boolean open;

    /** 记录鼠标按下后正在拖动的滑块编号 */
    private int draggingTarget = DRAG_NONE;

    /**
     * 创建音量设置面板控制器
     *
     * 参数：assets 提供界面图片素材
     */
    public SettingsDialog(Assets assets) {
        this.assets = assets;
    }

    /**
     * 返回当前画面下设置入口按钮的位置；不支持打开设置的画面返回 null
     *
     * 参数：screen 是当前画面编号
     * 返回：入口按钮区域，未提供入口时返回 null
     */
    public static Rectangle entryButtonBounds(int screen) {
        if (screen == GameScreen.MENU) {
            return new Rectangle(Layout.SETTINGS_MENU_LEFT, Layout.SETTINGS_MENU_TOP,
                Layout.SETTINGS_MENU_WIDTH, Layout.SETTINGS_MENU_HEIGHT);
        }
        if (screen == GameScreen.LEVEL_SELECT) {
            return new Rectangle(Layout.SETTINGS_SELECT_LEFT, Layout.SETTINGS_SELECT_TOP,
                Layout.SETTINGS_SELECT_WIDTH, Layout.SETTINGS_SELECT_HEIGHT);
        }
        if (GameScreen.canReturnToSelection(screen)) {
            return new Rectangle(Layout.SETTINGS_PLAY_LEFT, Layout.SETTINGS_PLAY_TOP,
                Layout.SETTINGS_PLAY_WIDTH, Layout.SETTINGS_PLAY_HEIGHT);
        }
        return null;
    }

    /** 返回设置面板的整体区域 */
    public static Rectangle panelBounds() {
        return new Rectangle(PANEL_LEFT, PANEL_TOP, PANEL_WIDTH, PANEL_HEIGHT);
    }

    /** 返回音乐音量滑轨区域，供测试定位点击 */
    public static Rectangle musicTrackBounds() {
        return new Rectangle(MUSIC_TRACK);
    }

    /** 返回音效音量滑轨区域，供测试定位点击 */
    public static Rectangle effectTrackBounds() {
        return new Rectangle(EFFECT_TRACK);
    }

    /** 返回静音开关整行区域，供测试定位点击 */
    public static Rectangle muteRowBounds() {
        return new Rectangle(MUTE_ROW);
    }

    /** 返回石碑底部关闭按钮区域，供测试定位点击 */
    public static Rectangle closeButtonBounds() {
        return new Rectangle(CLOSE_BUTTON);
    }

    /** 返回设置弹窗是否正在显示 */
    public boolean isOpen() {
        return open;
    }

    /** 打开设置弹窗并重置拖动状态 */
    public void open() {
        open = true;
        draggingTarget = DRAG_NONE;
    }

    /** 关闭设置弹窗并重置拖动状态 */
    public void close() {
        open = false;
        draggingTarget = DRAG_NONE;
    }

    /**
     * 在支持的界面角落画出设置入口按钮
     *
     * 参数：painter 是画笔；screen 是当前画面编号
     */
    public void drawEntryButton(Graphics2D painter, int screen) {
        Rectangle bounds = entryButtonBounds(screen);
        if (bounds == null) {
            return;
        }
        painter.drawImage(assets.image("LevelButton"), bounds.x, bounds.y,
            bounds.width, bounds.height, null);
        painter.setFont(new Font("SansSerif", Font.BOLD, 15));
        painter.setColor(TITLE_GOLD);
        String text = "设置";
        FontMetrics metrics = painter.getFontMetrics();
        int textLeft = bounds.x + (bounds.width - metrics.stringWidth(text)) / 2;
        int baseline = bounds.y + (bounds.height - metrics.getHeight()) / 2 + metrics.getAscent();
        painter.drawString(text, textLeft, baseline);
    }

    /**
     * 画出全屏半透明遮罩和居中的石碑音量设置弹窗
     *
     * 参数：painter 是画笔；audio 提供当前音量和静音状态；mouseX 和 mouseY 用于按钮悬停反馈
     */
    public void drawOverlay(Graphics2D painter, AudioSettings audio, int mouseX, int mouseY) {
        // 先压暗底层游戏画面，突出前方的设置石碑
        painter.setColor(BACKDROP_MASK);
        painter.fillRect(0, 0, Layout.WINDOW_WIDTH, Layout.WINDOW_HEIGHT);

        BufferedImage panel = assets.image("OptionsMenuBack");
        painter.drawImage(panel, PANEL_LEFT, PANEL_TOP, PANEL_WIDTH, PANEL_HEIGHT, null);

        drawCenteredTitle(painter, "音量设置", PANEL_TOP + 150);

        drawVolumeSlider(painter, MUSIC_TRACK, "音乐音量", audio.getMusicVolume(),
            TRACK_FILL_MUSIC, audio.isMuted());
        drawVolumeSlider(painter, EFFECT_TRACK, "音效音量", audio.getEffectVolume(),
            TRACK_FILL_EFFECT, audio.isMuted());
        drawMuteOption(painter, audio.isMuted());
        drawCloseButton(painter, mouseX, mouseY);
    }

    /**
     * 处理弹窗内鼠标按下事件：更新滑块、切换静音或关闭弹窗
     *
     * 参数：x 和 y 是点击坐标；audio 用于实时调整音量
     */
    public void mousePressed(int x, int y, AudioService audio) {
        if (hitTrack(MUSIC_TRACK).contains(x, y)) {
            draggingTarget = DRAG_MUSIC;
            audio.setMusicVolume(volumeFromX(MUSIC_TRACK, x));
            return;
        }
        if (hitTrack(EFFECT_TRACK).contains(x, y)) {
            draggingTarget = DRAG_EFFECT;
            audio.setEffectVolume(volumeFromX(EFFECT_TRACK, x));
            return;
        }
        if (MUTE_ROW.contains(x, y)) {
            boolean muted = audio.toggleMute();
            if (!muted) {
                audio.playEffect(SoundEffect.BUTTON_CLICK);
            }
            return;
        }
        if (CLOSE_BUTTON.contains(x, y) || !panelBounds().contains(x, y)) {
            audio.playEffect(SoundEffect.BUTTON_CLICK);
            close();
        }
    }

    /**
     * 处理弹窗内鼠标拖动事件：跟随鼠标连续调节正在拖动的音量滑块
     *
     * 参数：x 和 y 是当前鼠标坐标；audio 用于实时生效
     */
    public void mouseDragged(int x, int y, AudioSettings audio) {
        if (draggingTarget == DRAG_MUSIC) {
            audio.setMusicVolume(volumeFromX(MUSIC_TRACK, x));
            return;
        }
        if (draggingTarget == DRAG_EFFECT) {
            audio.setEffectVolume(volumeFromX(EFFECT_TRACK, x));
        }
    }

    /**
     * 处理鼠标松开事件：如果刚刚调过音效音量，播放一声清脆的收集音供玩家试听
     *
     * 参数：audio 用于播放试听音效
     */
    public void mouseReleased(AudioService audio) {
        if (draggingTarget == DRAG_EFFECT) {
            audio.playEffect(SoundEffect.POINTS);
        }
        draggingTarget = DRAG_NONE;
    }

    /**
     * 处理弹窗打开时的按键：ESC 或 O 关闭弹窗，M 切换静音
     *
     * 参数：keyCode 是按键码；audio 用于切换静音或播提示音
     */
    public void keyPressed(int keyCode, AudioService audio) {
        if (keyCode == KeyEvent.VK_ESCAPE || keyCode == KeyEvent.VK_O) {
            audio.playEffect(SoundEffect.BUTTON_CLICK);
            close();
            return;
        }
        if (keyCode == KeyEvent.VK_M) {
            boolean muted = audio.toggleMute();
            if (!muted) {
                audio.playEffect(SoundEffect.BUTTON_CLICK);
            }
        }
    }

    /** 在石碑顶部绘制居中副标题 */
    private static void drawCenteredTitle(Graphics2D painter, String text, int baselineY) {
        painter.setFont(new Font("SansSerif", Font.BOLD, 20));
        painter.setColor(TITLE_GOLD);
        FontMetrics metrics = painter.getFontMetrics();
        int left = PANEL_LEFT + (PANEL_WIDTH - metrics.stringWidth(text)) / 2;
        painter.drawString(text, left, baselineY);
    }

    /** 绘制单个音量标签、百分比数值、进度轨道与圆形拖动旋钮 */
    private static void drawVolumeSlider(Graphics2D painter, Rectangle track, String label,
            int volume, Color fillColor, boolean muted) {
        painter.setFont(new Font("SansSerif", Font.BOLD, 16));
        painter.setColor(LABEL_LIGHT);
        painter.drawString(label, track.x, track.y - 12);

        String percentText = volume + "%";
        if (muted) {
            percentText = volume + "% (已静音)";
        }
        FontMetrics metrics = painter.getFontMetrics();
        int right = track.x + track.width;
        painter.setColor(TITLE_GOLD);
        painter.drawString(percentText, right - metrics.stringWidth(percentText), track.y - 12);

        // 先画滑轨凹槽和边框，再画已完成进度和拖动旋钮
        painter.setColor(TRACK_BG);
        painter.fillRoundRect(track.x, track.y, track.width, track.height, 8, 8);
        int fillWidth = track.width * volume / 100;
        if (fillWidth > 0) {
            painter.setColor(fillColor);
            painter.fillRoundRect(track.x, track.y, fillWidth, track.height, 8, 8);
        }
        painter.setColor(TRACK_BORDER);
        painter.setStroke(new BasicStroke(2.0f));
        painter.drawRoundRect(track.x, track.y, track.width, track.height, 8, 8);

        int knobCenterX = track.x + fillWidth;
        int knobCenterY = track.y + track.height / 2;
        painter.setColor(KNOB_FACE);
        painter.fillOval(knobCenterX - KNOB_RADIUS, knobCenterY - KNOB_RADIUS,
            KNOB_RADIUS * 2, KNOB_RADIUS * 2);
        painter.setColor(KNOB_EDGE);
        painter.drawOval(knobCenterX - KNOB_RADIUS, knobCenterY - KNOB_RADIUS,
            KNOB_RADIUS * 2, KNOB_RADIUS * 2);
    }

    /** 绘制静音勾选框与说明文字 */
    private static void drawMuteOption(Graphics2D painter, boolean muted) {
        painter.setColor(TRACK_BG);
        painter.fillRoundRect(MUTE_BOX.x, MUTE_BOX.y, MUTE_BOX.width, MUTE_BOX.height, 5, 5);
        painter.setColor(TRACK_BORDER);
        painter.setStroke(new BasicStroke(2.0f));
        painter.drawRoundRect(MUTE_BOX.x, MUTE_BOX.y, MUTE_BOX.width, MUTE_BOX.height, 5, 5);

        if (muted) {
            painter.setColor(CHECK_GREEN);
            painter.setStroke(new BasicStroke(3.0f));
            painter.drawLine(MUTE_BOX.x + 5, MUTE_BOX.y + 11, MUTE_BOX.x + 9, MUTE_BOX.y + 16);
            painter.drawLine(MUTE_BOX.x + 9, MUTE_BOX.y + 16, MUTE_BOX.x + 17, MUTE_BOX.y + 6);
        }

        painter.setFont(new Font("SansSerif", Font.BOLD, 16));
        painter.setColor(LABEL_LIGHT);
        painter.drawString("全部静音（快捷键 M）", MUTE_BOX.x + 32, MUTE_BOX.y + 17);
    }

    /** 绘制底部原版石板返回按钮，鼠标悬停时切换高亮图态 */
    private void drawCloseButton(Graphics2D painter, int mouseX, int mouseY) {
        BufferedImage sheet = assets.image("OptionsBackButton");
        int halfHeight = sheet.getHeight() / 2;
        int sourceTop = 0;
        if (CLOSE_BUTTON.contains(mouseX, mouseY)) {
            sourceTop = halfHeight;
        }
        painter.drawImage(sheet, CLOSE_BUTTON.x, CLOSE_BUTTON.y,
            CLOSE_BUTTON.x + CLOSE_BUTTON.width, CLOSE_BUTTON.y + CLOSE_BUTTON.height,
            0, sourceTop, sheet.getWidth(), sourceTop + halfHeight, null);

        painter.setFont(new Font("SansSerif", Font.BOLD, 22));
        Rectangle shadowBounds = new Rectangle(
            CLOSE_BUTTON.x + 1, CLOSE_BUTTON.y + 1, CLOSE_BUTTON.width, CLOSE_BUTTON.height);
        painter.setColor(BUTTON_SHADOW);
        TextDrawing.drawCentered(painter, "返回游戏", shadowBounds);
        painter.setColor(BUTTON_TEXT_COLOR);
        TextDrawing.drawCentered(painter, "返回游戏", CLOSE_BUTTON);
    }

    /** 把鼠标横坐标换算为 0 到 100 的滑块音量百分比 */
    private static int volumeFromX(Rectangle track, int mouseX) {
        if (mouseX <= track.x) {
            return 0;
        }
        int right = track.x + track.width;
        if (mouseX >= right) {
            return 100;
        }
        double ratio = (double) (mouseX - track.x) / track.width;
        return (int) Math.round(ratio * 100.0);
    }

    /** 扩大滑轨上下命中范围，让鼠标更容易点住和拖动 */
    private static Rectangle hitTrack(Rectangle track) {
        return new Rectangle(track.x - KNOB_RADIUS, track.y - TRACK_HIT_PADDING,
            track.width + KNOB_RADIUS * 2, track.height + TRACK_HIT_PADDING * 2);
    }
}
