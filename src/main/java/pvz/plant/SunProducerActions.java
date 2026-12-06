package pvz.plant;

import pvz.game.BattleContext;
import pvz.game.GameBattleContext;
import pvz.game.GameState;
import pvz.world.Assets;

/**
 * 产阳光植物行为门面入口
 *
 * 保持外部调用接口兼容，内部委托给植物绑定的多态策略执行
 */
public class SunProducerActions {
    /** 战斗上下文 */
    private final BattleContext context;

    /**
     * 创建产阳光行为入口
     *
     * 参数：assets 提供素材；gameState 是当前游戏的数据
     */
    public SunProducerActions(Assets assets, GameState gameState) {
        context = new GameBattleContext(assets, gameState);
    }

    /**
     * 推进一株产阳光植物的逻辑
     *
     * 参数：plant 是那株植物
     */
    public void update(Plant plant) {
        plant.behavior().update(plant, context);
    }
}
