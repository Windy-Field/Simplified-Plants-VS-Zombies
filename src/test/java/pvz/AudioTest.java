package pvz;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.imageio.ImageIO;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import pvz.audio.AudioManager;
import pvz.audio.SoundEffect;
import pvz.game.CombatSystem;
import pvz.game.Game;
import pvz.game.GameScreen;
import pvz.game.GameState;
import pvz.game.SettingsDialog;
import pvz.plant.CloseAttackActions;
import pvz.plant.InstantPlantActions;
import pvz.plant.Plant;
import pvz.plant.ShooterActions;
import pvz.world.Assets;
import pvz.world.Bullet;
import pvz.world.Car;
import pvz.world.Layout;
import pvz.world.Sun;
import pvz.zombie.Zombie;
import pvz.zombie.ZombieActions;
import pvz.zombie.ZombieEffects;

/**
 * 验证游戏背景音乐与音效资源、场景切歌和核心战斗音效触发是否正常
 */
public final class AudioTest {
    /** 测试用草坪行和列 */
    private static final int TEST_ROW = 2;
    private static final int TEST_COLUMN = 3;

    /** 工具测试类禁止实例化 */
    private AudioTest() {
    }

    /**
     * 依次检查 WAV 音频文件、场景切歌策略、音量调节、设置界面和战斗音效
     *
     * 参数：assets 提供资源根目录与关卡素材；project 是素材目录路径
     */
    public static void run(Assets assets, Path project) throws Exception {
        checkAudioFiles(assets.audioDirectory());
        checkBattleMusicSelection();
        checkMuteAndStop();
        checkVolumeControls();
        checkSettingsDialog(assets, project);
        checkAnimationClockSync(assets);
        checkRapidCardSelectionCap(assets);
        checkInterfaceAndPlantingAudio(assets);
        checkCombatEffects(assets);
        System.out.println("PASS: Audio assets, BGM switching and sound effects");
    }

    /** 核对所有登记的背景音乐和音效 WAV 文件都存在、为标准 PCM 格式，且背景音乐开头无长时间静音 */
    private static void checkAudioFiles(Path audioDirectory) throws Exception {
        check(Files.isDirectory(audioDirectory), "缺少音频 WAV 目录：" + audioDirectory);
        for (int index = 0; index < SoundEffect.ALL_SOUNDS.length; index = index + 1) {
            String name = SoundEffect.ALL_SOUNDS[index];
            Path file = audioDirectory.resolve(name + ".wav");
            check(Files.isRegularFile(file), "缺少音频 WAV 文件：" + file);
            check(Files.size(file) > 44L, "音频文件内容为空：" + name);
            try (AudioInputStream stream = AudioSystem.getAudioInputStream(file.toFile())) {
                AudioFormat format = stream.getFormat();
                check(format.getEncoding() == AudioFormat.Encoding.PCM_SIGNED,
                    "音频不是有符号 PCM 格式：" + name);
                check(format.getSampleSizeInBits() == 16, "音频采样位数不是 16 位：" + name);
                if (name.startsWith("bgm_")) {
                    checkLeadInHasAudio(stream, format, name);
                }
            }
        }
    }

    /** 读取背景音乐前 200 毫秒 PCM 采样，确认不存在前奏死静音导致进歌太晚 */
    private static void checkLeadInHasAudio(AudioInputStream stream,
            AudioFormat format, String name) throws Exception {
        int frameSize = format.getFrameSize();
        int sampleBytes = (int) (format.getFrameRate() / 5.0f) * frameSize;
        byte[] buffer = new byte[sampleBytes];
        int totalRead = 0;
        while (totalRead < buffer.length) {
            int count = stream.read(buffer, totalRead, buffer.length - totalRead);
            if (count <= 0) {
                break;
            }
            totalRead = totalRead + count;
        }
        int maxAmplitude = 0;
        for (int offset = 0; offset + 1 < totalRead; offset = offset + 2) {
            int low = buffer[offset] & 0xFF;
            int high = buffer[offset + 1];
            int sample = (high << 8) | low;
            int amplitude = Math.abs(sample);
            if (amplitude > maxAmplitude) {
                maxAmplitude = amplitude;
            }
        }
        check(maxAmplitude >= 200, "背景音乐开头 200ms 仍为静音：" + name);
    }

    /** 核对不同地图和关卡模式会切到对应的原版背景音乐 */
    private static void checkBattleMusicSelection() {
        check(SoundEffect.battleMusicFor(Layout.BAR_NORMAL, 0).equals(SoundEffect.BGM_DAY),
            "白天草坪背景音乐不对");
        check(SoundEffect.battleMusicFor(Layout.BAR_NORMAL, 1).equals(SoundEffect.BGM_NIGHT),
            "夜晚草坪背景音乐不对");
        check(SoundEffect.battleMusicFor(Layout.BAR_NORMAL, 2).equals(SoundEffect.BGM_POOL_DAY),
            "白天泳池背景音乐不对");
        check(SoundEffect.battleMusicFor(Layout.BAR_NORMAL, 3).equals(SoundEffect.BGM_POOL_NIGHT),
            "夜晚泳池背景音乐不对");
        check(SoundEffect.battleMusicFor(Layout.BAR_CONVEYOR, 0).equals(SoundEffect.BGM_CONVEYOR),
            "传送带模式背景音乐不对");
        check(SoundEffect.battleMusicFor(Layout.BAR_BOWLING, 4).equals(SoundEffect.BGM_BOWLING),
            "坚果保龄球模式背景音乐不对");
    }

    /** 核对静音切换和停止清理后状态正确 */
    private static void checkMuteAndStop() {
        AudioManager manager = new AudioManager(null, false);
        manager.playMusic(SoundEffect.BGM_DAY);
        check(SoundEffect.BGM_DAY.equals(manager.getCurrentMusic()), "未记录当前背景音乐");
        check(!manager.isMuted(), "初始状态不应为静音");
        manager.toggleMute();
        check(manager.isMuted(), "切换后应为静音");
        check(SoundEffect.BGM_DAY.equals(manager.getCurrentMusic()),
            "静音时不应丢失当前曲目以便恢复");
        manager.toggleMute();
        check(!manager.isMuted(), "再次切换应取消静音");
        manager.stopAll();
        check(manager.getCurrentMusic() == null, "stopAll 后应清空当前曲目");
    }

    /** 核对音乐和音效独立音量边界钳位及静音同步 */
    private static void checkVolumeControls() {
        AudioManager manager = new AudioManager(null, false);
        check(manager.getMusicVolume() == AudioManager.DEFAULT_MUSIC_VOLUME, "默认音乐音量不对");
        check(manager.getEffectVolume() == AudioManager.DEFAULT_EFFECT_VOLUME, "默认音效音量不对");

        manager.playMusic(SoundEffect.BGM_DAY);
        manager.setMusicVolume(-20);
        check(manager.getMusicVolume() == 0, "音乐音量下限应限制为 0");
        check(SoundEffect.BGM_DAY.equals(manager.getCurrentMusic()), "音乐音量为 0 时应保留曲目以便恢复");

        manager.setMusicVolume(150);
        check(manager.getMusicVolume() == 100, "音乐音量上限应限制为 100");
        manager.setEffectVolume(-5);
        check(manager.getEffectVolume() == 0, "音效音量下限应限制为 0");
        manager.setEffectVolume(120);
        check(manager.getEffectVolume() == 100, "音效音量上限应限制为 100");

        manager.setMuted(true);
        check(manager.isMuted(), "setMuted(true) 未生效");
        manager.setMuted(false);
        check(!manager.isMuted(), "setMuted(false) 未生效");
    }

    /** 模拟打开设置弹窗、拖动调节音量滑块、切换静音并保存渲染截图供检查 */
    private static void checkSettingsDialog(Assets assets, Path project) throws Exception {
        Game game = new Game(assets, 0, false, false);
        GameState state = readState(game);
        SettingsDialog dialog = readSettingsDialog(game);
        check(!dialog.isOpen(), "初始不应打开设置界面");

        // 点击主菜单右上角设置按钮打开弹窗
        Rectangle entry = SettingsDialog.entryButtonBounds(GameScreen.MENU);
        check(entry != null, "主菜单应有设置入口按钮");
        game.click(entry.x + entry.width / 2, entry.y + entry.height / 2);
        check(dialog.isOpen(), "点击设置按钮后弹窗未打开");

        // 点击音乐滑轨左端、中点、右端核对音乐音量
        Rectangle musicTrack = SettingsDialog.musicTrackBounds();
        int musicCenterY = musicTrack.y + musicTrack.height / 2;
        game.click(musicTrack.x, musicCenterY);
        check(state.audio.getMusicVolume() == 0, "点击音乐滑轨最左端应为 0");
        game.click(musicTrack.x + musicTrack.width / 2, musicCenterY);
        check(state.audio.getMusicVolume() == 50, "点击音乐滑轨中点应为 50");
        game.click(musicTrack.x + musicTrack.width, musicCenterY);
        check(state.audio.getMusicVolume() == 100, "点击音乐滑轨最右端应为 100");

        // 点击音效滑轨中点，核对音效音量并确认触发了试听音
        state.audio.clearHistory();
        Rectangle effectTrack = SettingsDialog.effectTrackBounds();
        int effectCenterY = effectTrack.y + effectTrack.height / 2;
        game.click(effectTrack.x + effectTrack.width / 2, effectCenterY);
        check(state.audio.getEffectVolume() == 50, "点击音效滑轨中点应为 50");
        checkRecorded(state.audio, SoundEffect.POINTS);

        // 在打开状态下渲染一张画面到 build/test-settings-dialog.png 以便核对排版
        BufferedImage frame = new BufferedImage(
            Layout.WINDOW_WIDTH, Layout.WINDOW_HEIGHT, BufferedImage.TYPE_INT_ARGB);
        Graphics2D painter = frame.createGraphics();
        game.setSize(Layout.WINDOW_WIDTH, Layout.WINDOW_HEIGHT);
        game.paint(painter);
        painter.dispose();
        Path screenshot = project.resolve("../build/test-settings-dialog.png").normalize();
        Files.createDirectories(screenshot.getParent());
        ImageIO.write(frame, "png", screenshot.toFile());

        // 点击静音行，再点击返回游戏按钮关闭弹窗
        Rectangle muteRow = SettingsDialog.muteRowBounds();
        game.click(muteRow.x + 10, muteRow.y + 10);
        check(state.audio.isMuted(), "点击静音开关后未进入静音状态");
        Rectangle closeButton = SettingsDialog.closeButtonBounds();
        game.click(closeButton.x + closeButton.width / 2, closeButton.y + closeButton.height / 2);
        check(!dialog.isOpen(), "点击返回游戏后弹窗未关闭");

        // 测试快捷键 O 打开设置、ESC 关闭设置
        pressKey(game, KeyEvent.VK_O, 'o');
        check(dialog.isOpen(), "按 O 键后应打开设置界面");
        pressKey(game, KeyEvent.VK_ESCAPE, KeyEvent.CHAR_UNDEFINED);
        check(!dialog.isOpen(), "按 ESC 键后应关闭设置界面");
        game.stop();
    }

    /** 模拟主菜单、图鉴、选关、选卡、战斗和铲除操作，核对 BGM 切换与操作音效 */
    private static void checkInterfaceAndPlantingAudio(Assets assets) throws Exception {
        Game game = new Game(assets, 1, false, false);
        GameState state = readState(game);
        check(SoundEffect.BGM_MENU.equals(state.audio.getCurrentMusic()), "主菜单音乐未启动");

        // 点击主菜单图鉴按钮后再点击返回
        game.click(Layout.ALMANAC_BUTTON_LEFT + 10, Layout.ALMANAC_BUTTON_TOP + 10);
        check(game.getScreen() == GameScreen.ALMANAC, "未能进入图鉴画面");
        check(SoundEffect.BGM_ALMANAC.equals(state.audio.getCurrentMusic()), "图鉴背景音乐不对");
        checkRecorded(state.audio, SoundEffect.TAP);

        // 通过 KeyListener 触发 ESC 键退出图鉴回到主菜单（headless 下无窗口不走 AWT 焦点分发）
        pressKey(game, KeyEvent.VK_ESCAPE, KeyEvent.CHAR_UNDEFINED);
        check(game.getScreen() == GameScreen.MENU, "图鉴未返回主菜单");
        check(SoundEffect.BGM_MENU.equals(state.audio.getCurrentMusic()), "返回主菜单后未恢复菜单音乐");

        // 点击冒险模式按钮并进入第 1 关（白天草坪）
        state.audio.clearHistory();
        game.click(Layout.MENU_BUTTON_LEFT + 20, Layout.MENU_BUTTON_TOP + 20);
        check(game.getScreen() == GameScreen.LEVEL_SELECT, "未能进入选关画面");
        checkRecorded(state.audio, SoundEffect.GRAVE_BUTTON);
        checkRecorded(state.audio, SoundEffect.EVIL_LAUGH);

        game.loadLevel();
        check(game.getScreen() == GameScreen.CHOOSE, "测试模式载入正常关卡应直接进入选卡");
        check(SoundEffect.BGM_CHOOSE.equals(state.audio.getCurrentMusic()), "选卡音乐不对");

        // 第 1 关已有 4 张必选植物，点击第 3 号候选卡（TwinSunflower）后进入战斗
        state.audio.clearHistory();
        int thirdCardX = Layout.CHOOSER_LEFT + 2 * Layout.CHOOSER_COLUMN_SPACING + 15;
        int thirdCardY = Layout.CHOOSER_TOP + 15;
        game.click(thirdCardX, thirdCardY);
        checkRecorded(state.audio, SoundEffect.SEED_LIFT);
        state.maxCards = state.selected.size();
        game.click(Layout.START_BUTTON_LEFT + 10, Layout.START_BUTTON_TOP + 10);
        check(game.getScreen() == GameScreen.PLAY, "未能进入战斗画面");
        check(SoundEffect.BGM_DAY.equals(state.audio.getCurrentMusic()), "第 1 关战斗音乐应为白天草坪");

        // 收阳光、买卡、种植与铲除
        state.audio.clearHistory();
        int sunX = Layout.columnCenter(TEST_COLUMN);
        int sunY = Layout.rowBottom(TEST_ROW);
        Sun sun = new Sun(sunX, sunY, sunX, sunY, true, assets);
        state.suns.add(sun);
        java.awt.Rectangle sunBounds = sun.bounds(assets, state.time);
        game.click((int) sunBounds.getCenterX(), (int) sunBounds.getCenterY());
        checkRecorded(state.audio, SoundEffect.POINTS);

        state.sunValue = 200;
        game.click(Layout.cardSlotLeft(0) + 10, Layout.CARD_BAR_TOP + 10);
        checkRecorded(state.audio, SoundEffect.SEED_LIFT);
        game.click(Layout.columnCenter(TEST_COLUMN), Layout.GRID_TOP + TEST_ROW * Layout.CELL_HEIGHT + 20);
        checkRecordedAny(state.audio, SoundEffect.PLANT_SOUNDS);

        game.click(Layout.SHOVEL_SLOT_LEFT + 10, Layout.SHOVEL_SLOT_TOP + 10);
        checkRecorded(state.audio, SoundEffect.SHOVEL);
        game.click(Layout.columnCenter(TEST_COLUMN), Layout.GRID_TOP + TEST_ROW * Layout.CELL_HEIGHT + 20);
        checkRecorded(state.audio, SoundEffect.PLANT_1);

        // 按 M 键切换静音并关闭游戏
        pressKey(game, KeyEvent.VK_M, 'm');
        check(state.audio.isMuted(), "按 M 键后应进入静音状态");
        game.stop();
        check(state.audio.getCurrentMusic() == null, "停止游戏后应清空背景音乐");
    }

    /** 验证射手、火炬、防具受击、爆炸、近战、小推车和特殊僵尸触发对应音效 */
    private static void checkCombatEffects(Assets assets) {
        GameState state = new GameState();
        state.time = 5000L;

        // 1. 豌豆射手开火 & 火炬树桩转换 & 路障/铁桶/普通受击 & 寒冰减速
        Plant peashooter = new Plant("Peashooter", Layout.columnCenter(1),
            Layout.rowBottom(TEST_ROW), TEST_ROW, 1, assets, 0L, false);
        Zombie bucketZombie = new Zombie("BucketheadZombie", TEST_ROW, Layout.rowBottom(TEST_ROW), assets);
        bucketZombie.x = Layout.columnCenter(6);
        state.zombies.add(bucketZombie);
        ShooterActions shooterActions = new ShooterActions(assets, state);
        shooterActions.update(peashooter);
        checkRecordedAny(state.audio, SoundEffect.PEA_SHOOT_SOUNDS);

        state.audio.clearHistory();
        Plant torchwood = new Plant("Torchwood", Layout.columnCenter(2),
            Layout.rowBottom(TEST_ROW), TEST_ROW, 2, assets, 0L, false);
        state.plants.add(torchwood);
        Bullet pea = state.bullets.get(0);
        pea.x = torchwood.x + 15;
        CombatSystem combat = new CombatSystem(state, assets);
        combat.updateAll();
        checkRecorded(state.audio, SoundEffect.FIRE_PEA);

        state.audio.clearHistory();
        pea.x = bucketZombie.collisionBox(assets, state.time).getCenterX();
        combat.updateAll();
        checkRecordedAny(state.audio, SoundEffect.SHIELD_HIT_SOUNDS);

        // 2. 一次性植物：樱桃炸弹、火爆辣椒、寒冰菇
        state.audio.clearHistory();
        InstantPlantActions instantActions = new InstantPlantActions(assets, state);
        Plant cherry = new Plant("CherryBomb", Layout.columnCenter(3),
            Layout.rowBottom(TEST_ROW), TEST_ROW, 3, assets, 0L, false);
        instantActions.update(cherry);
        checkRecorded(state.audio, SoundEffect.CHERRY_BOMB);

        Plant jalapeno = new Plant("Jalapeno", Layout.columnCenter(3),
            Layout.rowBottom(TEST_ROW), TEST_ROW, 3, assets, 0L, false);
        instantActions.update(jalapeno);
        checkRecorded(state.audio, SoundEffect.JALAPENO);

        Plant iceShroom = new Plant("IceShroom", Layout.columnCenter(3),
            Layout.rowBottom(TEST_ROW), TEST_ROW, 3, assets, 0L, false);
        instantActions.update(iceShroom);
        checkRecorded(state.audio, SoundEffect.FROZEN);

        // 3. 土豆雷出土、窝瓜起跳与砸下、小推车、读报暴怒、小丑开盒爆炸、巨人砸地
        state.audio.clearHistory();
        CloseAttackActions closeActions = new CloseAttackActions(assets, state);
        Plant mine = new Plant("PotatoMine", Layout.columnCenter(4),
            Layout.rowBottom(TEST_ROW), TEST_ROW, 4, assets, 0L, false);
        state.time = Layout.POTATO_MINE_ARM_TIME + 100L;
        closeActions.update(mine);
        checkRecorded(state.audio, SoundEffect.DIRT_RISE);

        Zombie newspaper = new Zombie("NewspaperZombie", TEST_ROW, Layout.rowBottom(TEST_ROW), assets);
        newspaper.health = Layout.ZOMBIE_HELMET_LOST_HEALTH;
        state.zombies.add(newspaper);
        ZombieActions zombieActions = new ZombieActions(assets, state);
        zombieActions.updateAll();
        checkRecorded(state.audio, SoundEffect.NEWSPAPER_RARRGH);

        Zombie joker = new Zombie("JokerZombie", TEST_ROW, Layout.rowBottom(TEST_ROW), assets);
        ZombieEffects.die(joker, assets, state, state.time, false);
        checkRecorded(state.audio, SoundEffect.JACK_IN_THE_BOX);
        state.time = state.time + assets.count(joker.animation) * joker.frameInterval + 10L;
        ZombieEffects.updateDeath(joker, assets, state, state.time);
        checkRecorded(state.audio, SoundEffect.EXPLOSION);

        Car car = new Car(TEST_ROW);
        state.cars.add(car);
        Zombie targetForCar = new Zombie("Zombie", TEST_ROW, Layout.rowBottom(TEST_ROW), assets);
        java.awt.Rectangle zombieBox = targetForCar.collisionBox(assets, state.time);
        targetForCar.x = targetForCar.x + (car.x - zombieBox.x);
        state.zombies.add(targetForCar);
        combat.updateAll();
        checkRecorded(state.audio, SoundEffect.LAWNMOWER);
    }

    /** 验证游戏时钟落后系统时间（例如暂停或切页）后，新建精灵仍能正常推进帧动画 */
    private static void checkAnimationClockSync(Assets assets) throws Exception {
        Game game = new Game(assets, 1, false, false);
        GameState state = readState(game);
        long laggedClock = System.currentTimeMillis() - 60000L;
        state.time = laggedClock;
        state.schedule.add(new pvz.zombie.ZombieSpawn(1000, 0, "Zombie"));

        java.lang.reflect.Method buildIntro = Game.class.getDeclaredMethod("buildIntroZombies");
        buildIntro.setAccessible(true);
        buildIntro.invoke(game);

        check(!state.introZombies.isEmpty(), "未能生成开场展示僵尸");
        Zombie introZombie = state.introZombies.get(0);
        check(introZombie.animationStart == laggedClock,
            "开场展示僵尸未对齐游戏时钟");
        BufferedImage frame0 = introZombie.picture(assets, laggedClock);
        BufferedImage frame1 = introZombie.picture(assets, laggedClock + introZombie.frameInterval);
        check(frame0 != frame1, "游戏时钟落后系统时间时，开场展示僵尸动画停在第 0 帧");

        pvz.game.LevelSystem levelSystem = new pvz.game.LevelSystem(state, assets, new java.util.Random(1));
        state.playStart = laggedClock - 2000L;
        levelSystem.updateSpawnsAndDrops();
        check(!state.zombies.isEmpty(), "未能按游戏时钟生成出怪僵尸");
        check(state.zombies.get(0).animationStart == laggedClock,
            "关卡出怪僵尸未对齐游戏时钟");

        Plant plant = new Plant("Peashooter", Layout.columnCenter(0),
            Layout.rowBottom(0), 0, 0, assets, laggedClock, true);
        check(plant.animationStart == laggedClock, "新建植物未对齐游戏时钟");
        game.stop();
    }

    /** 验证卡片还在飞行中时连续快速点击，不会多选超过关卡限制 */
    private static void checkRapidCardSelectionCap(Assets assets) throws Exception {
        Game game = new Game(assets, 2, false, false);
        java.lang.reflect.Field testModeField = Game.class.getDeclaredField("testMode");
        testModeField.setAccessible(true);
        testModeField.set(game, Boolean.FALSE);

        GameState state = readState(game);
        state.screen = GameScreen.CHOOSE;
        state.introChooser = false;
        state.maxCards = 2;
        state.selected.clear();
        state.flyingCards.clear();
        state.bannedPlants.clear();
        state.requiredPlants.clear();

        // 在同一时刻快速连续点击前 4 张候选卡，第 3、4 张应在起飞前就被拦截
        for (int index = 0; index < 4; index = index + 1) {
            int clickX = Layout.CHOOSER_LEFT + index * Layout.CHOOSER_COLUMN_SPACING + 15;
            int clickY = Layout.CHOOSER_TOP + 15;
            game.click(clickX, clickY);
        }
        check(state.flyingCards.size() == 2,
            "快速连点选卡时允许同时起飞超过上限：" + state.flyingCards.size());

        // 推进时间让在途卡片落地，确认最终选中数量严格等于上限 2
        state.time = state.time + 500L;
        java.lang.reflect.Method updateFlying = Game.class.getDeclaredMethod("updateFlyingCards");
        updateFlying.setAccessible(true);
        updateFlying.invoke(game);
        check(state.flyingCards.isEmpty(), "飞行结束后未清空在途卡片");
        check(state.selected.size() == 2,
            "快速连点选卡落地后超过限制：" + state.selected.size());
        game.stop();
    }

    /** 在无窗口测试环境下直接把按键通知传递给游戏面板注册的键盘监听器 */
    private static void pressKey(Game game, int keyCode, char keyChar) {
        KeyEvent event = new KeyEvent(
            game, KeyEvent.KEY_PRESSED, System.currentTimeMillis(), 0, keyCode, keyChar);
        KeyListener[] listeners = game.getKeyListeners();
        for (int index = 0; index < listeners.length; index = index + 1) {
            listeners[index].keyPressed(event);
        }
    }

    /** 通过反射读取 Game 内部的 SettingsDialog，避免额外暴露内部字段 */
    private static SettingsDialog readSettingsDialog(Game game) throws Exception {
        java.lang.reflect.Field field = Game.class.getDeclaredField("settingsDialog");
        field.setAccessible(true);
        return (SettingsDialog) field.get(game);
    }

    /** 通过反射读取 Game 内部的 GameState，避免修改游戏对外接口 */
    private static GameState readState(Game game) throws Exception {
        java.lang.reflect.Field field = Game.class.getDeclaredField("state");
        field.setAccessible(true);
        return (GameState) field.get(game);
    }

    /** 核对音效记录里出现过指定名称 */
    private static void checkRecorded(AudioManager audio, String expected) {
        List<String> history = audio.getPlayedEffects();
        check(history.contains(expected), "未触发预期音效：" + expected);
    }

    /** 核对音效记录里至少出现过候选组中的某一个名称 */
    private static void checkRecordedAny(AudioManager audio, String[] candidates) {
        List<String> history = audio.getPlayedEffects();
        for (int index = 0; index < candidates.length; index = index + 1) {
            if (history.contains(candidates[index])) {
                return;
            }
        }
        check(false, "未触发候选音效组中的任意一项");
    }

    /** 条件不满足时立即报错 */
    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
