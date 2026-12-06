package source.presentation.gui.ui;

import javax.swing.BorderFactory;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Insets;

/**
 * Nhà máy tạo đường viền pixel art 9-slice, viền vát cạnh cổ điển và viền ghép dự phòng.
 * Người phụ trách: Thành viên 4 (UI Pixel & Custom Components)
 */
public final class PixelBorders {

    /** Ngăn khởi tạo lớp tiện ích tĩnh. */
    private PixelBorders() {}

    /**
     * Tạo đường viền dựa trên {@link NineSlicePainter} với khoảng đệm nội dung tùy chỉnh.
     */
    public static Border createNineSliceBorder(NineSlicePainter painter, Insets margin) {
        if (painter == null) {
            return margin != null ? new EmptyBorder(margin) : BorderFactory.createEmptyBorder();
        }
        return new NineSliceBorder(painter, margin != null ? margin : painter.getInsets());
    }
    /**
     * Tạo viền bảng điều khiển bằng tài nguyên 9-slice {@code panel_main} hoặc viền chuẩn dự phòng.
     */
    public static Border createPanelBorder() {
        NineSlicePainter painter = Theme.getUiNineSlice("panel_main");
        if (painter != null && painter.getImage() != null) {
            return createNineSliceBorder(painter, new Insets(12, 14, 12, 14));
        }
        return BorderFactory.createCompoundBorder(
                new LineBorder(Theme.BORDER_NORMAL, 1, false),
                new EmptyBorder(12, 14, 12, 14));
    }

    /**
     * Tạo viền thẻ chọn bằng tài nguyên 9-slice hoặc viền chuẩn dự phòng.
     *
     * @param selected {@code true} nếu thẻ đang được chọn
     */
    public static Border createCardBorder(boolean selected) {
        
        NineSlicePainter painter = Theme.getUiNineSlice("card_combatant_frame");
        if (painter == null || painter.getImage() == null) {
            painter = Theme.getUiNineSlice("panel_main");
        }
        if (painter != null && painter.getImage() != null) {
            Border nineSlice = createNineSliceBorder(painter, new Insets(16, 14, 16, 14));
            if (selected) {
                return new CompoundBorder(new LineBorder(Theme.BORDER_GOLD, 2, false), nineSlice);
            }
            return nineSlice;
        }
        return BorderFactory.createCompoundBorder(
                new LineBorder(selected ? Theme.BORDER_GOLD : Theme.BORDER_NORMAL, selected ? 2 : 1, false),
                new EmptyBorder(16, 14, 16, 14));
    }

    /**
     * Tạo viền thẻ thông tin chiến binh (anh hùng hoặc quái vật).
     */
    static Border createCombatantCardBorder(boolean isHero) {
        Color border = isHero ? Theme.BORDER_HERO : Theme.BORDER_MONSTER;
        return BorderFactory.createCompoundBorder(
                new LineBorder(border, 2, false),
                new EmptyBorder(12, 14, 12, 14));
    }

    /**
     * Lớp cài đặt đường viền Swing sử dụng {@link NineSlicePainter}.
     */
    private static class NineSliceBorder extends AbstractBorder {
        private static final long serialVersionUID = 1L;
        /** Bộ vẽ 9-slice dùng để kết xuất viền. */
        private transient NineSlicePainter painter;
        /** Khoảng đệm bên trong đường viền. */
        private Insets insets;

        /** Khởi tạo đường viền 9-slice. */
        private NineSliceBorder(NineSlicePainter painter, Insets insets) {
        this.painter = painter;
            this.insets = (insets != null) ? (Insets) insets.clone() : new Insets(0, 0, 0, 0);
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        if (painter != null) {
                painter.paint(g, x, y, width, height, false);
            }
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return (Insets) insets.clone();
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
        insets.top = this.insets.top;
        insets.left = this.insets.left;
        insets.bottom = this.insets.bottom;
        insets.right = this.insets.right;
        return insets;
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }
    }
}
