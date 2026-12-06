package pvz.plant;

import pvz.audio.SoundEffect;
import pvz.game.BattleContext;
import pvz.world.Assets;
import pvz.world.Layout;
import pvz.world.Sprite;
import pvz.zombie.Zombie;

/**
 * 土豆雷行为策略
 *
 * 种下后先埋在地下准备，出土后遇到接触到的僵尸就引爆自身并炸伤周围目标
 */
public class PotatoMineBehavior implements PlantBehavior {
    /** 埋在地下等待准备时的动画名 */
    private static final String INIT_ANIMATION = "PotatoMineInit";

    /** 出土准备就绪时的动画名 */
    private static final String ARMED_ANIMATION = "PotatoMine";

    /** 引爆时播放的爆炸动画名 */
    private static final String EXPLODE_ANIMATION = "PotatoMineExplode";

    /** 土豆雷爆炸波及的横向像素半径 */
    private static final int EXPLOSION_RANGE = 55;

    /**
     * 种下后切换为未出土的初始动画
     *
     * 参数：plant 是土豆雷；assets 提供素材；time 是种植时刻
     */
    public void onPlaced(Plant plant, Assets assets, long time) {
        plant.change(INIT_ANIMATION, assets, time);
    }

    /**
     * 推进土豆雷的出土准备与踩踏引爆
     *
     * 参数：plant 是土豆雷；context 是战斗上下文
     */
    public void update(Plant plant, BattleContext context) {
        Assets assets = context.assets();
        long time = context.currentTime();
        if (time - plant.placed > Layout.POTATO_MINE_ARM_TIME
                && plant.animation.equals(INIT_ANIMATION)) {
            plant.change(ARMED_ANIMATION, assets, time);
            context.soundPlayer().playEffect(SoundEffect.DIRT_RISE);
        }
        if (plant.animation.equals(INIT_ANIMATION)) {
            return;
        }

        for (Zombie zombie : context.zombies()) {
            if (!PlantRangeHelper.isGroundTargetInSameRow(plant, zombie)) {
                continue;
            }
            if (!Sprite.touches(plant, zombie, assets, time)) {
                continue;
            }
            // 先按引爆前位置结算伤害，避免换图后漏掉踩雷的僵尸
            PlantRangeHelper.blastArea(plant, zombie, 0, EXPLOSION_RANGE, context);
            plant.change(EXPLODE_ANIMATION, assets, time);
            plant.health = 0;
            context.soundPlayer().playEffect(SoundEffect.POTATO_MINE);
            return;
        }
    }
}
