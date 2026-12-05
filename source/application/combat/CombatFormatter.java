package source.application.combat;

import java.util.List;
import source.domain.calculator.DamageResult;
import source.domain.entity.character.Character;

/**
 * Dịch vụ tiện ích định dạng các thông điệp phản hồi chiến đấu cho hiệu ứng đầu lượt,
 * kết quả hành động, chi tiết sát thương, hồi phục hỗ trợ và hiệu ứng trạng thái
 * thành danh sách chuỗi cho {@link TurnReport}.
 * Người phụ trách: Thành viên 2 (Combat Engine & AI Quái vật)
 */
final class CombatFormatter {

    private CombatFormatter() {}

    /**
     * Định dạng các nhịp sát thương DoT và hiệu ứng hết hạn ở đầu lượt vào danh sách thông điệp.
     *
     * @param character chiến binh đang ở đầu lượt
     * @param turnStartResult kết quả xử lý hiệu ứng đầu lượt
     * @param messages danh sách nhận các chuỗi thông điệp
     */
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
    /**
     * Định dạng thông báo trượt, chi tiết sát thương, hồi phục hỗ trợ và trạng thái HP/STA vào danh sách.
     *
     * @param attacker nhân vật thực hiện kỹ năng
     * @param target nhân vật mục tiêu
     * @param actionResult kết quả thực thi kỹ năng
     * @param messages danh sách nhận thông điệp
     */ 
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

    /**
     * Định dạng ưu/nhược thế nguyên tố, sát thương gây ra, chí mạng, nội tại kích hoạt,
     * hấp thụ khiên, sát thương vào máu, hút máu và HP còn lại của mục tiêu.
     */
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

    /** 
     * Định dạng thông tin hi sinh máu, hồi máu, hồi thể lực và thanh tẩy hiệu ứng xấu.
     */
    private static void formatSupportDetails(
            Character attacker,
            ActionService.ActionResult actionResult,
            List<String> messages) {
        if (actionResult.getSelfSacrificedHp() > 0) messages.add(attacker.getName() + " sacrifices "+ actionResult.getSelfSacrificedHp() + " HP.");
        if (actionResult.getHealthRestored() > 0) messages.add(attacker.getName() + " restores " + actionResult.getHealthRestored() + " HP.");
        if (actionResult.getStaminaRestored() > 0) messages.add(attacker.getName() + " restores " + actionResult.getStaminaRestored() + " STA.");
        if (actionResult.getCleansedEffects() > 0) messages.add(attacker.getName() + " cleanses " + actionResult.getCleansedEffects() + " negative effects.");
    }

    /**
     * Định dạng thông báo áp dụng hiệu ứng trạng thái hoặc kháng hiệu ứng thành công vào danh sách thông điệp.
     *
     * @param appliedEffect kết quả áp dụng hiệu ứng
     * @param messages danh sách nhận dòng thông điệp
     */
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
