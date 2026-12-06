package pvz.plant;

import pvz.game.BattleContext;
import pvz.world.Assets;
import pvz.world.Layout;

/**
 * 坚果墙行为策略
 *
 * 根据剩余血量把坚果墙从完好状态切换到两阶段裂纹动画，不重复重启动画
 */
public class WallNutBehavior implements PlantBehavior {
    /**
     * 种下后保持默认完好动画
     *
     * 参数：plant 是当前植物；assets 提供资源；time 是种植时刻
     */
    public void onPlaced(Plant plant, Assets assets, long time) {
    }

    /**
     * 按当前血量切换两阶段裂纹动画
     *
     * 参数：plant 是坚果墙；context 提供资源和当前时刻
     */
    public void update(Plant plant, BattleContext context) {
        Assets assets = context.assets();
        long time = context.currentTime();
        boolean cracked2 = plant.animation.equals("WallNut_cracked2");
        if (plant.health <= Layout.WALL_NUT_SECOND_CRACK_HEALTH && !cracked2) {
            plant.change("WallNut_cracked2", assets, time);
            return;
        }
        boolean fresh = plant.animation.equals("WallNut");
        if (plant.health <= Layout.WALL_NUT_FIRST_CRACK_HEALTH && fresh) {
            plant.change("WallNut_cracked1", assets, time);
        }
    }
}
