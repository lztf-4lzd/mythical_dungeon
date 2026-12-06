package source.application.combat;

import java.util.List;
import source.domain.entity.character.Character;
import source.domain.entity.effect.EffectType;
import source.domain.entity.monster.Monster;
import source.domain.entity.monster.MonsterCatalogue;
import source.domain.entity.monster.MonsterRole;
import source.domain.entity.skill.Skill;


/**
 * Chiến lược AI cụ thể thực thi quy tắc ưu tiên chiến thuật cho toàn bộ 33 {@link Monster}.
 *
 * <p>Trình tự đánh giá:
 * <ol>
 *   <li>Ưu tiên 1 đến 3: kiểm tra điều kiện quan sát được theo từng loài quái (tỷ lệ HP, thể lực,
 *       khiên, hiệu ứng trạng thái). Điều kiện đầu tiên có kỹ năng đang trang bị và đủ điều kiện dùng
 *       sẽ được chọn.</li>
 *   <li>Ưu tiên 4 (Dự phòng tất định): khi không có điều kiện ưu tiên nào khớp, chọn kỹ năng chiến thuật
 *       khả dụng có {@code Power = basicDamage + scale * 10} cao nhất (nếu bằng nhau thì ưu tiên ô nhỏ hơn).</li>
 *   <li>Đánh thường: chỉ chọn khi không có kỹ năng chiến thuật nào khả dụng.</li>
 * </ol>
 * Người phụ trách: Thành viên 2 (Combat Engine & AI Quái vật)
 */
class RoleTactics implements MonsterTactics {

    /** Đánh giá ưu tiên chiến thuật để chọn kỹ năng cho quái vật hướng dữ liệu. */
    @Override
    public Skill selectTacticalSkill(Character monster, Character target, List<Skill> usableSkills) {
        if (monster == null) return null;
        if (usableSkills == null || usableSkills.isEmpty()) return monster.getEquippedSkills().get(0);
        if (target != null && monster instanceof Monster cm){
            Skill conditional = evaluateConditionalPriority(cm, target, usableSkills);
            if (conditional != null) return conditional;
        }
        return selectFallbackSkill(monster, usableSkills);
    }

    /**
     * Đánh giá các điều kiện Ưu tiên 1, 2 và 3 cho quái vật hiện tại.
     * Trả về kỹ năng được chọn nếu khả dụng, hoặc {@code null} nếu không điều kiện nào khớp.
     */
    private Skill evaluateConditionalPriority(Monster monster, Character target, List<Skill> usableSkills) {
        double selfHpRatio = getHealthRatio(monster);
        int selfShield = monster.getStats().getShield();
        MonsterRole role = MonsterCatalogue.getRole(monster.getMonsterId());
        // Ưu tiên 1: máu thấp thì hồi máu
        if (selfHpRatio < 0.5) {
            Skill heal = findHealSkill(usableSkills);
            if (heal != null) return heal;
        }
        // Ưu tiên 2: quy tắc riêng theo vai trò
        if (role == MonsterRole.VANGUARD_TANK && selfShield <= 0) {
            Skill shield = findByEffect(usableSkills, EffectType.SHIELD);
            if (shield != null) return shield;
        }
        boolean isControlRole = role == MonsterRole.CONTROLLER_HEXER
                || role == MonsterRole.ELEMENTAL_CASTER
                || role == MonsterRole.RANGED_MARKSMAN;
        if (isControlRole) {
            Skill debuff = findNewDebuff(usableSkills, target);
            if (debuff != null) return debuff;
        }

        // Ưu tiên 3: tự buff nếu chưa có
        return findNewSelfBuff(usableSkills, monster);
    }


    /**
     * Ưu tiên 4 / Dự phòng: chọn kỹ năng chiến thuật trong {@code usableSkills}
     * có chỉ số {@code Power = basicDamage + scale * 10} cao nhất.
     * Nếu bằng nhau thì ưu tiên ô kỹ năng có chỉ số nhỏ hơn ({@code Slot 1 > Slot 2 > Slot 3}).
     * Nếu không có kỹ năng chiến thuật nào khả dụng, quay về đòn đánh thường mặc định.
     */
    private static Skill selectFallbackSkill(Character monster, List<Skill> usableSkills) {
        if (monster == null) return null;
        List<Skill> equipped = monster.getEquippedSkills();
        Skill basicAttack = equipped.get(0);
        if (usableSkills == null || usableSkills.isEmpty()) return basicAttack;

        Skill best = null;
        double bestPower = 0.0;
        int bestSlot = Integer.MAX_VALUE;
        for (Skill s : usableSkills) {
            if (s == basicAttack) continue;                          // bỏ qua đòn đánh thường
            double power = s.getBasicDamage() + s.getDamageScale() * 10;                         // basicDamage + scale * 10
            if (power <= 0.0) continue;   // chiêu không gây sát thương thì không phải "chiêu mạnh nhất"
            int slot = getSkillSlot(equipped, s);
            if (best == null || power > bestPower || (power == bestPower && slot < bestSlot)) {
                best = s;
                bestPower = power;
                bestSlot = slot;
            }
        }
        return best != null ? best : basicAttack;
    }

    /** Tìm vị trí ô (slot index) của một kỹ năng trong danh sách đang trang bị. */
    private static int getSkillSlot(List<Skill> equipped, Skill skill) {
        if (equipped == null || skill == null) return Integer.MAX_VALUE;
        for (int i = 0; i < equipped.size(); i++){
            Skill s = equipped.get(i);
            if (s != null && s.getName().equalsIgnoreCase(skill.getName())) return i;
        }
        return Integer.MAX_VALUE;
    }

    /** Kiểm tra nhanh xem nhân vật có đang mang hiệu ứng trạng thái chỉ định hay không. */
    private static boolean hasEffect(Character character, EffectType type) {
        return DecisionService.hasActiveEffect(character, type);
    }

    /** Tìm kỹ năng theo tên trong danh sách kỹ năng khả dụng. */
    private static Skill find(List<Skill> skills, String name) {
        return DecisionService.findSkillByName(skills, name);
    }

    /** Tính tỷ lệ HP hiện tại trên HP tối đa của nhân vật. */
    private static double getHealthRatio(Character character) {
        if (character == null) return 0.0;
        double maxHp = character.getStats().getMaxHp();
        return character.getStats().getCurrentHp() / Math.max(1, maxHp);
    }

    private static Skill findByEffect(List<Skill> skills, EffectType type) {
        for (Skill s : skills) {
            if (s.hasAppliedEffect() && s.getAppliedEffect().getType() == type) return s;
        }
        return null;
    }

    private static Skill findHealSkill(List<Skill> skills) {
        for (Skill s : skills) {
            if (s.getSkillMods().getHpRestoreRatio() > 0) return s;
        }
        return null;
    }

    private static Skill findNewDebuff(List<Skill> skills, Character target) {
        for (Skill s : skills) {
            if (!s.hasAppliedEffect() || s.isSelfTarget()) continue;
            EffectType type = s.getAppliedEffect().getType();
            if (EffectService.isHarmfulEffect(type) && !hasEffect(target, type)) return s;
        }
        return null;
    }

    private static Skill findNewSelfBuff(List<Skill> skills, Character monster) {
        for (Skill s : skills) {
            if (!s.hasAppliedEffect()) continue;
            EffectType type = s.getAppliedEffect().getType();
            if (!EffectService.isHarmfulEffect(type) && !hasEffect(monster, type)) return s;
        }
        return null;
    }
}
