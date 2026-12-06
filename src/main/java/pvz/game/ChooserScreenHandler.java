package pvz.game;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import pvz.audio.SoundEffect;
import pvz.plant.Card;
import pvz.plant.PlantCatalog;
import pvz.world.Assets;
import pvz.world.Layout;

/**
 * 选卡界面状态处理器
 *
 * 管理必选植物自动飞入卡槽、卡片飞进飞出动画、选卡/取消点击和背包收回过渡
 */
public class ChooserScreenHandler implements GameScreenHandler {
    /** 选卡候选区每行摆放的植物卡片列数 */
    private static final int CHOOSER_COLUMNS = 8;

    /** 返回选卡画面编号 */
    public int screenId() {
        return GameScreen.CHOOSE;
    }

    /**
     * 推进选卡界面的飞行卡片和背包收起动画
     *
     * 参数：session 是游戏会话协调器；realElapsed 是真实经过毫秒数
     */
    public void tick(GameSession session, long realElapsed) {
        GameState state = session.state();
        state.time = state.time + realElapsed;
        updateFlyingCards(state);
        if (state.introChooserExiting
                && state.time - state.chooserExitStart >= Layout.CHOOSER_EXIT_TIME) {
            session.beginIntroReturn();
        }
    }

    /**
     * 处理选卡界面的点击：点击开始按钮、取消卡槽中的卡或选择候选卡
     *
     * 参数：session 是游戏会话协调器；x 和 y 是点击坐标；clickCount 是连击次数
     */
    public void onLeftClick(GameSession session, int x, int y, int clickCount) {
        GameState state = session.state();
        Assets assets = session.assets();
        boolean testMode = session.isTestMode();

        if (state.introChooserExiting) {
            return;
        }
        if (state.introChooser && state.time - state.screenStart < Layout.CHOOSER_RISE_TIME) {
            return;
        }
        if (state.selected.size() == state.maxCards && state.flyingCards.isEmpty()) {
            BufferedImage button = assets.image("StartButton");
            Rectangle start = new Rectangle(Layout.START_BUTTON_LEFT, Layout.START_BUTTON_TOP,
                button.getWidth(), button.getHeight());
            if (start.contains(x, y)) {
                state.audio.playEffect(SoundEffect.GRAVE_BUTTON);
                if (state.introChooser) {
                    state.introChooserExiting = true;
                    state.chooserExitStart = state.time;
                } else {
                    session.startPlay();
                }
                return;
            }
        }

        if (tryCancelSelectedCard(state, assets, testMode, x, y)) {
            return;
        }
        if (state.nextBarSlot() >= state.maxCards) {
            return;
        }
        trySelectCandidateCard(state, assets, testMode, x, y);
    }

    /** 选卡界面右键无特殊行为 */
    public void onRightClick(GameSession session) {
    }

    /** 选卡界面按键由全局快捷键处理 */
    public boolean onKeyPressed(GameSession session, int keyCode) {
        return false;
    }

    /**
     * 绘制选卡界面
     *
     * 参数：session 是游戏会话协调器；painter 是画笔；developerMode 表示是否调试模式
     */
    public void render(GameSession session, Graphics2D painter, boolean developerMode) {
        GameState state = session.state();
        session.renderer().draw(painter, state.screen, state.time, state, developerMode);
    }

    /**
     * 播放选卡阶段背景音乐
     *
     * 参数：session 是游戏会话协调器
     */
    public void syncMusic(GameSession session) {
        session.state().audio.playMusic(SoundEffect.BGM_CHOOSE);
    }

    /**
     * 开局进入选卡时自动将关卡必选植物放入或飞入卡槽
     *
     * 参数：state 是当前游戏状态；testMode 表示是否跳过飞行动画
     */
    public void launchRequiredCards(GameState state, boolean testMode) {
        int limit = Math.min(state.requiredPlants.size(), state.maxCards);
        for (int position = 0; position < limit; position = position + 1) {
            int plantIndex = state.requiredPlants.get(position).intValue();
            if (plantIndex >= PlantCatalog.CHOOSER_COUNT) {
                continue;
            }
            if (testMode) {
                state.selected.add(Integer.valueOf(plantIndex));
                continue;
            }
            Card card = chooserCard(plantIndex);
            int targetLeft = Layout.cardSlotLeft(position);
            card.startFly(targetLeft, Layout.CARD_BAR_TOP, state.time, true);
            state.flyingCards.add(card);
        }
    }

    /**
     * 推进飞行中的卡片，落地后更新已选列表并清理完成飞行的动画对象
     *
     * 参数：state 是当前游戏状态
     */
    public void updateFlyingCards(GameState state) {
        for (int position = 0; position < state.flyingCards.size(); position = position + 1) {
            Card card = state.flyingCards.get(position);
            boolean wasFlying = card.flying;
            card.updateFly(state.time);

            if (!wasFlying || card.flying) {
                continue;
            }
            if (card.flyingToBar) {
                Integer plantId = Integer.valueOf(card.index);
                if (state.selected.size() < state.maxCards && !state.selected.contains(plantId)) {
                    state.selected.add(plantId);
                }
            } else {
                state.selected.remove(Integer.valueOf(card.index));
            }
        }
        for (int position = state.flyingCards.size() - 1; position >= 0; position = position - 1) {
            Card card = state.flyingCards.get(position);
            if (!card.flying) {
                state.flyingCards.remove(position);
            }
        }
    }

    /**
     * 尝试点击已选中卡槽上的卡片将其退回候选区
     *
     * 参数：state 是游戏状态；assets 提供卡片尺寸；testMode 表示是否测试模式；x 和 y 是点击坐标
     * 返回：点中某张卡槽卡片并完成处理时返回真
     */
    private static boolean tryCancelSelectedCard(GameState state, Assets assets,
            boolean testMode, int x, int y) {
        for (int position = 0; position < state.selected.size(); position = position + 1) {
            int plantIndex = state.selected.get(position).intValue();
            int left = Layout.cardSlotLeft(position);
            Card card = new Card(plantIndex, left, Layout.CARD_BAR_TOP);
            if (card.bounds(assets, Layout.CARD_SCALE).contains(x, y)) {
                if (state.requiredPlants.contains(Integer.valueOf(plantIndex))) {
                    state.audio.playEffect(SoundEffect.BLEEP);
                    return true;
                }
                if (!testMode && state.isFlying(plantIndex)) {
                    return true;
                }
                state.audio.playEffect(SoundEffect.SEED_LIFT);
                if (testMode) {
                    state.selected.remove(position);
                    return true;
                }
                int column = plantIndex % CHOOSER_COLUMNS;
                int row = plantIndex / CHOOSER_COLUMNS;
                int targetLeft = Layout.CHOOSER_LEFT + column * Layout.CHOOSER_COLUMN_SPACING;
                int targetTop = Layout.CHOOSER_TOP + row * Layout.CHOOSER_ROW_SPACING;
                card.startFly(targetLeft, targetTop, state.time, false);
                state.flyingCards.add(card);
                return true;
            }
        }
        return false;
    }

    /**
     * 尝试点击候选区里的可用植物卡片并加入或飞入卡槽
     *
     * 参数：state 是游戏状态；assets 提供卡片尺寸；testMode 表示是否测试模式；x 和 y 是点击坐标
     */
    private static void trySelectCandidateCard(GameState state, Assets assets,
            boolean testMode, int x, int y) {
        for (int index = 0; index < PlantCatalog.CHOOSER_COUNT; index = index + 1) {
            if (state.bannedPlants.contains(Integer.valueOf(index))) {
                continue;
            }
            Card card = chooserCard(index);
            boolean alreadyChosen = state.selected.contains(Integer.valueOf(index));
            if (card.bounds(assets, Layout.CHOOSER_CARD_SCALE).contains(x, y) && !alreadyChosen) {
                if (!testMode && state.isFlying(index)) {
                    return;
                }
                state.audio.playEffect(SoundEffect.SEED_LIFT);
                if (testMode) {
                    state.selected.add(Integer.valueOf(index));
                    return;
                }
                int targetLeft = Layout.cardSlotLeft(state.nextBarSlot());
                card.startFly(targetLeft, Layout.CARD_BAR_TOP, state.time, true);
                state.flyingCards.add(card);
                return;
            }
        }
    }

    /**
     * 按植物编号生成摆放在候选区网格对应位置的卡片对象
     *
     * 参数：plantIndex 是植物编号
     * 返回：位于候选区网格中的卡片实例
     */
    private static Card chooserCard(int plantIndex) {
        int column = plantIndex % CHOOSER_COLUMNS;
        int row = plantIndex / CHOOSER_COLUMNS;
        int left = Layout.CHOOSER_LEFT + column * Layout.CHOOSER_COLUMN_SPACING;
        int top = Layout.CHOOSER_TOP + row * Layout.CHOOSER_ROW_SPACING;
        return new Card(plantIndex, left, top);
    }
}
