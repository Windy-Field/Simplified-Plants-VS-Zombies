package pvz.editor;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.swing.JComponent;

/**
 * 编辑器顶层拖拽玻璃面板
 *
 * 在所有界面之上半透明绘制随鼠标移动的僵尸图标与只数角标，
 * 同时穿透所有鼠标事件让底层网格与列表继续接收点击和拖拽
 */
public class EditorDragOverlay extends JComponent {
    /** 拖动时跟着鼠标走的僵尸图标高度 */
    private static final int DRAG_ICON_HEIGHT = 56;

    /** 拖动时跟着鼠标走的僵尸图标透明度 */
    private static final float DRAG_ICON_ALPHA = 0.8f;

    /** 拖拽数量角标的宽、高、圆角半径和底色 */
    private static final int BADGE_WIDTH = 34;
    private static final int BADGE_HEIGHT = 18;
    private static final int BADGE_ARC = 8;
    private static final Color BADGE_COLOR = new Color(0xC2, 0x43, 0x2E);

    /** 僵尸图标缓存 */
    private final EditorIcons icons;

    /** 当前是否正在拖拽中 */
    private boolean dragging;

    /** 正在拖拽的僵尸品种 */
    private String dragKind;

    /** 正在拖拽的僵尸数量 */
    private int dragCount;

    /** 鼠标在玻璃面板坐标系中的位置 */
    private Point dragPoint;

    /**
     * 创建编辑器顶层拖拽玻璃面板
     *
     * 参数：icons 提供缩放后的僵尸图标
     */
    public EditorDragOverlay(EditorIcons icons) {
        this.icons = icons;
        setOpaque(false);
    }

    /**
     * 返回当前是否正在拖动中
     *
     * 返回：正在拖动返回真
     */
    public boolean isDragging() {
        return dragging;
    }

    /**
     * 更新拖拽展示内容并触发重绘
     *
     * 参数：kind 是僵尸品种；count 是只数；point 是玻璃面板中的坐标
     */
    public void showDrag(String kind, int count, Point point) {
        dragging = true;
        dragKind = kind;
        dragCount = Math.max(1, count);
        dragPoint = point;
        repaint();
    }

    /**
     * 清除拖拽展示状态并重绘
     */
    public void clearDrag() {
        dragging = false;
        dragKind = null;
        dragCount = 0;
        dragPoint = null;
        repaint();
    }

    /**
     * 一律返回假让底层面板继续接收鼠标事件
     *
     * 参数：x 和 y 是鼠标坐标
     * 返回：始终返回假
     */
    public boolean contains(int x, int y) {
        return false;
    }

    /**
     * 画出半透明跟随鼠标的僵尸图标及数量标签
     *
     * 参数：graphics 是 Swing 提供的画笔
     */
    protected void paintComponent(Graphics graphics) {
        if (!dragging || dragPoint == null || dragKind == null) {
            return;
        }
        Graphics2D painter = (Graphics2D) graphics.create();
        painter.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON);
        painter.setComposite(
            AlphaComposite.getInstance(AlphaComposite.SRC_OVER, DRAG_ICON_ALPHA));

        BufferedImage image = icons.icon(dragKind, DRAG_ICON_HEIGHT);
        int left = dragPoint.x - image.getWidth() / 2;
        int top = dragPoint.y - image.getHeight() / 2;
        painter.drawImage(image, left, top, null);

        if (dragCount > 1) {
            drawDragCount(painter, image, left, top);
        }
        painter.dispose();
    }

    /**
     * 在跟手僵尸的右下角画出正在搬运的数量徽章
     *
     * 参数：painter 是画笔；image 是僵尸图标；left 和 top 是图标左上角坐标
     */
    private void drawDragCount(Graphics2D painter, BufferedImage image, int left, int top) {
        painter.setComposite(AlphaComposite.SrcOver);
        int badgeLeft = left + image.getWidth() - 8;
        int badgeTop = top + image.getHeight() - 16;
        painter.setColor(BADGE_COLOR);
        painter.fillRoundRect(badgeLeft, badgeTop, BADGE_WIDTH, BADGE_HEIGHT,
            BADGE_ARC, BADGE_ARC);
        painter.setColor(Color.WHITE);
        painter.setFont(getFont().deriveFont(Font.BOLD, 12f));
        painter.drawString("× " + dragCount, badgeLeft + 5, badgeTop + 13);
    }
}
