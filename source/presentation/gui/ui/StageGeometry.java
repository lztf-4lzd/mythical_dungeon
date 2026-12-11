package source.presentation.gui.ui;

import java.awt.Point;
import java.awt.Rectangle;

final class StageGeometry {

    private static final int DEFAULT_STAGE_WIDTH = 800;

    private static final int DEFAULT_STAGE_HEIGHT = 180;

    private static final int DEFAULT_SPRITE_SIZE = 72;

    private StageGeometry() {}

    static int calculateGroundY(int stageHeight) {
        int h = stageHeight > 0 ? stageHeight : DEFAULT_STAGE_HEIGHT;
        return Math.max(h - 30, h * 3 / 4);
    }

    static int calculateDrawSpriteSize(int groundY, int maxSpriteSize) {
        int availableHeight = groundY - 22;
        int maxSize = maxSpriteSize > 0 ? maxSpriteSize : DEFAULT_SPRITE_SIZE;
        return Math.min(maxSize, Math.max(48, availableHeight - 8));
    }

    static int calculateHeroCenterX(int stageWidth) {
        int w = stageWidth > 0 ? stageWidth : DEFAULT_STAGE_WIDTH;
        return (int) (w * 0.25);
    }

    static int calculateMonsterCenterX(int stageWidth) {
        int w = stageWidth > 0 ? stageWidth : DEFAULT_STAGE_WIDTH;
        return (int) (w * 0.75);
    }

    static Rectangle calculateHeroSpriteBounds(
            int stageWidth, int stageHeight, int heroOffsetX, int maxSpriteSize) {
        int w = stageWidth > 0 ? stageWidth : DEFAULT_STAGE_WIDTH;
        int h = stageHeight > 0 ? stageHeight : DEFAULT_STAGE_HEIGHT;
        int groundY = calculateGroundY(h);
        int drawSpriteSize = calculateDrawSpriteSize(groundY, maxSpriteSize);
        int heroCenterX = calculateHeroCenterX(w);
        int heroX = heroCenterX - (drawSpriteSize / 2) + heroOffsetX;
        int heroY = groundY - drawSpriteSize;
        return new Rectangle(heroX, heroY, drawSpriteSize, drawSpriteSize);
    }

    static Rectangle calculateMonsterSpriteBounds(
            int stageWidth, int stageHeight, int monsterOffsetX, int maxSpriteSize) {
        int w = stageWidth > 0 ? stageWidth : DEFAULT_STAGE_WIDTH;
        int h = stageHeight > 0 ? stageHeight : DEFAULT_STAGE_HEIGHT;
        int groundY = calculateGroundY(h);
        int drawSpriteSize = calculateDrawSpriteSize(groundY, maxSpriteSize);
        int monsterCenterX = calculateMonsterCenterX(w);
        int monsterX = monsterCenterX - (drawSpriteSize / 2) + monsterOffsetX;
        int monsterY = groundY - drawSpriteSize;
        return new Rectangle(monsterX, monsterY, drawSpriteSize, drawSpriteSize);
    }

    static Point calculateProjectileLaunchPoint(
            Rectangle heroBounds, Rectangle monsterBounds, boolean isHeroAttacker, String attackerClass) {
        if (isHeroAttacker) {
            Rectangle bounds = heroBounds != null
                    ? heroBounds : new Rectangle(0, 0, DEFAULT_SPRITE_SIZE, DEFAULT_SPRITE_SIZE);
            int lx = bounds.x + (int) (bounds.width * 0.78f);
            int ly;
            if (attackerClass != null && (attackerClass.equalsIgnoreCase("Hero")
                    || attackerClass.equalsIgnoreCase("Archer"))) {
                ly = bounds.y + (int) (bounds.height * 0.44f);
            } else if (attackerClass != null && attackerClass.equalsIgnoreCase("Mage")) {
                ly = bounds.y + (int) (bounds.height * 0.40f);
            } else {
                ly = bounds.y + (int) (bounds.height * 0.48f);
            }
            return new Point(lx, ly);
        } else {
            Rectangle bounds = monsterBounds != null
                    ? monsterBounds : new Rectangle(0, 0, DEFAULT_SPRITE_SIZE, DEFAULT_SPRITE_SIZE);
            int lx = bounds.x + (int) (bounds.width * 0.22f);
            int ly = bounds.y + (int) (bounds.height * 0.48f);
            return new Point(lx, ly);
        }
    }

    static Point calculateProjectileTargetPoint(
            Rectangle heroBounds, Rectangle monsterBounds, boolean isHeroAttacker) {
        Rectangle bounds = isHeroAttacker
                ? (monsterBounds != null ? monsterBounds : new Rectangle(0, 0, DEFAULT_SPRITE_SIZE, DEFAULT_SPRITE_SIZE))
                : (heroBounds != null ? heroBounds : new Rectangle(0, 0, DEFAULT_SPRITE_SIZE, DEFAULT_SPRITE_SIZE));
        int tx = bounds.x + (int) (bounds.width * 0.50f);
        int ty = bounds.y + (int) (bounds.height * 0.50f);
        return new Point(tx, ty);
    }
}
