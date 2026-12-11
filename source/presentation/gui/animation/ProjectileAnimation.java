package source.presentation.gui.animation;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

public class ProjectileAnimation extends BaseAnimation {

    public enum ProjectileStyle {
        ARROW,
        FIREBALL,
        ARCANE_ORB
    }

    public enum TrajectoryMode {
        PARABOLIC,
        LINEAR
    }

    private static final Color DEFAULT_FLETCHING_COLOR = new Color(228, 76, 76);

    private int startX;

    private int startY;

    private int targetX;

    private int targetY;

    private ProjectileStyle style;

    private TrajectoryMode trajectoryMode;

    private float arcHeight;

    private Color fletchingColor;

    private float currentX;

    private float currentY;

    private double rotationAngle = 0.0;

    private float alpha = 1.0f;

    private final List<Runnable> impactCallbacks = new ArrayList<>();

    private boolean impactTriggered = false;

    private boolean triggeringImpact = false;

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

        double vx = dx;
        double vy = (trajectoryMode == TrajectoryMode.PARABOLIC)
                ? dy - 4.0 * arcHeight * (1.0 - 2.0 * p)
                : dy;
        if (vx != 0.0 || vy != 0.0) {
            rotationAngle = Math.atan2(vy, vx);
        }
    }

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

        g.setStroke(new BasicStroke(2.0f));
        g.setColor(new Color(160, 110, 60));
        g.drawLine(-12, 0, 10, 0);

        g.setColor(Color.LIGHT_GRAY);
        int[] headX = {14, 7, 7};
        int[] headY = {0, -4, 4};
        g.fillPolygon(headX, headY, 3);

        g.setColor(fletchingColor);
        g.drawLine(-12, 0, -16, -4);
        g.drawLine(-12, 0, -16, 4);
    }

    private void renderFireball(Graphics2D g) {

        g.setColor(new Color(255, 100, 20, 160));
        g.fillOval(-14, -8, 24, 16);

        g.setColor(new Color(255, 220, 80));
        g.fillOval(-6, -5, 14, 10);
    }

    private void renderArcaneOrb(Graphics2D g) {

        g.setColor(new Color(
                fletchingColor.getRed(),
                fletchingColor.getGreen(),
                fletchingColor.getBlue(),
                150));
        g.fillOval(-9, -9, 18, 18);

        g.setColor(Color.WHITE);
        g.fillOval(-4, -4, 8, 8);
    }
}
