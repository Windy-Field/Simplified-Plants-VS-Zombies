package pvz.plant;

import pvz.audio.SoundEffect;
import pvz.game.BattleContext;
import pvz.world.Layout;
import pvz.zombie.Zombie;

/**
 * 寒冰菇行为策略
 *
 * 触发后冻住场上全部存活敌方僵尸，并在画面正中铺开雪花特效
 */
public class IceShroomBehavior extends AbstractInstantPlantBehavior {
    /** 寒冰菇雪花特效放大倍数 */
    private static final double ICE_SHROOM_SNOW_SCALE = 1.5;

    /**
     * 冻结所有非魅惑、未死亡的僵尸并播放雪花全屏特效
     *
     * 参数：plant 是寒冰菇；context 是战斗上下文
     */
    protected void triggerEffect(Plant plant, BattleContext context) {
        long time = context.currentTime();
        for (Zombie zombie : context.zombies()) {
            if (!zombie.hypno && !zombie.dying) {
                zombie.frozenUntil = time + Layout.ZOMBIE_FREEZE_DURATION;
            }
        }
        plant.scale = ICE_SHROOM_SNOW_SCALE;
        centerOnScreen(plant, "IceShroomSnow", context);
        context.soundPlayer().playEffect(SoundEffect.FROZEN);
    }
}
