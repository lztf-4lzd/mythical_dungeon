package source.presentation.gui.animation;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Hoạt ảnh đường đạn bay (mũi tên, cầu lửa hoặc quả cầu phép) di chuyển theo quỹ đạo cong parabol
 * hoặc đường thẳng từ tọa độ người bắn tới tọa độ mục tiêu.
 * Hỗ trợ kích hoạt callback va chạm đúng một lần, xoay hướng theo tiếp tuyến vận tốc và hủy an toàn.
 * Người phụ trách: Thành viên 5 (Hệ thống Hoạt ảnh Animation & Màn hình Game)
 */
public class ProjectileAnimation extends BaseAnimation {

    /** Kiểu dáng hiển thị của đạn bay. */
    public enum ProjectileStyle {
        ARROW,
        FIREBALL,
        ARCANE_ORB
    }

    /** Chế độ quỹ đạo bay của đạn. */
    public enum TrajectoryMode {
        PARABOLIC,
        LINEAR
    }

    /** Màu lông đuôi mũi tên mặc định. */
    private static final Color DEFAULT_FLETCHING_COLOR = new Color(228, 76, 76);

    /** Tọa độ X điểm xuất phát. */
    private int startX;
    /** Tọa độ Y điểm xuất phát. */
    private int startY;
    /** Tọa độ X điểm đích. */
    private int targetX;
    /** Tọa độ Y điểm đích. */
    private int targetY;
    /** Kiểu hình dáng đạn. */
    private ProjectileStyle style;
    /** Chế độ quỹ đạo bay. */
    private TrajectoryMode trajectoryMode;
    /** Độ cao vòm cong parabol. */
    private float arcHeight;
    /** Màu sắc phụ/lông đuôi tên hoặc màu nguyên tố của cầu phép. */
    private Color fletchingColor;

    /** Tọa độ X hiện tại của đạn. */
    private float currentX;
    /** Tọa độ Y hiện tại của đạn. */
    private float currentY;
    /** Góc xoay hiện tại theo hướng tiếp tuyến quỹ đạo (radian). */
    private double rotationAngle = 0.0;
    /** Độ mờ đục (alpha) hiện tại. */
    private float alpha = 1.0f;

    /** Danh sách các hàm gọi lại khi đạn chạm đích. */
    private final List<Runnable> impactCallbacks = new ArrayList<>();
    /** Cờ đánh dấu đã kích hoạt sự kiện va chạm. */
    private boolean impactTriggered = false;
    /** Cờ bảo vệ chống gọi đệ quy khi đang kích hoạt va chạm. */
    private boolean triggeringImpact = false;

    /**
     * Khởi tạo hoạt ảnh đạn bay với đầy đủ tham số cấu hình.
     *
     * @param durationMillis thời lượng bay (mili-giây)
     * @param startX tọa độ X xuất phát
     * @param startY tọa độ Y xuất phát
     * @param targetX tọa độ X mục tiêu
     * @param targetY tọa độ Y mục tiêu
     * @param style kiểu dáng đạn
     * @param trajectoryMode chế độ quỹ đạo (parabol hoặc thẳng)
     * @param arcHeight độ cao vòm cong parabol
     * @param fletchingColor màu sắc phụ/nguyên tố
     */
    public ProjectileAnimation(
            long durationMillis,
            int startX,
            int startY,
            int targetX,
            int targetY,
            ProjectileStyle style,
            TrajectoryMode trajectoryMode,
            float arcHeight,
            Color fletchingColor) {
        super(durationMillis);
        this.startX = startX;
        this.startY = startY;
        this.targetX = targetX;
        this.targetY = targetY;
        this.style = style != null ? style : ProjectileStyle.ARROW;
        this.trajectoryMode = trajectoryMode != null ? trajectoryMode : TrajectoryMode.PARABOLIC;
        this.arcHeight = Math.max(0.0f, arcHeight);
        this.fletchingColor = fletchingColor != null ? fletchingColor : DEFAULT_FLETCHING_COLOR;
        updateCoordinatesAndRotation(0.0f);
    }

    /**
     * Đăng ký callback chỉ chạy đúng một lần khi đạn bay tới đích (va chạm).
     *
     * @param callback hàm gọi lại khi va chạm
     * @return chính hoạt ảnh này để nối chuỗi lệnh
     */
    public synchronized ProjectileAnimation onImpact(Runnable callback) {
        if (callback != null) {
            if (impactTriggered) {
                callback.run();
            } else if (!isCancelled()) {
                impactCallbacks.add(callback);
            }
        }
        return this;
    }

    /**
     * Kích hoạt toàn bộ các callback va chạm một cách nguyên tử và duy nhất một lần.
     */
    private synchronized void triggerImpact() {
        if (impactTriggered || triggeringImpact || isCancelled()) {
            return;
        }
        triggeringImpact = true;
        impactTriggered = true;
        try {
            List<Runnable> callbacks = new ArrayList<>(impactCallbacks);
            impactCallbacks.clear();
            for (Runnable callback : callbacks) {
                callback.run();
            }
        } finally {
            triggeringImpact = false;
        }
    }

    @Override
    protected void onUpdate(float progress) {
        float p = Math.max(0.0f, Math.min(1.0f, progress));
        updateCoordinatesAndRotation(p);

        // Đường cong độ đục: hiện nhanh lúc phóng và mờ nhanh khi chạm đích
        if (p < 0.1f) {
            alpha = p / 0.1f;
        } else if (p > 0.9f) {
            alpha = Math.max(0.0f, (1.0f - p) / 0.1f);
        } else {
            alpha = 1.0f;
        }

        if (p >= 1.0f && !impactTriggered) {
            triggerImpact();
        }
    }

    @Override
    protected void onComplete() {
        if (!impactTriggered) {
            triggerImpact();
        }
    }

    @Override
    protected void onCancel() {
        alpha = 0.0f;
        impactCallbacks.clear();
    }

    /** Cập nhật tọa độ (X, Y) và góc xoay tiếp tuyến theo tiến độ chuẩn hóa. */
    private void updateCoordinatesAndRotation(float progress) {
        float p = Math.max(0.0f, Math.min(1.0f, progress));
        float dx = targetX - startX;
        float dy = targetY - startY;

        if (p <= 0.0f) {
            currentX = startX;
            currentY = startY;
        } else if (p >= 1.0f) {
            currentX = targetX;
            currentY = targetY;
        } else {
            currentX = startX + dx * p;
            if (trajectoryMode == TrajectoryMode.PARABOLIC) {
                float arcOffset = 4.0f * arcHeight * p * (1.0f - p);
                currentY = startY + dy * p - arcOffset;
            } else {
                currentY = startY + dy * p;
            }
        }

        // Tính vector tiếp tuyến (vận tốc) để xoay đạn theo hướng bay
        double vx = dx;
        double vy = (trajectoryMode == TrajectoryMode.PARABOLIC)
                ? dy - 4.0 * arcHeight * (1.0 - 2.0 * p)
                : dy;
        if (vx != 0.0 || vy != 0.0) {
            rotationAngle = Math.atan2(vy, vx);
        }
    }

    /**
     * Vẽ viên đạn tại vị trí và góc xoay hiện tại lên ngữ cảnh đồ họa.
     *
     * @param g2d ngữ cảnh đồ họa Graphics2D
     */
    public void render(Graphics2D g2d) {
        if (g2d == null || alpha <= 0.01f || isFinished()) {
            return;
        }
        Graphics2D g = (Graphics2D) g2d.create();
        try {
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            int cx = (int) currentX;
            int cy = (int) currentY;
            g.translate(cx, cy);
            g.rotate(rotationAngle);

            switch (style) {
                case ARROW:
                    renderArrow(g);
                    break;
                case FIREBALL:
                    renderFireball(g);
                    break;
                case ARCANE_ORB:
                    renderArcaneOrb(g);
                    break;
                default:
                    renderArrow(g);
                    break;
            }
        } finally {
            g.dispose();
        }
    }

    private void renderArrow(Graphics2D g) {
        // Thân tên
        g.setStroke(new BasicStroke(2.0f));
        g.setColor(new Color(160, 110, 60));
        g.drawLine(-12, 0, 10, 0);

        // Đầu mũi tên
        g.setColor(Color.LIGHT_GRAY);
        int[] headX = {14, 7, 7};
        int[] headY = {0, -4, 4};
        g.fillPolygon(headX, headY, 3);

        // Lông đuôi
        g.setColor(fletchingColor);
        g.drawLine(-12, 0, -16, -4);
        g.drawLine(-12, 0, -16, 4);
    }

    private void renderFireball(Graphics2D g) {
        // Quầng lửa ngoài
        g.setColor(new Color(255, 100, 20, 160));
        g.fillOval(-14, -8, 24, 16);
        // Lõi lửa sáng
        g.setColor(new Color(255, 220, 80));
        g.fillOval(-6, -5, 14, 10);
    }

    private void renderArcaneOrb(Graphics2D g) {
        // Hào quang phép thuật
        g.setColor(new Color(
                fletchingColor.getRed(),
                fletchingColor.getGreen(),
                fletchingColor.getBlue(),
                150));
        g.fillOval(-9, -9, 18, 18);
        // Lõi trắng sáng
        g.setColor(Color.WHITE);
        g.fillOval(-4, -4, 8, 8);
    }
}