package pvz.world;

/**
 * 一种子弹的固定资料
 *
 * 将伤害、是否冰冻减速、命中爆炸动画名与转换音效集中管理，避免在各处写死品种判断
 */
public class BulletDefinition {
    /** 子弹内部名称，同时也是飞行动画名 */
    public final String name;

    /** 直接伤害值 */
    public final int damage;

    /** 命中时是否附加寒冰减速效果 */
    public final boolean ice;

    /** 命中僵尸后播放的爆炸动画名 */
    public final String explodeAnimation;

    /** 经过火炬等物体转换成这种子弹时播放的音效名 */
    public final String transformSound;

    /**
     * 创建一种子弹的固定资料
     *
     * 参数：name 是子弹内部名；damage 是直接伤害；ice 表示是否减速；
     *       explodeAnimation 是爆炸动画名；transformSound 是转换音效名
     */
    public BulletDefinition(String name, int damage, boolean ice,
            String explodeAnimation, String transformSound) {
        this.name = name;
        this.damage = damage;
        this.ice = ice;
        this.explodeAnimation = explodeAnimation;
        this.transformSound = transformSound;
    }
}
