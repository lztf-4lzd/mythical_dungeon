package source.application.flow;

import source.application.view.MotionType;
import source.domain.entity.skill.Skill;

import java.util.Locale;

/**
 * Phân loại kỹ năng chiến đấu vào các nhóm chuyển động hoạt ảnh trình diễn
 * (Cận chiến, Đạn đạo tầm xa, Thi triển phép, Cường hóa) mà không làm thay đổi
 * mô hình source.domain.
 * Người phụ trách: Thành viên 3 (Luồng Game & Sinh Ngục tối)
 */
public final class MotionClassifier {

    private MotionClassifier() {
    }

    /**
     * Xác định kiểu chuyển động hoạt ảnh cho một đòn đánh dựa trên thuộc tính kỹ
     * năng và lớp nhân vật.
     */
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
