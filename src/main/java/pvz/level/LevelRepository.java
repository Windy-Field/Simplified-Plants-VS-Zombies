package pvz.level;

import java.util.List;

/**
 * 关卡数据仓储接口
 *
 * 隔离关卡数据来源，让选关界面和游戏主控不直接依赖具体文件加载实现
 */
public interface LevelRepository {
    /**
     * 返回所有可用关卡编号并按升序排列
     *
     * 返回：关卡编号列表
     */
    List<Integer> levelNumbers();

    /**
     * 读取指定编号的关卡配置
     *
     * 参数：levelNumber 是关卡编号，从 0 开始
     * 返回：读取完成的关卡数据对象
     */
    Level load(int levelNumber);
}
