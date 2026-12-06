package pvz.zombie;

import pvz.game.BattleContext;
import pvz.plant.Plant;
import pvz.world.Assets;
import pvz.world.Layout;

/**
 * 小鬼僵尸行为策略
 *
 * 组合复用标准僵尸的啃咬与碰撞规则，自己负责空中抛物线飞行落地及无掉头直接死亡
 */
public class ImpZombieBehavior implements ZombieBehavior {
    /** 组合标准行为，复用啃食与碰撞动画逻辑 */
    private final StandardZombieBehavior baseBehavior = new StandardZombieBehavior();

    /** 小鬼不使用普通掉臂和掉头流程 */
    public boolean usesStandardDamageStates() {
        return false;
    }

    /** 小鬼不需要脚底特殊对齐 */
    public boolean alignFeetOnSpawn() {
        return false;
    }

    /**
     * 返回小鬼行走或啃食动画名
     *
     * 参数：zombie 是小鬼僵尸；fighting 表示是否正在啃食
     * 返回：Imp 或 ImpAttack
     */
    public String stateAnimation(Zombie zombie, boolean fighting) {
        return StandardZombieBehavior.animationWithAttack("Imp", fighting);
    }

    /** 碰撞盒按行走动画计算 */
    public String collisionAnimation(Zombie zombie) {
        return "Imp";
    }

    /** 委托标准策略选择专属死亡图 */
    public String deathAnimation(Zombie zombie, Assets assets, boolean explosion) {
        return baseBehavior.deathAnimation(zombie, assets, explosion);
    }

    /**
     * 小鬼处于空中时按抛物线推进飞行，落地后才恢复地面移动和攻击
     *
     * 参数：zombie 是小鬼僵尸；context 是战斗上下文
     * 返回：仍在空中飞行时返回真
     */
    public boolean updateSpecialAction(Zombie zombie, BattleContext context) {
        if (!zombie.airborne) {
            return false;
        }
        long time = context.currentTime();
        long start = Math.max(zombie.lastFlightUpdate, zombie.frozenUntil);
        long elapsed = Math.max(0, time - start);
        zombie.lastFlightUpdate = time;
        zombie.flightElapsed = zombie.flightElapsed + elapsed;
        double progress = (double) zombie.flightElapsed / Layout.IMP_FLIGHT_DURATION;
        progress = Math.min(1, progress);
        zombie.x = zombie.flightStartX + (zombie.flightTargetX - zombie.flightStartX) * progress;
        double height = Layout.IMP_FLIGHT_HEIGHT * 4 * progress * (1 - progress);
        zombie.y = zombie.flightStartY + (zombie.flightTargetY - zombie.flightStartY) * progress - height;
        if (progress >= 1) {
            zombie.airborne = false;
            zombie.lastStep = time;
            zombie.lastAttack = time;
        }
        return true;
    }

    /** 小鬼无触碰前抢先引爆逻辑 */
    public boolean handlePreActionTrigger(Zombie zombie, BattleContext context) {
        return false;
    }

    /** 委托标准策略按啃咬间隔攻击植物或敌方僵尸 */
    public void performAttack(Zombie zombie, Plant prey, Zombie opponent, BattleContext context) {
        baseBehavior.performAttack(zombie, prey, opponent, context);
    }

    /** 受到一次性爆发伤害时直接死亡 */
    public void onInstantHit(Zombie zombie, BattleContext context, boolean explosion) {
        startDeath(zombie, context, explosion);
    }

    /**
     * 小鬼直接进入死亡动画，跳过掉头过渡
     *
     * 参数：zombie 是小鬼僵尸；context 是战斗上下文；explosion 表示是否爆炸死亡
     */
    public void startDeath(Zombie zombie, BattleContext context, boolean explosion) {
        if (!zombie.alive || zombie.dying) {
            return;
        }
        zombie.die(context.assets(), context.currentTime(), explosion);
    }

    /** 小鬼死亡动画结束后无需额外效果 */
    public void onDeathAnimationFinished(Zombie zombie, BattleContext context) {
    }
}
