package source.presentation.gui.animation;

import source.domain.entity.elemental.Elemental;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;

public class ImpactAnimation extends BaseAnimation {

    public enum ImpactType {
        NORMAL,
        CRITICAL,
        BLUNT,
        MAGIC_BURST
    }

    private static final long DURATION_NORMAL = 190L;

    private static final long DURATION_CRITICAL = 260L;

    private static final long DURATION_BLUNT = 215L;

    private static final long DURATION_MAGIC = 215L;

    private static final Color DEFAULT_NORMAL_PRIMARY = new Color(255, 175, 45);

    private static final Color DEFAULT_NORMAL_CORE = new Color(255, 245, 215);

    private static final Color DEFAULT_CRIT_PRIMARY = new Color(255, 215, 0);

    private static final Color DEFAULT_CRIT_CORE = Color.WHITE;

    private static final Color DEFAULT_BLUNT_PRIMARY = new Color(180, 205, 230);

    private static final Color DEFAULT_BLUNT_CORE = Color.WHITE;

    private static final Color DEFAULT_MAGIC_PRIMARY = new Color(80, 185, 255);

    private static final Color DEFAULT_MAGIC_CORE = new Color(225, 245, 255);

    private int centerX;

    private int centerY;

    private ImpactType impactType;

    private Color primaryColor;

    private Color coreColor;

    private int particleCount;

    private float maxRadius;

    private float alpha = 1.0f;

    private float progress = 0.0f;

    public static Color resolveElementColor(Elemental element) {
        if (element == null) {
            return null;
        }
        switch (element.name()) {
            case "FIRE":
                return new Color(255, 95, 25);
            case "WATER":
                return new Color(65, 165, 255);
            case "ICE":
                return new Color(145, 230, 255);
            case "LIGHTNING":
            case "ELECTRIC":
                return new Color(255, 230, 70);
            case "GROUND":
            case "EARTH":
                return new Color(190, 140, 85);
            case "WIND":
                return new Color(120, 235, 175);
            case "NATURE":
            case "GRASS":
                return new Color(85, 210, 95);
            case "POISON":
                return new Color(175, 85, 235);
            case "DARK":
                return new Color(135, 70, 185);
            case "LIGHT":
            case "HOLY":
                return new Color(255, 245, 150);
            default:
                return null;
        }
    }

    public ImpactAnimation(int centerX, int centerY, ImpactType impactType, Color customColor) {
        super(resolveDefaultDuration(impactType));
        this.centerX = centerX;
        this.centerY = centerY;
        this.impactType = impactType != null ? impactType : ImpactType.NORMAL;

        switch (this.impactType) {
            case CRITICAL:
                this.primaryColor = customColor != null ? customColor : DEFAULT_CRIT_PRIMARY;
                this.coreColor = DEFAULT_CRIT_CORE;
                this.particleCount = 10;
                this.maxRadius = 38.0f;
                break;
            case BLUNT:
                this.primaryColor = customColor != null ? customColor : DEFAULT_BLUNT_PRIMARY;
                this.coreColor = DEFAULT_BLUNT_CORE;
                this.particleCount = 6;
                this.maxRadius = 26.0f;
                break;
            case MAGIC_BURST:
                this.primaryColor = customColor != null ? customColor : DEFAULT_MAGIC_PRIMARY;
                this.coreColor = DEFAULT_MAGIC_CORE;
                this.particleCount = 8;
                this.maxRadius = 34.0f;
                break;
            case NORMAL:
            default:
                this.primaryColor = customColor != null ? customColor : DEFAULT_NORMAL_PRIMARY;
                this.coreColor = DEFAULT_NORMAL_CORE;
                this.particleCount = 6;
                this.maxRadius = 28.0f;
                break;
        }
    }

    private static long resolveDefaultDuration(ImpactType type) {
        if (type == null) {
            return DURATION_NORMAL;
        }
        switch (type) {
            case CRITICAL:
                return DURATION_CRITICAL;
            case BLUNT:
                return DURATION_BLUNT;
            case MAGIC_BURST:
                return DURATION_MAGIC;
            case NORMAL:
            default:
                return DURATION_NORMAL;
        }
    }

    @Override
    protected void onUpdate(float progress) {
        this.progress = Math.max(0.0f, Math.min(1.0f, progress));

        if (this.progress > 0.4f) {
            this.alpha = Math.max(0.0f, (1.0f - this.progress) / 0.6f);
        } else {
            this.alpha = 1.0f;
        }
    }

    @Override
    protected void onCancel() {
        this.alpha = 0.0f;
    }

    public void render(Graphics2D g2d) {
        if (g2d == null || alpha <= 0.01f || isFinished()) {
            return;
        }
        Graphics2D g = (Graphics2D) g2d.create();
        try {
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            float p = progress;
            float eased = 1.0f - (1.0f - p) * (1.0f - p);

            int ringRadius = Math.max(2, Math.round(4.0f + maxRadius * eased));
            float strokeWidth = Math.max(1.0f, (impactType == ImpactType.CRITICAL ? 3.5f : 2.5f) * (1.0f - p * 0.6f));
            g.setColor(primaryColor);
            g.setStroke(new BasicStroke(strokeWidth));
            g.drawOval(centerX - ringRadius, centerY - ringRadius, ringRadius * 2, ringRadius * 2);

            if (p < 0.55f) {
                float flashScale = 1.0f - (p / 0.55f);
                int flashRadius = Math.max(2, Math.round((maxRadius * 0.45f) * flashScale));
                g.setColor(coreColor);
                g.fillOval(centerX - flashRadius, centerY - flashRadius, flashRadius * 2, flashRadius * 2);
            }

            int rays = (impactType == ImpactType.CRITICAL) ? 8 : 4;
            float rayInner = 3.0f + p * 6.0f;
            float rayOuter = (maxRadius * 0.75f) * (0.4f + 0.6f * eased);
            g.setColor(coreColor);
            g.setStroke(new BasicStroke(impactType == ImpactType.CRITICAL ? 2.0f : 1.5f));
            for (int i = 0; i < rays; i++) {
                double angle = (2.0 * Math.PI * i / rays) + (Math.PI / 4.0);
                int x1 = centerX + (int) Math.round(Math.cos(angle) * rayInner);
                int y1 = centerY + (int) Math.round(Math.sin(angle) * rayInner);
                int x2 = centerX + (int) Math.round(Math.cos(angle) * rayOuter);
                int y2 = centerY + (int) Math.round(Math.sin(angle) * rayOuter);
                g.drawLine(x1, y1, x2, y2);
            }

            int particleSize = (impactType == ImpactType.CRITICAL) ? 4 : 3;
            g.setColor(primaryColor);
            for (int i = 0; i < particleCount; i++) {
                double angle = (2.0 * Math.PI * i / particleCount) + 0.35;
                float dist = (maxRadius * 0.35f) + (maxRadius * 0.85f * eased);
                int px = centerX + (int) Math.round(Math.cos(angle) * dist) - particleSize / 2;
                int py = centerY + (int) Math.round(Math.sin(angle) * dist) - particleSize / 2;
                g.fillRect(px, py, particleSize, particleSize);
            }
        } finally {
            g.dispose();
        }
    }
}
