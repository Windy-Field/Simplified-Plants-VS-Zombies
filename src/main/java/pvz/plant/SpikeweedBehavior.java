package pvz.plant;

import pvz.game.BattleContext;
import pvz.world.Assets;
import pvz.world.Layout;
import pvz.world.Sprite;
import pvz.zombie.Zombie;

/**
 * 地刺行为策略
 *
 * 按固定攻击间隔对踩到自己的地面僵尸造成刺伤
 */
public class SpikeweedBehavior implements PlantBehavior {
    /**
     * 种下后保持默认动画
     *
     * 参数：plant 是地刺；assets 提供资源；time 是种植时刻
     */
    public void onPlaced(Plant plant, Assets assets, long time) {
    }

    /**
     * 检查踩在上面的同行僵尸，满足伤害间隔时扣血
     *
     * 参数：plant 是地刺；context 是战斗上下文
     */
    public void update(Plant plant, BattleContext context) {
        Assets assets = context.assets();
        long time = context.currentTime();
        for (Zombie zombie : context.zombies()) {
            if (!PlantRangeHelper.isGroundTargetInSameRow(plant, zombie)) {
                continue;
            }
            if (!Sprite.touches(plant, zombie, assets, time)) {
                continue;
            }
            if (time - plant.lastAction > Layout.SPIKEWEED_DAMAGE_INTERVAL) {
                zombie.health = zombie.health - Layout.SPIKEWEED_DAMAGE;
                plant.lastAction = time;
            }
        }
    }
}
