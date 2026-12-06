package pvz.world;

/**
 * 场上所有需要回收的可存活实体公共接口
 *
 * 让植物、僵尸、子弹、阳光与小推车以统一契约被回收，无需针对特定子类特判
 */
public interface GameEntity {
    /**
     * 返回这个实体是否仍然存活在场上
     *
     * 返回：存活返回真，等待清理返回假
     */
    boolean isAlive();
}
