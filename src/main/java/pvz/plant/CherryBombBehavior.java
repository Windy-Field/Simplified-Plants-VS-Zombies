package pvz.plant;

import java.awt.Rectangle;
import pvz.audio.SoundEffect;
import pvz.game.BattleContext;
import pvz.world.Assets;
import pvz.world.Layout;
import pvz.zombie.Zombie;
import pvz.zombie.ZombieEffects;

/**
 * 樱桃炸弹行为策略
 *
 * 在引爆瞬间按原位置结算相邻一格的爆炸伤害，再切换为火球爆炸动画
 */
public class CherryBombBehavior extends AbstractInstantPlantBehavior {
    /** 樱桃炸弹横向波及相邻一格的距离 */
    private static final int CHERRY_BLAST_RADIUS = Layout.CELL_WIDTH * 3 / 2;

    /**
     * 炸伤周围九宫格范围内的敌方僵尸，再播放火球动画与音效
     *
     * 参数：plant 是樱桃炸弹；context 是战斗上下文
     */
    protected void triggerEffect(Plant plant, BattleContext context) {
        Assets assets = context.assets();
        long time = context.currentTime();
        // 先用樱桃自己的身体中心计算爆炸距离，避免换图后中心偏移导致漏判左边列
        Rectangle cherryBody = plant.collisionBox(assets, time);
        for (Zombie zombie : context.zombies()) {
            if (zombie.hypno) {
                continue;
            }
            Rectangle zombieBody = zombie.collisionBox(assets, time);
            double distanceX = Math.abs(zombieBody.getCenterX() - cherryBody.getCenterX());
            if (Math.abs(zombie.row - plant.row) <= 1 && distanceX <= CHERRY_BLAST_RADIUS) {
                ZombieEffects.hitInstant(zombie, assets, context.state(), time, true);
            }
        }
        explodeInPlace(plant, "CherryBombExplode", context);
        context.soundPlayer().playEffect(SoundEffect.CHERRY_BOMB);
    }
}
