package source.presentation.gui.ui;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

public class NineSlicePainter {

    private BufferedImage image;

    private int top;

    private int left;

    private int bottom;

    private int right;

    NineSlicePainter(BufferedImage image, int top, int left, int bottom, int right) {
        this.image = image;
        this.top = Math.max(0, top);
        this.left = Math.max(0, left);
        this.bottom = Math.max(0, bottom);
        this.right = Math.max(0, right);
    }

    BufferedImage getImage() {
        return image;
    }

    int getTop() {
        return top;
    }

    int getLeft() {

        return left;
    }

    Insets getInsets() {
        return new Insets(top, left, bottom, right);
    }

    void paint(Graphics g, int x, int y, int width, int height) {
        paint(g, x, y, width, height, true);
    }

    void paint(Graphics g, int x, int y, int width, int height, boolean drawCenter) {
         if (image == null || width <= 0 || height <= 0 || g == null) {
            return;
        }
        Graphics2D g2d = (Graphics2D) g.create();
        try {
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

            int imgW = image.getWidth();
            int imgH = image.getHeight();
            int l = Math.min(left, Math.min(imgW / 2, width / 2));
            int r = Math.min(right, Math.min(imgW - l, width - l));
            int t = Math.min(top, Math.min(imgH / 2, height / 2));
            int b = Math.min(bottom, Math.min(imgH - t, height - t));

            int[] sx = { 0, l, imgW - r, imgW };
            int[] sy = { 0, t, imgH - b, imgH };
            int[] dx = { x, x + l, x + width - r, x + width };
            int[] dy = { y, y + t, y + height - b, y + height };

            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 3; col++) {
                    if (!drawCenter && row == 1 && col == 1) {
                        continue;
                    }
                    if (dx[col + 1] > dx[col] && dy[row + 1] > dy[row]
                            && sx[col + 1] > sx[col] && sy[row + 1] > sy[row]) {
                        g2d.drawImage(image,
                                dx[col], dy[row], dx[col + 1], dy[row + 1],
                                sx[col], sy[row], sx[col + 1], sy[row + 1], null);
                    }
                }
            }
        } finally {
            g2d.dispose();
        }
    }
}
