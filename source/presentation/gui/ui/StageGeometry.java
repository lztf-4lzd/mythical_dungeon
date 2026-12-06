package source.presentation.gui.ui;

import java.awt.Point;
import java.awt.Rectangle;

/**
 * Tiện ích tính toán hình học và tọa độ thuần túy cho sàn đấu chiến thuật,
 * tách biệt hoàn toàn khỏi bộ vẽ và bộ đếm thời gian hoạt ảnh.
 * Người phụ trách: Thành viên 4 (UI Pixel & Custom Components)
 */
final class StageGeometry {

    /** Chiều rộng sàn đấu mặc định (pixel). */
    private static final int DEFAULT_STAGE_WIDTH = 800;
    /** Chiều cao sàn đấu mặc định (pixel). */
    private static final int DEFAULT_STAGE_HEIGHT = 180;
    /** Kích thước khung chuẩn của một sprite chiến binh (pixel). */
    private static final int DEFAULT_SPRITE_SIZE = 72;

    /** Ngăn khởi tạo lớp tiện ích tĩnh. */
    private StageGeometry() {}

    /**
     * Tính tọa độ Y của đường mặt đất dựa trên chiều cao khung sàn đấu.
     */
    static int calculateGroundY(int stageHeight) {
        int h = stageHeight > 0 ? stageHeight : DEFAULT_STAGE_HEIGHT;
        return Math.max(h - 30, h * 3 / 4);
    }

    /**
     * Tính kích thước vẽ cơ sở của sprite dựa trên khoảng trống phía trên đường mặt đất.
     */
    static int calculateDrawSpriteSize(int groundY, int maxSpriteSize) {
        int availableHeight = groundY - 22;
        int maxSize = maxSpriteSize > 0 ? maxSpriteSize : DEFAULT_SPRITE_SIZE;
        return Math.min(maxSize, Math.max(48, availableHeight - 8));
    }

    /**
     * Tính tọa độ tâm ngang (X) của bệ đứng anh hùng (ở vị trí 25% chiều rộng sàn đấu).
     */
    static int calculateHeroCenterX(int stageWidth) {
        int w = stageWidth > 0 ? stageWidth : DEFAULT_STAGE_WIDTH;
        return (int) (w * 0.25);
    }

    /**
     * Tính tọa độ tâm ngang (X) của bệ đứng quái vật (ở vị trí 75% chiều rộng sàn đấu).
     */
    static int calculateMonsterCenterX(int stageWidth) {
        int w = stageWidth > 0 ? stageWidth : DEFAULT_STAGE_WIDTH;
        return (int) (w * 0.75);
    }

    /**
     * Trả về hình chữ nhật bao quanh sprite anh hùng trên sàn đấu (đã tính độ lệch hoạt ảnh).
     */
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

    /**
     * Trả về hình chữ nhật bao quanh sprite quái vật trên sàn đấu (đã tính độ lệch hoạt ảnh).
     */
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

    /**
     * Tính tọa độ điểm xuất phát của đạn (x, y) dựa trên khung bao của người tấn công và hệ nghề/hình dáng.
     *
     * @param heroBounds     khung bao sprite anh hùng
     * @param monsterBounds  khung bao sprite quái vật
     * @param isHeroAttacker {@code true} nếu anh hùng là người phóng đạn
     * @param attackerClass  tên hệ nghề hoặc lớp của người tấn công
     * @return điểm xuất phát của đạn
     */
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

    /**
     * Tính tọa độ điểm va chạm mục tiêu (x, y) tại tâm thân của chiến binh bị tấn công.
     *
     * @param heroBounds     khung bao sprite anh hùng
     * @param monsterBounds  khung bao sprite quái vật
     * @param isHeroAttacker {@code true} nếu anh hùng là người tấn công (mục tiêu là quái vật)
     * @return điểm đích của đạn trên thân mục tiêu
     */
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
