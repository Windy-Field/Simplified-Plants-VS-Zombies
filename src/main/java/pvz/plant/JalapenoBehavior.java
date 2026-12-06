package pvz.plant;

import pvz.audio.SoundEffect;
import pvz.game.BattleContext;
import pvz.world.Assets;
import pvz.zombie.Zombie;
import pvz.zombie.ZombieEffects;

/**
 * 火爆辣椒行为策略
 *
 * 在引爆瞬间沿当前整行铺开火舌并消灭该行所有敌方僵尸
 */
public class JalapenoBehavior extends AbstractInstantPlantBehavior {
    /**
     * 铺开整行火焰特效并对同行所有敌方僵尸造成爆炸伤害
     *
     * 参数：plant 是火爆辣椒；context 是战斗上下文
     */
    protected void triggerEffect(Plant plant, BattleContext context) {
        Assets assets = context.assets();
        long time = context.currentTime();
        explodeAcrossLawn(plant, "JalapenoExplode", context);
        context.soundPlayer().playEffect(SoundEffect.JALAPENO);
        for (Zombie zombie : context.zombies()) {
            if (!zombie.hypno && zombie.row == plant.row) {
                ZombieEffects.hitInstant(zombie, assets, context.state(), time, true);
            }
        }
    }
}
