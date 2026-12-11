package source.application.combat;

import java.util.List;
import source.domain.entity.character.Character;
import source.domain.entity.effect.EffectType;
import source.domain.entity.monster.Monster;
import source.domain.entity.monster.MonsterCatalogue;
import source.domain.entity.monster.MonsterRole;
import source.domain.entity.skill.Skill;

class RoleTactics implements MonsterTactics {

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

    private Skill evaluateConditionalPriority(Monster monster, Character target, List<Skill> usableSkills) {
        double selfHpRatio = getHealthRatio(monster);
        int selfShield = monster.getStats().getShield();
        MonsterRole role = MonsterCatalogue.getRole(monster.getMonsterId());

        if (selfHpRatio < 0.5) {
            Skill heal = findHealSkill(usableSkills);
            if (heal != null) return heal;
        }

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

        return findNewSelfBuff(usableSkills, monster);
    }

    private static Skill selectFallbackSkill(Character monster, List<Skill> usableSkills) {
        if (monster == null) return null;
        List<Skill> equipped = monster.getEquippedSkills();
        Skill basicAttack = equipped.get(0);
        if (usableSkills == null || usableSkills.isEmpty()) return basicAttack;

        Skill best = null;
        double bestPower = 0.0;
        int bestSlot = Integer.MAX_VALUE;
        for (Skill s : usableSkills) {
            if (s == basicAttack) continue;
            double power = s.getBasicDamage() + s.getDamageScale() * 10;
            if (power <= 0.0) continue;
            int slot = getSkillSlot(equipped, s);
            if (best == null || power > bestPower || (power == bestPower && slot < bestSlot)) {
                best = s;
                bestPower = power;
                bestSlot = slot;
            }
        }
        return best != null ? best : basicAttack;
    }

    private static int getSkillSlot(List<Skill> equipped, Skill skill) {
        if (equipped == null || skill == null) return Integer.MAX_VALUE;
        for (int i = 0; i < equipped.size(); i++){
            Skill s = equipped.get(i);
            if (s != null && s.getName().equalsIgnoreCase(skill.getName())) return i;
        }
        return Integer.MAX_VALUE;
    }

    private static boolean hasEffect(Character character, EffectType type) {
        return DecisionService.hasActiveEffect(character, type);
    }

    private static Skill find(List<Skill> skills, String name) {
        return DecisionService.findSkillByName(skills, name);
    }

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
