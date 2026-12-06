package pvz.plant;

import pvz.audio.SoundEffect;
import pvz.game.BattleContext;
import pvz.world.Assets;
import pvz.world.Layout;
import pvz.zombie.Zombie;

/**
 * 大嘴花行为策略
 *
 * 锁定前方一格内的非巨人僵尸并一口吞下，之后进入消化状态直到恢复待机
 */
public class ChomperBehavior implements PlantBehavior {
    /** 待机动画名 */
    private static final String IDLE_ANIMATION = "Chomper";

    /** 扑咬动画名 */
    private static final String ATTACK_ANIMATION = "ChomperAttack";

    /** 消化咀嚼动画名 */
    private static final String DIGEST_ANIMATION = "ChomperDigest";

    /**
     * 种下后保持默认待机动画
     *
     * 参数：plant 是大嘴花；assets 提供资源；time 是种植时刻
     */
    public void onPlaced(Plant plant, Assets assets, long time) {
    }

    /**
     * 未触发时寻找前方目标开咬，已触发后推进吞咽和消化倒计时
     *
     * 参数：plant 是大嘴花；context 是战斗上下文
     */
    public void update(Plant plant, BattleContext context) {
        if (!plant.triggered) {
            tryBiteTarget(plant, context);
        }
        updateDigestCycle(plant, context);
    }

    /**
     * 检查前方索敌或接触范围内的非巨人僵尸并咬住第一个目标
     *
     * 参数：plant 是大嘴花；context 是战斗上下文
     */
    private static void tryBiteTarget(Plant plant, BattleContext context) {
        Assets assets = context.assets();
        long time = context.currentTime();
        PlantDefinition definition = PlantCatalog.definitionOf(plant.name);
        for (Zombie zombie : context.zombies()) {
            if (!PlantRangeHelper.isGroundTargetInSameRow(plant, zombie)) {
                continue;
            }
            if (!PlantRangeHelper.touchesOrInForwardRange(plant, zombie, definition, context)) {
                continue;
            }
            if (!zombie.isGargantuar()) {
                plant.change(ATTACK_ANIMATION, assets, time);
                plant.triggered = true;
                plant.stateStart = time;
                plant.target = zombie;
                context.soundPlayer().playEffect(SoundEffect.CHOMP);
                return;
            }
        }
    }

    /**
     * 推进大嘴花的吞咽与消化过程，结束后恢复待机动画
     *
     * 参数：plant 是大嘴花；context 是战斗上下文
     */
    private static void updateDigestCycle(Plant plant, BattleContext context) {
        Assets assets = context.assets();
        long time = context.currentTime();
        boolean attacking = plant.animation.equals(ATTACK_ANIMATION);
        if (plant.triggered && attacking) {
            if (time - plant.stateStart > Layout.CHOMPER_SWALLOW_DELAY) {
                Zombie target = plant.target;
                if (target != null && target.alive && !target.dying) {
                    // 吞咽直接移除僵尸，不触发掉头或小丑爆炸
                    target.health = 0;
                    target.alive = false;
                }
                plant.target = null;
                plant.change(DIGEST_ANIMATION, assets, time);
            }
            return;
        }
        boolean digesting = plant.animation.equals(DIGEST_ANIMATION);
        if (digesting && time - plant.stateStart > Layout.CHOMPER_DIGEST_TIME) {
            plant.triggered = false;
            plant.change(IDLE_ANIMATION, assets, time);
        }
    }
}
