package pvz.plant;

import pvz.audio.SoundEffect;
import pvz.game.BattleContext;
import pvz.world.Assets;
import pvz.world.Layout;
import pvz.world.Sprite;
import pvz.zombie.Zombie;

/**
 * 爆炸坚果保龄球行为策略
 *
 * 向右滚动直到接触僵尸后原地引爆周围 3×3 范围，动画延迟结束后消失
 */
public class RedBowlingNutBehavior implements PlantBehavior {
    /** 爆炸动画名 */
    private static final String EXPLODE_ANIMATION = "RedWallNutBowlingExplode";

    /** 爆炸波及的横向像素半径 */
    private static final int EXPLOSION_RANGE = 120;

    /**
     * 种下后保持滚动动画
     *
     * 参数：plant 是爆炸保龄球；assets 提供资源；time 是种植时刻
     */
    public void onPlaced(Plant plant, Assets assets, long time) {
    }

    /**
     * 未爆炸时向右滚动并检查接触，爆炸后停止移动并在延迟结束时清除自身
     *
     * 参数：plant 是爆炸保龄球；context 是战斗上下文
     */
    public void update(Plant plant, BattleContext context) {
        long time = context.currentTime();
        if (!plant.triggered) {
            rollForward(plant, time);
            checkExplosionTrigger(plant, context);
        }
        if (plant.triggered && time - plant.stateStart > Layout.RED_BOWLING_EXPLODE_DELAY) {
            plant.health = 0;
        }
    }

    /**
     * 沿着当前行向右推进，飞出屏幕右边后自动清理
     *
     * 参数：plant 是爆炸保龄球；time 是当前游戏时刻
     */
    private static void rollForward(Plant plant, long time) {
        if (time - plant.lastAction <= Layout.BOWLING_MOVE_INTERVAL) {
            return;
        }
        plant.x = plant.x + Layout.BOWLING_MOVE_STEP;
        plant.lastAction = time;
        if (plant.x > Layout.WINDOW_WIDTH) {
            plant.health = 0;
        }
    }

    /**
     * 检测是否碰到僵尸并触发范围爆炸
     *
     * 参数：plant 是爆炸保龄球；context 是战斗上下文
     */
    private static void checkExplosionTrigger(Plant plant, BattleContext context) {
        Assets assets = context.assets();
        long time = context.currentTime();
        for (Zombie zombie : context.zombies()) {
            if (!PlantRangeHelper.isGroundTargetInSameRow(plant, zombie)) {
                continue;
            }
            if (!Sprite.touches(plant, zombie, assets, time)) {
                continue;
            }
            plant.triggered = true;
            plant.stateStart = time;
            plant.change(EXPLODE_ANIMATION, assets, time);
            PlantRangeHelper.blastArea(plant, zombie, 1, EXPLOSION_RANGE, context);
            context.soundPlayer().playEffect(SoundEffect.EXPLOSION);
            return;
        }
    }
}
