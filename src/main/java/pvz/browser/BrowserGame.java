package pvz.browser;

import java.nio.file.Path;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import pvz.game.Game;
import pvz.world.Assets;

/**
 * 浏览器环境适配器，通过 CheerpJ 在网页中运行游戏
 *
 * 这个类替代 Main 的 JFrame 创建逻辑，让 CheerpJ 直接管理窗口
 */
public class BrowserGame {
    private Game game;

    /**
     * 打开游戏或编辑器窗口
     *
     * @param assetsDirectory 素材目录路径
     * @param editorMode 是否打开编辑器模式
     */
    public void open(String assetsDirectory, boolean editorMode) {
        SwingUtilities.invokeLater(() -> {
            try {
                Path assetsPath = Path.of(assetsDirectory);
                Assets assets = new Assets(assetsPath);

                // 关键：runTimer 必须为 true，否则游戏定时器不会启动，僵尸就不会动
                game = new Game(assets, 0, true, false);

                JFrame window = new JFrame("植物大战僵尸");
                window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                window.setContentPane(game);
                window.pack();
                window.setLocationRelativeTo(null);
                window.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
                throw new RuntimeException("游戏启动失败: " + e.getMessage());
            }
        });
    }
}
