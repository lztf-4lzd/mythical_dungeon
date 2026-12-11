package source.application.view;

public final class AnimationEvent {

    public enum EventType {

        ACTION_NAME,

        DAMAGE_HP,

        DAMAGE_SHIELD,

        HEAL_HP,

        RESTORE_STA,

        MISS,

        CRITICAL_HIT,

        EFFECT_TICK,

        EFFECT_APPLIED,

        EFFECT_RESISTED,

        EFFECT_EXPIRED,

        DEFEAT
    }

    private final EventType type;

    private final String sourceName;

    private final String targetName;

    private final int value;

    private final String description;

    private final boolean isCrit;

    private final MotionType motionType;

    public AnimationEvent(
            EventType type,
            String sourceName,
            String targetName,
            int value,
            String description,
            boolean isCrit) {
        this(type, sourceName, targetName, value, description, isCrit, null);
    }

    public AnimationEvent(
            EventType type,
            String sourceName,
            String targetName,
            int value,
            String description,
            boolean isCrit,
            MotionType motionType) {
        this.type = type;
        this.sourceName = sourceName == null ? "" : sourceName;
        this.targetName = targetName == null ? "" : targetName;
        this.value = value;
        this.description = description == null ? "" : description;
        this.isCrit = isCrit;
        this.motionType = motionType;
    }

    public EventType getType() {
        return type;
    }

    public String getSourceName() {
        return sourceName;
    }

    public String getTargetName() {
        return targetName;
    }

    public int getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }

    public boolean isCrit() {
        return isCrit;
    }

    public MotionType getMotionType() {
        return motionType;
    }

    @Override
    public String toString() {
        return "[" + type + "] " + sourceName + " -> " + targetName + ": " + value + " (" + description + ")";
    }
}
