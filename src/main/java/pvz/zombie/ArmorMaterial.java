package pvz.zombie;

/**
 * 僵尸防具材质分类
 *
 * 用于按防具材质统一匹配受击音效，避免音效模块硬编码僵尸品种名字
 */
public enum ArmorMaterial {
    /** 没有额外防具的普通肉体 */
    NONE,

    /** 路障等塑料材质防具 */
    PLASTIC,

    /** 铁桶或橄榄球头盔等金属防具 */
    METAL
}
