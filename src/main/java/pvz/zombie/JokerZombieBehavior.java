package pvz.zombie;

import java.awt.Rectangle;
import pvz.audio.SoundEffect;
import pvz.game.BattleContext;
import pvz.plant.Plant;
import pvz.world.Assets;
import pvz.world.Layout;
import pvz.world.Sprite;

/**
 * 小丑僵尸行为策略
 *
 * 组合复用标准僵尸的基础状态计算，自己负责靠近植物触发开盒以及死亡动画结束后的 3×3 自爆
 */
public class JokerZombieBehavior implements ZombieBehavior {
    /** 小丑爆炸的 3×3 范围，中心格上下左右各扩一格 */
    private static final int JOKER_EXPLOSION_RANGE = 1;

    /** 小丑爆炸横向波及像素半径，覆盖左右各一格半 */
    private static final double JOKER_EXPLOSION_HORIZONTAL_RANGE = Layout.CELL_WIDTH * 1.5;

    /** 组合标准行为，复用动画与常规攻击逻辑 */
    private final StandardZombieBehavior baseBehavior = new StandardZombieBehavior();

    /** 不使用普通掉头流程 */
    public boolean usesStandardDamageStates() {
        return false;
    }

    /** 不使用脚底特殊对齐 */
    public boolean alignFeetOnSpawn() {
        return false;
    }

    /** 委托标准策略返回专属站立/移动动画 */
    public String stateAnimation(Zombie zombie, boolean fighting) {
        return baseBehavior.stateAnimation(zombie, fighting);
    }

    /** 委托标准策略返回稳定碰撞动画 */
    public String collisionAnimation(Zombie zombie) {
        return baseBehavior.collisionAnimation(zombie);
    }

    /** 委托标准策略返回能力动画 */
    public String deathAnimation(Zombie zombie, Assets assets, boolean explosion) {
        return baseBehavior.deathAnimation(zombie, assets, explosion);
    }

    /** 小丑无半血飞行等前置动作 */
    public boolean updateSpecialAction(Zombie zombie, BattleContext context) {
        return false;
    }

    /**
     * 检查是否碰到普通植物并立即开盒自爆，若碰到受保护的攻击中植物则先停下
     *
     * 参数：zombie 是小丑僵尸；context 是战斗上下文
     * 返回：触发开盒或被受保护植物挡住时返回真
     */
    public boolean handlePreActionTrigger(Zombie zombie, BattleContext context) {
        Plant target = findExplodingTarget(zombie, context);
        if (target != null) {
            startDeath(zombie, context, false);
            return true;
        }
        return hasTouchingProtectedPlant(zombie, context);
    }

    /** 委托标准攻击处理特殊情景（如被魅惑后与其他僵尸相遇） */
    public void performAttack(Zombie zombie, Plant prey, Zombie opponent, BattleContext context) {
        baseBehavior.performAttack(zombie, prey, opponent, context);
    }

    /** 受到一次性爆发伤害时直接触发开盒死亡 */
    public void onInstantHit(Zombie zombie, BattleContext context, boolean explosion) {
        startDeath(zombie, context, explosion);
    }

    /**
     * 记录开盒前的躯干爆炸中心并播放八音盒开盒动画
     *
     * 参数：zombie 是小丑僵尸；context 是战斗上下文；explosion 表示原始死亡方式
     */
    public void startDeath(Zombie zombie, BattleContext context, boolean explosion) {
        Assets assets = context.assets();
        long time = context.currentTime();
        if (!zombie.alive || zombie.dying) {
            return;
        }
        zombie.explosionOrigin = zombie.collisionBox(assets, time);
        zombie.pendingDeathExplosion = explosion;
        zombie.die(assets, time, explosion);
        context.soundPlayer().playEffect(SoundEffect.JACK_IN_THE_BOX);
    }

    /**
     * 开盒动画播完后执行 3×3 范围自爆，清除植物并伤害范围内的魅惑僵尸
     *
     * 参数：zombie 是小丑僵尸；context 是战斗上下文
     */
    public void onDeathAnimationFinished(Zombie zombie, BattleContext context) {
        if (zombie.explosionOrigin == null) {
            return;
        }
        Assets assets = context.assets();
        long time = context.currentTime();
        Rectangle origin = zombie.explosionOrigin;
        zombie.explosionOrigin = null;
        int centerX = (int) origin.getCenterX();
        int centerY = (int) origin.getMaxY();

        clearPlantsInRange(zombie.row, centerX, context);
        damageHypnotizedZombies(zombie, centerX, context);

        Sprite effect = new Sprite("JokerBoom", centerX, centerY, zombie.row, 0, assets);
        effect.animationStart = time;
        effect.frameInterval = (int) Layout.DEFAULT_ANIMATION_INTERVAL;
        context.addEffect(effect);
        context.soundPlayer().playEffect(SoundEffect.EXPLOSION);
    }

    /**
     * 找到接触到的最近未受保护植物
     *
     * 参数：zombie 是小丑僵尸；context 是战斗上下文
     * 返回：最近的植物目标，没有返回 null
     */
    private static Plant findExplodingTarget(Zombie zombie, BattleContext context) {
        Assets assets = context.assets();
        long time = context.currentTime();
        Rectangle zombieBody = zombie.collisionBox(assets, time);
        Plant firstPlant = null;
        double nearestDistance = Double.MAX_VALUE;
        for (Plant plant : context.plants()) {
            if (!plant.alive || plant.health <= 0 || plant.row != zombie.row) {
                continue;
            }
            if (plant.isProtectedFromExplodingZombie()) {
                continue;
            }
            if (!Sprite.touches(zombie, plant, assets, time)) {
                continue;
            }
            Rectangle plantBody = plant.collisionBox(assets, time);
            double distance = Math.abs(zombieBody.getCenterX() - plantBody.getCenterX());
            if (distance < nearestDistance) {
                nearestDistance = distance;
                firstPlant = plant;
            }
        }
        return firstPlant;
    }

    /**
     * 判断是否碰到了正在播放不可打断攻击动画的植物（如扑咬中的大嘴花或窝瓜）
     *
     * 参数：zombie 是小丑僵尸；context 是战斗上下文
     * 返回：接触到受保护植物返回真
     */
    private static boolean hasTouchingProtectedPlant(Zombie zombie, BattleContext context) {
        Assets assets = context.assets();
        long time = context.currentTime();
        for (Plant plant : context.plants()) {
            if (!plant.alive || plant.health <= 0 || plant.row != zombie.row) {
                continue;
            }
            if (!plant.isProtectedFromExplodingZombie()) {
                continue;
            }
            if (Sprite.touches(zombie, plant, assets, time)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 清除小丑爆炸 3×3 范围内的所有植物并释放格子
     *
     * 参数：centerRow 和 centerX 是爆炸中心位置；context 是战斗上下文
     */
    private static void clearPlantsInRange(int centerRow, int centerX, BattleContext context) {
        Assets assets = context.assets();
        long time = context.currentTime();
        for (Plant plant : context.plants()) {
            if (!plant.alive) {
                continue;
            }
            if (Math.abs(plant.row - centerRow) > JOKER_EXPLOSION_RANGE) {
                continue;
            }
            Rectangle plantBody = plant.collisionBox(assets, time);
            double horizontalDistance = Math.abs(plantBody.getCenterX() - centerX);
            if (horizontalDistance > JOKER_EXPLOSION_HORIZONTAL_RANGE) {
                continue;
            }
            context.removePlant(plant);
        }
    }

    /**
     * 伤害小丑爆炸 3×3 范围内的魅惑僵尸
     *
     * 参数：zombie 是自爆的小丑僵尸；centerX 是爆炸中心横坐标；context 是战斗上下文
     */
    private static void damageHypnotizedZombies(Zombie zombie, int centerX, BattleContext context) {
        Assets assets = context.assets();
        long time = context.currentTime();
        for (Zombie other : context.zombies()) {
            if (other == zombie || !other.alive || other.dying || !other.hypno) {
                continue;
            }
            if (Math.abs(other.row - zombie.row) > JOKER_EXPLOSION_RANGE) {
                continue;
            }
            Rectangle body = other.collisionBox(assets, time);
            double horizontalDistance = Math.abs(body.getCenterX() - centerX);
            if (horizontalDistance > JOKER_EXPLOSION_HORIZONTAL_RANGE) {
                continue;
            }
            other.health = other.health - Layout.JOKER_EXPLOSION_DAMAGE;
        }
    }
}
