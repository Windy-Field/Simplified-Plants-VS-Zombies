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
     * 参数 assetsDirectory 是素材目录路径，editorMode 表示是否打开编辑器模式
     */
    public void open(String assetsDirectory, boolean editorMode) {
        SwingUtilities.invokeLater(new OpenBrowserWindow(this, assetsDirectory));
    }

    /** 在 Swing 事件线程中创建浏览器游戏窗口 */
    private static class OpenBrowserWindow implements Runnable {
        private final BrowserGame owner;
        private final String assetsDirectory;

        /** 参数 owner 是浏览器适配器实例，assetsDirectory 是素材目录 */
        OpenBrowserWindow(BrowserGame owner, String assetsDirectory) {
            this.owner = owner;
            this.assetsDirectory = assetsDirectory;
        }

        /** 创建游戏窗口并启动主循环 */
        public void run() {
            try {
                Path assetsPath = Path.of(assetsDirectory);
                Assets assets = new Assets(assetsPath);

                // 关键：runTimer 必须为 true，否则游戏定时器不会启动，僵尸就不会动
                owner.game = new Game(assets, 0, true, false);

                JFrame window = new JFrame("植物大战僵尸");
                window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                window.setContentPane(owner.game);
                window.pack();
                window.setLocationRelativeTo(null);
                window.setVisible(true);
            } catch (Exception exception) {
                exception.printStackTrace();
                throw new RuntimeException("游戏启动失败: " + exception.getMessage());
            }
        }
    }
}
