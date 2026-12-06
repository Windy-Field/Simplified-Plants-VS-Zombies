package pvz.plant;

import java.awt.Rectangle;
import pvz.game.BattleContext;
import pvz.world.Assets;
import pvz.zombie.Zombie;

/**
 * 胆小菇行为策略（组合复用原则示例）
 *
 * 在内部组合一个标准 ShooterBehavior：先判断是否被同一行近处僵尸吓哭，
 * 只有在安全时才委托给内部射手策略执行索敌与开火
 */
public class ScaredyShroomBehavior implements PlantBehavior {
    /** 触发胆小菇躲藏的横向警戒距离（像素） */
    private static final int DANGER_DISTANCE = 160;

    /** 吓哭时切换的动画名 */
    private static final String CRY_ANIMATION = "ScaredyShroomCry";

    /** 恢复正常时切换的动画名 */
    private static final String IDLE_ANIMATION = "ScaredyShroom";

    /** 组合的标准射手策略 */
    private final ShooterBehavior shooterBehavior;

    /**
     * 创建胆小菇策略
     *
     * 参数：config 是安全状态下的射击配置
     */
    public ScaredyShroomBehavior(ShooterConfig config) {
        shooterBehavior = new ShooterBehavior(config);
    }

    /**
     * 种下后保持默认待机动画
     *
     * 参数：plant 是胆小菇；assets 提供资源；time 是种植时刻
     */
    public void onPlaced(Plant plant, Assets assets, long time) {
    }

    /**
     * 先检查附近危险并切换表情，安全时再射击
     *
     * 参数：plant 是胆小菇；context 是战斗上下文
     */
    public void update(Plant plant, BattleContext context) {
        boolean inDanger = hasZombieNearby(plant, context);
        boolean crying = plant.animation.equals(CRY_ANIMATION);
        if (inDanger && !crying) {
            plant.change(CRY_ANIMATION, context.assets(), context.currentTime());
        } else if (!inDanger && crying) {
            plant.change(IDLE_ANIMATION, context.assets(), context.currentTime());
        }
        if (inDanger) {
            return;
        }
        shooterBehavior.update(plant, context);
    }

    /**
     * 判断同一行前方或附近是否存在敌方僵尸
     *
     * 参数：plant 是胆小菇；context 是战斗上下文
     * 返回：有僵尸进入警戒距离返回真
     */
    private static boolean hasZombieNearby(Plant plant, BattleContext context) {
        Assets assets = context.assets();
        long time = context.currentTime();
        for (Zombie zombie : context.zombies()) {
            if (!zombie.alive || zombie.dying || zombie.hypno || zombie.row != plant.row) {
                continue;
            }
            Rectangle target = zombie.bounds(assets, time);
            if (target.getMaxX() >= plant.x && target.x < plant.x + DANGER_DISTANCE) {
                return true;
            }
        }
        return false;
    }
}
