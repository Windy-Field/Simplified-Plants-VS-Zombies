package pvz.plant;

import java.util.HashMap;
import java.util.Map;
import pvz.world.Layout;

/**
 * 植物行为策略注册表
 *
 * 将植物内部名映射到对应的无状态 PlantBehavior 策略对象，支持通过注册新策略扩展植物而无需改动调度逻辑
 */
public final class PlantBehaviorRegistry {
    /** 小喷菇最大射程（像素） */
    private static final int PUFF_SHROOM_MAX_RANGE = 320;

    /** 默认的空操作策略 */
    private static final PlantBehavior NO_OP_BEHAVIOR = new NoOpPlantBehavior();

    /** 植物内部名到行为策略的映射表 */
    private static final Map<String, PlantBehavior> REGISTRY =
        new HashMap<String, PlantBehavior>();

    static {
        PlantBehavior sunProducer = new SunProducerBehavior();
        PlantBehavior sunShroom = new SunShroomBehavior("SunShroomBig", Layout.SUN_SHROOM_GROW_TIME);
        PlantBehavior wallNut = new WallNutBehavior();

        register("Peashooter", new ShooterBehavior(new ShooterConfig(
            "PeaNormal", Layout.PEA_SHOOTER_MUZZLE_OFFSET, Layout.SHOOT_INTERVAL,
            0, 1, false, false)));
        register("SnowPea", new ShooterBehavior(new ShooterConfig(
            "PeaIce", Layout.SNOW_PEA_MUZZLE_OFFSET, Layout.SHOOT_INTERVAL,
            0, 1, false, false)));
        register("RepeaterPea", new ShooterBehavior(new ShooterConfig(
            "PeaNormal", Layout.REPEATER_MUZZLE_OFFSET, Layout.SHOOT_INTERVAL,
            0, 2, false, false)));
        register("Threepeater", new ShooterBehavior(new ShooterConfig(
            "PeaNormal", Layout.THREEPEATER_MUZZLE_OFFSET, Layout.SHOOT_INTERVAL,
            0, 1, true, false)));
        register("PuffShroom", new ShooterBehavior(new ShooterConfig(
            "BulletMushRoom", Layout.PUFF_SHROOM_MUZZLE_OFFSET, Layout.SHROOM_SHOOT_INTERVAL,
            PUFF_SHROOM_MAX_RANGE, 1, false, true)));
        register("ScaredyShroom", new ScaredyShroomBehavior(new ShooterConfig(
            "BulletMushRoom", Layout.SCAREDY_SHROOM_MUZZLE_OFFSET, Layout.SHOOT_INTERVAL,
            0, 1, false, true)));

        register("SunFlower", sunProducer);
        register("TwinSunflower", sunProducer);
        register("SunShroom", sunShroom);

        register("WallNut", wallNut);
        register("Torchwood", NO_OP_BEHAVIOR);
        register("HypnoShroom", NO_OP_BEHAVIOR);

        register("CherryBomb", new CherryBombBehavior());
        register("Jalapeno", new JalapenoBehavior());
        register("IceShroom", new IceShroomBehavior());

        register("PotatoMine", new PotatoMineBehavior());
        register("Squash", new SquashBehavior());
        register("Chomper", new ChomperBehavior());
        register("Spikeweed", new SpikeweedBehavior());
        register("WallNutBowling", new BowlingNutBehavior());
        register("RedWallNutBowling", new RedBowlingNutBehavior());
    }

    /** 只提供静态注册和查找方法，禁止实例化 */
    private PlantBehaviorRegistry() {
    }

    /**
     * 为指定植物名绑定行为策略
     *
     * 参数：plantName 是植物内部名；behavior 是要绑定的行为策略
     */
    public static void register(String plantName, PlantBehavior behavior) {
        REGISTRY.put(plantName, behavior);
    }

    /**
     * 注销自定义植物行为策略
     *
     * 参数：plantName 是植物内部名
     */
    public static void unregister(String plantName) {
        REGISTRY.remove(plantName);
    }

    /**
     * 按植物名查找对应的行为策略；未登记时返回空操作策略
     *
     * 参数：plantName 是植物内部名
     * 返回：对应的植物行为策略
     */
    public static PlantBehavior behaviorFor(String plantName) {
        PlantBehavior behavior = REGISTRY.get(plantName);
        if (behavior != null) {
            return behavior;
        }
        return NO_OP_BEHAVIOR;
    }
}
