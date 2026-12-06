package pvz.game;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import pvz.audio.SoundEffect;
import pvz.plant.Card;
import pvz.plant.Plant;
import pvz.plant.PlantCatalog;
import pvz.plant.PlantDefinition;
import pvz.plant.PlantFactory;
import pvz.world.Assets;
import pvz.world.Layout;
import pvz.world.Sun;

/**
 * 战斗界面状态处理器
 *
 * 负责推进倍速战斗逻辑、处理加速按钮、铲子、收集阳光、选卡和草坪种植操作
 */
public class PlayScreenHandler implements GameScreenHandler {
    /** 返回战斗画面编号 */
    public int screenId() {
        return GameScreen.PLAY;
    }

    /**
     * 按当前速度倍率推进一帧战斗时间
     *
     * 参数：session 是游戏会话协调器；realElapsed 是真实经过毫秒数
     */
    public void tick(GameSession session, long realElapsed) {
        GameState state = session.state();
        session.advancePlayBy(realElapsed * state.speedMultiplier);
    }

    /**
     * 处理战斗画面内的左键点击：加速按钮、铲子、收集阳光、选卡与种植
     *
     * 参数：session 是游戏会话协调器；x 和 y 是点击坐标；clickCount 是连击次数
     */
    public void onLeftClick(GameSession session, int x, int y, int clickCount) {
        GameState state = session.state();
        if (clickSpeedButton(state, x, y)) {
            return;
        }
        if (clickShovelSlot(state, x, y)) {
            return;
        }
        if (state.heldShovel) {
            boolean removedPlant = removePlantAt(session, x, y);
            if (removedPlant || isEmptyGridCell(state, x, y)) {
                state.heldShovel = false;
            }
            return;
        }
        if (state.heldCard == null) {
            if (collectSun(session.assets(), state, x, y)) {
                return;
            }
            selectCard(session.assets(), state, x, y);
            return;
        }
        plantHeldCard(session.assets(), state, x, y);
    }

    /**
     * 右键点击取消当前手里拿着的卡片或铲子
     *
     * 参数：session 是游戏会话协调器
     */
    public void onRightClick(GameSession session) {
        GameState state = session.state();
        boolean hadSelection = state.heldCard != null || state.heldShovel;
        state.heldCard = null;
        state.heldShovel = false;
        if (hadSelection) {
            state.audio.playEffect(SoundEffect.TAP);
        }
    }

    /** 战斗画面按键由全局快捷键处理 */
    public boolean onKeyPressed(GameSession session, int keyCode) {
        return false;
    }

    /**
     * 绘制战斗画面主体与可选开发者调试叠层
     *
     * 参数：session 是游戏会话协调器；painter 是画笔；developerMode 表示是否调试模式
     */
    public void render(GameSession session, Graphics2D painter, boolean developerMode) {
        GameState state = session.state();
        session.renderer().draw(painter, state.screen, state.time, state, developerMode);
    }

    /**
     * 根据卡槽模式和草坪背景同步战斗背景音乐
     *
     * 参数：session 是游戏会话协调器
     */
    public void syncMusic(GameSession session) {
        GameState state = session.state();
        String battleMusic = SoundEffect.battleMusicFor(state.barType, state.backgroundIndex);
        state.audio.playMusic(battleMusic);
    }

    /**
     * 处理铲子卡槽的点击
     *
     * 参数：state 是当前游戏状态；x 和 y 是点击坐标
     * 返回：点中铲子卡槽时返回真
     */
    private static boolean clickShovelSlot(GameState state, int x, int y) {
        if (state.barType != Layout.BAR_NORMAL) {
            return false;
        }
        if (!Layout.insideShovelSlot(x, y)) {
            return false;
        }
        state.heldCard = null;
        state.heldShovel = !state.heldShovel;
        if (state.heldShovel) {
            state.audio.playEffect(SoundEffect.SHOVEL);
        } else {
            state.audio.playEffect(SoundEffect.TAP);
        }
        return true;
    }

    /**
     * 判断鼠标是否点中了没有植物的草坪格子
     *
     * 参数：state 是当前游戏状态；x 和 y 是鼠标坐标
     * 返回：点中空格子时返回真
     */
    private static boolean isEmptyGridCell(GameState state, int x, int y) {
        int column = Layout.columnAt(x);
        int row = Layout.rowAt(y);
        if (x < Layout.GRID_LEFT || y < Layout.LAWN_TOP) {
            return false;
        }
        if (!Layout.insideGrid(row, column)) {
            return false;
        }
        return !state.occupied[row][column];
    }

    /**
     * 判断有没有点中右上角的加速按钮并切换游戏速度倍率
     *
     * 参数：state 是当前游戏状态；x 和 y 是鼠标坐标
     * 返回：点中按钮返回真
     */
    private static boolean clickSpeedButton(GameState state, int x, int y) {
        Rectangle button = new Rectangle(Layout.SPEED_BUTTON_LEFT, Layout.SPEED_BUTTON_TOP,
            Layout.SPEED_BUTTON_WIDTH, Layout.SPEED_BUTTON_HEIGHT);
        if (!button.contains(x, y)) {
            return false;
        }
        state.speedMultiplier = nextSpeedMultiplier(state.speedMultiplier);
        state.audio.playEffect(SoundEffect.BUTTON_CLICK);
        return true;
    }

    /**
     * 从配置数组里找出当前倍率的下一个倍率值
     *
     * 参数：current 是当前倍率
     * 返回：下一个倍率
     */
    private static int nextSpeedMultiplier(int current) {
        for (int index = 0; index < Layout.SPEED_MULTIPLIERS.length - 1; index = index + 1) {
            if (Layout.SPEED_MULTIPLIERS[index] == current) {
                return Layout.SPEED_MULTIPLIERS[index + 1];
            }
        }
        return Layout.SPEED_MULTIPLIERS[0];
    }

    /**
     * 尝试点击并收集场上的一颗阳光
     *
     * 参数：assets 提供碰撞范围；state 是游戏状态；x 和 y 是点击坐标
     * 返回：成功收集一颗阳光返回真
     */
    private static boolean collectSun(Assets assets, GameState state, int x, int y) {
        for (Sun sun : state.suns) {
            if (!sun.alive) {
                continue;
            }
            Rectangle bounds = sun.bounds(assets, state.time);
            if (bounds.contains(x, y)) {
                sun.startCollect(assets, state.time);
                state.audio.playEffect(SoundEffect.POINTS);
                return true;
            }
        }
        return false;
    }

    /**
     * 尝试从卡槽选中一张可用卡片
     *
     * 参数：assets 提供卡片尺寸；state 是游戏状态；x 和 y 是点击坐标
     */
    private static void selectCard(Assets assets, GameState state, int x, int y) {
        for (Card card : state.cards) {
            Rectangle bounds = card.bounds(assets, Layout.CARD_SCALE);
            if (!bounds.contains(x, y)) {
                continue;
            }
            if (state.barType != Layout.BAR_NORMAL) {
                state.heldCard = card;
                state.audio.playEffect(SoundEffect.SEED_LIFT);
                return;
            }
            PlantDefinition definition = PlantCatalog.definitionAt(card.index);
            boolean enoughSun = state.sunValue >= definition.cost;
            boolean cooledDown = state.time - card.lastUsed > definition.cooldown;
            if (enoughSun && cooledDown) {
                state.heldCard = card;
                state.audio.playEffect(SoundEffect.SEED_LIFT);
            } else {
                state.audio.playEffect(SoundEffect.BLEEP);
            }
            return;
        }
    }

    /**
     * 使用手里拿着的卡片在草坪指定格子上种下植物
     *
     * 参数：assets 提供素材；state 是游戏状态；x 和 y 是点击坐标
     */
    private static void plantHeldCard(Assets assets, GameState state, int x, int y) {
        if (y < Layout.PLAY_CARD_BAR_BOTTOM) {
            state.heldCard = null;
            state.audio.playEffect(SoundEffect.TAP);
            return;
        }

        int column = Layout.columnAt(x);
        int row = Layout.rowAt(y);
        if (x < Layout.GRID_LEFT || y < Layout.LAWN_TOP) {
            return;
        }
        if (!Layout.insideGrid(row, column)) {
            return;
        }
        if (state.occupied[row][column]) {
            return;
        }

        String name = PlantCatalog.nameAt(state.heldCard.index);
        int center = Layout.columnCenter(column);
        int bottom = Layout.rowBottom(row);
        boolean day = state.backgroundIndex == 0;
        Plant plant = PlantFactory.create(name, center, bottom, row, column, assets, state.time, day);
        state.plants.add(plant);

        if (state.barType != Layout.BAR_BOWLING) {
            state.occupied[row][column] = true;
        }

        if (state.barType == Layout.BAR_NORMAL) {
            PlantDefinition definition = PlantCatalog.definitionAt(state.heldCard.index);
            state.sunValue = state.sunValue - definition.cost;
            state.heldCard.lastUsed = state.time;
        } else {
            state.cards.remove(state.heldCard);
        }
        if (state.barType == Layout.BAR_BOWLING) {
            state.audio.playEffect(SoundEffect.BOWLING);
        } else {
            state.audio.playRandomEffect(SoundEffect.PLANT_SOUNDS);
        }
        state.heldCard = null;
    }

    /**
     * 找到鼠标指向的植物并用铲子移除它
     *
     * 参数：session 是游戏会话协调器；x 和 y 是鼠标坐标
     * 返回：成功铲除一株植物返回真
     */
    private static boolean removePlantAt(GameSession session, int x, int y) {
        GameState state = session.state();
        Assets assets = session.assets();
        for (int position = state.plants.size() - 1; position >= 0; position = position - 1) {
            Plant plant = state.plants.get(position);
            if (!plant.alive) {
                continue;
            }
            Rectangle bounds = plant.collisionBox(assets, state.time);
            if (bounds.contains(x, y)) {
                session.plantActions().removePlant(plant);
                state.shovelSwingStart = state.time;
                state.shovelSwingX = x;
                state.shovelSwingY = y;
                state.audio.playEffect(SoundEffect.PLANT_1);
                return true;
            }
        }
        return false;
    }
}
