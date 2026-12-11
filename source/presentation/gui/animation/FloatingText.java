package source.presentation.gui.animation;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

public class FloatingText extends BaseAnimation {

    private static final Font DEFAULT_FONT = new Font("SansSerif", Font.BOLD, 12);

    private String text;

    private Color color;

    private Font font;

    private int anchorX;

    private int anchorY;

    private float currentX;

    private float currentY;

    private float alpha = 1.0f;

    public FloatingText(String text, int anchorX, int anchorY, long durationMillis, Color color, Font font) {
        super(durationMillis);
        this.text = text != null ? text : "";
        this.anchorX = anchorX;
        this.anchorY = anchorY;
        this.currentX = anchorX;
        this.currentY = anchorY;
        this.color = color != null ? color : new Color(228, 76, 76);
        this.font = font != null ? font : DEFAULT_FONT;
    }

    @Override
    protected void onUpdate(float progress) {

        currentY = anchorY - (progress * 24.0f);
        currentX = anchorX;

        if (progress < 0.15f) {
            alpha = Math.min(1.0f, progress / 0.15f);
        } else if (progress < 0.6f) {
            alpha = 1.0f;
        } else {
            alpha = Math.max(0.0f, 1.0f - (progress - 0.6f) / 0.4f);
        }
    }

    @Override
    protected void onCancel() {
        alpha = 0.0f;
    }

    public void render(Graphics2D g2d) {
        if (alpha <= 0.01f || text.isEmpty()) {
            return;
        }
        Graphics2D g = (Graphics2D) g2d.create();
        try {
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g.setFont(font);

            FontMetrics fm = g.getFontMetrics();
            int drawX = Math.round(currentX - fm.stringWidth(text) / 2.0f);
            int drawY = Math.round(currentY);

            g.setColor(Color.BLACK);
            g.drawString(text, drawX - 1, drawY);
            g.drawString(text, drawX + 1, drawY);
            g.drawString(text, drawX, drawY - 1);
            g.drawString(text, drawX, drawY + 1);

            g.setColor(color);
            g.drawString(text, drawX, drawY);
        } finally {
            g.dispose();
        }
    }
}
