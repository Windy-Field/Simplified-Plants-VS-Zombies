package pvz.zombie;

import java.awt.Rectangle;
import pvz.audio.SoundEffect;
import pvz.game.BattleContext;
import pvz.plant.Plant;
import pvz.plant.PlantCatalog;
import pvz.plant.PlantDefinition;
import pvz.world.Assets;
import pvz.world.Layout;
import pvz.world.Sprite;

/**
 * 标准僵尸行为策略
 *
 * 为普通僵尸、路障、铁桶、旗帜、读报与橄榄球僵尸提供基于配置数据的动画、啃咬与掉头死亡逻辑
 */
public class StandardZombieBehavior implements ZombieBehavior {
    /** 不使用脚底特殊对齐 */
    public boolean alignFeetOnSpawn() {
        return false;
    }

    /** 标准僵尸使用掉装备、掉臂和掉头阶段 */
    public boolean usesStandardDamageStates() {
        return true;
    }

    /**
     * 按配置数据挑选当前状态动画名
     *
     * 参数：zombie 是当前僵尸；fighting 表示是否正在啃食或攻击
     * 返回：对应的动画名
     */
    public String stateAnimation(Zombie zombie, boolean fighting) {
        ZombieDefinition definition = ZombieCatalog.definitionOf(zombie.name);
        if (definition.idleAnimation != null) {
            return definition.idleAnimation;
        }
        if (zombie.helmet) {
            return animationWithAttack(zombie.name, fighting);
        }
        if (zombie.hasNoArmArt()) {
            String base = "ZombieNoArm";
            if (zombie.headLost) {
                base = base + "LostHead";
            }
            return animationWithAttack(base, fighting);
        }
        if (zombie.headLost) {
            if (definition.headLostAnimation != null) {
                return animationWithAttack(definition.headLostAnimation, fighting);
            }
            String base = zombie.name;
            if (definition.helmetLostAnimation != null) {
                base = definition.helmetLostAnimation;
            }
            return animationWithAttack(base + "LostHead", fighting);
        }
        String base = zombie.name;
        if (definition.helmetLostAnimation != null) {
            base = definition.helmetLostAnimation;
        }
        return animationWithAttack(base, fighting);
    }

    /**
     * 计算稳定碰撞盒所用的行走动画名
     *
     * 参数：zombie 是当前僵尸
     * 返回：非攻击状态的行走动画名
     */
    public String collisionAnimation(Zombie zombie) {
        return stateAnimation(zombie, false);
    }

    /**
     * 按死亡方式和当前断臂状态选出死亡动画名
     *
     * 参数：zombie 是当前僵尸；assets 提供动画存在性检查；explosion 表示是否爆炸死亡
     * 返回：应该播放的死亡动画名
     */
    public String deathAnimation(Zombie zombie, Assets assets, boolean explosion) {
        ZombieDefinition definition = ZombieCatalog.definitionOf(zombie.name);
        if (definition.abilityAnimation != null) {
            return definition.abilityAnimation;
        }
        if (!explosion && zombie.hasNoArmArt()) {
            return "ZombieNoArmDie";
        }
        String suffix = "Die";
        if (explosion) {
            suffix = "BoomDie";
        }
        String preferred = zombie.name + suffix;
        if (assets.hasAnimation(preferred)) {
            return preferred;
        }
        if (explosion) {
            return "BoomDie";
        }
        return "ZombieDie";
    }

    /**
     * 标准僵尸没有特殊开场动作
     *
     * 参数：zombie 是当前僵尸；context 是战斗上下文
     * 返回：始终返回假
     */
    public boolean updateSpecialAction(Zombie zombie, BattleContext context) {
        return false;
    }

    /**
     * 标准僵尸没有触碰前抢先触发的能力
     *
     * 参数：zombie 是当前僵尸；context 是战斗上下文
     * 返回：始终返回假
     */
    public boolean handlePreActionTrigger(Zombie zombie, BattleContext context) {
        return false;
    }

    /**
     * 按啃咬间隔对目标植物或敌方僵尸造成伤害，吃下魅惑菇后反转阵营
     *
     * 参数：zombie 是攻击者；prey 是植物目标；opponent 是僵尸目标；context 是战斗上下文
     */
    public void performAttack(Zombie zombie, Plant prey, Zombie opponent, BattleContext context) {
        long time = context.currentTime();
        long interval = Layout.ZOMBIE_ATTACK_INTERVAL;
        if (time < zombie.slowedUntil) {
            interval = interval * 2;
        }
        if (time - zombie.lastAttack <= interval) {
            return;
        }
        if (prey != null) {
            prey.health = prey.health - Layout.ZOMBIE_BITE_DAMAGE;
            PlantDefinition plantDefinition = PlantCatalog.definitionOf(prey.name);
            if (prey.health <= 0 && plantDefinition.hypnotizesEater && !prey.sleeping) {
                zombie.hypno = true;
            }
        }
        if (opponent != null) {
            opponent.health = opponent.health - Layout.ZOMBIE_BITE_DAMAGE;
        }
        if (prey != null || opponent != null) {
            context.soundPlayer().playRandomEffect(SoundEffect.CHOMP_SOUNDS);
        }
        zombie.lastAttack = time;
    }

    /**
     * 受到一次性重击时直接进入死亡流程
     *
     * 参数：zombie 是受击僵尸；context 是战斗上下文；explosion 表示是否播放灰烬图
     */
    public void onInstantHit(Zombie zombie, BattleContext context, boolean explosion) {
        startDeath(zombie, context, explosion);
    }

    /**
     * 根据是否爆炸和是否已经掉头决定立即倒地还是先播掉头过渡
     *
     * 参数：zombie 是死亡僵尸；context 是战斗上下文；explosion 表示是否爆炸死亡
     */
    public void startDeath(Zombie zombie, BattleContext context, boolean explosion) {
        Assets assets = context.assets();
        long time = context.currentTime();
        if (!zombie.alive || zombie.dying) {
            return;
        }
        if (explosion) {
            zombie.die(assets, time, true);
            return;
        }
        if (!zombie.headLost) {
            startHeadLoss(zombie, context, explosion);
            return;
        }
        zombie.die(assets, time, explosion);
    }

    /**
     * 普通僵尸死亡动画结束后无额外区域效果
     *
     * 参数：zombie 是结束死亡动画的僵尸；context 是战斗上下文
     */
    public void onDeathAnimationFinished(Zombie zombie, BattleContext context) {
    }

    /**
     * 开始播放普通僵尸的掉头过渡动画，结束后再真正倒地
     *
     * 参数：zombie 是即将掉头的僵尸；context 是战斗上下文；explosion 表示之后是否播放爆炸死亡图
     */
    private static void startHeadLoss(Zombie zombie, BattleContext context, boolean explosion) {
        Assets assets = context.assets();
        long time = context.currentTime();
        Rectangle oldBody = zombie.bounds(assets, time);
        int center = (int) oldBody.getCenterX();
        int bottom = (int) oldBody.getMaxY();
        ZombieDefinition definition = ZombieCatalog.definitionOf(zombie.name);

        Sprite head = new Sprite(definition.headAnimation, center, bottom,
            zombie.row, 0, assets);
        head.animationStart = time;
        context.addHead(head);

        zombie.helmet = false;
        zombie.headLost = true;
        zombie.attacking = false;
        zombie.dying = true;
        zombie.headLossTime = time;
        zombie.deathTime = time;
        zombie.pendingDeathExplosion = explosion;
        zombie.waitingForDeath = true;

        String headlessAnimation = zombie.stateAnimation(false);
        zombie.frameInterval = Zombie.animationIntervalFor(headlessAnimation);
        zombie.change(headlessAnimation, assets, time);
    }

    /**
     * 根据是否正在攻击组合出对应的动画名
     *
     * 参数：base 是基础动画名；fight 表示是否正在攻击
     * 返回：拼接后的动画名
     */
    protected static String animationWithAttack(String base, boolean fight) {
        if (fight) {
            return base + "Attack";
        }
        return base;
    }
}
