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

/**
 * Xử lý các hiệu ứng trạng thái đầu lượt và áp dụng hiệu ứng đi kèm kỹ năng lên
 * chiến binh.
 * Người phụ trách: Thành viên 2 (Combat Engine & AI Quái vật)
 */
public final class EffectService {
    /** Bộ sinh số ngẫu nhiên mặc định cho phép thử xác suất hiệu ứng. */
    private static final Random RNG = GameRandom.getDefault();

    private EffectService() {
    }

    /**
     * Tính tốc độ hiệu dụng sau khi áp dụng Tăng tốc và Băng giá mà không sửa tốc
     * độ gốc.
     */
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

    /**
     * Áp dụng sát thương/hồi máu đầu lượt và giảm thời lượng hiệu ứng, sau đó trả
     * về kết quả chi tiết.
     * Sát thương theo lượt (DoT) bỏ qua khiên và phòng thủ, đồng thời kích hoạt
     * trước khi giảm số lượt.
     */
    static TurnStartResult processTurnStartEffectsWithResult(Character character) {
        if (character.getStats().getCurrentHp() <= 0) return new TurnStartResult(false, List.of(), List.of());
        List<StatusEffect> effectsToProcess = character.getActiveEffects();
        if (effectsToProcess.isEmpty()) {
            return new TurnStartResult(false, List.of(), List.of());
        }
        // Bước 1: khám từng hiệu ứng
        boolean isParalyzed = false;
        List<DamageTick> damageTicks = new ArrayList<>(); // "cuốn sổ" để hàm con ghi các lần trừ máu
        for (StatusEffect effect : effectsToProcess) {
            if (applyTurnStartEffect(character, effect, damageTicks)) {
                isParalyzed = true; // chỉ cần MỘT hiệu ứng gây tê liệt là mất lượt
            }
        }
        // Bước 2: đếm ngược, lấy danh sách MỚI vì danh sách cũ có thể đã lệch
        List<String> expiredEffects =
                decrementEffectDurations(character, character.getActiveEffects());
        // Bước 3: viết phiếu khám
        return new TurnStartResult(isParalyzed, damageTicks, expiredEffects);
    }

    /**
     * Thực thi tác dụng đầu lượt của một hiệu ứng và cho biết nó có gây tê liệt hay
     * không.
     */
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

    /** Giảm số lượt còn lại của các hiệu ứng và xóa những hiệu ứng đã hết hạn. */
    private static List<String> decrementEffectDurations(
            Character character,
            List<StatusEffect> remainingEffects) {
        List<String> expiredEffects = new ArrayList<>();
        int activeEffectIndex = 0;
        for (StatusEffect effect : remainingEffects) {
            effect.decrementDuration();                      // giảm trên bản sao
            if (effect.getDuration() <= 0) {
                expiredEffects.add(effect.getName());
                character.removeActiveEffect(activeEffectIndex); // xóa thật; chỉ số GIỮ NGUYÊN
            } 
                else {
                character.replaceActiveEffect(activeEffectIndex, effect); // ghi bản đã giảm vào nhân vật
                activeEffectIndex++;
            }
        }
        return expiredEffects;
    }

    /**
     * Trừ sát thương vào HP và kích hoạt hiệu ứng UNDYING đầu tiên nếu sát thương
     * gây tử vong.
     *
     * @param character nhân vật nhận sát thương
     * @param damage    lượng sát thương truyền vào HP (sau khi đã trừ khiên nếu có)
     * @return lượng máu thực tế bị mất, tối đa bằng HP hiện có trước khi nhận đòn
     */
    static int applyDamage(Character character, int damage) {
        double currentHp = character.getStats().getCurrentHp();
        if (damage <= 0 || currentHp <= 0) {
            return 0;
        }
        if (damage >= currentHp) { // đòn kết liễu: thử UNDYING trước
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

    /**
     * Xóa toàn bộ hiệu ứng bất lợi trên nhân vật và trả về số lượng đã xóa.
     *
     * @param character nhân vật được thanh tẩy
     * @return số lượng hiệu ứng bất lợi đã bị loại bỏ
     */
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

    /**
     * Xác định các hiệu ứng bất lợi có thể bị xóa bởi thanh tẩy; giữ nguyên các
     * buff có lợi.
     */
    private static boolean isNegativeEffect(EffectType type) {
        return type == EffectType.POISON || type == EffectType.BURN || type == EffectType.BLEED || type == EffectType.FROST || type == EffectType.PARALYZE || type == EffectType.WEAKEN || type == EffectType.DEF_DOWN || type == EffectType.BLIND || type == EffectType.DODGE_DOWN || type == EffectType.CRIT_DOWN || type == EffectType.RESISTANCE_DOWN || type == EffectType.VULNERABLE;
    }

    /**
     * Kiểm tra điều kiện, kháng hiệu ứng và xác suất trước khi gắn hiệu ứng lên mục
     * tiêu.
     *
     * @return kết quả áp dụng hiệu ứng, thông báo kháng thành công, hoặc
     *         {@code null} nếu không kích hoạt
     */
    static AppliedEffect applySkillEffectWithResult(
            Character attacker,
            Character target,
            Skill skill) {
        if (!skill.hasAppliedEffect()) return null;
        StatusEffect effect = skill.getAppliedEffect();
        Character receiver = (skill.isSelfTarget() || !isHarmfulEffect(effect.getType())) ? attacker : target;
        if (receiver.getStats().getCurrentHp() <= 0) return null;
        double baseChance = skill.getEffectApplyChancePercent();   // xác suất gốc của chiêu
        double finalChance = baseChance;                           // xác suất sau khi trừ kháng
        if (receiver != attacker && isHarmfulEffect(effect.getType())) {
            finalChance = calculateEffectiveChance(baseChance, receiver.getEffectiveResistancePercent());
        }
        double roll = RNG.nextDouble() * 100.0;                    // tung xúc xắc 0..100
        if (roll >= baseChance) {
            return null;                                           // chiêu không kích hoạt hiệu ứng
        }
        if (roll >= finalChance) {
            // lẽ ra trúng, nhưng sức kháng của mục tiêu chặn lại
            return new AppliedEffect(receiver, effect.getName(), effect.getType(), true);
        }
        return applySuccessfulEffect(receiver, effect);
    }

    /**
     * Gắn hiệu ứng sau khi quay số thành công; xử lý Tử Tức bằng sát thương chí tử.
     */
    private static AppliedEffect applySuccessfulEffect(
            Character receiver,
            StatusEffect effect) {
        if (effect.getType() == EffectType.INSTANT_DEATH) {
            applyDamage(receiver, (int) Math.ceil(receiver.getStats().getCurrentHp()));
        }
        else {
            receiver.addActiveEffect(effect); // Character tự sao chép và xử lý chồng hiệu ứng, khiên
        }
        return new AppliedEffect(receiver, effect.getName(), effect.getType(), false);
    }

    /** Kiểm tra xem loại hiệu ứng có phải hiệu ứng có hại lên đối thủ hay không. */
    static boolean isHarmfulEffect(EffectType type) {
        return isNegativeEffect(type) || type == EffectType.INSTANT_DEATH;
    }

    /**
     * Giảm xác suất gốc của hiệu ứng có hại theo phần trăm kháng hiệu ứng của mục
     * tiêu.
     */
    private static double calculateEffectiveChance(double baseChance, double finalResistance) {
        return baseChance * (1.0 - finalResistance / 100.0);
    }

    /** Tính tỷ lệ HP hiện tại trên HP tối đa để kiểm tra ngưỡng máu. */
    private static double healthRatio(Character character) {
        return character.getStats().getCurrentHp() / Math.max(1, character.getStats().getMaxHp());
    }

    /** Kết quả thu thập được khi xử lý các hiệu ứng trạng thái ở đầu lượt. */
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

        /** Kiểm tra xem nhân vật có bị tê liệt mất lượt hay không. */
        boolean isParalyzed() {
            return paralyzed;
        }

        /** Trả về danh sách các nhịp sát thương theo lượt (DoT) đã kích hoạt. */
        public List<DamageTick> getDamageTicks() {
            return damageTicks;
        }

        /** Trả về danh sách tên các hiệu ứng vừa hết hạn ở đầu lượt. */
        public List<String> getExpiredEffects() {
            return expiredEffects;
        }
    }

    /**
     * Thông tin tên hiệu ứng và lượng sát thương của một nhịp sát thương theo lượt
     * (DoT).
     */
    public static final class DamageTick {
        private String effectName;
        private int damage;

        private DamageTick(String effectName, int damage) {
            this.effectName = effectName;
            this.damage = damage;
        }

        /** Trả về tên hiệu ứng gây sát thương. */
        public String getEffectName() {
            return effectName;
    }

        /** Trả về lượng sát thương của nhịp DoT. */
        public int getDamage() {
            return damage;
    }
    }

    /** Kết quả áp dụng hoặc kháng một hiệu ứng trạng thái từ kỹ năng. */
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

        /** Trả về tên nhân vật nhận hiệu ứng. */
        public String getReceiverName() {
            return receiverName;
        }

        /** Trả về tên hiệu ứng trạng thái. */
        public String getEffectName() {
            return effectName;
        }

        /** Trả về loại hiệu ứng trạng thái. */
        EffectType getType() {
            return type;
        }

        /** Kiểm tra xem mục tiêu đã kháng thành công hiệu ứng này hay chưa. */
        public boolean wasResisted() {
            return resisted;
        }
    }
}
