package pvz.zombie;

import java.util.HashMap;
import java.util.Map;

/**
 * 僵尸行为策略注册表
 *
 * 将僵尸内部名映射到对应的无状态 ZombieBehavior 策略对象，支持通过注册表扩展新品种
 */
public final class ZombieBehaviorRegistry {
    /** 普通及装备型僵尸共用的默认行为策略 */
    private static final ZombieBehavior STANDARD_BEHAVIOR = new StandardZombieBehavior();

    /** 僵尸内部名到行为策略的映射表 */
    private static final Map<String, ZombieBehavior> REGISTRY =
        new HashMap<String, ZombieBehavior>();

    static {
        register("JokerZombie", new JokerZombieBehavior());
        register("Gargantuar", new GargantuarBehavior());
        register("Imp", new ImpZombieBehavior());
    }

    /** 只提供静态注册和查找方法，禁止实例化 */
    private ZombieBehaviorRegistry() {
    }

    /**
     * 为指定僵尸名注册专用行为策略
     *
     * 参数：zombieName 是僵尸内部名；behavior 是行为策略
     */
    public static void register(String zombieName, ZombieBehavior behavior) {
        REGISTRY.put(zombieName, behavior);
    }

    /**
     * 注销自定义僵尸行为策略
     *
     * 参数：zombieName 是僵尸内部名
     */
    public static void unregister(String zombieName) {
        REGISTRY.remove(zombieName);
    }

    /**
     * 按僵尸名查找对应的行为策略；未单独登记时回退为标准僵尸策略
     *
     * 参数：zombieName 是僵尸内部名
     * 返回：对应的僵尸行为策略
     */
    public static ZombieBehavior behaviorFor(String zombieName) {
        ZombieBehavior behavior = REGISTRY.get(zombieName);
        if (behavior != null) {
            return behavior;
        }
        return STANDARD_BEHAVIOR;
    }
}
