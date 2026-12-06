package pvz.plant;

import java.awt.Rectangle;
import pvz.audio.SoundEffect;
import pvz.game.BattleContext;
import pvz.world.Assets;
import pvz.world.Bullet;
import pvz.world.Layout;
import pvz.zombie.Zombie;

/**
 * 通用射手行为策略
 *
 * 基于 ShooterConfig 驱动所有射手的索敌、射击间隔、多发和三线发射逻辑，
 * 新增不同参数的射手时只需补充配置而无需修改本类
 */
public class ShooterBehavior implements PlantBehavior {
    /** 双发或多发子弹之间的横向错开像素 */
    private static final int MULTI_SHOT_OFFSET = 40;

    /** 当前射手使用的配置参数 */
    private final ShooterConfig config;

    /**
     * 使用指定配置创建射手行为策略
     *
     * 参数：config 是该射手的固定参数配置
     */
    public ShooterBehavior(ShooterConfig config) {
        this.config = config;
    }

    /**
     * 种下后保持默认动画
     *
     * 参数：plant 是射手植物；assets 提供资源；time 是种植时刻
     */
    public void onPlaced(Plant plant, Assets assets, long time) {
    }

    /**
     * 射手每帧检查索敌目标并按间隔发射子弹
     *
     * 参数：plant 是当前射手；context 是战斗上下文
     */
    public void update(Plant plant, BattleContext context) {
        if (!hasTargetInRange(plant, context)) {
            return;
        }
        long time = context.currentTime();
        if (time - plant.lastAction <= config.shootInterval) {
            return;
        }
        fireBullets(plant, context);
        plant.lastAction = time;
    }

    /**
     * 检查射程内是否存在敌方目标僵尸
     *
     * 参数：plant 是当前射手；context 是战斗上下文
     * 返回：存在可攻击目标时返回真
     */
    private boolean hasTargetInRange(Plant plant, BattleContext context) {
        Assets assets = context.assets();
        long time = context.currentTime();
        for (Zombie zombie : context.zombies()) {
            if (!zombie.alive || zombie.dying || zombie.hypno) {
                continue;
            }
            Rectangle target = zombie.bounds(assets, time);
            if (target.getMaxX() < plant.x) {
                continue;
            }
            if (zombie.row == plant.row) {
                if (config.maxRange <= 0 || target.x <= plant.x + config.maxRange) {
                    return true;
                }
            } else if (config.tripleLane && Math.abs(zombie.row - plant.row) == 1) {
                return true;
            }
        }
        return false;
    }

    /**
     * 按配置发射单发、连发或三线子弹并播放对应音效
     *
     * 参数：plant 是开火的射手；context 是战斗上下文
     */
    private void fireBullets(Plant plant, BattleContext context) {
        Assets assets = context.assets();
        long time = context.currentTime();
        Rectangle source = plant.bounds(assets, time);
        String bulletName = config.bulletName;
        int muzzleX = source.x + source.width;
        int muzzleY = source.y + config.muzzleOffset;
        int[] bulletVisible = assets.animationBounds(bulletName);
        int bulletHeight = bulletVisible[3] - bulletVisible[1];
        int top = muzzleY - bulletHeight / 2;

        if (config.tripleLane) {
            for (int offset = -1; offset <= 1; offset = offset + 1) {
                int row = plant.row + offset;
                if (row < 0 || row >= Layout.ROW_COUNT) {
                    continue;
                }
                int targetY = top + offset * Layout.CELL_HEIGHT;
                Bullet bullet = new Bullet(bulletName, muzzleX, top, row, targetY, assets);
                bullet.animationStart = time;
                context.addBullet(bullet);
            }
            playFireSound(context);
            return;
        }

        for (int shot = 0; shot < config.bulletCount; shot = shot + 1) {
            int bulletLeft = muzzleX + shot * MULTI_SHOT_OFFSET;
            Bullet bullet = new Bullet(bulletName, bulletLeft, top, plant.row, top, assets);
            bullet.animationStart = time;
            context.addBullet(bullet);
        }
        playFireSound(context);
    }

    /**
     * 播放开火音效
     *
     * 参数：context 提供短音效播放器
     */
    private void playFireSound(BattleContext context) {
        if (config.usePuffSound) {
            context.soundPlayer().playEffect(SoundEffect.PUFF);
        } else {
            context.soundPlayer().playRandomEffect(SoundEffect.PEA_SHOOT_SOUNDS);
        }
    }
}
