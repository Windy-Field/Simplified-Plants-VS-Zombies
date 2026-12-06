package pvz.zombie;

import java.awt.Rectangle;
import pvz.game.BattleContext;
import pvz.game.GameBattleContext;
import pvz.game.GameState;
import pvz.plant.Plant;
import pvz.plant.PlantCatalog;
import pvz.world.Assets;
import pvz.world.Layout;
import pvz.world.Sprite;

/**
 * 僵尸行为的总调度入口
 *
 * 统一推进死亡动画、受伤状态变化、掉头流血、阵营索敌与普通行走，
 * 具体品种的特殊能力、攻击与死亡效果通过多态委托给 ZombieBehavior 策略
 */
public class ZombieActions {
    /** 战斗上下文 */
    private final BattleContext context;

    /**
     * 使用资源和游戏状态创建僵尸行为入口
     *
     * 参数：assets 提供素材；state 提供本局数据
     */
    public ZombieActions(Assets assets, GameState state) {
        this(new GameBattleContext(assets, state));
    }

    /**
     * 使用外部注入的战斗上下文创建僵尸行为入口
     *
     * 参数：battleContext 提供场地、时钟、音效与事件通知服务
     */
    public ZombieActions(BattleContext battleContext) {
        context = battleContext;
    }

    /**
     * 按固定顺序推进本帧开始时在场的所有僵尸
     */
    public void updateAll() {
        Assets assets = context.assets();
        GameState state = context.state();
        long time = context.currentTime();
        // 只遍历本帧开始时已有的僵尸，避免途中投掷出的小鬼在同一帧重复推进
        int zombieCount = context.zombies().size();
        for (int index = 0; index < zombieCount; index = index + 1) {
            Zombie zombie = context.zombies().get(index);
            if (!zombie.alive) {
                continue;
            }
            if (ZombieEffects.updateDeath(zombie, assets, state, time)) {
                continue;
            }
            if (zombie.health <= 0) {
                zombie.behavior().startDeath(zombie, context, false);
                continue;
            }
            updateDamageState(zombie);
            updateBleeding(zombie);

            if (zombie.behavior().updateSpecialAction(zombie, context)) {
                continue;
            }
            if (time < zombie.frozenUntil) {
                continue;
            }
            updateActions(zombie);
        }
    }

    /**
     * 根据血量阈值更新装备掉落、独臂与掉头过渡状态
     *
     * 参数：zombie 是当前僵尸
     */
    private void updateDamageState(Zombie zombie) {
        if (!zombie.usesStandardDamageStates()) {
            return;
        }
        Assets assets = context.assets();
        long time = context.currentTime();
        ZombieDefinition definition = ZombieCatalog.definitionOf(zombie.name);

        if (zombie.helmet && zombie.health <= Layout.ZOMBIE_HELMET_LOST_HEALTH) {
            zombie.helmet = false;
            zombie.speed = zombie.speedAfterHelmet;
            zombie.change(zombie.stateAnimation(zombie.attacking), assets, time);
            if (definition.helmetLostSound != null) {
                context.soundPlayer().playEffect(definition.helmetLostSound);
            }
        }
        if (!zombie.armLost && zombie.health <= Layout.ZOMBIE_ARM_LOST_HEALTH) {
            zombie.armLost = true;
            String next = zombie.stateAnimation(zombie.attacking);
            zombie.frameInterval = Zombie.animationIntervalFor(next);
            zombie.change(next, assets, time);
        }
        if (zombie.headLost || zombie.health > Layout.ZOMBIE_HEAD_LOST_HEALTH) {
            return;
        }
        zombie.headLost = true;
        zombie.lastBleed = time;
        Rectangle body = zombie.bounds(assets, time);
        int center = (int) body.getCenterX();
        int bottom = (int) body.getMaxY();
        Sprite head = new Sprite(definition.headAnimation, center, bottom, zombie.row, 0, assets);
        head.animationStart = time;
        context.addHead(head);
        zombie.change(zombie.stateAnimation(zombie.attacking), assets, time);
    }

    /**
     * 掉头后按固定间隔持续流血直到死亡
     *
     * 参数：zombie 是当前僵尸
     */
    private void updateBleeding(Zombie zombie) {
        if (!zombie.headLost) {
            return;
        }
        long time = context.currentTime();
        if (time - zombie.lastBleed <= Layout.ZOMBIE_BLEED_INTERVAL) {
            return;
        }
        zombie.health = zombie.health - Layout.ZOMBIE_BLEED_DAMAGE;
        zombie.lastBleed = time;
    }

    /**
     * 执行触碰前特殊能力判断、按阵营索敌、攻击或移动以及越界检查
     *
     * 参数：zombie 是当前僵尸
     */
    private void updateActions(Zombie zombie) {
        if (zombie.behavior().handlePreActionTrigger(zombie, context)) {
            return;
        }
        Plant prey = null;
        Zombie opponent = null;
        if (zombie.hypno) {
            opponent = findOpponent(zombie, false);
        } else {
            prey = findPrey(zombie);
            if (prey == null) {
                opponent = findOpponent(zombie, true);
            }
        }
        boolean fighting = prey != null || opponent != null;
        updateFightingState(zombie, fighting);
        if (fighting) {
            zombie.behavior().performAttack(zombie, prey, opponent, context);
        } else {
            walk(zombie);
        }
        checkOutOfScreen(zombie);
    }

    /**
     * 寻找同一行接触到的敌对阵营僵尸
     *
     * 参数：zombie 是索敌者；hypnotized 表示目标是否为被魅惑僵尸
     * 返回：第一个接触到的敌方僵尸，没有返回 null
     */
    private Zombie findOpponent(Zombie zombie, boolean hypnotized) {
        Assets assets = context.assets();
        long time = context.currentTime();
        for (Zombie other : context.zombies()) {
            if (other == zombie || !other.alive || other.dying || other.airborne) {
                continue;
            }
            if (other.hypno != hypnotized || other.row != zombie.row) {
                continue;
            }
            if (Sprite.touches(zombie, other, assets, time)) {
                return other;
            }
        }
        return null;
    }

    /**
     * 寻找同一行接触到的可食用植物
     *
     * 参数：zombie 是索敌者
     * 返回：第一个可啃食植物，没有返回 null
     */
    private Plant findPrey(Zombie zombie) {
        Assets assets = context.assets();
        long time = context.currentTime();
        for (Plant plant : context.plants()) {
            if (!plant.alive || plant.health <= 0 || plant.row != zombie.row) {
                continue;
            }
            if (!PlantCatalog.canBeEaten(plant.name)) {
                continue;
            }
            if (Sprite.touches(zombie, plant, assets, time)) {
                return plant;
            }
        }
        return null;
    }

    /**
     * 当攻击状态切换时重启动画并重置攻击计时
     *
     * 参数：zombie 是当前僵尸；fighting 表示本帧是否处于战斗接触状态
     */
    private void updateFightingState(Zombie zombie, boolean fighting) {
        if (fighting == zombie.attacking) {
            return;
        }
        long time = context.currentTime();
        zombie.attacking = fighting;
        String next = zombie.stateAnimation(fighting);
        zombie.frameInterval = Zombie.animationIntervalFor(next);
        zombie.change(next, context.assets(), time);
        zombie.lastAttack = time;
        zombie.actionElapsed = 0;
        zombie.lastActionUpdate = time;
        zombie.smashResolved = false;
    }

    /**
     * 按阵营方向走一步，被冰冻减速时步间等待翻倍
     *
     * 参数：zombie 是当前僵尸
     */
    private void walk(Zombie zombie) {
        long time = context.currentTime();
        long interval = Layout.ZOMBIE_STEP_INTERVAL;
        if (time < zombie.slowedUntil) {
            interval = interval * 2;
        }
        if (time - zombie.lastStep <= interval) {
            return;
        }
        if (zombie.hypno) {
            zombie.x = zombie.x + zombie.speed;
        } else {
            zombie.x = zombie.x - zombie.speed;
        }
        zombie.lastStep = time;
    }

    /**
     * 检查僵尸是否越过屏幕左右边界：敌方突破左侧时通知观察者判负，魅惑僵尸走出右侧则移除
     *
     * 参数：zombie 是当前僵尸
     */
    private void checkOutOfScreen(Zombie zombie) {
        Rectangle bounds = zombie.bounds(context.assets(), context.currentTime());
        if (!zombie.hypno && bounds.getMaxX() < 0) {
            context.notifyZombieBreached();
        }
        if (zombie.hypno && bounds.x > Layout.WINDOW_WIDTH) {
            zombie.alive = false;
        }
    }
}
