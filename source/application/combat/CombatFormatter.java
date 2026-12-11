package source.application.combat;

import java.util.List;
import source.domain.calculator.DamageResult;
import source.domain.entity.character.Character;

final class CombatFormatter {

    private CombatFormatter() {}

    static void formatTurnStartEffects(
            Character character,
            EffectService.TurnStartResult turnStartResult,
            List<String> messages) {
        if (turnStartResult == null || messages == null) return;
        for (EffectService.DamageTick damageTick : turnStartResult.getDamageTicks()){
            messages.add(damageTick.getEffectName() + " deals "
            + damageTick.getDamage() + " damage to " + character.getName() + ".");
        }
        if (!turnStartResult.getDamageTicks().isEmpty()){
            int hpRemaining = (int) Math.ceil(character.getStats().getCurrentHp());
            messages.add(character.getName() + " has " + hpRemaining + " HP remaining.");
        }

        for (String effectName : turnStartResult.getExpiredEffects()) {
            messages.add(character.getName() + "'s " + effectName + " has expired.");
        }
    }

    static void formatActionResult(
            Character attacker,
            Character target,
            ActionService.ActionResult actionResult,
            List<String> messages) {
        if (actionResult == null || messages == null) return;
        DamageResult damageResult = actionResult.getDamageResult();
        if (actionResult.wasMissed()) messages.add("Miss!");
        else if (damageResult != null){
            formatDamageDetails(attacker, target, actionResult, damageResult, messages);
        }
        formatSupportDetails(attacker, actionResult, messages);
    }

    private static void formatDamageDetails(
            Character attacker,
            Character target,
            ActionService.ActionResult actionResult,
            DamageResult damageResult,
            List<String> messages) {
        double elementMultiplier = damageResult.getElementalMultiplier();
        if (elementMultiplier > 1.0) messages.add(String.format(java.util.Locale.ROOT,"Elemental advantage! (%.2fx)",elementMultiplier));
        if (elementMultiplier < 1.0) messages.add(String.format(java.util.Locale.ROOT,"Elemental disadvantage! (%.2fx)",elementMultiplier));
        if (damageResult.isCriticalHit()) messages.add("Critical hit!");
        if (!damageResult.getTriggeredMechanicNote().isEmpty()) messages.add(damageResult.getTriggeredMechanicNote());
        messages.add(attacker.getName() + " deals " + damageResult.getFinalDamage() + " damage to " + target.getName() + ".");
        if (actionResult.getShieldAbsorbed() > 0) messages.add(target.getName() + "'s shield absorbs " + actionResult.getShieldAbsorbed() + " damage.");
        messages.add(target.getName() + " loses " + actionResult.getHealthDamage() + " HP.");
        if (actionResult.getLifestealRestored() > 0) messages.add(attacker.getName() + " drains " + actionResult.getLifestealRestored() + " HP.");
        int targetHpRemaining = (int) Math.ceil(target.getStats().getCurrentHp());
        messages.add(target.getName() + " has " + targetHpRemaining + " HP remaining.");
    }

    private static void formatSupportDetails(
            Character attacker,
            ActionService.ActionResult actionResult,
            List<String> messages) {
        if (actionResult.getSelfSacrificedHp() > 0) messages.add(attacker.getName() + " sacrifices "+ actionResult.getSelfSacrificedHp() + " HP.");
        if (actionResult.getHealthRestored() > 0) messages.add(attacker.getName() + " restores " + actionResult.getHealthRestored() + " HP.");
        if (actionResult.getStaminaRestored() > 0) messages.add(attacker.getName() + " restores " + actionResult.getStaminaRestored() + " STA.");
        if (actionResult.getCleansedEffects() > 0) messages.add(attacker.getName() + " cleanses " + actionResult.getCleansedEffects() + " negative effects.");
    }

    static void formatAppliedEffect(
            EffectService.AppliedEffect appliedEffect,
            List<String> messages) {
        if (appliedEffect == null || messages == null) return;
        String receiverName = appliedEffect.getReceiverName();
        if (appliedEffect.wasResisted()){
            messages.add(receiverName + " resisted " + appliedEffect.getEffectName() + ".");
            return;
        }
        if (EffectService.isHarmfulEffect(appliedEffect.getType())) {
            messages.add(receiverName + " is afflicted with " + appliedEffect.getEffectName() + ".");
        }
        else {
            messages.add(receiverName + " gains " + appliedEffect.getEffectName() + ".");
        }
    }
}
