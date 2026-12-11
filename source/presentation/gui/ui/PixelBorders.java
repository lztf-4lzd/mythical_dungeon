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

public final class PixelBorders {

    private PixelBorders() {}

    public static Border createNineSliceBorder(NineSlicePainter painter, Insets margin) {
        if (painter == null) {
            return margin != null ? new EmptyBorder(margin) : BorderFactory.createEmptyBorder();
        }
        return new NineSliceBorder(painter, margin != null ? margin : painter.getInsets());
    }

    public static Border createPanelBorder() {
        NineSlicePainter painter = Theme.getUiNineSlice("panel_main");
        if (painter != null && painter.getImage() != null) {
            return createNineSliceBorder(painter, new Insets(12, 14, 12, 14));
        }
        return BorderFactory.createCompoundBorder(
                new LineBorder(Theme.BORDER_NORMAL, 1, false),
                new EmptyBorder(12, 14, 12, 14));
    }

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

    static Border createCombatantCardBorder(boolean isHero) {
        Color border = isHero ? Theme.BORDER_HERO : Theme.BORDER_MONSTER;
        return BorderFactory.createCompoundBorder(
                new LineBorder(border, 2, false),
                new EmptyBorder(12, 14, 12, 14));
    }

    private static class NineSliceBorder extends AbstractBorder {
        private static final long serialVersionUID = 1L;

        private transient NineSlicePainter painter;

        private Insets insets;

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
