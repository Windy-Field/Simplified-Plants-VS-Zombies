package pvz.plant;

import java.awt.Rectangle;
import pvz.game.BattleContext;
import pvz.world.Assets;
import pvz.world.Layout;
import pvz.world.Sprite;
import pvz.zombie.Zombie;
import pvz.zombie.ZombieEffects;

/**
 * 近战植物通用的空间范围和爆炸结算辅助工具
 *
 * 供土豆雷、窝瓜、大嘴花、地刺和保龄球策略组合复用，消除重复几何判定代码
 */
public final class PlantRangeHelper {
    /** 只提供静态范围计算方法，禁止实例化 */
    private PlantRangeHelper() {
    }

    /**
     * 判断僵尸当前是否可以被植物在地面锁定或命中
     *
     * 参数：plant 是植物；zombie 是待检测僵尸
     * 返回：同行的存活敌方地面僵尸返回真
     */
    public static boolean isGroundTargetInSameRow(Plant plant, Zombie zombie) {
        return zombie.alive && !zombie.dying && !zombie.hypno
            && !zombie.airborne && zombie.row == plant.row;
    }

    /**
     * 判断僵尸是否进入植物资料规定的前方索敌范围或身体接触范围
     *
     * 参数：plant 是植物；zombie 是僵尸；definition 是植物固定资料；context 是战斗上下文
     * 返回：进入任意有效命中范围返回真
     */
    public static boolean touchesOrInForwardRange(Plant plant, Zombie zombie,
            PlantDefinition definition, BattleContext context) {
        if (Sprite.touches(plant, zombie, context.assets(), context.currentTime())) {
            return true;
        }
        if (definition.forwardAttackRange <= 0) {
            return false;
        }
        return inPlantRange(plant, zombie, 0, definition.forwardAttackRange, context);
    }

    /**
     * 判断僵尸躯干中心是否落在植物周围的连续横坐标范围内
     *
     * 参数：plant 是中心植物；zombie 是待检查僵尸；
     *       leftCells 是向左扩展格数；rightCells 是向右扩展格数；context 是战斗上下文
     * 返回：在范围内返回真
     */
    public static boolean inPlantRange(Plant plant, Zombie zombie,
            int leftCells, int rightCells, BattleContext context) {
        double left = Layout.GRID_LEFT
            + (plant.column - leftCells) * Layout.CELL_WIDTH;
        double right = Layout.GRID_LEFT
            + (plant.column + rightCells + 1) * Layout.CELL_WIDTH;
        return inHorizontalRange(zombie, left, right, context);
    }

    /**
     * 判断僵尸躯干中心是否落在指定横向区间内
     *
     * 参数：zombie 是待检查僵尸；left 和 right 是区间端点；context 是战斗上下文
     * 返回：在区间内返回真
     */
    public static boolean inHorizontalRange(Zombie zombie, double left, double right,
            BattleContext context) {
        Rectangle zombieBody = zombie.collisionBox(context.assets(), context.currentTime());
        double zombieCenter = zombieBody.getCenterX();
        return zombieCenter >= left && zombieCenter <= right;
    }

    /**
     * 判断僵尸躯干矩形是否与指定横向区间重叠
     *
     * 参数：zombie 是待检查僵尸；left 和 right 是区间端点；context 是战斗上下文
     * 返回：相交返回真
     */
    public static boolean touchesHorizontalRange(Zombie zombie, double left, double right,
            BattleContext context) {
        Rectangle zombieBody = zombie.collisionBox(context.assets(), context.currentTime());
        if (zombieBody.getMaxX() < left) {
            return false;
        }
        return zombieBody.getMinX() <= right;
    }

    /**
     * 对爆炸范围内的敌方僵尸执行一次性爆炸伤害
     *
     * 参数：plant 是爆炸植物；trigger 是直接触发爆炸的僵尸；
     *       rowRange 是上下波及行数；xRange 是横向最大距离；context 是战斗上下文
     */
    public static void blastArea(Plant plant, Zombie trigger, int rowRange, int xRange,
            BattleContext context) {
        Assets assets = context.assets();
        long time = context.currentTime();
        Rectangle plantBody = plant.bounds(assets, time);
        for (Zombie zombie : context.zombies()) {
            if (!zombie.alive || zombie.dying || zombie.hypno || zombie.airborne) {
                continue;
            }
            if (Math.abs(zombie.row - plant.row) > rowRange) {
                continue;
            }
            Rectangle zombieBody = zombie.collisionBox(assets, time);
            double distance = Math.abs(zombieBody.getCenterX() - plantBody.getCenterX());
            if (zombie != trigger && distance > xRange) {
                continue;
            }
            ZombieEffects.hitInstant(zombie, assets, context.state(), time, true);
        }
    }
}
