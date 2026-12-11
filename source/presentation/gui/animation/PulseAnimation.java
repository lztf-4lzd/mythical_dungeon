package source.presentation.gui.animation;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;

public class PulseAnimation extends BaseAnimation {

    private static final Color DEFAULT_PULSE_COLOR = new Color(74, 144, 226);

    private boolean isAttackerHero;

    private Color color;

    private float currentRadius = 12.0f;

    private float alpha = 0.8f;

    public PulseAnimation(long durationMillis, boolean isAttackerHero, Color color) {
        super(durationMillis);
        this.isAttackerHero = isAttackerHero;
        this.color = color != null ? color : DEFAULT_PULSE_COLOR;
    }

    @Override
    protected void onUpdate(float progress) {

        currentRadius = 12.0f + (progress * 26.0f);

        alpha = Math.max(0.0f, (1.0f - progress) * 0.8f);
    }

    @Override
    protected void onCancel() {
        alpha = 0.0f;
    }

    public void render(Graphics2D g2d, int centerX, int centerY) {
        if (g2d == null || alpha <= 0.01f || isFinished()) {
            return;
        }
        Graphics2D g = (Graphics2D) g2d.create();
        try {
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g.setColor(color);
            g.setStroke(new BasicStroke(2.5f));

            int r = Math.round(currentRadius);
            g.drawOval(centerX - r, centerY - r, r * 2, r * 2);
        } finally {
            g.dispose();
        }
    }

    public boolean isAttackerHero() {
        return isAttackerHero;
    }
}
