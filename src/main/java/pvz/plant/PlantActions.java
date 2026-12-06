package pvz.plant;

import pvz.game.BattleContext;
import pvz.game.GameBattleContext;
import pvz.game.GameState;
import pvz.world.Assets;

/**
 * 植物行为的总调度入口
 *
 * 检查植物存活与睡眠状态后，通过多态直接委派给每株植物自身的 PlantBehavior 策略
 */
public class PlantActions {
    /** 植物运行所依赖的战斗上下文 */
    private final BattleContext context;

    /**
     * 使用资源和游戏状态创建植物行为总入口
     *
     * 参数：assets 提供素材；gameState 是当前游戏的数据
     */
    public PlantActions(Assets assets, GameState gameState) {
        this(new GameBattleContext(assets, gameState));
    }

    /**
     * 使用外部注入的战斗上下文创建植物行为总入口
     *
     * 参数：battleContext 提供场地、时钟和音效服务
     */
    public PlantActions(BattleContext battleContext) {
        context = battleContext;
    }

    /**
     * 遍历所有植物，跳过已死亡或睡眠中的个体，并按多态行为策略推进每株植物
     */
    public void updateAll() {
        for (Plant plant : context.plants()) {
            if (!plant.alive) {
                continue;
            }
            if (plant.health <= 0) {
                removePlant(plant);
                continue;
            }
            if (plant.sleeping) {
                continue;
            }
            plant.behavior().update(plant, context);
        }
    }

    /**
     * 从场上移除一株植物，并释放它占用的格子
     *
     * 参数：plant 是要移除的植物
     */
    public void removePlant(Plant plant) {
        context.removePlant(plant);
    }
}
