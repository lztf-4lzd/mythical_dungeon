package source.application.view;

import source.domain.entity.effect.EffectType;
import source.domain.entity.effect.StatusEffect;

public final class EffectView {
    private final EffectType type;
    private final String name;
    private final int duration;
    private final int value;

    private EffectView(EffectType type, String name, int duration, int value) {
        this.type = type;
        this.name = name == null ? "" : name;
        this.duration = duration;
        this.value = value;
    }

    public static EffectView fromDomain(StatusEffect effect) {
        if (effect == null) {
            return new EffectView(null, "", 0, 0);
        }
        return new EffectView(
                effect.getType(),
                effect.getName(),
                effect.getDuration(),
                effect.getValue());
    }

    public EffectType getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public int getDuration() {
        return duration;
    }

    public int getValue() {
        return value;
    }

    @Override
    public String toString() {
        return name + " (" + duration + " turns)";
    }
}
