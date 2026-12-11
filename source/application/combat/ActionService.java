package source.application.combat;

import java.util.Random;
import source.domain.calculator.DamageCalculator;
import source.domain.calculator.DamageResult;
import source.domain.entity.character.Character;
import source.domain.entity.skill.Skill;
import source.domain.entity.skill.SkillMods;
import source.domain.util.GameRandom;

public final class ActionService {

    private static final Random RNG = GameRandom.getDefault();

    private ActionService() {}

    static ActionResult executeSkillActionWithResult(
            Character attacker,
            Character target,
            Skill skill,
            double damageMultiplier) {
        if (!canExecuteSkill(attacker, skill)) return ActionResult.notExecuted();
        attacker.getStats().setCurrentStamina(Math.max(0, attacker.getStats().getCurrentSta() - skill.getStaminaCost()));
        SkillMods mods = skill.getSkillMods();
        int restoredHealth = applyHealing(attacker, mods);
        int staminaRestored = applyStaminaRestoration(attacker, mods);
        int cleansedEffects = mods.isCleanseSelf() ? EffectService.cleanseNegativeEffects(attacker) : 0;
        if (isOffensiveSkill(skill)) {
            return executeOffensiveSkill(attacker, target, skill, restoredHealth, staminaRestored, cleansedEffects, damageMultiplier);
        }
        return buildNonDamageResult(attacker, skill, false, restoredHealth, staminaRestored, cleansedEffects);
    }

    private static boolean canExecuteSkill(Character attacker, Skill skill) {
        if (skill.getSkillMods().isOncePerBattle() && attacker.hasUsedOnceSkill(skill.getName())) return false;
        return attacker.getStats().getCurrentSta() >= skill.getStaminaCost();
    }

    private static int applyHealing(Character attacker, SkillMods mods) {
        if (mods.getHpRestoreRatio() <= 0) return 0;
        double maxHp = attacker.getStats().getMaxHp();
        double healAmount = maxHp * mods.getHpRestoreRatio();
        double preCurrentHp = attacker.getStats().getCurrentHp();
        attacker.getStats().setCurrentHp(Math.min(maxHp, attacker.getStats().getCurrentHp() + healAmount));
        double realHealAmount = attacker.getStats().getCurrentHp() - preCurrentHp;
        return (int) Math.round(realHealAmount);
    }

    private static int applyStaminaRestoration(Character attacker, SkillMods mods) {
        if (mods.getStaminaRestoreAmount() > 0) {
            int maxSta = attacker.getStats().getMaxSta();
            int staRestoration = Math.min(mods.getStaminaRestoreAmount(), maxSta - attacker.getStats().getCurrentSta());
            attacker.getStats().setCurrentStamina(attacker.getStats().getCurrentSta() + staRestoration);
            return staRestoration;
        }
        return 0;
    }

    private static int applySelfSacrifice(Character attacker, SkillMods mods) {
        if (mods.getSelfSacrificeRatio() <= 0) return 0;
        double maxHp = attacker.getStats().getMaxHp();
        double currentHp = attacker.getStats().getCurrentHp();
        if (currentHp <= 1) return 0;
        double lostHp = Math.min(currentHp - 1, maxHp * mods.getSelfSacrificeRatio());
        currentHp = Math.max(1, currentHp - maxHp * mods.getSelfSacrificeRatio());
        attacker.getStats().setCurrentHp(currentHp);
        return (int) Math.round(lostHp);
    }

    private static ActionResult executeOffensiveSkill(
        Character attacker,
        Character target,
        Skill skill,
        int restoredHealth,
        int staminaRestored,
        int cleansedEffects,
        double damageMultiplier) {
        SkillMods mods = skill.getSkillMods();

        if (!hitsTarget(attacker, target)) {
            return buildNonDamageResult(attacker, skill, true,
                    restoredHealth, staminaRestored, cleansedEffects);
        }

        if (!hasDirectDamage(skill)) {
            return buildNonDamageResult(attacker, skill, false,
                    restoredHealth, staminaRestored, cleansedEffects);
        }

        DamageResult calculated = DamageCalculator.calculateAttackDamage(attacker, target, skill, RNG);

        DamageResult damageResult = calculated;
        if (damageMultiplier > 1.0) {
            int boosted = (int) Math.round(calculated.getFinalDamage() * damageMultiplier);
            damageResult = new DamageResult(boosted,
                    calculated.isCriticalHit(),
                    calculated.getElementalMultiplier(),
                    calculated.getTriggeredMechanicNote());
        }
        int damage = damageResult.getFinalDamage();

        int shield = target.getStats().getShield();
        int shieldAbsorbed = Math.min(shield, damage);
        if (shieldAbsorbed > 0) {
            target.setShieldAmount(shield - shieldAbsorbed);
        }

        int healthDamage = EffectService.applyDamage(target, damage - shieldAbsorbed);

        int lifestealRestored = 0;
        if (mods.getLifeStealRatio() > 0 && healthDamage > 0) {
            double maxHp = attacker.getStats().getMaxHp();
            double hpBefore = attacker.getStats().getCurrentHp();
            double hpAfter = Math.min(maxHp, hpBefore + healthDamage * mods.getLifeStealRatio());
            attacker.getStats().setCurrentHp(hpAfter);
            lifestealRestored = (int) Math.round(hpAfter - hpBefore);
        }

        int selfSacrificedHp = 0;
        if (mods.getSelfSacrificeRatio() > 0) {
            selfSacrificedHp = applySelfSacrifice(attacker, mods);
        }
        markOnceSkillUsed(attacker, skill);

        return new ActionResult(true, false, damageResult, shieldAbsorbed, healthDamage,
                restoredHealth, staminaRestored, lifestealRestored,
                cleansedEffects, selfSacrificedHp);
    }

    private static ActionResult buildNonDamageResult(
            Character attacker,
            Skill skill,
            boolean missed,
            int restoredHealth,
            int staminaRestored,
            int cleansedEffects) {
        int selfSacrificedHp = 0;
        if (skill.getSkillMods().getSelfSacrificeRatio() > 0){
            selfSacrificedHp = applySelfSacrifice(attacker, skill.getSkillMods());
        }
        markOnceSkillUsed(attacker, skill);
        return new ActionResult(true, missed, null, 0, 0, restoredHealth, staminaRestored, 0, cleansedEffects, selfSacrificedHp);
    }

    private static boolean isOffensiveSkill(Skill skill) {
        if (hasDirectDamage(skill)) return true;
        return !skill.isSelfTarget() && skill.hasAppliedEffect() && EffectService.isHarmfulEffect(skill.getAppliedEffect().getType());
    }

    private static boolean hasDirectDamage(Skill skill) {
        return skill.getBasicDamage() > 0.0 || skill.getDamageScale() > 0.0;
    }

    private static boolean hitsTarget(Character attacker, Character target) {
        return RNG.nextDouble() * 100.0 < calculateHitChance(attacker, target);
    }

    private static double calculateHitChance(Character attacker, Character target) {
        double hitChance = attacker.getEffectiveAccuracyPercent() - target.getEffectiveDodgePercent();
        if (Double.isNaN(hitChance)) return 0.0;
        return Math.max(0.0, Math.min(100.0, hitChance));
    }

    private static void markOnceSkillUsed(Character attacker, Skill skill) {
        if (skill.getSkillMods().isOncePerBattle()) attacker.markOnceSkillAsUsed(skill.getName());
    }

    public static final class ActionResult {
        private boolean executed;
        private boolean missed;
        private DamageResult damageResult;
        private int shieldAbsorbed;
        private int healthDamage;
        private int healthRestored;
        private int staminaRestored;
        private int lifestealRestored;
        private int cleansedEffects;
        private int selfSacrificedHp;

        private ActionResult(
                boolean executed,
                boolean missed,
                DamageResult damageResult,
                int shieldAbsorbed,
                int healthDamage,
                int healthRestored,
                int staminaRestored,
                int lifestealRestored,
                int cleansedEffects,
                int selfSacrificedHp) {
            this.executed = executed;
            this.missed = missed;
            this.damageResult = damageResult;
            this.shieldAbsorbed = shieldAbsorbed;
            this.healthDamage = healthDamage;
            this.healthRestored = healthRestored;
            this.staminaRestored = staminaRestored;
            this.lifestealRestored = lifestealRestored;
            this.cleansedEffects = cleansedEffects;
            this.selfSacrificedHp = selfSacrificedHp;
        }

        private static ActionResult notExecuted() {
            return new ActionResult(false, false, null, 0, 0, 0, 0, 0, 0, 0);
        }

        public boolean wasExecuted() {
            return executed;
        }

        public boolean wasMissed() {
            return missed;
        }

        public DamageResult getDamageResult() {
            return damageResult;
        }

        public int getShieldAbsorbed() {
            return shieldAbsorbed;
        }

        public int getHealthDamage() {
            return healthDamage;
        }

        public int getHealthRestored() {
            return healthRestored;
        }

        public int getStaminaRestored() {
            return staminaRestored;
        }

        public int getLifestealRestored() {
            return lifestealRestored;
        }

        public int getCleansedEffects() {
            return cleansedEffects;
        }

        public int getSelfSacrificedHp() {
            return selfSacrificedHp;
        }
    }
}
