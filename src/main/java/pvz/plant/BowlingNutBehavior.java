package pvz.plant;

import pvz.audio.SoundEffect;
import pvz.game.BattleContext;
import pvz.world.Assets;
import pvz.world.Layout;
import pvz.world.Sprite;
import pvz.zombie.Zombie;

/**
 * 普通坚果保龄球行为策略
 *
 * 持续向右滚动并在撞到第一只僵尸后上下反弹，直到滚出屏幕右侧
 */
public class BowlingNutBehavior implements PlantBehavior {
    /** 反弹时草坪底部的最大纵坐标限制 */
    private static final int BOUNCE_BOTTOM_LIMIT = 490;

    /** 反弹计算行号时的纵向中心偏移 */
    private static final int ROW_CENTER_OFFSET = 35;

    /**
     * 种下后保持默认滚动动画
     *
     * 参数：plant 是保龄球；assets 提供资源；time 是种植时刻
     */
    public void onPlaced(Plant plant, Assets assets, long time) {
    }

    /**
     * 先推进滚动位置，再检测是否撞到同行僵尸
     *
     * 参数：plant 是保龄球；context 是战斗上下文
     */
    public void update(Plant plant, BattleContext context) {
        roll(plant, context.currentTime());
        checkCollisions(plant, context);
    }

    /**
     * 按移动间隔向右推进，撞击后同时上下弹跳并更新所在行
     *
     * 参数：plant 是保龄球；time 是当前游戏时刻
     */
    private static void roll(Plant plant, long time) {
        if (time - plant.lastAction <= Layout.BOWLING_MOVE_INTERVAL) {
            return;
        }
        plant.x = plant.x + Layout.BOWLING_MOVE_STEP;

        if (plant.triggered) {
            if (plant.attacking) {
                plant.y = plant.y + Layout.BOWLING_MOVE_STEP;
            } else {
                plant.y = plant.y - Layout.BOWLING_MOVE_STEP;
            }
            if (plant.y < Layout.GRID_TOP) {
                plant.attacking = true;
            }
            if (plant.y > BOUNCE_BOTTOM_LIMIT) {
                plant.attacking = false;
            }
            int row = ((int) plant.y + ROW_CENTER_OFFSET - Layout.GRID_TOP) / Layout.CELL_HEIGHT;
            if (Layout.insideGrid(row, 0)) {
                plant.row = row;
            }
        }
        plant.lastAction = time;

        if (plant.x > Layout.WINDOW_WIDTH) {
            plant.health = 0;
        }
    }

    /**
     * 检测与同行僵尸的碰撞并在满足冷却间隔后造成撞击伤害
     *
     * 参数：plant 是保龄球；context 是战斗上下文
     */
    private static void checkCollisions(Plant plant, BattleContext context) {
        Assets assets = context.assets();
        long time = context.currentTime();
        for (Zombie zombie : context.zombies()) {
            if (!PlantRangeHelper.isGroundTargetInSameRow(plant, zombie)) {
                continue;
            }
            if (!Sprite.touches(plant, zombie, assets, time)) {
                continue;
            }
            if (time - plant.stateStart > Layout.BOWLING_HIT_INTERVAL) {
                zombie.health = zombie.health - Layout.BOWLING_DAMAGE;
                plant.triggered = true;
                plant.stateStart = time;
                context.soundPlayer().playRandomEffect(SoundEffect.BOWLING_HIT_SOUNDS);
            }
        }
    }
}
