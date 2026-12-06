package pvz.plant;

import java.awt.Rectangle;
import pvz.game.BattleContext;
import pvz.world.Assets;
import pvz.world.Layout;
import pvz.world.Sun;

/**
 * 产阳光植物行为策略
 *
 * 负责向日葵与双子向日葵的首次生产等待、间隔控制与多颗阳光生成
 */
public class SunProducerBehavior implements PlantBehavior {
    /** 产出多颗阳光时相邻两颗之间的水平间距（像素） */
    private static final int MULTI_SUN_SPACING = 20;

    /**
     * 种下后保持默认待机动画
     *
     * 参数：plant 是产阳光植物；assets 提供资源；time 是种植时刻
     */
    public void onPlaced(Plant plant, Assets assets, long time) {
    }

    /**
     * 更新一次产阳光逻辑
     *
     * 参数：plant 是产阳光植物；context 是战斗上下文
     */
    public void update(Plant plant, BattleContext context) {
        long time = context.currentTime();
        long alive = time - plant.placed;
        beforeProduce(plant, alive, context);

        if (alive < Layout.SUN_PRODUCE_FIRST_DELAY) {
            return;
        }
        boolean firstTime = plant.lastAction == 0;
        if (!firstTime && time - plant.lastAction < Layout.SUN_PRODUCE_INTERVAL) {
            return;
        }

        Assets assets = context.assets();
        Rectangle bounds = plant.bounds(assets, time);
        boolean big = isBigSun(plant);
        int center = (int) bounds.getCenterX();
        int bottom = (int) bounds.getMaxY();
        int sunTargetX = bounds.x + bounds.width;
        int sunTargetY = bottom + bounds.height / 2;
        PlantDefinition definition = PlantCatalog.definitionOf(plant.name);
        for (int index = 0; index < definition.sunCount; index = index + 1) {
            int halfSpacing = MULTI_SUN_SPACING / 2;
            int sourceCenter = center - (definition.sunCount - 1) * halfSpacing
                + index * MULTI_SUN_SPACING;
            int targetX = sunTargetX - (definition.sunCount - 1) * halfSpacing
                + index * MULTI_SUN_SPACING;
            Sun sun = new Sun(sourceCenter, bottom, targetX, sunTargetY, big, assets);
            sun.animationStart = time;
            context.addSun(sun);
        }
        plant.lastAction = time;
    }

    /**
     * 产阳光前执行的扩展钩子，供阳光菇等子类处理成长逻辑
     *
     * 参数：plant 是当前植物；alive 是已存活时间；context 是战斗上下文
     */
    protected void beforeProduce(Plant plant, long alive, BattleContext context) {
    }

    /**
     * 决定这次产出的是大阳光还是小阳光
     *
     * 参数：plant 是当前植物
     * 返回：大阳光返回真，小阳光返回假
     */
    protected boolean isBigSun(Plant plant) {
        return true;
    }
}
