package source.application.combat;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import source.domain.entity.character.Character;
import source.domain.entity.effect.EffectType;
import source.domain.entity.effect.StatusEffect;
import source.domain.entity.skill.Skill;
import source.domain.entity.skill.SkillMods;
import source.domain.util.GameRandom;

/**
 * Lựa chọn kỹ năng hành động cho quái vật dựa trên thể lực hiện có và thứ tự ưu tiên chiến thuật.
 * Người phụ trách: Thành viên 2 (Combat Engine & AI Quái vật)
 */
final class DecisionService {
    /** Bộ sinh số ngẫu nhiên mặc định cho quyết định của quái vật. */
    private static final Random RNG = GameRandom.getDefault();

    private DecisionService() {}

    /**
     * Chọn một kỹ năng khả dụng cho quái vật trong lượt hiện tại.
     *
     * @param monster quái vật đang tới lượt
     * @param target đối thủ của quái vật
     * @return kỹ năng được chọn
     */
    static Skill chooseMonsterSkill(Character monster, Character target) {
        if (monster.getStats().getCurrentHp() <= 0) return monster.getEquippedSkills().get(0); 
        //Tuyệt kỹ có điều kiện ngưỡng HP được ưu tiên ngay khi thỏa mãn toàn bộ điều kiện.
        List<Skill> usableSkills = new ArrayList<>();
        for (Skill skill : monster.getEquippedSkills()){
            if (!isAvailable(skill, monster, target)) continue;
            if (hasUltimateThreshold(skill)) return skill;
            usableSkills.add(skill);
        }
        Skill tactical = MonsterTactics.Registry.get(monster).selectTacticalSkill(monster, target, usableSkills);
        return tactical != null ? tactical : monster.getEquippedSkills().get(0); //Nếu không có kỹ năng chiến thuật, dùng kỹ năng cơ bản.
    }

    /** Kiểm tra thể lực, giới hạn 1 lần/trận và điều kiện ngưỡng HP của tuyệt kỹ trước khi chọn. */
    private static boolean isAvailable(Skill skill, Character monster, Character target) {
        boolean alreadyUsed = skill.getSkillMods().isOncePerBattle() && monster.hasUsedOnceSkill(skill.getName());
        if (alreadyUsed || skill.getStaminaCost() > monster.getStats().getCurrentSta()) return false;
        return !hasUltimateThreshold(skill) || meetsUltimateThresholds(skill, monster, target);
    }

    /** Kiểm tra xem kỹ năng có khai báo điều kiện ngưỡng HP của bản thân hoặc mục tiêu hay không. */
    private static boolean hasUltimateThreshold(Skill skill) {
        SkillMods mods = skill.getSkillMods();
        return mods.getUltimateSelfHpThreshold() >= 0.0 || mods.getUltimateTargetHpThreshold() >= 0.0;
    }

    /** Kiểm tra mọi điều kiện ngưỡng HP đã cấu hình; điều kiện âm nghĩa là không giới hạn. */
    private static boolean meetsUltimateThresholds(Skill skill, Character monster, Character target) {
        SkillMods mods = skill.getSkillMods();
        double selfHpMax = mods.getUltimateSelfHpThreshold();
        double targetHpMax = mods.getUltimateTargetHpThreshold();
        if (selfHpMax >= 0.0 && healthRatio(monster) > selfHpMax) return false;
        if (targetHpMax >= 0.0 && healthRatio(target) > targetHpMax) return false;
        return true;
    }

    /** Tính tỷ lệ HP hiện tại trên HP tối đa để kiểm tra điều kiện kích hoạt tuyệt kỹ. */
    private static double healthRatio(Character character) {
        if (character == null) return 0.0;
        return character.getStats().getCurrentHp() / Math.max(1, character.getStats().getMaxHp());
    }

    /** Kiểm tra xem nhân vật có đang mang hiệu ứng trạng thái chỉ định hay không. */
    static boolean hasActiveEffect(Character character, EffectType type) {
        if (character == null || character.getActiveEffects() == null) return false;
        for (StatusEffect effect : character.getActiveEffects()){
            if (effect.getType() == type) return true;
        }
        return false;
    }

    /** Tìm kỹ năng trong danh sách khả dụng theo tên (không phân biệt hoa thường). */
    static Skill findSkillByName(List<Skill> skills, String name) {
        for (Skill skill : skills){
            if (skill.getName().equalsIgnoreCase(name)) return skill;
        }
        return null;
    }
}
