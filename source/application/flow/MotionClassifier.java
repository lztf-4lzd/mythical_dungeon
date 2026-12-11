package source.application.flow;

import source.application.view.MotionType;
import source.domain.entity.skill.Skill;

import java.util.Locale;

public final class MotionClassifier {

    private MotionClassifier() {
    }

    public static MotionType classify(Skill skill, String attackerClass) {
        if (skill == null)
            return MotionType.MELEE;
        if (skill.isSelfTarget())
            return MotionType.BUFF;
        String skillName = skill.getName() != null ? skill.getName().trim().toLowerCase(Locale.ROOT) : "";
        String cls = attackerClass != null ? attackerClass.trim().toLowerCase(Locale.ROOT) : "";
        switch (cls) {
            case "warrior":
                return MotionType.MELEE;

            case "mage":
                switch (skillName) {
                    case "fireball":
                    case "frost bolt":
                        return MotionType.PROJECTILE;

                    default:
                        return MotionType.CASTING;
                }

            case "paladin":
                switch (skillName) {
                    case "holy smite":
                    case "consecrated hammer":
                    case "aegis bash":
                    case "crusader's verdict":
                    case "judgement of light":
                        return MotionType.MELEE;

                    default:
                        return MotionType.CASTING;
                }

            case "archer":
                return MotionType.PROJECTILE;
            default:
                return MotionType.MELEE;
        }
    }
}
