package source.presentation.gui.ui;

import source.presentation.gui.animation.FrameAnimation;
import source.application.view.CombatantView;
import source.application.view.EffectView;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * Bộ kết xuất chiến binh (anh hùng và quái vật) trên sàn đấu với nội suy pixel art
 * nearest-neighbor, chọn khung hoạt ảnh, thanh HUD mini trên đầu và bảng tên dưới sàn.
 * Người phụ trách: Thành viên 4 (UI Pixel & Custom Components)
 */
class CombatantRenderer {

    /**
     * Tạo bản sao ảnh màu trắng giữ nguyên kênh alpha để làm hiệu ứng chớp sáng khi trúng đòn.
     *
     * @param source ảnh sprite gốc
     * @return ảnh bóng trắng dùng cho hiệu ứng hit flash
     */
    static BufferedImage createTintedFlashImage(BufferedImage source) {
        if (source == null) {
            return null;
        }
        int w = source.getWidth();
        int h = source.getHeight();
        BufferedImage tinted = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = source.getRGB(x, y);
                int alpha = (argb >>> 24) & 0xFF;
                if (alpha > 0) {
                    tinted.setRGB(x, y, (alpha << 24) | 0x00FFFFFF);
                }
            }
        }
        return tinted;
    }

    /** Chọn khung hoạt ảnh đang hoạt động theo ưu tiên: Death > Hurt > Attack > Idle > Static. */
    private static BufferedImage selectActiveFrame(
            CombatantView combatant,
            BufferedImage staticSprite,
            FrameAnimation hurtAnim,
            FrameAnimation attackAnim,
            FrameAnimation idleAnim,
            FrameAnimation deathAnim) {
        if (combatant != null && combatant.getCurrentHp() <= 0
                && deathAnim != null && deathAnim.getCurrentFrame() != null) {
            return deathAnim.getCurrentFrame();
        }
        if (hurtAnim != null && !hurtAnim.isFinished() && hurtAnim.getCurrentFrame() != null) {
            return hurtAnim.getCurrentFrame();
        }
        if (attackAnim != null && !attackAnim.isFinished() && attackAnim.getCurrentFrame() != null) {
            return attackAnim.getCurrentFrame();
        }
        if (idleAnim != null && idleAnim.getCurrentFrame() != null) {
            return idleAnim.getCurrentFrame();
        }
        return staticSprite;
    }

    /** Phủ lớp ảnh bóng trắng hit-flash theo cường độ alpha và khôi phục Composite gốc. */
    private void renderHitFlash(Graphics2D g2d, BufferedImage flashSprite, float alpha,
                                int x, int y, int w, int h) {
        if (flashSprite == null || alpha <= 0.01f) {
            return;
        }
        Composite oldComposite = g2d.getComposite();
        float clamped = Math.max(0.0f, Math.min(1.0f, alpha));
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, clamped));
        g2d.drawImage(flashSprite, x, y, w, h, null);
        g2d.setComposite(oldComposite);
    }

    /**
     * Vẽ sprite anh hùng và quái vật theo kích thước đích riêng biệt, ưu tiên hoạt ảnh
     * theo thứ tự: Death &gt; Hurt &gt; Attack &gt; Idle &gt; Static, kèm lớp chớp sáng trúng đòn.
     */
    void renderCombatants(Graphics2D g2d,
                                 CombatantView hero,
                                 CombatantView monster,
                                 BufferedImage heroSprite,
                                 BufferedImage monsterSprite,
                                 BufferedImage heroFlashSprite,
                                 BufferedImage monsterFlashSprite,
                                 FrameAnimation heroHurtAnimation,
                                 FrameAnimation heroAttackAnimation,
                                 FrameAnimation heroIdleAnimation,
                                 FrameAnimation heroDeathAnimation,
                                 FrameAnimation monsterHurtAnimation,
                                 FrameAnimation monsterAttackAnimation,
                                 FrameAnimation monsterIdleAnimation,
                                 FrameAnimation monsterDeathAnimation,
                                 float heroFlashAlpha,
                                 float monsterFlashAlpha,
                                 int heroX,
                                 int heroY,
                                 int monsterX,
                                 int monsterY,
                                 int heroDrawW,
                                 int heroDrawH,
                                 int monsterDrawW,
                                 int monsterDrawH) {
        if (g2d == null) {
            return;
        }
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        BufferedImage drawHero = selectActiveFrame(
                hero, heroSprite, heroHurtAnimation, heroAttackAnimation, heroIdleAnimation, heroDeathAnimation);
        if (drawHero != null) {
            g2d.drawImage(drawHero, heroX, heroY, heroDrawW, heroDrawH, null);
            renderHitFlash(g2d, heroFlashSprite, heroFlashAlpha, heroX, heroY, heroDrawW, heroDrawH);
        }

        BufferedImage drawMonster = selectActiveFrame(
                monster, monsterSprite, monsterHurtAnimation, monsterAttackAnimation, monsterIdleAnimation, monsterDeathAnimation);
        if (drawMonster != null) {
            g2d.drawImage(drawMonster, monsterX, monsterY, monsterDrawW, monsterDrawH, null);
            renderHitFlash(g2d, monsterFlashSprite, monsterFlashAlpha, monsterX, monsterY, monsterDrawW, monsterDrawH);
        }
    }

    /**
     * Vẽ thanh HUD mini trên đầu, chỉ báo lượt đánh và bảng tên dưới sàn cho cả hai chiến binh.
     */
    void renderTurnIndicatorsAndBadges(Graphics2D g2d,
                                             CombatantView hero,
                                             CombatantView monster,
                                             boolean isGameOver,
                                             boolean isPlayerTurn,
                                             int heroCenterX,
                                             int monsterCenterX,
                                             int heroY,
                                             int monsterY,
                                             int groundY) {
                if (g2d == null) {
            return;
        }
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int heroOverheadTopY = Math.max(26, heroY - 28);
        int monsterOverheadTopY = Math.max(26, monsterY - 28);

        if (hero != null && hero.getCurrentHp() > 0) {
            renderCombatantOverheadHUD(g2d, hero, heroCenterX, heroOverheadTopY, true);
        }
        if (monster != null && monster.getCurrentHp() > 0) {
            renderCombatantOverheadHUD(g2d, monster, monsterCenterX, monsterOverheadTopY, false);
        }

        if (!isGameOver) {
            int activeCx = isPlayerTurn ? heroCenterX : monsterCenterX;
            int activeTopY = isPlayerTurn ? heroOverheadTopY : monsterOverheadTopY;
            g2d.setFont(Theme.FONT_CAPTION_BOLD);
            g2d.setColor(isPlayerTurn ? Theme.GOLD_BRIGHT : Theme.RUBY_BRIGHT);
            drawCenteredString(g2d, "▼", activeCx, Math.max(12, activeTopY - 12));
        }

        renderCombatantFloorNameplate(g2d, hero, true, heroCenterX, groundY, !isGameOver && isPlayerTurn);
        renderCombatantFloorNameplate(g2d, monster, false, monsterCenterX, groundY, !isGameOver && !isPlayerTurn);
    }

    /**
     * Vẽ cụm HUD mini trên đầu chiến binh gồm thanh HP, lớp phủ Khiên, thanh Stamina và huy hiệu hiệu ứng.
     */
    private void renderCombatantOverheadHUD(Graphics2D g2d, CombatantView combatant, int centerX, int topY, boolean isHero) {
        int barWidth = 68;
        int barHeight = 5;
        int x = centerX - (barWidth / 2);

        g2d.setColor(new Color(20, 22, 30, 210));
        g2d.fillRect(x - 1, topY - 1, barWidth + 2, barHeight + 2);

        double hpRatio = Math.max(0.0, Math.min(1.0,
                (double) combatant.getCurrentHp() / Math.max(1, combatant.getMaxHp())));
        int hpW = (int) Math.round(barWidth * hpRatio);
        g2d.setColor(isHero ? Theme.HP_BAR : Theme.HP_BAR_MONSTER);
        if (hpW > 0) {
            g2d.fillRect(x, topY, hpW, barHeight);
        }

        if (combatant.getShield() > 0) {
            double shieldRatio = Math.min(1.0,
                    (double) combatant.getShield() / Math.max(1, combatant.getMaxHp()));
            int shieldW = Math.max(2, (int) Math.round(barWidth * shieldRatio));
            g2d.setColor(Theme.SHIELD_BAR);
            g2d.fillRect(x, topY, shieldW, 2);
        }

        int staY = topY + barHeight + 2;
        int staH = 3;
        g2d.setColor(new Color(20, 22, 30, 200));
        g2d.fillRect(x - 1, staY - 1, barWidth + 2, staH + 2);
        double staRatio = Math.max(0.0, Math.min(1.0,
                (double) combatant.getCurrentSta() / Math.max(1, combatant.getMaxSta())));
        int staW = (int) Math.round(barWidth * staRatio);
        g2d.setColor(isHero ? Theme.STA_BAR : Theme.STA_BAR_MONSTER);
        if (staW > 0) {
            g2d.fillRect(x, staY, staW, staH);
        }

        List<EffectView> effects = combatant.getActiveEffects();
        if (effects != null && !effects.isEmpty()) {
            int count = Math.min(5, effects.size());
            int pipSize = 6;
            int gap = 2;
            int totalW = count * pipSize + (count - 1) * gap;
            int startX = centerX - totalW / 2;
            int pipY = topY - pipSize - 3;
            for (int i = 0; i < count; i++) {
                EffectView eff = effects.get(i);
                int px = startX + i * (pipSize + gap);
                g2d.setColor(Color.BLACK);
                g2d.fillRect(px - 1, pipY - 1, pipSize + 2, pipSize + 2);
                g2d.setColor(Theme.getEffectColor(eff != null ? eff.getType() : null));
                g2d.fillRect(px, pipY, pipSize, pipSize);
            }
        }    
    }

    /**
     * Định dạng nhãn tên hiển thị trên bảng tên sàn đấu của quái vật.
     */
    private static String formatMonsterPlate(CombatantView monster) {
        if (monster == null) {
            return "";
        }
        String display = monster.getDisplayName();
        if (display != null && !display.isEmpty()) {
            return display;
        }
        return monster.getName() != null ? monster.getName() : "";
    }

    /**
     * Vẽ bảng tên bo tròn căn giữa dưới chân chiến binh trên mặt sàn đấu.
     */
    private void renderCombatantFloorNameplate(Graphics2D g2d, CombatantView combatant, boolean isHero, int centerX, int groundY, boolean isActiveTurn) {
        if (combatant == null) {
            return;
        }
        String name = isHero
                ? combatant.getName() + " [Lvl " + combatant.getLevel() + " " + combatant.getClassName() + "]"
                : formatMonsterPlate(combatant);
        if (name == null || name.isEmpty()) {
            return;
        }

        g2d.setFont(Theme.FONT_CAPTION_BOLD);
        FontMetrics fm = g2d.getFontMetrics();
        int textW = fm.stringWidth(name);
        int boxW = textW + 14;
        int boxH = 18;
        int boxX = centerX - (boxW / 2);
        int boxY = groundY + 6;

        g2d.setColor(new Color(14, 15, 22, 215));
        g2d.fillRect(boxX, boxY, boxW, boxH);

        Stroke oldStroke = g2d.getStroke();
        g2d.setStroke(new BasicStroke(isActiveTurn ? 1.5f : 1.0f));
        g2d.setColor(isActiveTurn ? Theme.BORDER_GOLD : (isHero ? Theme.BORDER_HERO : Theme.BORDER_MONSTER));
        g2d.drawRect(boxX, boxY, boxW, boxH);
        g2d.setStroke(oldStroke);

        g2d.setColor(isActiveTurn ? Theme.GOLD_BRIGHT : Theme.TEXT_PRIMARY);
        drawCenteredString(g2d, name, centerX, boxY + ((boxH + fm.getAscent() - fm.getDescent()) / 2));
    }

    /**
     * Vẽ chuỗi văn bản căn giữa theo tọa độ ngang {@code centerX}.
     */
    private void drawCenteredString(Graphics2D g2d, String text, int centerX, int y) {
         if (text == null || text.isEmpty()) {
            return;
        }
        FontMetrics fm = g2d.getFontMetrics();
        int strWidth = fm.stringWidth(text);
        g2d.drawString(text, centerX - (strWidth / 2), y);
    }
}
