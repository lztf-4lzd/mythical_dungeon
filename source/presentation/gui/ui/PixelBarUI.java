package source.presentation.gui.ui;

import source.presentation.gui.asset.AssetProvider;
import source.presentation.gui.asset.AssetRegistry;

import javax.swing.JComponent;
import javax.swing.JProgressBar;
import javax.swing.plaf.basic.BasicProgressBarUI;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/**
 * Giao diện thanh tiến trình pixel art 16-bit hỗ trợ khung 9-slice, dải lấp đầy có họa tiết,
 * nội suy nearest-neighbor và chế độ vẽ dự phòng bằng mã nguồn.
 * Người phụ trách: Thành viên 4 (UI Pixel & Custom Components)
 */
class PixelBarUI extends BasicProgressBarUI {

    /** Bộ vẽ 9-slice cho khung viền thanh tiến trình. */
    private NineSlicePainter framePainter;
    /** Ảnh họa tiết lấp đầy bên trong thanh tiến trình. */
    private BufferedImage fillImage;

    /** Màu lấp đầy dự phòng khi không dùng ảnh. */
    private Color fallbackFillColor = Theme.HP_BAR;
    /** Màu nền rãnh dự phòng khi không dùng ảnh. */
    private Color fallbackTrackColor = Theme.HP_BAR_BG;
    /** Màu viền dự phòng khi không dùng ảnh. */
    private Color fallbackBorderColor = Theme.BORDER_NORMAL;

    /**
     * Khởi tạo giao diện thanh tiến trình từ mã tài nguyên khung và dải lấp đầy.
     *
     * @param frameAssetId  mã tài nguyên khung 9-slice
     * @param fillAssetId   mã tài nguyên dải lấp đầy
     * @param fallbackFill  màu lấp đầy dự phòng
     * @param fallbackTrack màu nền rãnh dự phòng
     */
    PixelBarUI(String frameAssetId, String fillAssetId, Color fallbackFill, Color fallbackTrack) {
        this.fallbackFillColor = fallbackFill != null ? fallbackFill : Theme.HP_BAR;
        this.fallbackTrackColor = fallbackTrack != null ? fallbackTrack : Theme.HP_BAR_BG;
        if (frameAssetId != null) {
            AssetProvider.UiAsset asset = AssetRegistry.getUiAsset(frameAssetId);
            BufferedImage frameImg = AssetRegistry.getUiImage(frameAssetId);
            if (frameImg != null && asset != null) {
                int top = asset.hasSliceInsets() ? asset.computeImageSliceTop(frameImg.getWidth()) : 2;
                int left = asset.hasSliceInsets() ? asset.computeImageSliceLeft(frameImg.getWidth()) : 2;
                int bottom = asset.hasSliceInsets() ? asset.computeImageSliceBottom(frameImg.getHeight()) : 2;
                int right = asset.hasSliceInsets() ? asset.computeImageSliceRight(frameImg.getWidth()) : 2;
                this.framePainter = new NineSlicePainter(frameImg, top, left, bottom, right);
            }
        }
        if (fillAssetId != null) {
            this.fillImage = AssetRegistry.getUiImage(fillAssetId);
        }
    }

    @Override
    protected void paintDeterminate(Graphics g, JComponent c) {
        JProgressBar bar = (JProgressBar) c;
        int w = bar.getWidth();
        int h = bar.getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        double percent = Math.max(0.0, Math.min(1.0, bar.getPercentComplete()));

        Graphics2D g2d = (Graphics2D) g.create();
        try {
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

            if (framePainter != null || fillImage != null) {
                paintSkinned(g2d, bar, percent, w, h);
            } else {
                paintFallback(g2d, bar, percent, w, h);
            }

            if (bar.isStringPainted()) {
                paintString(g2d, bar, w, h);
            }
        } finally {
            g2d.dispose();
        }
    }

    /** Vẽ thanh tiến trình bằng tài nguyên ảnh skinning. */
    private void paintSkinned(Graphics2D g2d, JProgressBar bar, double percent, int w, int h) {
        if (framePainter != null) {
            framePainter.paint(g2d, 0, 0, w, h, true);
        } else {
            Color track = bar.getBackground() != null ? bar.getBackground() : fallbackTrackColor;
            g2d.setColor(track);
            g2d.fillRect(0, 0, w, h);
        }

        int insetX = framePainter != null ? Math.min(framePainter.getLeft(), Math.max(1, w / 6)) : 2;
        int insetY = framePainter != null ? Math.min(framePainter.getTop(), Math.max(1, h / 4)) : 2;
        int innerW = Math.max(0, w - insetX * 2);
        int innerH = Math.max(0, h - insetY * 2);
        int fillW = (int) Math.round(innerW * percent);

        if (fillW > 0 && innerH > 0) {
            if (fillImage != null) {
                int srcW = Math.max(1, (int) Math.round(fillImage.getWidth() * percent));
                g2d.drawImage(
                        fillImage,
                        insetX, insetY, insetX + fillW, insetY + innerH,
                        0, 0, srcW, fillImage.getHeight(),
                        null);
            } else {
                Color fill = bar.getForeground() != null ? bar.getForeground() : fallbackFillColor;
                g2d.setColor(fill);
                g2d.fillRect(insetX, insetY, fillW, innerH);
                if (innerH >= 3) {
                    g2d.setColor(new Color(255, 255, 255, 65));
                    g2d.fillRect(insetX, insetY, fillW, 1);
                }
            }
        }
    }

    /** Vẽ thanh tiến trình bằng màu thuần khi tắt skinning hoặc thiếu ảnh. */
    private void paintFallback(Graphics2D g2d, JProgressBar bar, double percent, int w, int h) {
        Color track = fallbackTrackColor != null ? fallbackTrackColor
                : (bar.getBackground() != null ? bar.getBackground() : Theme.BG_DARKEST);
        Color fill = fallbackFillColor != null ? fallbackFillColor
                : (bar.getForeground() != null ? bar.getForeground() : Theme.HP_BAR);

        g2d.setColor(track);
        g2d.fillRect(0, 0, w, h);

        int innerX = 2;
        int innerY = 2;
        int innerW = Math.max(0, w - 4);
        int innerH = Math.max(0, h - 4);
        int fillW = (int) Math.round(innerW * percent);

        if (fillW > 0 && innerH > 0) {
            g2d.setColor(fill);
            g2d.fillRect(innerX, innerY, fillW, innerH);
            if (innerH >= 3) {
                g2d.setColor(new Color(255, 255, 255, 70));
                g2d.fillRect(innerX, innerY, fillW, 1);
            }
            g2d.setColor(new Color(0, 0, 0, 45));
            for (int segX = innerX + 8; segX < innerX + fillW; segX += 8) {
                g2d.drawLine(segX, innerY, segX, innerY + innerH - 1);
            }
        }

        g2d.setColor(Color.BLACK);
        g2d.drawRect(0, 0, w - 1, h - 1);
        if (w > 2 && h > 2) {
            g2d.setColor(fallbackBorderColor);
            g2d.drawRect(1, 1, w - 3, h - 3);
        }
    }

    /** Vẽ chuỗi thông số có viền bóng đổ nằm giữa thanh tiến trình. */
    private void paintString(Graphics2D g2d, JProgressBar bar, int w, int h) {
        String text = bar.getString();
        if (text == null || text.isEmpty()) {
            return;
        }
        g2d.setFont(bar.getFont() != null ? bar.getFont() : Theme.FONT_CAPTION_BOLD);
        FontMetrics fm = g2d.getFontMetrics();
        int textW = fm.stringWidth(text);
        int textX = (w - textW) / 2;
        int textY = (h + fm.getAscent() - fm.getDescent()) / 2;

        g2d.setColor(new Color(0, 0, 0, 200));
        g2d.drawString(text, textX + 1, textY + 1);
        g2d.setColor(Color.WHITE);
        g2d.drawString(text, textX, textY);
    }

    @Override
    protected void paintIndeterminate(Graphics g, JComponent c) {
        paintDeterminate(g, c);
    }
}
