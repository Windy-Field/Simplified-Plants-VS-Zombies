package pvz.game;

import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import pvz.audio.SoundEffect;
import pvz.world.Assets;
import pvz.world.Layout;
import pvz.zombie.Zombie;
import pvz.zombie.ZombieFactory;
import pvz.zombie.ZombieSpawn;

/**
 * 开局演出画面状态处理器
 *
 * 负责生成右侧展示僵尸、推进第一段镜头推远扫视和第二段镜头回移倒计时
 */
public class IntroScreenHandler implements GameScreenHandler {
    /** 返回开局演出画面编号 */
    public int screenId() {
        return GameScreen.INTRO;
    }

    /**
     * 推进开局演出时钟和两段镜头动画
     *
     * 参数：session 是游戏会话协调器；realElapsed 是真实经过毫秒数
     */
    public void tick(GameSession session, long realElapsed) {
        GameState state = session.state();
        state.time = state.time + realElapsed;
        if (state.introReturning) {
            updateIntroReturn(session);
            return;
        }
        updateIntroOpening(session);
    }

    /** 演出期间屏蔽左键操作 */
    public void onLeftClick(GameSession session, int x, int y, int clickCount) {
    }

    /** 演出期间右键无特殊行为 */
    public void onRightClick(GameSession session) {
    }

    /** 演出期间只响应全局返回选关快捷键 */
    public boolean onKeyPressed(GameSession session, int keyCode) {
        return false;
    }

    /**
     * 绘制开局演出画面
     *
     * 参数：session 是游戏会话协调器；painter 是画笔；developerMode 表示是否调试模式
     */
    public void render(GameSession session, Graphics2D painter, boolean developerMode) {
        GameState state = session.state();
        session.renderer().draw(painter, state.screen, state.time, state, developerMode);
    }

    /**
     * 同步开局演出音乐并在倒计时开始瞬间切为提示音
     *
     * 参数：session 是游戏会话协调器
     */
    public void syncMusic(GameSession session) {
        GameState state = session.state();
        if (!state.introReturning) {
            state.audio.playMusic(SoundEffect.BGM_CHOOSE);
            return;
        }
        long elapsed = state.time - state.introReturnStart;
        long countdownDelay = Layout.introCountdownDelay(state.barType);
        if (elapsed >= countdownDelay && !state.introCountdownPlayed) {
            state.introCountdownPlayed = true;
            state.audio.stopMusic();
            state.audio.playEffect(SoundEffect.READY_SET_PLANT);
        }
    }

    /**
     * 把本关出场表中的僵尸品种各生成一只摆放在草坪右侧供玩家预览
     *
     * 参数：assets 提供图片素材；state 是当前游戏状态
     */
    public void buildIntroZombies(Assets assets, GameState state) {
        state.introZombies.clear();

        List<String> kinds = new ArrayList<String>();
        for (ZombieSpawn spawn : state.schedule) {
            if (!kinds.contains(spawn.name)) {
                kinds.add(spawn.name);
            }
        }

        for (int index = 0; index < kinds.size(); index = index + 1) {
            int row = index % Layout.ROW_COUNT;
            int bank = index / Layout.ROW_COUNT;
            int x = Layout.INTRO_ZOMBIE_X + bank * Layout.INTRO_ZOMBIE_BANK_SPACING;
            int bottom = Layout.ZOMBIE_FOOT_BASE + row * Layout.CELL_HEIGHT;

            Zombie zombie = ZombieFactory.createIntroPreview(
                kinds.get(index), row, x, bottom, assets, state.time);
            state.introZombies.add(zombie);
        }
    }

    /**
     * 推进第一段开局演出：镜头向右推进展示僵尸后进入选卡或直接开始回移
     *
     * 参数：session 是游戏会话协调器
     */
    private void updateIntroOpening(GameSession session) {
        GameState state = session.state();
        long elapsed = state.time - state.introStart;

        if (elapsed < Layout.INTRO_PAN_OUT_TIME) {
            double progress = (double) elapsed / Layout.INTRO_PAN_OUT_TIME;
            state.cameraOffset = interpolateCamera(progress);
            return;
        }
        if (elapsed < Layout.INTRO_CHOOSE_PHASE_TIME) {
            state.cameraOffset = Layout.CAMERA_RIGHT_OFFSET;
            return;
        }

        state.cameraOffset = Layout.CAMERA_RIGHT_OFFSET;
        if (state.barType == Layout.BAR_NORMAL) {
            state.introChooser = true;
            state.screenStart = state.time;
            state.screen = GameScreen.CHOOSE;
            session.launchRequiredCards();
            return;
        }
        session.beginIntroReturn();
    }

    /**
     * 推进第二段开局演出：镜头移回草坪并在倒计时结束后进入战斗
     *
     * 参数：session 是游戏会话协调器
     */
    public void updateIntroReturn(GameSession session) {
        GameState state = session.state();
        state.introChooser = false;
        state.introChooserExiting = false;

        long elapsed = state.time - state.introReturnStart;

        long duration = Layout.introCountdownDelay(state.barType) + Layout.INTRO_COUNTDOWN_TIME;
        if (elapsed >= duration) {
            session.startPlay();
            return;
        }
        if (elapsed < Layout.INTRO_PAN_BACK_TIME) {
            double progress = 1.0 - (double) elapsed / Layout.INTRO_PAN_BACK_TIME;
            state.cameraOffset = interpolateCamera(progress);
            return;
        }
        state.cameraOffset = Layout.CAMERA_LEFT_OFFSET;
    }

    /**
     * 按进度计算相机截取背景图的横坐标
     *
     * 参数：progress 是 0 到 1 之间的进度值
     * 返回：对应相机横向偏移量
     */
    private static int interpolateCamera(double progress) {
        int span = Layout.CAMERA_RIGHT_OFFSET - Layout.CAMERA_LEFT_OFFSET;
        return Layout.CAMERA_LEFT_OFFSET + (int) (span * progress);
    }
}
