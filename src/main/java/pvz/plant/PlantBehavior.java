package pvz.plant;

import pvz.game.BattleContext;
import pvz.world.Assets;

/**
 * 植物行为策略接口
 *
 * 将不同品种植物的放置初始化和每帧更新行为抽象成统一接口，支持对扩展开放、对修改关闭
 */
public interface PlantBehavior {
    /**
     * 植物刚被种下时执行的初始化动作，例如切换到特殊初始动画
     *
     * 参数：plant 是刚种下的植物；assets 提供图片资源；time 是种植时刻
     */
    void onPlaced(Plant plant, Assets assets, long time);

    /**
     * 推进这株植物在一帧中的行为逻辑
     *
     * 参数：plant 是当前植物；context 提供战斗场地、时钟和音效服务
     */
    void update(Plant plant, BattleContext context);
}
