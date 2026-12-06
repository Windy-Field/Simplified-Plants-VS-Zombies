package pvz.zombie;

import pvz.audio.SoundEffect;
import pvz.game.BattleContext;
import pvz.plant.Plant;
import pvz.world.Assets;
import pvz.world.Layout;

/**
 * 巨人僵尸行为策略
 *
 * 负责巨人的脚底对齐、挥棒秒杀植物、半血投掷小鬼以及受到高爆攻击只扣约定血量的特殊规则
 */
public class GargantuarBehavior implements ZombieBehavior {
    /** 巨人不使用掉臂和掉头阶段 */
    public boolean usesStandardDamageStates() {
        return false;
    }

    /** 巨人画布四周留白较大，生成时需按可见脚底对齐地面 */
    public boolean alignFeetOnSpawn() {
        return true;
    }

    /**
     * 根据是否已经扔出小鬼和是否正在挥棒选出动画名
     *
     * 参数：zombie 是巨人僵尸；fighting 表示是否正在攻击
     * 返回：对应的动画名
     */
    public String stateAnimation(Zombie zombie, boolean fighting) {
        String base = "Gargantuar";
        if (zombie.impThrown) {
            base = "GargantuarNoImp";
        }
        return StandardZombieBehavior.animationWithAttack(base, fighting);
    }

    /**
     * 碰撞盒始终沿用背着小鬼时的行走图，避免投掷后身体尺寸跳变
     *
     * 参数：zombie 是巨人僵尸
     * 返回：固定行走动画名
     */
    public String collisionAnimation(Zombie zombie) {
        return "Gargantuar";
    }

    /**
     * 根据是否扔出小鬼返回对应的倒地动画名
     *
     * 参数：zombie 是巨人僵尸；assets 提供资源；explosion 表示是否爆炸死亡
     * 返回：死亡动画名
     */
    public String deathAnimation(Zombie zombie, Assets assets, boolean explosion) {
        if (zombie.impThrown) {
            return "GargantuarNoImpDie";
        }
        return "GargantuarDie";
    }

    /**
     * 推进巨人的动作计时并在半血时触发投掷小鬼
     *
     * 参数：zombie 是巨人僵尸；context 是战斗上下文
     * 返回：冻结或正在投掷时返回真，阻止普通移动和挥棒
     */
    public boolean updateSpecialAction(Zombie zombie, BattleContext context) {
        long time = context.currentTime();
        long elapsed = activeElapsed(time, zombie.lastActionUpdate, zombie.frozenUntil);
        zombie.lastActionUpdate = time;
        if (time < zombie.slowedUntil) {
            elapsed = elapsed / 2;
        }
        if (zombie.attacking || zombie.throwingImp) {
            zombie.actionElapsed = zombie.actionElapsed + elapsed;
            zombie.animationStart = time - zombie.actionElapsed;
        }
        if (time < zombie.frozenUntil) {
            return true;
        }
        if (!zombie.throwingImp && !zombie.impThrown
                && zombie.health <= Layout.GARGANTUAR_HEALTH / 2) {
            startThrow(zombie, context);
        }
        if (zombie.throwingImp) {
            updateThrow(zombie, context);
            return true;
        }
        return false;
    }

    /** 巨人无触碰前抢先引爆逻辑 */
    public boolean handlePreActionTrigger(Zombie zombie, BattleContext context) {
        return false;
    }

    /**
     * 挥动大棒砸击目标：落棒时刻秒杀植物并对敌方僵尸造成重击伤害
     *
     * 参数：zombie 是巨人僵尸；prey 是植物目标；opponent 是僵尸目标；context 是战斗上下文
     */
    public void performAttack(Zombie zombie, Plant prey, Zombie opponent, BattleContext context) {
        Assets assets = context.assets();
        long time = context.currentTime();
        if (!zombie.smashResolved && zombie.actionElapsed >= Layout.GARGANTUAR_SMASH_DELAY) {
            zombie.smashResolved = true;
            if (prey != null) {
                context.removePlant(prey);
            }
            if (opponent != null) {
                opponent.health = opponent.health - Layout.GARGANTUAR_SMASH_DAMAGE;
            }
            context.soundPlayer().playEffect(SoundEffect.GARGANTUAR_THUMP);
        }
        long duration = (long) assets.count(zombie.animation) * zombie.frameInterval;
        if (zombie.actionElapsed >= duration) {
            zombie.actionElapsed = 0;
            zombie.smashResolved = false;
            zombie.change(zombie.stateAnimation(true), assets, time);
        }
    }

    /**
     * 受到一次性重击时先扣除约定血量，血量归零后才进入死亡
     *
     * 参数：zombie 是巨人僵尸；context 是战斗上下文；explosion 表示是否爆炸死亡
     */
    public void onInstantHit(Zombie zombie, BattleContext context, boolean explosion) {
        zombie.health = zombie.health - Layout.GARGANTUAR_INSTANT_DAMAGE;
        if (zombie.health > 0) {
            return;
        }
        startDeath(zombie, context, explosion);
    }

    /**
     * 巨人直接进入死亡倒地动画，跳过普通掉头流程
     *
     * 参数：zombie 是巨人僵尸；context 是战斗上下文；explosion 表示是否爆炸死亡
     */
    public void startDeath(Zombie zombie, BattleContext context, boolean explosion) {
        if (!zombie.alive || zombie.dying) {
            return;
        }
        zombie.die(context.assets(), context.currentTime(), explosion);
    }

    /** 巨人死亡动画结束后无需额外区域效果 */
    public void onDeathAnimationFinished(Zombie zombie, BattleContext context) {
    }

    /**
     * 计算上一帧到现在且未被寒冰菇冻结的有效经过时间
     *
     * 参数：time 是当前时刻；previous 是上次更新时刻；frozenUntil 是解冻时刻
     * 返回：有效推进的毫秒数
     */
    private static long activeElapsed(long time, long previous, long frozenUntil) {
        long start = Math.max(previous, frozenUntil);
        return Math.max(0, time - start);
    }

    /**
     * 半血巨人开始播放投掷小鬼动画，期间停止移动与挥棒
     *
     * 参数：giant 是巨人僵尸；context 是战斗上下文
     */
    private static void startThrow(Zombie giant, BattleContext context) {
        giant.throwingImp = true;
        giant.attacking = false;
        giant.actionElapsed = 0;
        giant.change("GargantuarThrow", context.assets(), context.currentTime());
    }

    /**
     * 推进投掷动作，在脱手点放出小鬼并在动画结束后恢复行走
     *
     * 参数：giant 是投掷中的巨人；context 是战斗上下文
     */
    private static void updateThrow(Zombie giant, BattleContext context) {
        Assets assets = context.assets();
        long time = context.currentTime();
        if (!giant.impThrown && giant.actionElapsed >= assets.gargantuarReleaseDelay()) {
            giant.impThrown = true;
            Zombie imp = ZombieFactory.createThrownImp(giant, context);
            context.addZombie(imp);
        }
        long duration = (long) assets.count(giant.animation) * giant.frameInterval;
        if (giant.actionElapsed >= duration) {
            giant.throwingImp = false;
            giant.change(giant.stateAnimation(false), assets, time);
            giant.lastStep = time;
        }
    }
}
