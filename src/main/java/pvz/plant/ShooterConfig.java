package pvz.plant;

/**
 * 射手植物的固定配置参数
 *
 * 将子弹类型、枪口高度偏移、射击间隔、射程、连发数量、三线和音效封装成配置对象
 */
public class ShooterConfig {
    /** 射出的子弹素材名 */
    public final String bulletName;

    /** 嘴中心相对身体可见范围上沿的偏移像素 */
    public final int muzzleOffset;

    /** 两次射击之间的最小毫秒间隔 */
    public final long shootInterval;

    /** 最大前方索敌像素距离；0 或负数表示整行全图索敌 */
    public final int maxRange;

    /** 单行每次发射的子弹数量 */
    public final int bulletCount;

    /** 是否同时向本行及上下相邻行发射三线子弹 */
    public final boolean tripleLane;

    /** 是否播放蘑菇类吐孢子音效 */
    public final boolean usePuffSound;

    /**
     * 创建射手配置参数
     *
     * 参数：bulletName 是子弹名；muzzleOffset 是枪口纵向偏移；shootInterval 是射击间隔；
     *       maxRange 是最大射程（0 表示无限）；bulletCount 是每次发射颗数；
     *       tripleLane 表示是否三线射击；usePuffSound 表示是否播放吐孢子音效
     */
    public ShooterConfig(String bulletName, int muzzleOffset, long shootInterval,
            int maxRange, int bulletCount, boolean tripleLane, boolean usePuffSound) {
        this.bulletName = bulletName;
        this.muzzleOffset = muzzleOffset;
        this.shootInterval = shootInterval;
        this.maxRange = maxRange;
        this.bulletCount = bulletCount;
        this.tripleLane = tripleLane;
        this.usePuffSound = usePuffSound;
    }
}
