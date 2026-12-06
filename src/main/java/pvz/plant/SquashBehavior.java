package pvz.plant;

import java.awt.Rectangle;
import pvz.audio.SoundEffect;
import pvz.game.BattleContext;
import pvz.world.Assets;
import pvz.world.Layout;
import pvz.world.Sprite;
import pvz.zombie.Zombie;
import pvz.zombie.ZombieEffects;

/**
 * 窝瓜行为策略
 *
 * 探测左中右三格内最近的僵尸或身体接触到的僵尸后起跳，延迟结束后砸下并压扁落点附近僵尸
 */
public class SquashBehavior implements PlantBehavior {
    /** 窝瓜起跳攻击动画名 */
    private static final String ATTACK_ANIMATION = "SquashAttack";

    /**
     * 种下后保持默认动画
     *
     * 参数：plant 是窝瓜；assets 提供资源；time 是种植时刻
     */
    public void onPlaced(Plant plant, Assets assets, long time) {
    }

    /**
     * 未触发时主动索敌或等待接触，已触发后等待落地结算压扁效果
     *
     * 参数：plant 是窝瓜；context 是战斗上下文
     */
    public void update(Plant plant, BattleContext context) {
        if (!plant.triggered) {
            Zombie target = findSquashTarget(plant, context);
            if (target != null) {
                triggerSquash(plant, target, context);
                return;
            }
            for (Zombie zombie : context.zombies()) {
                if (!PlantRangeHelper.isGroundTargetInSameRow(plant, zombie)) {
                    continue;
                }
                if (Sprite.touches(plant, zombie, context.assets(), context.currentTime())) {
                    triggerSquash(plant, zombie, context);
                    break;
                }
            }
        }
        if (plant.triggered) {
            resolveLanding(plant, context);
        }
    }

    /**
     * 在左中右三格范围内寻找距离种植格中心最近的敌方僵尸
     *
     * 参数：plant 是窝瓜；context 是战斗上下文
     * 返回：最近的目标僵尸，没有目标返回 null
     */
    private static Zombie findSquashTarget(Plant plant, BattleContext context) {
        Assets assets = context.assets();
        long time = context.currentTime();
        Zombie nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        double plantCenter = Layout.columnCenter(plant.column);
        for (Zombie zombie : context.zombies()) {
            if (!PlantRangeHelper.isGroundTargetInSameRow(plant, zombie)) {
                continue;
            }
            if (!PlantRangeHelper.inPlantRange(plant, zombie, 1, 1, context)) {
                continue;
            }
            Rectangle zombieBody = zombie.collisionBox(assets, time);
            double distance = Math.abs(zombieBody.getCenterX() - plantCenter);
            if (distance < nearestDistance) {
                nearest = zombie;
                nearestDistance = distance;
            }
        }
        return nearest;
    }

    /**
     * 让窝瓜进入起跳状态并对准目标僵尸
     *
     * 参数：plant 是窝瓜；target 是目标僵尸；context 是战斗上下文
     */
    private static void triggerSquash(Plant plant, Zombie target, BattleContext context) {
        Assets assets = context.assets();
        long time = context.currentTime();
        plant.change(ATTACK_ANIMATION, assets, time);
        plant.triggered = true;
        plant.stateStart = time;
        plant.target = target;
        placeSquashOnTarget(plant, target, context);
        context.soundPlayer().playEffect(SoundEffect.SQUASH_HMM);
    }

    /**
     * 将窝瓜身体中心对齐到目标僵尸躯干中心
     *
     * 参数：plant 是窝瓜；zombie 是目标僵尸；context 是战斗上下文
     */
    private static void placeSquashOnTarget(Plant plant, Zombie zombie, BattleContext context) {
        Assets assets = context.assets();
        long time = context.currentTime();
        Rectangle preyBody = zombie.collisionBox(assets, time);
        int[] ownBody = assets.animationBounds(plant.animation);
        double ownCenterInImage = (ownBody[0] + ownBody[2]) / 2.0;
        plant.x = preyBody.getCenterX() - ownCenterInImage;
    }

    /**
     * 等待起跳延迟结束后在落点压扁范围内的所有敌方僵尸
     *
     * 参数：plant 是已触发的窝瓜；context 是战斗上下文
     */
    private static void resolveLanding(Plant plant, BattleContext context) {
        Assets assets = context.assets();
        long time = context.currentTime();
        if (time - plant.stateStart <= Layout.SQUASH_HIT_DELAY) {
            return;
        }
        if (plant.target != null && plant.target.alive && !plant.target.dying) {
            placeSquashOnTarget(plant, plant.target, context);
        }

        Rectangle landingBody = plant.bounds(assets, time);
        double landingCenter = landingBody.getCenterX();
        double halfCell = Layout.CELL_WIDTH / 2.0;
        double left = landingCenter - halfCell;
        double right = landingCenter + halfCell;
        for (Zombie zombie : context.zombies()) {
            if (!PlantRangeHelper.isGroundTargetInSameRow(plant, zombie)) {
                continue;
            }
            if (PlantRangeHelper.touchesHorizontalRange(zombie, left, right, context)) {
                ZombieEffects.hitInstant(zombie, assets, context.state(), time, false);
            }
        }
        context.soundPlayer().playEffect(SoundEffect.GARGANTUAR_THUMP);
        plant.health = 0;
    }
}
