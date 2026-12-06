package pvz.world;

import java.util.HashMap;
import java.util.Map;
import pvz.audio.SoundEffect;

/**
 * 子弹固定资料注册表
 *
 * 支持按子弹名字查询固定属性，并允许在不修改已有子弹类代码的前提下注册新子弹
 */
public final class BulletCatalog {
    /** 按子弹名保存所有已登记的子弹资料 */
    private static final Map<String, BulletDefinition> REGISTRY =
        new HashMap<String, BulletDefinition>();

    static {
        register(new BulletDefinition("PeaNormal", Layout.BULLET_DAMAGE, false,
            "PeaNormalExplode", SoundEffect.IGNITE));
        register(new BulletDefinition("PeaIce", Layout.BULLET_DAMAGE, true,
            "PeaNormalExplode", SoundEffect.IGNITE));
        register(new BulletDefinition("PeaFire", Layout.FIRE_PEA_DAMAGE, false,
            "PeaNormalExplode", SoundEffect.FIRE_PEA));
        register(new BulletDefinition("BulletMushRoom", Layout.BULLET_DAMAGE, true,
            "BulletMushRoomExplode", SoundEffect.IGNITE));
    }

    /** 只提供静态注册和查询方法，不允许实例化 */
    private BulletCatalog() {
    }

    /**
     * 登记一种子弹资料
     *
     * 参数：definition 是要登记的子弹资料
     */
    public static void register(BulletDefinition definition) {
        REGISTRY.put(definition.name, definition);
    }

    /**
     * 注销一种自定义子弹资料
     *
     * 参数：name 是子弹内部名
     */
    public static void unregister(String name) {
        REGISTRY.remove(name);
    }

    /**
     * 按名字查询子弹资料；未单独登记时返回默认普通豌豆属性
     *
     * 参数：kind 是子弹内部名
     * 返回：对应的子弹资料
     */
    public static BulletDefinition definitionOf(String kind) {
        BulletDefinition definition = REGISTRY.get(kind);
        if (definition != null) {
            return definition;
        }
        return new BulletDefinition(kind, Layout.BULLET_DAMAGE, false,
            "PeaNormalExplode", SoundEffect.IGNITE);
    }
}
