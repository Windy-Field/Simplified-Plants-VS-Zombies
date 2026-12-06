package pvz.zombie;

import pvz.game.BattleContext;
import pvz.game.GameBattleContext;
import pvz.game.GameState;
import pvz.world.Assets;

/**
 * 僵尸死亡流程与死亡动画推进门面工具
 *
 * 保持外部静态方法入口稳定，内部通过多态策略委托给对应僵尸的行为对象处理
 */
public final class ZombieEffects {
    /** 这个类只提供静态方法，禁止实例化 */
    private ZombieEffects() {
    }

    /**
     * 受到一次性植物爆炸或重压伤害时的处理入口
     *
     * 参数：zombie 是受击僵尸；assets 提供素材；state 是当前游戏数据；
     *       time 是当前时刻；explosion 表示是否使用灰烬死亡图
     */
    public static void hitInstant(Zombie zombie, Assets assets, GameState state,
            long time, boolean explosion) {
        if (!zombie.alive || zombie.dying || zombie.hypno) {
            return;
        }
        BattleContext context = new GameBattleContext(assets, state);
        zombie.behavior().onInstantHit(zombie, context, explosion);
    }

    /**
     * 触发一只僵尸进入死亡流程
     *
     * 参数：zombie 是要死亡的僵尸；assets 提供素材；state 是当前游戏数据；
     *       time 是当前时刻；explosion 表示是否使用普通爆炸死亡图
     */
    public static void die(Zombie zombie, Assets assets, GameState state,
            long time, boolean explosion) {
        if (!zombie.alive || zombie.dying) {
            return;
        }
        BattleContext context = new GameBattleContext(assets, state);
        zombie.behavior().startDeath(zombie, context, explosion);
    }

    /**
     * 推进正在死亡的僵尸动画，动画播完后执行收尾效果并标记移除
     *
     * 参数：zombie 是待更新的僵尸；assets 提供帧数；state 是游戏状态；time 是当前时刻
     * 返回：正在死亡或已经死亡返回真
     */
    public static boolean updateDeath(Zombie zombie, Assets assets,
            GameState state, long time) {
        if (!zombie.dying) {
            return false;
        }

        if (zombie.waitingForDeath) {
            long headLossDuration = assets.count(zombie.animation)
                * zombie.frameInterval;
            if (time - zombie.headLossTime >= headLossDuration) {
                zombie.waitingForDeath = false;
                zombie.die(assets, time, zombie.pendingDeathExplosion);
            }
            return true;
        }

        long duration = assets.count(zombie.animation) * zombie.frameInterval;
        if (time - zombie.deathTime >= duration) {
            BattleContext context = new GameBattleContext(assets, state);
            zombie.behavior().onDeathAnimationFinished(zombie, context);
            zombie.alive = false;
        }
        return true;
    }
}
