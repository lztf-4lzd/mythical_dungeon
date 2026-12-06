package source.presentation.gui.ui;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/**
 * Bộ vẽ 9-slice chuyên dụng cho giao diện pixel art 16-bit: giữ nguyên tỷ lệ 1:1 ở 4 góc
 * và co giãn 4 cạnh cùng phần tâm bằng nội suy nearest-neighbor để không bị nhòe.
 * Người phụ trách: Thành viên 4 (UI Pixel & Custom Components)
 */
public class NineSlicePainter {

    /** Ảnh nguồn dùng để cắt 9 phần. */
    private BufferedImage image;
    /** Độ dày lề cắt phía trên (pixel). */
    private int top;
    /** Độ dày lề cắt phía trái (pixel). */
    private int left;
    /** Độ dày lề cắt phía dưới (pixel). */
    private int bottom;
    /** Độ dày lề cắt phía phải (pixel). */
    private int right;

    /**
     * Khởi tạo bộ vẽ 9-slice với hệ số phóng đại mặc định bằng 1.
     */
    NineSlicePainter(BufferedImage image, int top, int left, int bottom, int right) {
        this.image = image;
        this.top = Math.max(0, top);
        this.left = Math.max(0, left);
        this.bottom = Math.max(0, bottom);
        this.right = Math.max(0, right);
    }
    /** Trả về ảnh nguồn. */
    BufferedImage getImage() {
        return image;
    }

    /** Trả về độ dày lề cắt trên. */
    int getTop() {
        return top;
    }

    /** Trả về độ dày lề cắt trái. */
    int getLeft() {
        
        return left;
    }

    /** Trả về đối tượng {@link Insets} biểu diễn 4 lề cắt. */
    Insets getInsets() {
        return new Insets(top, left, bottom, right);
    }

    /**
     * Vẽ toàn bộ ảnh 9-slice (bao gồm cả phần tâm) lên ngữ cảnh đồ họa đích.
     *
     * @param g      ngữ cảnh đồ họa đích
     * @param x      tọa độ X đích
     * @param y      tọa độ Y đích
     * @param width  chiều rộng đích
     * @param height chiều cao đích
     */
    void paint(Graphics g, int x, int y, int width, int height) {
        paint(g, x, y, width, height, true);
    }

    /**
     * Vẽ ảnh 9-slice lên ngữ cảnh đồ họa đích với tùy chọn bỏ qua phần tâm (khi dùng làm viền).
     *
     * @param g          ngữ cảnh đồ họa đích
     * @param x          tọa độ X đích
     * @param y          tọa độ Y đích
     * @param width      chiều rộng đích
     * @param height     chiều cao đích
     * @param drawCenter {@code true} nếu vẽ cả phần tâm, {@code false} nếu chỉ vẽ viền ngoài
     */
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