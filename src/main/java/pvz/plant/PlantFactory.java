package pvz.plant;

import pvz.world.Assets;

/**
 * 植物工厂类
 *
 * 集中负责创建植物对象并装配对应的行为策略，向调用方隐藏植物初始化细节
 */
public final class PlantFactory {
    /** 工厂类只提供静态创建方法，禁止实例化 */
    private PlantFactory() {
    }

    /**
     * 在指定格子创建一个植物实例并完成放置初始化
     *
     * 参数：kind 是植物内部名；center 和 bottom 是格子底边中心；
     *       row 和 column 是所在行列；assets 提供素材；time 是种植时刻；day 表示是否为白天
     * 返回：已初始化完成的植物对象
     */
    public static Plant create(String kind, int center, int bottom, int row, int column,
            Assets assets, long time, boolean day) {
        return new Plant(kind, center, bottom, row, column, assets, time, day);
    }

    /**
     * 使用指定的自定义行为策略创建植物实例
     *
     * 参数：kind 是植物内部名；center 和 bottom 是格子底边中心；
     *       row 和 column 是所在行列；assets 提供素材；time 是种植时刻；
     *       day 表示是否为白天；behavior 是外部注入的行为策略
     * 返回：已初始化完成的植物对象
     */
    public static Plant createWithBehavior(String kind, int center, int bottom, int row,
            int column, Assets assets, long time, boolean day, PlantBehavior behavior) {
        return new Plant(kind, center, bottom, row, column, assets, time, day, behavior);
    }
}
