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

final class DecisionService {

    private static final Random RNG = GameRandom.getDefault();

    private DecisionService() {}

    static Skill chooseMonsterSkill(Character monster, Character target) {
        if (monster.getStats().getCurrentHp() <= 0) return monster.getEquippedSkills().get(0);

        List<Skill> usableSkills = new ArrayList<>();
        for (Skill skill : monster.getEquippedSkills()){
            if (!isAvailable(skill, monster, target)) continue;
            if (hasUltimateThreshold(skill)) return skill;
            usableSkills.add(skill);
        }
        Skill tactical = MonsterTactics.Registry.get(monster).selectTacticalSkill(monster, target, usableSkills);
        return tactical != null ? tactical : monster.getEquippedSkills().get(0);
    }

    private static boolean isAvailable(Skill skill, Character monster, Character target) {
        boolean alreadyUsed = skill.getSkillMods().isOncePerBattle() && monster.hasUsedOnceSkill(skill.getName());
        if (alreadyUsed || skill.getStaminaCost() > monster.getStats().getCurrentSta()) return false;
        return !hasUltimateThreshold(skill) || meetsUltimateThresholds(skill, monster, target);
    }

    private static boolean hasUltimateThreshold(Skill skill) {
        SkillMods mods = skill.getSkillMods();
        return mods.getUltimateSelfHpThreshold() >= 0.0 || mods.getUltimateTargetHpThreshold() >= 0.0;
    }

    private static boolean meetsUltimateThresholds(Skill skill, Character monster, Character target) {
        SkillMods mods = skill.getSkillMods();
        double selfHpMax = mods.getUltimateSelfHpThreshold();
        double targetHpMax = mods.getUltimateTargetHpThreshold();
        if (selfHpMax >= 0.0 && healthRatio(monster) > selfHpMax) return false;
        if (targetHpMax >= 0.0 && healthRatio(target) > targetHpMax) return false;
        return true;
    }

    private static double healthRatio(Character character) {
        if (character == null) return 0.0;
        return character.getStats().getCurrentHp() / Math.max(1, character.getStats().getMaxHp());
    }

    static boolean hasActiveEffect(Character character, EffectType type) {
        if (character == null || character.getActiveEffects() == null) return false;
        for (StatusEffect effect : character.getActiveEffects()){
            if (effect.getType() == type) return true;
        }
        return false;
    }

    static Skill findSkillByName(List<Skill> skills, String name) {
        for (Skill skill : skills){
            if (skill.getName().equalsIgnoreCase(name)) return skill;
        }
        return null;
    }
}
