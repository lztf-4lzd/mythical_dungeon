package source.presentation.gui.ui;

import source.presentation.gui.asset.AssetProvider;
import source.presentation.gui.asset.AssetRegistry;

import javax.swing.AbstractButton;
import javax.swing.ButtonModel;
import javax.swing.JComponent;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/**
 * Giao diện nút bấm pixel art 16-bit hỗ trợ skinning 9-slice theo 4 trạng thái
 * (bình thường, rê chuột, nhấn, vô hiệu hóa) kèm cơ chế vẽ thuần mã nguồn dự phòng.
 * Người phụ trách: Thành viên 4 (UI Pixel & Custom Components)
 */
public class PixelButtonUI extends BasicButtonUI {

    /** Bộ vẽ 9-slice cho trạng thái bình thường. */
    private NineSlicePainter normalPainter;
    /** Bộ vẽ 9-slice cho trạng thái rê chuột (hover). */
    private NineSlicePainter hoverPainter;
    /** Bộ vẽ 9-slice cho trạng thái đang nhấn. */
    private NineSlicePainter pressedPainter;
    /** Bộ vẽ 9-slice cho trạng thái vô hiệu hóa. */
    private NineSlicePainter disabledPainter;

    /** Màu nền dự phòng ở trạng thái bình thường. */
    private Color fallbackBg = new Color(56, 116, 204);
    /** Màu chữ dự phòng. */
    private Color fallbackFg = Color.WHITE;
    /** Màu nền dự phòng khi rê chuột. */
    private Color fallbackHoverBg = new Color(74, 138, 230);
    /** Màu nền dự phòng khi nhấn giữ. */
    private Color fallbackPressedBg = new Color(40, 90, 165);
    /** Màu nền dự phòng khi vô hiệu hóa. */
    private Color fallbackDisabledBg = new Color(42, 44, 58);
    
    public PixelButtonUI() {
        applyFallbackColors(Theme.BG_PANEL, Color.WHITE);
    }
    /**
     * Khởi tạo giao diện nút bấm theo mã tài nguyên UI.
     *
     * @param assetId mã định danh tài nguyên nút bấm trong manifest
     */
    public PixelButtonUI(String assetId) {
        initFromAssetId(assetId);
    }

    /** Khởi tạo các bộ vẽ 9-slice từ kho tài nguyên UI theo mã định danh. */
    private void initFromAssetId(String assetId) {
        if (assetId == null || assetId.trim().isEmpty()) {
            return;
        }
        AssetProvider.UiAsset asset = AssetRegistry.getUiAsset(assetId);
        if (asset != null && asset.hasSliceInsets()) {
            BufferedImage normalImg = AssetRegistry.getUiImage(assetId, "normal");
            BufferedImage hoverImg = AssetRegistry.getUiImage(assetId, "hover");
            BufferedImage pressedImg = AssetRegistry.getUiImage(assetId, "pressed");
            BufferedImage disabledImg = AssetRegistry.getUiImage(assetId, "disabled");

            this.normalPainter = createPainter(normalImg, asset);
            this.hoverPainter = createPainter(hoverImg, asset);
            this.pressedPainter = createPainter(pressedImg, asset);
            this.disabledPainter = createPainter(disabledImg, asset);
        }
    }

    /** Tạo bộ vẽ 9-slice từ ảnh trạng thái và siêu dữ liệu lề cắt. */
    private static NineSlicePainter createPainter(BufferedImage img, AssetProvider.UiAsset asset) {
        if (img == null || asset == null) {
            return null;
        }
        return new NineSlicePainter(
                img,
                asset.computeImageSliceTop(img.getWidth()),
                asset.computeImageSliceLeft(img.getWidth()),
                asset.computeImageSliceBottom(img.getHeight()),
                asset.computeImageSliceRight(img.getWidth()));
    }

    /** Làm sáng màu nền theo hệ số, kẹp an toàn trong khoảng [0, 255]. */
    private static Color brighten(Color c, float factor) {
        int r = Math.min(255, Math.max(0, Math.round(c.getRed() * factor + 8)));
        int g = Math.min(255, Math.max(0, Math.round(c.getGreen() * factor + 8)));
        int b = Math.min(255, Math.max(0, Math.round(c.getBlue() * factor + 8)));
        return new Color(r, g, b);
    }

    /** Làm tối màu nền theo hệ số, kẹp an toàn trong khoảng [0, 255]. */
    private static Color darken(Color c, float factor) {
        int r = Math.min(255, Math.max(0, Math.round(c.getRed() * factor)));
        int g = Math.min(255, Math.max(0, Math.round(c.getGreen() * factor)));
        int b = Math.min(255, Math.max(0, Math.round(c.getBlue() * factor)));
        return new Color(r, g, b);
    }

    /**
     * Thiết lập bảng màu dự phòng khi không dùng ảnh skinning.
     *
     * @param bg màu nền cơ sở
     * @param fg màu chữ cơ sở
     */
    void setFallbackColors(Color bg, Color fg) {
        applyFallbackColors(bg, fg);
    }

    private void applyFallbackColors(Color bg, Color fg) {
        if (bg != null) {
            this.fallbackBg = bg;
            this.fallbackHoverBg = brighten(bg, 1.10f);
            this.fallbackPressedBg = darken(bg, 0.80f);
        }
        if (fg != null) {
            this.fallbackFg = fg;
        }
    }

    @Override
    public void installUI(JComponent c) {
        super.installUI(c);
        AbstractButton b = (AbstractButton) c;
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setRolloverEnabled(true);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    public void paint(Graphics g, JComponent c) {
        AbstractButton b = (AbstractButton) c;
        ButtonModel model = b.getModel();
        int w = b.getWidth();
        int h = b.getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        NineSlicePainter painter = resolvePainter(model);
        if (painter != null && painter.getImage() != null) {
            painter.paint(g, 0, 0, w, h, true);
        } else {
            paintFallbackBackground(g, b, model, w, h);
        }
        super.paint(g, c);
    }

    /** Chọn bộ vẽ 9-slice tương ứng với trạng thái hiện tại của nút. */
    private NineSlicePainter resolvePainter(ButtonModel model) {
        if (!model.isEnabled()) {
            return disabledPainter != null ? disabledPainter : normalPainter;
        }
        if (model.isArmed() && model.isPressed()) {
            return pressedPainter != null ? pressedPainter : normalPainter;
        }
        if (model.isRollover()) {
            return hoverPainter != null ? hoverPainter : normalPainter;
        }
        return normalPainter;
    }

    /** Vẽ nền nút bấm bằng mã nguồn khi không có ảnh skinning. */
    private void paintFallbackBackground(Graphics g, AbstractButton b, ButtonModel model, int w, int h) {
        Graphics2D g2d = (Graphics2D) g.create();
        try {
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            boolean pressed = model.isArmed() && model.isPressed();
            Color bg;
            if (!model.isEnabled()) {
                bg = fallbackDisabledBg;
            } else if (pressed) {
                bg = fallbackPressedBg;
            } else if (model.isRollover()) {
                bg = fallbackHoverBg;
            } else {
                bg = fallbackBg;
            }

            // Nền phẳng retro bên trong viền đôi 2px
            g2d.setColor(bg);
            g2d.fillRect(2, 2, Math.max(0, w - 4), Math.max(0, h - 4));

            // Viền nổi 1px phong cách 16-bit
            if (w > 6 && h > 6) {
                Color topLeftBevel = pressed ? darken(bg, 0.70f) : brighten(bg, 1.15f);
                Color bottomRightBevel = pressed ? brighten(bg, 1.05f) : darken(bg, 0.65f);
                g2d.setColor(topLeftBevel);
                g2d.drawLine(2, 2, w - 3, 2);
                g2d.drawLine(2, 2, 2, h - 3);
                g2d.setColor(bottomRightBevel);
                g2d.drawLine(2, h - 3, w - 3, h - 3);
                g2d.drawLine(w - 3, 2, w - 3, h - 3);
            }

            // Viền đen đôi 2 pixel bao quanh nút bấm
            g2d.setColor(Color.BLACK);
            g2d.drawRect(0, 0, w - 1, h - 1);
            if (w > 2 && h > 2) {
                g2d.setColor(new Color(14, 15, 20));
                g2d.drawRect(1, 1, w - 3, h - 3);
            }
        } finally {
            g2d.dispose();
        }
    }

    @Override
    protected void paintText(Graphics g, JComponent c, Rectangle textRect, String text) {
        if (text == null || text.isEmpty()) {
            return;
        }
        AbstractButton b = (AbstractButton) c;
        ButtonModel model = b.getModel();
        FontMetrics fm = g.getFontMetrics();
        Rectangle shiftedRect = new Rectangle(textRect);
        if (model.isArmed() && model.isPressed()) {
            shiftedRect.y += 1;
        }

        int textX = shiftedRect.x;
        int textY = shiftedRect.y + fm.getAscent();

        g.setColor(new Color(0, 0, 0, 170));
        g.drawString(text, textX + 1, textY + 1);

        Color fg = model.isEnabled()
                ? (b.getForeground() != null ? b.getForeground() : fallbackFg)
                : Theme.TEXT_MUTED;
        g.setColor(fg);
        g.drawString(text, textX, textY);
    }    
}
