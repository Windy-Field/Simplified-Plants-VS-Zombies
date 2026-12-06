package pvz.plant;

import pvz.game.BattleContext;
import pvz.world.Assets;

/**
 * 空操作植物行为策略
 *
 * 用于火炬树桩、魅惑菇等不需要主动索敌或定时动作的植物
 */
public class NoOpPlantBehavior implements PlantBehavior {
    /**
     * 种下后无需切换特殊初始动画
     *
     * 参数：plant 是当前植物；assets 提供资源；time 是种植时刻
     */
    public void onPlaced(Plant plant, Assets assets, long time) {
    }

    /**
     * 每帧无需主动执行动作
     *
     * 参数：plant 是当前植物；context 是战斗上下文
     */
    public void update(Plant plant, BattleContext context) {
    }
}
