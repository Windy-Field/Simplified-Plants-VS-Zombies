package pvz.zombie;

import java.awt.Rectangle;
import pvz.game.BattleContext;
import pvz.world.Assets;
import pvz.world.Layout;

/**
 * 僵尸工厂类
 *
 * 集中封装普通出场僵尸、开场展示僵尸与巨人抛出的空中飞翔小鬼的创建和初始定位
 */
public final class ZombieFactory {
    /** 工厂类只提供静态创建方法，禁止实例化 */
    private ZombieFactory() {
    }

    /**
     * 按关卡出场配置创建一只僵尸并设置动画起始时刻
     *
     * 参数：kind 是僵尸内部名；row 是所在行；bottom 是脚底纵坐标；
     *       assets 提供图片资源；time 是出场时刻
     * 返回：创建并对齐好的僵尸实例
     */
    public static Zombie create(String kind, int row, int bottom, Assets assets, long time) {
        Zombie zombie = new Zombie(kind, row, bottom, assets);
        zombie.animationStart = time;
        return zombie;
    }

    /**
     * 使用自定义行为策略创建一只僵尸
     *
     * 参数：kind 是僵尸内部名；row 是所在行；bottom 是脚底纵坐标；
     *       assets 提供资源；time 是出场时刻；behavior 是外部注入的行为策略
     * 返回：创建好的僵尸实例
     */
    public static Zombie createWithBehavior(String kind, int row, int bottom,
            Assets assets, long time, ZombieBehavior behavior) {
        Zombie zombie = new Zombie(kind, row, bottom, assets, behavior);
        zombie.animationStart = time;
        return zombie;
    }

    /**
     * 创建开场镜头扫视用的静态展示僵尸
     *
     * 参数：kind 是僵尸内部名；row 是所在行；x 是左沿横坐标；
     *       bottom 是脚底纵坐标；assets 提供资源；time 是演出起始时刻
     * 返回：摆放到展示位置的僵尸实例
     */
    public static Zombie createIntroPreview(String kind, int row, int x, int bottom,
            Assets assets, long time) {
        Zombie zombie = new Zombie(kind, row, bottom, assets);
        zombie.x = x;
        zombie.animationStart = time;
        return zombie;
    }

    /**
     * 由半血巨人抛出一只沿同一行飞向前方三格的空中飞翔小鬼
     *
     * 参数：giant 是投掷小鬼的巨人；context 是战斗上下文
     * 返回：已经设置好起飞参数和阵营的小鬼僵尸
     */
    public static Zombie createThrownImp(Zombie giant, BattleContext context) {
        Assets assets = context.assets();
        long time = context.currentTime();
        Rectangle body = giant.collisionBox(assets, time);
        int bottom = Layout.rowBottom(giant.row);
        Zombie imp = new Zombie("Imp", giant.row, bottom, assets);
        imp.hypno = giant.hypno;
        Rectangle impBody = imp.bounds(assets, time);
        imp.x = imp.x + body.getCenterX() - impBody.getCenterX();
        imp.y = imp.y + bottom - impBody.getMaxY();
        imp.flightTargetY = imp.y;
        imp.flightStartY = imp.y - Layout.IMP_RELEASE_HEIGHT;
        imp.flightStartX = imp.x;
        double distance = -Layout.IMP_THROW_DISTANCE;
        if (giant.hypno) {
            distance = Layout.IMP_THROW_DISTANCE;
        }
        double targetCenter = body.getCenterX() + distance;
        targetCenter = Math.max(Layout.columnCenter(0), targetCenter);
        targetCenter = Math.min(Layout.columnCenter(Layout.COLUMN_COUNT - 1), targetCenter);
        imp.flightTargetX = imp.x + targetCenter - body.getCenterX();
        imp.y = imp.flightStartY;
        imp.airborne = true;
        imp.lastFlightUpdate = time;
        imp.animationStart = time;
        return imp;
    }
}
