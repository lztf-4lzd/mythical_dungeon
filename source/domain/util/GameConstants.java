package source.domain.util;

public final class GameConstants {
    private GameConstants() {}

    public static final int MAX_LEVEL = 10;

    public static final int BASE_EXP = 100;

    public static final int MAX_SKILL_SLOTS = 5;

    public static final int REGULAR_SKILL_PICKS = 3;

    public static final int ULTIMATE_SKILL_PICKS = 1;

    public static final int TACTICAL_SKILL_PICKS = REGULAR_SKILL_PICKS + ULTIMATE_SKILL_PICKS;

    public static final int HERO_BATTLE_SKILLS = 1 + TACTICAL_SKILL_PICKS;

    public static final int MONSTER_BATTLE_SKILLS = 4;

    public static final int BOSS_SIGNATURE_SKILLS = 2;

    public static final int ROUND_STAMINA_RECOVERY = 9;

    public static final int ENRAGE_START_ROUND = 60;

    public static final double ENRAGE_MULTIPLIER_STEP = 0.10;

    public static final double BOSS_HP_MULTIPLIER = 2.0;

    public static final double MINI_BOSS_HP_MULTIPLIER = 1.5;

    public static final double MULTIPLIER_ADVANTAGE = 1.5;

    public static final double MULTIPLIER_DISADVANTAGE = 0.75;

    public static final double MULTIPLIER_NORMAL = 1.0;

    public static final double CRIT_MULTIPLIER = 1.5;

    public static final double HP_BASE = 60.0;

    public static final double HP_PER_VIT = 8.0;

    public static final double HP_PER_STR = 2.0;

    public static final double STAMINA_BASE = 30.0;

    public static final double STAMINA_PER_END = 3.0;

    public static final double STAMINA_PER_DEX = 0.5;

    public static final double ATTACK_BASE = 8.0;

    public static final double ATTACK_PER_STR_OR_INT = 1.2;

    public static final double ATTACK_PER_DEX_OR_MND = 0.25;

    public static final double DEFENSE_BASE = 5.0;

    public static final double DEFENSE_PER_VIT_OR_MND = 0.8;

    public static final double DEFENSE_PER_END_OR_INT = 0.4;

    public static final double SPEED_BASE = 10.0;

    public static final double SPEED_PER_DEX = 0.6;

    public static final double CRIT_BASE = 3.0;

    public static final double CRIT_PER_DEX = 0.12;

    public static final double CRIT_MAX = 25.0;

    public static final double RESISTANCE_PER_VIT = 0.25;

    public static final double RESISTANCE_PER_MND = 0.05;

    public static final double RESISTANCE_MAX = 35.0;

    public static final double ACCURACY_BASE = 90.0;

    public static final double ACCURACY_PER_DEX = 0.15;

    public static final double ACCURACY_MAX = 100.0;

    public static final double DODGE_BASE = 0.0;

    public static final double DODGE_PER_DEX = 0.20;

    public static final double DODGE_MAX = 30.0;
}
