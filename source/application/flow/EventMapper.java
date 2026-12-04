package source.application.flow;

import source.application.view.AnimationEvent;
import source.application.view.MotionType;
import source.domain.calculator.DamageResult;
import source.application.combat.ActionService;
import source.application.combat.EffectService;
import source.application.combat.TurnReport;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.swing.event.DocumentEvent.EventType;

/**
 * Chuyển đổi kết quả có cấu trúc trong {@link TurnReport} và
 * {@link TurnReport.ActionRecord}
 * thành chuỗi sự kiện hoạt ảnh {@link AnimationEvent} tuần tự cho hệ thống hoạt
 * ảnh giao diện
 * (chữ nổi, số sát thương, rung màn hình, biểu tượng hiệu ứng).
 * Người phụ trách: Thành viên 3 (Luồng Game & Sinh Ngục tối)
 */
final class EventMapper {

    private EventMapper() {
    }

    /**
     * Chuyển đổi toàn bộ bản ghi hành động trong một {@link TurnReport} thành danh
     * sách sự kiện hoạt ảnh.
     *
     * @param report báo cáo lượt đấu chứa các bản ghi hành động đã giải quyết
     * @return danh sách bất biến các sự kiện hoạt ảnh theo thứ tự thời gian
     */
    static List<AnimationEvent> toAnimationEvents(TurnReport report) {
        if (report == null || report.getActionRecords() == null)
            return List.of();
        List<AnimationEvent> events = new ArrayList<>();
        for (TurnReport.ActionRecord record : report.getActionRecords())
            events.addAll(toAnimationEvents(record));
        if (report.isVictory()) {
            events.add(new AnimationEvent(
                    AnimationEvent.EventType.DEFEAT,
                    "",
                    report.getMonster() != null ? report.getMonster().getName() : "Monster",
                    0,
                    "Monster is defeated",
                    false));
        } else if (report.isDefeat()) {
            events.add(new AnimationEvent(
                    AnimationEvent.EventType.DEFEAT,
                    "",
                    report.getHero() != null ? report.getHero().getName() : "Hero",
                    0,
                    "Hero is defeated",
                    false));
        }
        return events;
    }

    /**
     * Chuyển đổi một bản ghi hành động đơn lẻ (nhịp DoT đầu lượt + kết quả kỹ năng
     * + hiệu ứng áp dụng)
     * thành danh sách sự kiện hoạt ảnh theo đúng trình tự diễn ra.
     *
     * @param record bản ghi hành động chiến đấu đơn lẻ
     * @return danh sách bất biến các sự kiện hoạt ảnh
     */
    private static List<AnimationEvent> toAnimationEvents(
            TurnReport.ActionRecord record) {

        if (record == null) {
            return List.of();
        }

        List<AnimationEvent> events = new ArrayList<>();

        String attacker = record.getAttackerName();
        String target = record.getTargetName();

        MotionType motionType = MotionClassifier.classify(
                record.getSkill(),
                record.getAttackerClass());

        EffectService.TurnStartResult turnStart = record.getTurnStartResult();

        if (turnStart != null) {

            if (turnStart.getDamageTicks() != null) {
                for (EffectService.DamageTick tick : turnStart.getDamageTicks()) {

                    events.add(new AnimationEvent(
                            AnimationEvent.EventType.EFFECT_TICK,
                            null,
                            attacker,
                            tick.getDamage(),
                            tick.getEffectName() + " gây "
                                    + tick.getDamage() + " sát thương.",
                            false));
                }
            }

            if (turnStart.getExpiredEffects() != null) {
                for (String effectName : turnStart.getExpiredEffects()) {

                    events.add(new AnimationEvent(
                            AnimationEvent.EventType.EFFECT_EXPIRED,
                            null,
                            attacker,
                            0,
                            effectName + " đã hết hiệu lực.",
                            false));
                }
            }
        }

        ActionService.ActionResult actionResult = record.getActionResult();

        if (actionResult != null) {

            if (record.getSkill() != null
                    && (actionResult.wasExecuted() || actionResult.wasMissed())) {

                events.add(new AnimationEvent(
                        AnimationEvent.EventType.ACTION_NAME,
                        attacker,
                        target,
                        0,
                        record.getSkill().getName(),
                        false,
                        motionType));
            }

            if (actionResult.wasMissed()) {

                events.add(new AnimationEvent(
                        AnimationEvent.EventType.MISS,
                        attacker,
                        target,
                        0,
                        attacker + " đã đánh trượt " + target + ".",
                        false,
                        motionType));
            }

            else if (actionResult.wasExecuted()) {

                DamageResult damageResult = actionResult.getDamageResult();

                boolean isCrit = damageResult != null
                        && damageResult.isCriticalHit();

                if (isCrit) {
                    events.add(new AnimationEvent(
                            AnimationEvent.EventType.CRITICAL_HIT,
                            attacker,
                            target,
                            damageResult.getFinalDamage(),
                            attacker + " gây sát thương chí mạng!",
                            true,
                            motionType));
                }

                if (actionResult.getSelfSacrificedHp() > 0) {
                    events.add(new AnimationEvent(
                            AnimationEvent.EventType.DAMAGE_HP,
                            attacker,
                            attacker,
                            actionResult.getSelfSacrificedHp(),
                            attacker + " hy sinh HP để sử dụng kỹ năng.",
                            false));
                }

                if (actionResult.getShieldAbsorbed() > 0) {
                    events.add(new AnimationEvent(
                            AnimationEvent.EventType.DAMAGE_SHIELD,
                            attacker,
                            target,
                            actionResult.getShieldAbsorbed(),
                            "Khiên hấp thụ " + actionResult.getShieldAbsorbed() + " sát thương.",
                            isCrit,
                            motionType));
                }

                if (actionResult.getHealthDamage() > 0) {
                    events.add(new AnimationEvent(
                            AnimationEvent.EventType.DAMAGE_HP,
                            attacker,
                            target,
                            actionResult.getHealthDamage(),
                            "Gây " + actionResult.getHealthDamage() + " sát thương HP.",
                            isCrit,
                            motionType));
                }

                if (actionResult.getHealthRestored() > 0) {
                    events.add(new AnimationEvent(
                            AnimationEvent.EventType.HEAL_HP,
                            attacker,
                            target,
                            actionResult.getHealthRestored(),
                            target + " hồi " + actionResult.getHealthRestored() + " HP.",
                            false,
                            motionType));
                }

                if (actionResult.getStaminaRestored() > 0) {
                    events.add(new AnimationEvent(
                            AnimationEvent.EventType.RESTORE_STA,
                            attacker,
                            attacker,
                            actionResult.getStaminaRestored(),
                            attacker + " hồi " + actionResult.getStaminaRestored() + " STA.",
                            false,
                            motionType));
                }

                if (actionResult.getLifestealRestored() > 0) {
                    events.add(new AnimationEvent(
                            AnimationEvent.EventType.HEAL_HP,
                            attacker,
                            attacker,
                            actionResult.getLifestealRestored(),
                            attacker + " hút máu và hồi " + actionResult.getLifestealRestored() + " HP.",
                            false,
                            motionType));
                }
            }
        }

        EffectService.AppliedEffect appliedEffect = record.getAppliedEffect();

        if (appliedEffect != null) {

            String receiver = appliedEffect.getReceiverName();
            String effectName = appliedEffect.getEffectName();

            boolean resisted = appliedEffect.wasResisted();

            events.add(new AnimationEvent(
                    resisted ? AnimationEvent.EventType.EFFECT_RESISTED : AnimationEvent.EventType.EFFECT_APPLIED,
                    attacker,
                    receiver,
                    0,

                    resisted ? receiver + " đã kháng hiệu ứng " + effectName + "."
                            : receiver + " bị áp dụng hiệu ứng " + effectName + ".",
                    false,
                    motionType));
        }

        return List.copyOf(events);
    }
}
