package pvz.game;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import pvz.plant.Plant;
import pvz.world.Assets;
import pvz.world.Bullet;
import pvz.world.Layout;
import pvz.world.Sun;
import pvz.zombie.Zombie;

/**
 * 开发者调试信息叠层渲染器
 *
 * 单独负责绘制草坪碰撞网格、各实体真实碰撞箱以及实时统计面板，
 * 与常规游戏画面渲染解耦以遵循单一职责原则
 */
public class DeveloperOverlayRenderer {
    /** 调试框使用独立颜色，图例同时写出类型，避免只靠颜色判断 */
    private static final Color PLANT_DEBUG_COLOR = new Color(68, 235, 114);
    private static final Color ZOMBIE_DEBUG_COLOR = new Color(255, 93, 86);
    private static final Color HYPNO_DEBUG_COLOR = new Color(78, 225, 240);
    private static final Color BULLET_DEBUG_COLOR = new Color(255, 227, 74);
    private static final Color SUN_DEBUG_COLOR = new Color(255, 161, 62);

    /** 调试网格线颜色与标签/摘要面板底色 */
    private static final Color GRID_LINE_COLOR = new Color(255, 255, 255, 115);
    private static final Color LABEL_BACKGROUND = new Color(0, 0, 0, 200);
    private static final Color SUMMARY_BACKGROUND = new Color(0, 0, 0, 195);

    /** 调试摘要面板的屏幕位置和尺寸 */
    private static final int SUMMARY_LEFT = 452;
    private static final int SUMMARY_TOP = 90;
    private static final int SUMMARY_WIDTH = 340;
    private static final int SUMMARY_HEIGHT = 66;

    /** 提供图片素材用于计算碰撞矩形 */
    private final Assets assets;

    /**
     * 创建开发者调试叠层渲染器
     *
     * 参数：assets 是已经加载好图片的资源对象
     */
    public DeveloperOverlayRenderer(Assets assets) {
        this.assets = assets;
    }

    /**
     * 在战斗画面之上绘制调试网格、碰撞箱与实时统计
     *
     * 参数：painter 是画笔；time 是当前游戏时刻；state 是游戏数据
     */
    public void draw(Graphics2D painter, long time, GameState state) {
        Graphics2D debugPainter = (Graphics2D) painter.create();
        debugPainter.setFont(new Font("SansSerif", Font.BOLD, 12));
        debugPainter.setStroke(new BasicStroke(2));

        drawDebugGrid(debugPainter);
        drawDebugEntities(debugPainter, time, state);
        drawDebugSummary(debugPainter, state);
        debugPainter.dispose();
    }

    /**
     * 标出种植和爆炸规则所使用的行列边界
     *
     * 参数：painter 是调试画笔
     */
    private void drawDebugGrid(Graphics2D painter) {
        int right = Layout.GRID_LEFT + Layout.COLUMN_COUNT * Layout.CELL_WIDTH;
        int bottom = Layout.LAWN_TOP + Layout.ROW_COUNT * Layout.CELL_HEIGHT;
        painter.setStroke(new BasicStroke(1));
        painter.setColor(GRID_LINE_COLOR);

        for (int column = 0; column <= Layout.COLUMN_COUNT; column = column + 1) {
            int left = Layout.GRID_LEFT + column * Layout.CELL_WIDTH;
            painter.drawLine(left, Layout.LAWN_TOP, left, bottom);
        }
        for (int row = 0; row <= Layout.ROW_COUNT; row = row + 1) {
            int top = Layout.LAWN_TOP + row * Layout.CELL_HEIGHT;
            painter.drawLine(Layout.GRID_LEFT, top, right, top);
        }
        painter.setStroke(new BasicStroke(2));
    }

    /**
     * 画出场上实体实际参与碰撞的矩形和血量
     *
     * 参数：painter 是调试画笔；time 是游戏时刻；state 是游戏数据
     */
    private void drawDebugEntities(Graphics2D painter, long time, GameState state) {
        for (Plant plant : state.plants) {
            if (plant.alive) {
                drawDebugBox(painter, plant.collisionBox(assets, time),
                    PLANT_DEBUG_COLOR, "植物 " + plant.health);
            }
        }
        for (Zombie zombie : state.zombies) {
            if (!zombie.alive) {
                continue;
            }
            Color color = ZOMBIE_DEBUG_COLOR;
            String label = "僵尸 " + zombie.health;
            if (zombie.hypno) {
                color = HYPNO_DEBUG_COLOR;
                label = "魅惑 " + zombie.health;
            }
            drawDebugBox(painter, zombie.collisionBox(assets, time), color, label);
        }
        for (Bullet bullet : state.bullets) {
            if (bullet.alive && !bullet.exploded) {
                drawDebugBox(painter, bullet.collisionBox(assets, time),
                    BULLET_DEBUG_COLOR, "子弹");
            }
        }
        for (Sun sun : state.suns) {
            if (sun.alive) {
                drawDebugBox(painter, sun.collisionBox(assets, time),
                    SUN_DEBUG_COLOR, "阳光 " + sun.value);
            }
        }
    }

    /**
     * 画一个碰撞箱，在框上方标出对象类型及血量
     *
     * 参数：painter 是调试画笔；box 是对象的真实碰撞矩形；
     * color 是分类颜色；label 是类型和数值说明
     */
    private void drawDebugBox(Graphics2D painter, Rectangle box,
            Color color, String label) {
        if (box.getMaxX() <= 0 || box.x >= Layout.WINDOW_WIDTH) {
            return;
        }
        if (box.getMaxY() <= 0 || box.y >= Layout.WINDOW_HEIGHT) {
            return;
        }

        painter.setColor(color);
        painter.drawRect(box.x, box.y, box.width, box.height);

        int textWidth = painter.getFontMetrics().stringWidth(label);
        int labelLeft = box.x;
        if (labelLeft < 0) {
            labelLeft = 0;
        }
        if (labelLeft + textWidth + 6 > Layout.WINDOW_WIDTH) {
            labelLeft = Layout.WINDOW_WIDTH - textWidth - 6;
        }

        int labelTop = box.y - 17;
        if (labelTop < Layout.GRID_TOP) {
            labelTop = box.y + box.height + 1;
        }
        if (labelTop + 16 > Layout.WINDOW_HEIGHT) {
            labelTop = Layout.WINDOW_HEIGHT - 16;
        }
        painter.setColor(LABEL_BACKGROUND);
        painter.fillRect(labelLeft, labelTop, textWidth + 6, 16);
        painter.setColor(color);
        painter.drawString(label, labelLeft + 3, labelTop + 12);
    }

    /**
     * 显示本关进度、场上数量与碰撞箱颜色图例
     *
     * 参数：painter 是调试画笔；state 是游戏数据
     */
    private void drawDebugSummary(Graphics2D painter, GameState state) {
        int left = SUMMARY_LEFT;
        int top = SUMMARY_TOP;
        painter.setColor(SUMMARY_BACKGROUND);
        painter.fillRect(left, top, SUMMARY_WIDTH, SUMMARY_HEIGHT);
        painter.setFont(new Font("SansSerif", Font.BOLD, 12));
        painter.setColor(Color.WHITE);

        long elapsedSeconds = (state.time - state.playStart) / 1000;
        String progress = "调试  第" + (state.levelNumber + 1) + "关  "
            + elapsedSeconds + "秒  出怪 " + state.nextSpawnIndex
            + "/" + state.schedule.size();
        painter.drawString(progress, left + 8, top + 16);

        int plantCount = 0;
        for (Plant plant : state.plants) {
            if (plant.alive) {
                plantCount = plantCount + 1;
            }
        }
        int zombieCount = 0;
        for (Zombie zombie : state.zombies) {
            if (zombie.alive) {
                zombieCount = zombieCount + 1;
            }
        }
        int bulletCount = 0;
        for (Bullet bullet : state.bullets) {
            if (bullet.alive) {
                bulletCount = bulletCount + 1;
            }
        }
        int sunCount = 0;
        for (Sun sun : state.suns) {
            if (sun.alive) {
                sunCount = sunCount + 1;
            }
        }

        String counts = "植物 " + plantCount + "  僵尸 " + zombieCount
            + "  子弹 " + bulletCount + "  阳光 " + sunCount;
        painter.drawString(counts, left + 8, top + 36);
        painter.drawString("绿 植物  红 僵尸  青 魅惑  黄 子弹  橙 阳光",
            left + 8, top + 55);
    }
}
