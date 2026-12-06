package pvz.plant;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import pvz.game.BattleContext;
import pvz.world.Assets;
import pvz.world.Layout;

/**
 * 一次性植物行为抽象基类（模板方法模式）
 *
 * 固定“准备动画 -> 触发一次性效果 -> 特效播完消失”的执行骨架，
 * 具体的爆炸、火烧或冻结效果延迟到子类实现
 */
public abstract class AbstractInstantPlantBehavior implements PlantBehavior {
    /**
     * 种下后保持默认准备动画
     *
     * 参数：plant 是当前植物；assets 提供资源；time 是种植时刻
     */
    public void onPlaced(Plant plant, Assets assets, long time) {
    }

    /**
     * 模板方法：等待准备动画结束后触发一次效果，特效播完后清除植物
     *
     * 参数：plant 是当前一次性植物；context 是战斗上下文
     */
    public void update(Plant plant, BattleContext context) {
        Assets assets = context.assets();
        long time = context.currentTime();
        if (!plant.triggered) {
            long growTime = assets.count(plant.animation) * Layout.DEFAULT_ANIMATION_INTERVAL;
            if (time - plant.placed < growTime) {
                return;
            }
            plant.triggered = true;
            plant.stateStart = time;
            triggerEffect(plant, context);
        }

        // 单帧特效按最小停留时长结束，多帧特效等待动画播完
        long animationTime = assets.count(plant.animation) * Layout.DEFAULT_ANIMATION_INTERVAL;
        long effectDuration = Math.max(animationTime, Layout.SHORT_EFFECT_DURATION);
        if (time - plant.stateStart > effectDuration) {
            plant.health = 0;
        }
    }

    /**
     * 由子类实现的一次性触发效果
     *
     * 参数：plant 是刚触发的植物；context 是战斗上下文
     */
    protected abstract void triggerEffect(Plant plant, BattleContext context);

    /**
     * 换成爆炸动画，并让爆炸中心正对着植物所在格子中心
     *
     * 参数：plant 是要引爆的植物；explodeAnimation 是爆炸动画名；context 是战斗上下文
     */
    protected void explodeInPlace(Plant plant, String explodeAnimation, BattleContext context) {
        Assets assets = context.assets();
        long time = context.currentTime();
        double cellCenterX = Layout.columnCenter(plant.column);
        double cellCenterY = Layout.GRID_TOP + plant.row * Layout.CELL_HEIGHT
            + Layout.CELL_HEIGHT / 2.0;

        plant.change(explodeAnimation, assets, time);

        Rectangle blast = plant.bounds(assets, time);
        plant.x = plant.x + (cellCenterX - blast.getCenterX());
        plant.y = plant.y + (cellCenterY - blast.getCenterY());
    }

    /**
     * 换成横向铺满整行草坪的特效，从草坪左沿开始对齐
     *
     * 参数：plant 是引爆的植物；effectAnimation 是特效动画名；context 是战斗上下文
     */
    protected void explodeAcrossLawn(Plant plant, String effectAnimation, BattleContext context) {
        plant.change(effectAnimation, context.assets(), context.currentTime());
        plant.x = Layout.GRID_LEFT;
    }

    /**
     * 换成铺满屏幕中央的特效
     *
     * 参数：plant 是触发特效的植物；effectAnimation 是特效动画名；context 是战斗上下文
     */
    protected void centerOnScreen(Plant plant, String effectAnimation, BattleContext context) {
        Assets assets = context.assets();
        long time = context.currentTime();
        plant.change(effectAnimation, assets, time);

        BufferedImage effect = plant.picture(assets, time);
        plant.x = (Layout.WINDOW_WIDTH - effect.getWidth()) / 2.0;
        plant.y = (Layout.WINDOW_HEIGHT - effect.getHeight()) / 2.0;
    }
}
