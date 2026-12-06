package pvz.zombie;

import pvz.game.BattleContext;
import pvz.plant.Plant;
import pvz.world.Assets;

/**
 * 僵尸行为策略接口
 *
 * 将不同品种僵尸的动画映射、受伤流程、特殊动作、攻击与死亡效果拆分为可替换策略
 */
public interface ZombieBehavior {
    /**
     * 判断这只僵尸是否使用普通掉装备、掉臂和掉头流程
     *
     * 返回：使用标准受伤状态返回真，特殊品种返回假
     */
    boolean usesStandardDamageStates();

    /**
     * 判断这只僵尸生成时是否需要按实际可见脚底对齐地面
     *
     * 返回：巨人等高大留白素材返回真，其余返回假
     */
    boolean alignFeetOnSpawn();

    /**
     * 根据当前战斗状态挑选该播放的动画名
     *
     * 参数：zombie 是当前僵尸；fighting 表示是否正在攻击
     * 返回：对应的动画名
     */
    String stateAnimation(Zombie zombie, boolean fighting);

    /**
     * 返回用于计算碰撞躯干范围的行走动画名
     *
     * 参数：zombie 是当前僵尸
     * 返回：用于稳定碰撞盒的动画名
     */
    String collisionAnimation(Zombie zombie);

    /**
     * 根据死亡方式选出应该播放的死亡动画名
     *
     * 参数：zombie 是当前僵尸；assets 提供素材检查；explosion 表示是否被炸死
     * 返回：死亡动画名
     */
    String deathAnimation(Zombie zombie, Assets assets, boolean explosion);

    /**
     * 更新僵尸在普通行走与冻结判断之前执行的特殊动作（例如小鬼飞行、巨人投掷）
     *
     * 参数：zombie 是当前僵尸；context 是战斗上下文
     * 返回：如果特殊动作占用了本帧（不再继续普通走路与攻击）则返回真
     */
    boolean updateSpecialAction(Zombie zombie, BattleContext context);

    /**
     * 在常规索敌和啃咬之前执行的触碰触发逻辑（例如小丑靠近植物开盒）
     *
     * 参数：zombie 是当前僵尸；context 是战斗上下文
     * 返回：如果本帧已被触发逻辑接管则返回真
     */
    boolean handlePreActionTrigger(Zombie zombie, BattleContext context);

    /**
     * 对已锁定的植物或敌方僵尸执行攻击动作
     *
     * 参数：zombie 是攻击者；prey 是植物目标；opponent 是僵尸目标；context 是战斗上下文
     */
    void performAttack(Zombie zombie, Plant prey, Zombie opponent, BattleContext context);

    /**
     * 受到樱桃炸弹、辣椒、土豆雷等一次性高爆或重压伤害时的处理
     *
     * 参数：zombie 是受击僵尸；context 是战斗上下文；explosion 表示是否播放灰烬死亡图
     */
    void onInstantHit(Zombie zombie, BattleContext context, boolean explosion);

    /**
     * 触发僵尸进入死亡流程（包括普通掉头过渡、直接倒地或特殊开盒演出）
     *
     * 参数：zombie 是死亡僵尸；context 是战斗上下文；explosion 表示是否爆炸死亡
     */
    void startDeath(Zombie zombie, BattleContext context, boolean explosion);

    /**
     * 死亡动画播放结束时的收尾结算（例如小丑自爆）
     *
     * 参数：zombie 是死亡动画播完的僵尸；context 是战斗上下文
     */
    void onDeathAnimationFinished(Zombie zombie, BattleContext context);
}
