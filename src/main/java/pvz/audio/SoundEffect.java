package pvz.audio;

import java.util.Random;
import pvz.world.Layout;
import pvz.zombie.ArmorMaterial;
import pvz.zombie.Zombie;

/**
 * 集中管理游戏中使用的背景音乐和音效名称，并提供按场景和防具选择音频的辅助方法
 */
public final class SoundEffect {
    /** 主菜单与选关界面背景音乐 */
    public static final String BGM_MENU = "bgm_menu";

    /** 开局镜头扫视与选卡界面背景音乐 */
    public static final String BGM_CHOOSE = "bgm_choose";

    /** 植物与僵尸图鉴界面背景音乐 */
    public static final String BGM_ALMANAC = "bgm_almanac";

    /** 白天草坪战斗背景音乐 */
    public static final String BGM_DAY = "bgm_day";

    /** 夜晚草坪战斗背景音乐 */
    public static final String BGM_NIGHT = "bgm_night";

    /** 白天泳池战斗背景音乐 */
    public static final String BGM_POOL_DAY = "bgm_pool_day";

    /** 夜晚泳池战斗背景音乐 */
    public static final String BGM_POOL_NIGHT = "bgm_pool_night";

    /** 坚果保龄球模式背景音乐 */
    public static final String BGM_BOWLING = "bgm_bowling";

    /** 传送带模式背景音乐 */
    public static final String BGM_CONVEYOR = "bgm_conveyor";

    /** 开局倒计时提示音 */
    public static final String READY_SET_PLANT = "readysetplant";

    /** 关卡胜利音乐 */
    public static final String WIN_MUSIC = "winmusic";

    /** 关卡失败音乐 */
    public static final String LOSE_MUSIC = "losemusic";

    /** 僵尸进屋时的惊叫声 */
    public static final String SCREAM = "scream";

    /** 首位僵尸出场警报声 */
    public static final String AWOOGA = "awooga";

    /** 最后一波僵尸来袭警报声 */
    public static final String FINAL_WAVE = "finalwave";

    /** 点击冒险模式时的邪恶笑声 */
    public static final String EVIL_LAUGH = "evillaugh";

    /** 通用界面按钮点击声 */
    public static final String BUTTON_CLICK = "buttonclick";

    /** 轻量界面点击和取消手牌声 */
    public static final String TAP = "tap";

    /** 墓碑按钮点击声 */
    public static final String GRAVE_BUTTON = "gravebutton";

    /** 拿起或选择植物卡片声 */
    public static final String SEED_LIFT = "seedlift";

    /** 操作无效或阳光不足提示音 */
    public static final String BLEEP = "bleep";

    /** 拿起铲子声 */
    public static final String SHOVEL = "shovel";

    /** 收集阳光音效 */
    public static final String POINTS = "points";

    /** 种植植物音效之一 */
    public static final String PLANT_1 = "plant1";

    /** 种植植物音效之二 */
    public static final String PLANT_2 = "plant2";

    /** 豌豆类射手开火音效之一 */
    public static final String KERNELPULT = "kernelpult";

    /** 豌豆类射手开火音效之二 */
    public static final String KERNELPULT_2 = "kernelpult2";

    /** 蘑菇类射手吐孢子音效 */
    public static final String PUFF = "puff";

    /** 普通豌豆穿过火炬树桩变成火球声 */
    public static final String FIRE_PEA = "firepea";

    /** 冰豌豆穿过火炬树桩融化声 */
    public static final String IGNITE = "ignite";

    /** 豌豆命中普通肉体音效之一 */
    public static final String SPLAT_1 = "splat1";

    /** 豌豆命中普通肉体音效之二 */
    public static final String SPLAT_2 = "splat2";

    /** 豌豆命中普通肉体音效之三 */
    public static final String SPLAT_3 = "splat3";

    /** 豌豆命中路障或塑料防具声 */
    public static final String PLASTIC_HIT = "plastichit";

    /** 豌豆命中铁桶或头盔音效之一 */
    public static final String SHIELD_HIT = "shieldhit";

    /** 豌豆命中铁桶或头盔音效之二 */
    public static final String SHIELD_HIT_2 = "shieldhit2";

    /** 樱桃炸弹爆炸声 */
    public static final String CHERRY_BOMB = "cherrybomb";

    /** 火爆辣椒燃烧爆炸声 */
    public static final String JALAPENO = "jalapeno";

    /** 寒冰减速或冻结声 */
    public static final String FROZEN = "frozen";

    /** 土豆雷钻出地面准备就绪声 */
    public static final String DIRT_RISE = "dirt_rise";

    /** 土豆雷引爆声 */
    public static final String POTATO_MINE = "potato_mine";

    /** 窝瓜发现目标起跳声 */
    public static final String SQUASH_HMM = "squash_hmm";

    /** 啃咬或大嘴花吞咬音效之一 */
    public static final String CHOMP = "chomp";

    /** 啃咬音效之二 */
    public static final String CHOMP_SOFT = "chompsoft";

    /** 滚动保龄球放球声 */
    public static final String BOWLING = "bowling";

    /** 保龄球撞击僵尸音效之一 */
    public static final String BOWLING_IMPACT = "bowlingimpact";

    /** 保龄球撞击僵尸音效之二 */
    public static final String BOWLING_IMPACT_2 = "bowlingimpact2";

    /** 爆炸坚果或小丑僵尸爆炸声 */
    public static final String EXPLOSION = "explosion";

    /** 除草小推车发动声 */
    public static final String LAWNMOWER = "lawnmower";

    /** 读报僵尸失去报纸暴怒声 */
    public static final String NEWSPAPER_RARRGH = "newspaper_rarrgh2";

    /** 巨人砸地和窝瓜压扁声 */
    public static final String GARGANTUAR_THUMP = "gargantuar_thump";

    /** 小丑僵尸开盒八音盒声 */
    public static final String JACK_IN_THE_BOX = "jackinthebox";

    /** 僵尸环境低吼音效 */
    public static final String GROAN_1 = "groan1";
    public static final String GROAN_2 = "groan2";
    public static final String GROAN_3 = "groan3";
    public static final String GROAN_4 = "groan4";
    public static final String GROAN_5 = "groan5";
    public static final String GROAN_6 = "groan6";

    /** 种下植物时的随机音效表 */
    public static final String[] PLANT_SOUNDS = {PLANT_1, PLANT_2};

    /** 子弹命中普通僵尸时的随机音效表 */
    public static final String[] SPLAT_SOUNDS = {SPLAT_1, SPLAT_2, SPLAT_3};

    /** 子弹命中金属防具时的随机音效表 */
    public static final String[] SHIELD_HIT_SOUNDS = {SHIELD_HIT, SHIELD_HIT_2};

    /** 僵尸啃食植物时的随机音效表 */
    public static final String[] CHOMP_SOUNDS = {CHOMP, CHOMP_SOFT};

    /** 豌豆类射手发射时的随机音效表 */
    public static final String[] PEA_SHOOT_SOUNDS = {KERNELPULT, KERNELPULT_2};

    /** 坚果保龄球撞击僵尸时的随机音效表 */
    public static final String[] BOWLING_HIT_SOUNDS = {BOWLING_IMPACT, BOWLING_IMPACT_2};

    /** 场上存在僵尸时的环境低吼随机音效表 */
    public static final String[] GROAN_SOUNDS = {
        GROAN_1, GROAN_2, GROAN_3, GROAN_4, GROAN_5, GROAN_6
    };

    /** 全部必须存在的音频文件名清单，供自检程序核对文件完整性 */
    public static final String[] ALL_SOUNDS = {
        BGM_MENU, BGM_CHOOSE, BGM_ALMANAC, BGM_DAY, BGM_NIGHT,
        BGM_POOL_DAY, BGM_POOL_NIGHT, BGM_BOWLING, BGM_CONVEYOR,
        READY_SET_PLANT, WIN_MUSIC, LOSE_MUSIC, SCREAM, AWOOGA, FINAL_WAVE, EVIL_LAUGH,
        BUTTON_CLICK, TAP, GRAVE_BUTTON, SEED_LIFT, BLEEP, SHOVEL, POINTS, PLANT_1, PLANT_2,
        KERNELPULT, KERNELPULT_2, PUFF, FIRE_PEA, IGNITE, SPLAT_1, SPLAT_2, SPLAT_3,
        PLASTIC_HIT, SHIELD_HIT, SHIELD_HIT_2, CHERRY_BOMB, JALAPENO, FROZEN, DIRT_RISE,
        POTATO_MINE, SQUASH_HMM, CHOMP, CHOMP_SOFT, BOWLING, BOWLING_IMPACT, BOWLING_IMPACT_2,
        EXPLOSION, LAWNMOWER, NEWSPAPER_RARRGH, GARGANTUAR_THUMP, JACK_IN_THE_BOX,
        GROAN_1, GROAN_2, GROAN_3, GROAN_4, GROAN_5, GROAN_6
    };

    /** 工具类只提供常量与静态查询，禁止实例化 */
    private SoundEffect() {
    }

    /**
     * 按关卡卡槽模式与地图背景编号选择实际战斗背景音乐
     *
     * 参数：barType 是卡槽模式（正常、传送带、保龄球）；backgroundIndex 是地图背景编号
     * 返回：对应的背景音乐名称
     */
    public static String battleMusicFor(int barType, int backgroundIndex) {
        if (barType == Layout.BAR_BOWLING) {
            return BGM_BOWLING;
        }
        if (barType == Layout.BAR_CONVEYOR) {
            return BGM_CONVEYOR;
        }
        if (backgroundIndex == 1) {
            return BGM_NIGHT;
        }
        if (backgroundIndex == 2) {
            return BGM_POOL_DAY;
        }
        if (backgroundIndex == 3) {
            return BGM_POOL_NIGHT;
        }
        return BGM_DAY;
    }

    /**
     * 根据受击僵尸当前是否佩戴防具及防具材质，选出贴合原版的命中音效
     *
     * 参数：zombie 是被子弹命中的僵尸；random 用于在多个同类音效中随机挑一个
     * 返回：命中的音效名称
     */
    public static String hitSoundFor(Zombie zombie, Random random) {
        if (zombie.helmet) {
            ArmorMaterial material = zombie.armorMaterial();
            if (material == ArmorMaterial.METAL) {
                return pickRandom(SHIELD_HIT_SOUNDS, random);
            }
            if (material == ArmorMaterial.PLASTIC) {
                return PLASTIC_HIT;
            }
        }
        return pickRandom(SPLAT_SOUNDS, random);
    }

    /**
     * 从候选音效数组中随机挑出一个名称
     *
     * 参数：candidates 是候选音效名数组；random 是随机数生成器
     * 返回：选中的音效名
     */
    public static String pickRandom(String[] candidates, Random random) {
        int index = random.nextInt(candidates.length);
        return candidates[index];
    }
}
