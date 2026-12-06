package pvz.game;

import java.util.List;
import pvz.audio.SoundPlayer;
import pvz.plant.Plant;
import pvz.world.Assets;
import pvz.world.Bullet;
import pvz.world.Layout;
import pvz.world.Sprite;
import pvz.world.Sun;
import pvz.zombie.Zombie;

/**
 * 基于 GameState 和 BattleEventBus 的标准战斗上下文实现
 *
 * 将植物与僵尸的通用场地操作集中在这里，保证移除植物释放格子与越界事件发布走同一条路径
 */
public class GameBattleContext implements BattleContext {
    /** 图片与动画资源 */
    private final Assets assets;

    /** 当前一局的运行状态 */
    private final GameState state;

    /** 战斗事件总线，用于向外通知胜负等全局事件 */
    private final BattleEventBus eventBus;

    /**
     * 使用默认事件总线和观察者创建战斗上下文
     *
     * 参数：assets 是资源管理器；state 是游戏状态
     */
    public GameBattleContext(Assets assets, GameState state) {
        this(assets, state, createDefaultEventBus());
    }

    /**
     * 使用指定的事件总线创建战斗上下文
     *
     * 参数：assets 是资源管理器；state 是游戏状态；eventBus 是事件发布总线
     */
    public GameBattleContext(Assets assets, GameState state, BattleEventBus eventBus) {
        this.assets = assets;
        this.state = state;
        this.eventBus = eventBus;
    }

    /** 构建并挂载默认战斗事件观察者的总线 */
    private static BattleEventBus createDefaultEventBus() {
        BattleEventBus bus = new BattleEventBus();
        bus.attach(new GameBattleObserver());
        return bus;
    }

    /** 返回当前游戏时刻 */
    public long currentTime() {
        return state.time;
    }

    /** 返回资源管理器 */
    public Assets assets() {
        return assets;
    }

    /** 返回底层游戏状态 */
    public GameState state() {
        return state;
    }

    /** 返回短音效播放器 */
    public SoundPlayer soundPlayer() {
        return state.audio;
    }

    /** 返回场上植物列表 */
    public List<Plant> plants() {
        return state.plants;
    }

    /** 返回场上僵尸列表 */
    public List<Zombie> zombies() {
        return state.zombies;
    }

    /** 返回场上子弹列表 */
    public List<Bullet> bullets() {
        return state.bullets;
    }

    /** 返回场上阳光列表 */
    public List<Sun> suns() {
        return state.suns;
    }

    /** 返回场上特效列表 */
    public List<Sprite> effects() {
        return state.effects;
    }

    /** 返回场上僵尸头列表 */
    public List<Sprite> heads() {
        return state.heads;
    }

    /** 判断当前关卡是否为保龄球模式 */
    public boolean isBowlingMode() {
        return state.barType == Layout.BAR_BOWLING;
    }

    /**
     * 标记植物死亡，并在普通草坪模式下释放其占用的格子
     *
     * 参数：plant 是要移除的植物
     */
    public void removePlant(Plant plant) {
        if (plant == null) {
            return;
        }
        plant.health = 0;
        plant.alive = false;
        if (!isBowlingMode() && Layout.insideGrid(plant.row, plant.column)) {
            state.occupied[plant.row][plant.column] = false;
        }
    }

    /** 添加子弹到战斗场地 */
    public void addBullet(Bullet bullet) {
        state.bullets.add(bullet);
    }

    /** 添加阳光到战斗场地 */
    public void addSun(Sun sun) {
        state.suns.add(sun);
    }

    /** 添加僵尸到战斗场地 */
    public void addZombie(Zombie zombie) {
        state.zombies.add(zombie);
    }

    /** 添加短时特效到战斗场地 */
    public void addEffect(Sprite effect) {
        state.effects.add(effect);
    }

    /** 添加掉落僵尸头到战斗场地 */
    public void addHead(Sprite head) {
        state.heads.add(head);
    }

    /** 通知观察者有僵尸突破左边界 */
    public void notifyZombieBreached() {
        eventBus.notifyZombieBreached(state);
    }
}
