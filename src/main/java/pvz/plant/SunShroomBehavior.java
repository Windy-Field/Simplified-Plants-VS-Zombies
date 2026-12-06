package pvz.plant;

import pvz.game.BattleContext;

/**
 * 阳光菇行为策略
 *
 * 组合复用标准产阳光逻辑，并在到达成长时间后切换为大阳光菇并产出大阳光
 */
public class SunShroomBehavior implements PlantBehavior {
    /** 组合的标准产阳光策略，只覆写成长与大小阳光钩子 */
    private final SunProducerBehavior producerBehavior;

    /**
     * 创建阳光菇策略
     *
     * 参数：grownAnimation 是长大后的动画名；growTime 是成长等待毫秒数
     */
    public SunShroomBehavior(String grownAnimation, long growTime) {
        producerBehavior = new GrownSunProducerBehavior(grownAnimation, growTime);
    }

    /**
     * 种下后保持小阳光菇动画
     *
     * 参数：plant 是阳光菇；assets 提供资源；time 是种植时刻
     */
    public void onPlaced(Plant plant, pvz.world.Assets assets, long time) {
    }

    /**
     * 委托内部的产阳光策略完成成长和产出
     *
     * 参数：plant 是阳光菇；context 是战斗上下文
     */
    public void update(Plant plant, BattleContext context) {
        producerBehavior.update(plant, context);
    }

    /** 内部具名子类，复用标准产阳光骨架并接入阳光菇的成长判定 */
    private static class GrownSunProducerBehavior extends SunProducerBehavior {
        private final String grownAnimation;
        private final long growTime;

        /** 参数 grownAnimation 是成长后的动画名；growTime 是成长耗时 */
        GrownSunProducerBehavior(String grownAnimation, long growTime) {
            this.grownAnimation = grownAnimation;
            this.growTime = growTime;
        }

        /** 存活超过成长时间且尚未长大时切换到大阳光菇动画 */
        protected void beforeProduce(Plant plant, long alive, BattleContext context) {
            boolean grownUp = plant.animation.equals(grownAnimation);
            if (alive > growTime && !grownUp) {
                plant.change(grownAnimation, context.assets(), context.currentTime());
            }
        }

        /** 长大后产大阳光，未长大时产小阳光 */
        protected boolean isBigSun(Plant plant) {
            return plant.animation.equals(grownAnimation);
        }
    }
}
