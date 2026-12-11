package source.application.view;

import source.domain.entity.elemental.Elemental;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class CombatantView {
    private final String name;
    private final String className;
    private final int level;
    private final Elemental element;
    private final int currentHp;
    private final int maxHp;
    private final int currentSta;
    private final int maxSta;
    private final int shield;
    private final List<EffectView> activeEffects;
    private final boolean isBoss;

    public CombatantView(
            String name,
            String className,
            int level,
            Elemental element,
            int currentHp,
            int maxHp,
            int currentSta,
            int maxSta,
            int shield,
            List<EffectView> activeEffects,
            boolean isBoss) {
        this.name = name == null ? "" : name;
        this.className = className == null ? "" : className;
        this.level = Math.max(1, level);
        this.element = element == null ? Elemental.NORMAL : element;
        this.currentHp = Math.max(0, currentHp);
        this.maxHp = Math.max(1, maxHp);
        this.currentSta = Math.max(0, currentSta);
        this.maxSta = Math.max(1, maxSta);
        this.shield = Math.max(0, shield);
        this.activeEffects = activeEffects == null
                ? List.of()
                : Collections.unmodifiableList(new ArrayList<>(activeEffects));
        this.isBoss = isBoss;
    }

    public String getName() {
        return name;
    }

    public String getClassName() {
        return className;
    }

    public String getTypeIdentifier() {
        return className;
    }

    public int getLevel() {
        return level;
    }

    public Elemental getElement() {
        return element;
    }

    public int getCurrentHp() {
        return currentHp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public int getCurrentSta() {
        return currentSta;
    }

    public int getMaxSta() {
        return maxSta;
    }

    public int getShield() {
        return shield;
    }

    public List<EffectView> getActiveEffects() {
        return activeEffects;
    }

    public boolean isBoss() {
        return isBoss;
    }

    public String getDisplayName() {
        if (name == null || name.isEmpty()) {
            return "";
        }
        String upper = name.toUpperCase();
        if (upper.contains("[MINI-BOSS]") || upper.contains("[BOSS]")) {
            return name;
        }
        return isBoss ? name + " [BOSS]" : name;
    }
}
