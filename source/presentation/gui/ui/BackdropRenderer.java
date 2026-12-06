package source.presentation.gui.ui;

import source.presentation.gui.asset.AssetRegistry;
import source.application.dungeon.FloorCatalog;
import source.application.view.CombatantView;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.Rectangle;
import java.awt.TexturePaint;
import java.awt.image.BufferedImage;

/**
 * Bộ kết xuất bối cảnh môi trường sàn đấu theo 4 chủ đề Hầm Ngục Phe Phái (Dark Fantasy):
 * {@code UNDEAD_CRYPT}, {@code ORC_STRONGHOLD}, {@code INFERNAL_ABYSS} và {@code DARK_CITADEL}.
 * Người phụ trách: Thành viên 4 (UI Pixel & Custom Components)
 */
class BackdropRenderer {

    // =========================================================================
    // Hằng số màu sắc mặc định (giữ tương thích)
    // =========================================================================

    /** Màu đỉnh phông nền sàn đấu mặc định. */
    static final Color STAGE_BG_TOP = new Color(13, 14, 21);
    /** Màu bóng đổ tiếp đất dưới chân chiến binh. */
    private static final Color SHADOW_COLOR = new Color(0, 0, 0, 140);

    /** Màu hào quang nền dưới chân anh hùng khi tới lượt. */
    private static final Color HERO_TURN_GLOW = new Color(74, 144, 226, 75);
    /** Màu vòng tròn chỉ báo dưới chân anh hùng khi tới lượt. */
    private static final Color HERO_TURN_RING = new Color(74, 144, 226, 190);
    /** Màu hào quang nền dưới chân quái vật khi tới lượt. */
    private static final Color MONSTER_TURN_GLOW = new Color(224, 86, 96, 75);
    /** Màu vòng tròn chỉ báo dưới chân quái vật khi tới lượt. */
    private static final Color MONSTER_TURN_RING = new Color(224, 86, 96, 190);

    // =========================================================================
    // Mã tài nguyên ảnh nền hầm ngục phe phái (resources/assets/ui/manifest.json)
    // =========================================================================

    /** Mã tài nguyên ảnh nền Hầm Mộ Bất Tử (Undead Crypt). */
    private static final String BG_DUNGEON_UNDEAD = "bg_dungeon_undead";
    /** Mã tài nguyên ảnh nền Pháo Đài Orc (Orc Stronghold). */
    private static final String BG_DUNGEON_ORC = "bg_dungeon_orc";
    /** Mã tài nguyên ảnh nền Vực Thẳm Địa Ngục (Infernal Abyss). */
    private static final String BG_DUNGEON_INFERNAL = "bg_dungeon_infernal";
    /** Mã tài nguyên ảnh nền Thành Nội Hắc Ám (Dark Citadel). */
    private static final String BG_DUNGEON_CITADEL = "bg_dungeon_citadel";

    /** Họa tiết dither 2x2 kiểu retro giúp phá vỡ các mảng màu phẳng đơn điệu. */
    private static final TexturePaint DITHER_TEXTURE;
    static {
        BufferedImage tile = new BufferedImage(2, 2, BufferedImage.TYPE_INT_ARGB);
        tile.setRGB(0, 0, 0x00000000);
        tile.setRGB(1, 1, 0x00000000);
        tile.setRGB(1, 0, 0x1A000000); // Điểm ảnh tối 10%
        tile.setRGB(0, 1, 0x1A000000);
        DITHER_TEXTURE = new TexturePaint(tile, new Rectangle(0, 0, 2, 2));
    }

    // =========================================================================
    // Chủ đề môi trường theo phe phái
    // =========================================================================

    /**
     * Bảng màu môi trường tương ứng với 4 hầm ngục phe phái.
     */
    private enum EnvironmentTheme {
        /** Hầm Mộ Bất Tử: ánh trăng xanh lạnh, tường gạch cổ và sương mù mặt đất. */
        UNDEAD_CRYPT(
                new Color(10, 16, 20),
                new Color(18, 28, 32),
                new Color(30, 48, 52),
                new Color(42, 62, 68),
                new Color(22, 32, 36),
                new Color(12, 18, 22),
                new Color(70, 110, 115),
                new Color(80, 160, 150, 40)
        ),
        /** Pháo Đài Orc: ánh đuốc rực cháy, đá thô tán đinh sắt và khói chiến trường. */
        ORC_STRONGHOLD(
                new Color(22, 16, 14),
                new Color(36, 24, 18),
                new Color(54, 38, 28),
                new Color(72, 50, 36),
                new Color(38, 26, 20),
                new Color(24, 16, 12),
                new Color(130, 90, 60),
                new Color(220, 120, 50, 45)
        ),
        /** Vực Thẳm Địa Ngục: ánh dung nham đỏ rực, khe nứt hắc diện thạch và tàn lửa. */
        INFERNAL_ABYSS(
                new Color(26, 10, 12),
                new Color(44, 16, 18),
                new Color(64, 24, 26),
                new Color(82, 30, 32),
                new Color(42, 16, 18),
                new Color(26, 10, 12),
                new Color(150, 50, 50),
                new Color(240, 70, 50, 50)
        ),
        /** Thành Nội Hắc Ám: không khí tím hư không, cổ ngữ ma thuật và sàn đá bóng. */
        DARK_CITADEL(
                new Color(16, 12, 24),
                new Color(28, 20, 42),
                new Color(46, 32, 68),
                new Color(64, 44, 92),
                new Color(32, 22, 48),
                new Color(18, 12, 28),
                new Color(110, 80, 150),
                new Color(160, 90, 230, 45)
        );

        /** Màu đỉnh phông nền. */
        private Color bgTop;
        /** Màu đáy phông nền. */
        private Color bgBottom;
        /** Màu mạch vữa tường đá. */
        private Color wallMortar;
        /** Màu bề mặt sàn đá. */
        private Color floorSurface;
        /** Màu thân sàn đá. */
        private Color floorBody;
        /** Màu khe gạch lát sàn. */
        private Color floorTick;
        /** Màu viền sáng mép sàn. */
        private Color floorHighlight;
        /** Màu sương mù / ánh sáng môi trường sát mặt sàn. */
        private Color ambientAura;

        EnvironmentTheme(Color bgTop, Color bgBottom, Color wallMortar,
                         Color floorSurface, Color floorBody, Color floorTick,
                         Color floorHighlight, Color ambientAura) {
            this.bgTop = bgTop;
            this.bgBottom = bgBottom;
            this.wallMortar = wallMortar;
            this.floorSurface = floorSurface;
            this.floorBody = floorBody;
            this.floorTick = floorTick;
            this.floorHighlight = floorHighlight;
            this.ambientAura = ambientAura;
        }
    }

    /** Chủ đề môi trường đang được áp dụng. */
    private EnvironmentTheme currentTheme = EnvironmentTheme.UNDEAD_CRYPT;

    /**
     * Ánh xạ trực tiếp loại hầm ngục ({@link FloorCatalog.DungeonType}) sang chủ đề môi trường.
     */
    void setThemeFromDungeon(FloorCatalog.DungeonType dungeonType) {
        if (dungeonType == null) {
            return;
        }
        switch (dungeonType) {
            case UNDEAD_CRYPT -> this.currentTheme = EnvironmentTheme.UNDEAD_CRYPT;
            case ORC_STRONGHOLD -> this.currentTheme = EnvironmentTheme.ORC_STRONGHOLD;
            case INFERNAL_ABYSS -> this.currentTheme = EnvironmentTheme.INFERNAL_ABYSS;
            case DARK_CITADEL -> this.currentTheme = EnvironmentTheme.DARK_CITADEL;
        }
    }

    /**
     * Suy luận chủ đề môi trường phe phái dựa trên tên hoặc lớp của quái vật.
     */
    void setThemeFromMonster(CombatantView monster) {
        if (monster == null) {
            return;
        }
        String name = monster.getDisplayName() != null
                ? monster.getDisplayName().toLowerCase(java.util.Locale.ROOT) : "";
        String cls = monster.getClassName() != null
                ? monster.getClassName().toLowerCase(java.util.Locale.ROOT) : "";

        if (name.contains("orc") || name.contains("werebear") || name.contains("werewolf")
                || name.contains("minotaur") || cls.contains("orc") || cls.equals("bat")) {
            this.currentTheme = EnvironmentTheme.ORC_STRONGHOLD;
        } else if (name.contains("hell") || name.contains("flame") || name.contains("lava")
                || name.contains("imp") || name.contains("demon") || name.contains("fiend")
                || name.contains("succubus") || name.contains("obsidian") || cls.contains("demon")) {
            this.currentTheme = EnvironmentTheme.INFERNAL_ABYSS;
        } else if (name.contains("knight") || name.contains("dread cavalier") || name.contains("warlock")
                || name.contains("eyeball") || name.contains("ocular") || name.contains("slime")
                || name.contains("blood") || cls.contains("black_knight")) {
            this.currentTheme = EnvironmentTheme.DARK_CITADEL;
        } else {
            this.currentTheme = EnvironmentTheme.UNDEAD_CRYPT;
        }
    }

    /**
     * Phân giải mã tài nguyên ảnh nền trong manifest cho một chủ đề môi trường cho trước.
     */
    private static String getDungeonBackgroundAssetId(EnvironmentTheme theme) {
        if (theme == null) {
            return BG_DUNGEON_UNDEAD;
        }
        return switch (theme) {
            case UNDEAD_CRYPT -> BG_DUNGEON_UNDEAD;
            case ORC_STRONGHOLD -> BG_DUNGEON_ORC;
            case INFERNAL_ABYSS -> BG_DUNGEON_INFERNAL;
            case DARK_CITADEL -> BG_DUNGEON_CITADEL;
        };
    }

    /**
     * Vẽ phông nền sàn đấu: ưu tiên ảnh nền hầm ngục phe phái, sau đó đến ảnh nền chung
     * hoặc vẽ kiến trúc đá bằng mã nguồn kèm lớp phủ dither và sương mù.
     */
    void renderBackground(Graphics2D g2d, int w, int groundY, BufferedImage backgroundSprite) {
        if (g2d == null || w <= 0 || groundY <= 0) {
            return;
        }

        // 1. Ưu tiên ảnh nền hầm ngục phe phái từ manifest UI
        String factionBgId = getDungeonBackgroundAssetId(currentTheme);
        if (AssetRegistry.hasUiAsset(factionBgId)) {
            BufferedImage factionBg = AssetRegistry.getUiImage(factionBgId);
            if (factionBg != null) {
                g2d.drawImage(factionBg, 0, 0, w, groundY, null);
                renderAmbientLightingOverlay(g2d, w, groundY);
                return;
            }
        }

        // 2. Ảnh nền ngục tối chung
        if (backgroundSprite != null) {
            g2d.drawImage(backgroundSprite, 0, 0, w, groundY, null);
            renderAmbientLightingOverlay(g2d, w, groundY);
            return;
        }

        // 3. Dự phòng: vẽ kiến trúc hầm ngục bằng mã nguồn + dither retro
        Paint oldPaint = g2d.getPaint();
        g2d.setPaint(new GradientPaint(0, 0, currentTheme.bgTop, 0, groundY, currentTheme.bgBottom));
        g2d.fillRect(0, 0, w, groundY);
        g2d.setPaint(oldPaint);

        switch (currentTheme) {
            case UNDEAD_CRYPT -> renderUndeadCryptDetails(g2d, w, groundY);
            case ORC_STRONGHOLD -> renderOrcStrongholdDetails(g2d, w, groundY);
            case INFERNAL_ABYSS -> renderInfernalAbyssDetails(g2d, w, groundY);
            case DARK_CITADEL -> renderDarkCitadelDetails(g2d, w, groundY);
        }

        renderDitherOverlay(g2d, w, groundY);
        renderAmbientLightingOverlay(g2d, w, groundY);
    }

    /** Phủ lớp họa tiết dither 2x2 lên toàn bộ vùng phông nền. */
    private void renderDitherOverlay(Graphics2D g2d, int w, int groundY) {
        Paint oldPaint = g2d.getPaint();
        g2d.setPaint(DITHER_TEXTURE);
        g2d.fillRect(0, 0, w, groundY);
        g2d.setPaint(oldPaint);
    }

    /** Vẽ lưới mạch vữa tường gạch so le theo kích thước viên gạch cho trước. */
    private void renderBrickWall(Graphics2D g2d, int w, int groundY, int rowHeight, int brickWidth) {
        g2d.setColor(currentTheme.wallMortar);
        int row = 0;
        for (int y = rowHeight; y < groundY; y += rowHeight) {
            g2d.drawLine(0, y, w, y);
            int offset = (row % 2 == 0) ? 0 : brickWidth / 2;
            for (int x = offset; x < w; x += brickWidth) {
                g2d.drawLine(x, y - rowHeight, x, y);
            }
            row++;
        }
    }

    /** Vẽ chi tiết tường gạch cổ, quầng trăng lạnh và cột đá cho Hầm Mộ Bất Tử. */
    private void renderUndeadCryptDetails(Graphics2D g2d, int w, int groundY) {
        renderBrickWall(g2d, w, groundY, 22, 44);
        g2d.setColor(new Color(90, 150, 160, 40));
        g2d.fillOval(w / 2 - 42, 12, 84, 84);
        g2d.setColor(new Color(22, 34, 38));
        g2d.fillRect(w / 6 - 10, 0, 20, groundY);
        g2d.fillRect(w * 5 / 6 - 10, 0, 20, groundY);
    }
    /** Vẽ khối đá thô tán đinh sắt và ánh đuốc treo tường cho Pháo Đài Orc. */
    private void renderOrcStrongholdDetails(Graphics2D g2d, int w, int groundY) {
        renderBrickWall(g2d, w, groundY, 26, 52);
        Color torchGlow = new Color(240, 140, 45, 55);
        renderTorchLight(g2d, w / 5, Math.max(36, groundY / 2), torchGlow);
        renderTorchLight(g2d, w * 4 / 5, Math.max(36, groundY / 2), torchGlow);
    }

    /** Vẽ vách đá bazan núi lửa, ánh nhiệt dung nham và mạch nứt cho Vực Thẳm Địa Ngục. */
    private void renderInfernalAbyssDetails(Graphics2D g2d, int w, int groundY) {
        renderBrickWall(g2d, w, groundY, 24, 48);
        g2d.setColor(new Color(255, 85, 40, 90));
        g2d.drawLine(w / 4, groundY, w / 4 + 14, groundY - 36);
        g2d.drawLine(w * 3 / 4, groundY, w * 3 / 4 - 18, groundY - 42);
        Color lavaGlow = new Color(255, 75, 35, 60);
        renderTorchLight(g2d, w / 2, Math.max(32, groundY / 2), lavaGlow);
    }

    /** Vẽ tường đá gothic, vòm cung ma thuật và cầu sáng tím cho Thành Nội Hắc Ám. */
    private void renderDarkCitadelDetails(Graphics2D g2d, int w, int groundY) {
        renderBrickWall(g2d, w, groundY, 20, 40);
        g2d.setColor(new Color(140, 85, 220, 50));
        g2d.drawArc(w / 2 - 50, 10, 100, Math.max(40, groundY - 10), 0, 180);
        renderTorchLight(g2d, w / 4, Math.max(36, groundY / 2), new Color(165, 95, 240, 55));
        renderTorchLight(g2d, w * 3 / 4, Math.max(36, groundY / 2), new Color(165, 95, 240, 55));
    }

    /** Vẽ ngọn đuốc treo tường và quầng sáng xung quanh. */
    private void renderTorchLight(Graphics2D g2d, int cx, int cy, Color glow) {
        g2d.setColor(glow);
        g2d.fillOval(cx - 30, cy - 30, 60, 60);
        g2d.setColor(new Color(255, 200, 100, 160));
        g2d.fillRect(cx - 2, cy - 4, 4, 8);
        g2d.setColor(new Color(80, 50, 30));
        g2d.fillRect(cx - 3, cy + 4, 6, 8);
    }

    /** Vẽ lớp sương mù / hào quang môi trường sát mặt sàn. */
    private void renderAmbientLightingOverlay(Graphics2D g2d, int w, int groundY) {
        Paint oldPaint = g2d.getPaint();
        int mistTop = Math.max(0, groundY - 28);
        GradientPaint mistGrad = new GradientPaint(
                0, mistTop, new Color(0, 0, 0, 0),
                0, groundY, currentTheme.ambientAura);
        g2d.setPaint(mistGrad);
        g2d.fillRect(0, mistTop, w, groundY - mistTop);
        g2d.setPaint(oldPaint);
    }

    // =========================================================================
    // Kết xuất mặt sàn
    // =========================================================================

    /**
     * Vẽ mặt sàn đá của đấu trường từ tọa độ {@code groundY} xuống đáy khung vẽ.
     */
    void renderFloor(Graphics2D g2d, int w, int h, int groundY) {
        if (g2d == null || w <= 0 || h <= groundY) {
            return;
        }
        g2d.setColor(currentTheme.floorHighlight);
        g2d.drawLine(0, groundY, w, groundY);
        g2d.setColor(currentTheme.floorSurface);
        g2d.fillRect(0, groundY + 1, w, 3);

        int bodyY = groundY + 4;
        if (h > bodyY) {
            g2d.setColor(currentTheme.floorBody);
            g2d.fillRect(0, bodyY, w, h - bodyY);
            g2d.setColor(currentTheme.floorTick);
            for (int x = 32; x < w; x += 48) {
                g2d.drawLine(x, bodyY, x - 8, h);
            }
        }
    }

    /**
     * Vẽ bóng đổ tiếp đất và vòng hào quang chỉ báo lượt đánh theo kích thước hiển thị riêng của từng bên.
     */
    void renderPedestalsAndShadows(Graphics2D g2d, int heroCenterX, int monsterCenterX,
                                   int groundY, int heroDrawSize, int monsterDrawSize,
                                   boolean isGameOver, boolean isPlayerTurn) {
        if (g2d == null) {
            return;
        }
        g2d.setColor(SHADOW_COLOR);
        int heroShadowW = Math.max(48, (int) (heroDrawSize * 0.72));
        int monsterShadowW = Math.max(48, (int) (monsterDrawSize * 0.72));
        g2d.fillOval(heroCenterX - (heroShadowW / 2), groundY - 5, heroShadowW, 10);
        g2d.fillOval(monsterCenterX - (monsterShadowW / 2), groundY - 5, monsterShadowW, 10);

        if (!isGameOver) {
            int cx = isPlayerTurn ? heroCenterX : monsterCenterX;
            int ringW = (isPlayerTurn ? heroShadowW : monsterShadowW) + 12;
            int ringH = 14;
            g2d.setColor(isPlayerTurn ? HERO_TURN_GLOW : MONSTER_TURN_GLOW);
            g2d.fillOval(cx - ringW / 2, groundY - ringH / 2, ringW, ringH);

            java.awt.Stroke oldStroke = g2d.getStroke();
            g2d.setStroke(new BasicStroke(1.5f));
            g2d.setColor(isPlayerTurn ? HERO_TURN_RING : MONSTER_TURN_RING);
            g2d.drawOval(cx - ringW / 2, groundY - ringH / 2, ringW, ringH);
            g2d.setStroke(oldStroke);
        }
    }
}
