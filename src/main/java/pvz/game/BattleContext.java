package pvz.game;

import java.util.List;
import pvz.audio.SoundPlayer;
import pvz.plant.Plant;
import pvz.world.Assets;
import pvz.world.Bullet;
import pvz.world.Sprite;
import pvz.world.Sun;
import pvz.zombie.Zombie;

/**
 * 战斗上下文接口
 *
 * 为植物和僵尸策略提供统一的战斗服务入口，避免具体行为类直接耦合完整的 GameState 实现细节
 */
public interface BattleContext {
    /** 返回当前游戏逻辑时刻 */
    long currentTime();

    /** 返回图片和动画资源管理器 */
    Assets assets();

    /** 返回当前游戏状态对象，供需要协同的公共效果使用 */
    GameState state();

    /** 返回短音效播放器 */
    SoundPlayer soundPlayer();

    /** 返回场上植物列表 */
    List<Plant> plants();

    /** 返回场上僵尸列表 */
    List<Zombie> zombies();

    /** 返回场上子弹列表 */
    List<Bullet> bullets();

    /** 返回场上阳光列表 */
    List<Sun> suns();

    /** 返回场上特效列表 */
    List<Sprite> effects();

    /** 返回场上掉落僵尸头列表 */
    List<Sprite> heads();

    /** 返回当前是否处于保龄球模式 */
    boolean isBowlingMode();

    /**
     * 从场上移除一株植物并在非保龄球模式下释放其占用的草坪格子
     *
     * 参数：plant 是要移除的植物
     */
    void removePlant(Plant plant);

    /**
     * 在场上添加一颗子弹
     *
     * 参数：bullet 是新生成的子弹
     */
    void addBullet(Bullet bullet);

    /**
     * 在场上添加一颗阳光
     *
     * 参数：sun 是新生成的阳光
     */
    void addSun(Sun sun);

    /**
     * 在场上添加一只僵尸
     *
     * 参数：zombie 是新生成或投掷出的僵尸
     */
    void addZombie(Zombie zombie);

    /**
     * 在场上添加一个短时特效
     *
     * 参数：effect 是新生成的特效精灵
     */
    void addEffect(Sprite effect);

    /**
     * 在场上添加一个掉落僵尸头动画
     *
     * 参数：head 是掉落的僵尸头精灵
     */
    void addHead(Sprite head);

    /**
     * 发布僵尸突破左边界事件，通知观察者处理失败结算
     */
    void notifyZombieBreached();
}
