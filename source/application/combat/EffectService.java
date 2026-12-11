package source.application.combat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import source.domain.entity.character.Character;
import source.domain.entity.effect.EffectType;
import source.domain.entity.effect.StatusEffect;
import source.domain.entity.skill.Skill;
import source.domain.util.GameRandom;

public final class EffectService {

    private static final Random RNG = GameRandom.getDefault();

    private EffectService() {
    }

    static int getEffectiveSpd(Character character) {
        double effectiveSpeed = character.getStats().getSpeed();
        for (StatusEffect effect : character.getActiveEffects()){
            if (effect.getType() == EffectType.SPD_BUFF){
            int val = Math.max(0, effect.getValue());
            if (val >= 15)  effectiveSpeed = Math.round(effectiveSpeed * (1.0 + val / 100.0));
            }
            else if (effect.getType() == EffectType.FROST){
                int val = Math.max(0, effect.getValue());
                if (val >= 15)  effectiveSpeed = Math.round(effectiveSpeed * (1.0 - val / 100.0));
            }
        }
        return (int) Math.round(effectiveSpeed);
    }

    static TurnStartResult processTurnStartEffectsWithResult(Character character) {
        if (character.getStats().getCurrentHp() <= 0) return new TurnStartResult(false, List.of(), List.of());
        List<StatusEffect> effectsToProcess = character.getActiveEffects();
        if (effectsToProcess.isEmpty()) {
            return new TurnStartResult(false, List.of(), List.of());
        }

        boolean isParalyzed = false;
        List<DamageTick> damageTicks = new ArrayList<>();
        for (StatusEffect effect : effectsToProcess) {
            if (applyTurnStartEffect(character, effect, damageTicks)) {
                isParalyzed = true;
            }
        }

        List<String> expiredEffects =
                decrementEffectDurations(character, character.getActiveEffects());

        return new TurnStartResult(isParalyzed, damageTicks, expiredEffects);
    }

    private static boolean applyTurnStartEffect(
            Character character,
            StatusEffect effect,
            List<DamageTick> damageTicks) {
        switch (effect.getType()) {
            case POISON:
            case BURN:
            case BLEED:
                if (character.getStats().getCurrentHp() <= 0) {
                    return false;
                }
                int lostHp = applyDamage(character, effect.getValue());
                damageTicks.add(new DamageTick(effect.getName(), lostHp));
                return false;
            case REGEN:
                if (character.getStats().getCurrentHp() <= 0) {
                    return false;
                }
                double hp = character.getStats().getCurrentHp();
                double maxHp = character.getStats().getMaxHp();
                character.getStats().setCurrentHp(Math.min(maxHp, hp + effect.getValue()));
                return false;
            case PARALYZE:
                return true;
            default:
                return false;
}
    }

    private static List<String> decrementEffectDurations(
            Character character,
            List<StatusEffect> remainingEffects) {
        List<String> expiredEffects = new ArrayList<>();
        int activeEffectIndex = 0;
        for (StatusEffect effect : remainingEffects) {
            effect.decrementDuration();
            if (effect.getDuration() <= 0) {
                expiredEffects.add(effect.getName());
                character.removeActiveEffect(activeEffectIndex);
            }
                else {
                character.replaceActiveEffect(activeEffectIndex, effect);
                activeEffectIndex++;
            }
        }
        return expiredEffects;
    }

    static int applyDamage(Character character, int damage) {
        double currentHp = character.getStats().getCurrentHp();
        if (damage <= 0 || currentHp <= 0) {
            return 0;
        }
        if (damage >= currentHp) {
            List<StatusEffect> activeEffects = character.getActiveEffects();
            for (int effectIndex = 0; effectIndex < activeEffects.size(); effectIndex++) {
                StatusEffect effect = activeEffects.get(effectIndex);
                if (effect.getType() == EffectType.UNDYING) {
                    double maxHp = character.getStats().getMaxHp();
                    double restoredHp = Math.max(1.0, Math.round(maxHp * effect.getValue() / 100.0));
                    character.getStats().setCurrentHp(restoredHp);
                    character.removeActiveEffect(effectIndex);
                    return (int) Math.max(0, Math.round(currentHp - restoredHp));
                }
            }
        }
        double lost = Math.min(damage, currentHp);
        character.getStats().setCurrentHp(currentHp - lost);
        return (int) Math.round(lost);
}

    static int cleanseNegativeEffects(Character character) {
        List<StatusEffect> activeEffects = character.getActiveEffects();
        int removed = 0;
        for (int effectIndex = 0; effectIndex < activeEffects.size(); effectIndex++){
            StatusEffect effect = activeEffects.get(effectIndex);
            if (isNegativeEffect(effect.getType())){
                character.removeActiveEffect(effectIndex - removed);
                removed++;
            }
        }
        return removed;
    }

    private static boolean isNegativeEffect(EffectType type) {
        return type == EffectType.POISON || type == EffectType.BURN || type == EffectType.BLEED || type == EffectType.FROST || type == EffectType.PARALYZE || type == EffectType.WEAKEN || type == EffectType.DEF_DOWN || type == EffectType.BLIND || type == EffectType.DODGE_DOWN || type == EffectType.CRIT_DOWN || type == EffectType.RESISTANCE_DOWN || type == EffectType.VULNERABLE;
    }

    static AppliedEffect applySkillEffectWithResult(
            Character attacker,
            Character target,
            Skill skill) {
        if (!skill.hasAppliedEffect()) return null;
        StatusEffect effect = skill.getAppliedEffect();
        Character receiver = (skill.isSelfTarget() || !isHarmfulEffect(effect.getType())) ? attacker : target;
        if (receiver.getStats().getCurrentHp() <= 0) return null;
        double baseChance = skill.getEffectApplyChancePercent();
        double finalChance = baseChance;
        if (receiver != attacker && isHarmfulEffect(effect.getType())) {
            finalChance = calculateEffectiveChance(baseChance, receiver.getEffectiveResistancePercent());
        }
        double roll = RNG.nextDouble() * 100.0;
        if (roll >= baseChance) {
            return null;
        }
        if (roll >= finalChance) {

            return new AppliedEffect(receiver, effect.getName(), effect.getType(), true);
        }
        return applySuccessfulEffect(receiver, effect);
    }

    private static AppliedEffect applySuccessfulEffect(
            Character receiver,
            StatusEffect effect) {
        if (effect.getType() == EffectType.INSTANT_DEATH) {
            applyDamage(receiver, (int) Math.ceil(receiver.getStats().getCurrentHp()));
        }
        else {
            receiver.addActiveEffect(effect);
        }
        return new AppliedEffect(receiver, effect.getName(), effect.getType(), false);
    }

    static boolean isHarmfulEffect(EffectType type) {
        return isNegativeEffect(type) || type == EffectType.INSTANT_DEATH;
    }

    private static double calculateEffectiveChance(double baseChance, double finalResistance) {
        return baseChance * (1.0 - finalResistance / 100.0);
    }

    private static double healthRatio(Character character) {
        return character.getStats().getCurrentHp() / Math.max(1, character.getStats().getMaxHp());
    }

    public static final class TurnStartResult {
        private boolean paralyzed;
        private List<DamageTick> damageTicks;
        private List<String> expiredEffects;

        private TurnStartResult(
                boolean paralyzed,
                List<DamageTick> damageTicks,
                List<String> expiredEffects) {
            this.paralyzed = paralyzed;
            this.damageTicks = Collections.unmodifiableList(new ArrayList<>(damageTicks));
            this.expiredEffects = Collections.unmodifiableList(new ArrayList<>(expiredEffects));
        }

        boolean isParalyzed() {
            return paralyzed;
        }

        public List<DamageTick> getDamageTicks() {
            return damageTicks;
        }

        public List<String> getExpiredEffects() {
            return expiredEffects;
        }
    }

    public static final class DamageTick {
        private String effectName;
        private int damage;

        private DamageTick(String effectName, int damage) {
            this.effectName = effectName;
            this.damage = damage;
        }

        public String getEffectName() {
            return effectName;
    }

        public int getDamage() {
            return damage;
    }
    }

    public static final class AppliedEffect {
        private String receiverName;
        private String effectName;
        private EffectType type;
        private boolean resisted;

        private AppliedEffect(Character receiver, String effectName, EffectType type, boolean resisted) {
            this.receiverName = receiver.getName();
            this.effectName = effectName;
            this.type = type;
            this.resisted = resisted;
        }

        public String getReceiverName() {
            return receiverName;
        }

        public String getEffectName() {
            return effectName;
        }

        EffectType getType() {
            return type;
        }

        public boolean wasResisted() {
            return resisted;
        }
    }
}
