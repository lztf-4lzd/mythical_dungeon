package source.application.combat;

import java.util.Random;
import source.domain.calculator.DamageCalculator;
import source.domain.calculator.DamageResult;
import source.domain.entity.character.Character;
import source.domain.entity.skill.Skill;
import source.domain.entity.skill.SkillMods;
import source.domain.util.GameRandom;

/**
 * Xử lý tiêu hao thể lực và các hiệu ứng hỗ trợ của kỹ năng, sau đó kiểm tra độ chính xác
 * trước khi tính sát thương qua khiên/máu và hút máu.
 * Người phụ trách: Thành viên 2 (Combat Engine & AI Quái vật)
 */
public final class ActionService {
    /** Bộ sinh số ngẫu nhiên mặc định cho các phép thử trúng đòn và sát thương. */
    private static final Random RNG = GameRandom.getDefault();

    private ActionService() {}

    /**
     * Xác thực kỹ năng và giải quyết hành động cùng hệ số sát thương Cuồng Nộ.
     * Hệ số {@code damageMultiplier} chỉ nhân vào sát thương trực tiếp (khi > 1.0);
     * khiên, hồi máu, buff và sát thương theo lượt giữ nguyên.
     */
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

    /** Từ chối kỹ năng giới hạn 1 lần đã dùng hoặc kỹ năng vượt quá thể lực hiện tại. */
    private static boolean canExecuteSkill(Character attacker, Skill skill) {
        if (skill.getSkillMods().isOncePerBattle() && attacker.hasUsedOnceSkill(skill.getName())) return false;
        return attacker.getStats().getCurrentSta() >= skill.getStaminaCost();
    }

    /** Hồi máu theo phần trăm HP tối đa cho người thi triển, không vượt quá MaxHP. */
    private static int applyHealing(Character attacker, SkillMods mods) {
        if (mods.getHpRestoreRatio() <= 0) return 0;
        double maxHp = attacker.getStats().getMaxHp();
        double healAmount = maxHp * mods.getHpRestoreRatio();
        double preCurrentHp = attacker.getStats().getCurrentHp();
        attacker.getStats().setCurrentHp(Math.min(maxHp, attacker.getStats().getCurrentHp() + healAmount));
        double realHealAmount = attacker.getStats().getCurrentHp() - preCurrentHp;
        return (int) Math.round(realHealAmount);
    }

    /** Hồi phục thể lực theo cấu hình kỹ năng sau khi đã trừ chi phí thi triển. */
    private static int applyStaminaRestoration(Character attacker, SkillMods mods) {
        if (mods.getStaminaRestoreAmount() > 0) {
            int maxSta = attacker.getStats().getMaxSta();
            int staRestoration = Math.min(mods.getStaminaRestoreAmount(), maxSta - attacker.getStats().getCurrentSta());
            attacker.getStats().setCurrentStamina(attacker.getStats().getCurrentSta() + staRestoration);
            return staRestoration;
        }
        return 0;
    }

    /** Trừ máu của người thi triển theo phần trăm hi sinh nhưng không bao giờ làm giảm xuống dưới 1 HP. */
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

    /** Kiểm tra trúng đòn, trừ sát thương qua khiên và máu, sau đó tính hút máu nếu có. */
    private static ActionResult executeOffensiveSkill(
        Character attacker,
        Character target,
        Skill skill,
        int restoredHealth,
        int staminaRestored,
        int cleansedEffects,
        double damageMultiplier) {
        SkillMods mods = skill.getSkillMods();

        // Bước 1: trượt thì dựng biên lai "trượt"
        if (!hitsTarget(attacker, target)) {
            return buildNonDamageResult(attacker, skill, true,
                    restoredHealth, staminaRestored, cleansedEffects);
        }
        // Bước 2: trúng nhưng chiêu không có sát thương trực tiếp
        if (!hasDirectDamage(skill)) {
            return buildNonDamageResult(attacker, skill, false,
                    restoredHealth, staminaRestored, cleansedEffects);
        }

        // Bước 3: nhờ domain tính sát thương
        DamageResult calculated = DamageCalculator.calculateAttackDamage(attacker, target, skill, RNG);

        // Bước 4: nhân hệ số Cuồng Nộ (DamageResult bất biến nên phải tạo cái mới)
        DamageResult damageResult = calculated;
        if (damageMultiplier > 1.0) {
            int boosted = (int) Math.round(calculated.getFinalDamage() * damageMultiplier);
            damageResult = new DamageResult(boosted,
                    calculated.isCriticalHit(),
                    calculated.getElementalMultiplier(),
                    calculated.getTriggeredMechanicNote());
        }
        int damage = damageResult.getFinalDamage();

        // Bước 5: khiên hấp thụ trước
        int shield = target.getStats().getShield();
        int shieldAbsorbed = Math.min(shield, damage);
        if (shieldAbsorbed > 0) {
            target.setShieldAmount(shield - shieldAbsorbed);
        }

        // Bước 6: phần còn lại trừ vào máu qua "cửa duy nhất"
        int healthDamage = EffectService.applyDamage(target, damage - shieldAbsorbed);

        // Bước 7: hút máu, tính trên máu thật bị mất
        int lifestealRestored = 0;
        if (mods.getLifeStealRatio() > 0 && healthDamage > 0) {
            double maxHp = attacker.getStats().getMaxHp();
            double hpBefore = attacker.getStats().getCurrentHp();
            double hpAfter = Math.min(maxHp, hpBefore + healthDamage * mods.getLifeStealRatio());
            attacker.getStats().setCurrentHp(hpAfter);
            lifestealRestored = (int) Math.round(hpAfter - hpBefore);
        }

        // Bước 8: hi sinh máu + đánh dấu chiêu một lần
        int selfSacrificedHp = 0;
        if (mods.getSelfSacrificeRatio() > 0) {
            selfSacrificedHp = applySelfSacrifice(attacker, mods);
        }
        markOnceSkillUsed(attacker, skill);

        // Bước 9: đóng gói biên lai
        return new ActionResult(true, false, damageResult, shieldAbsorbed, healthDamage,
                restoredHealth, staminaRestored, lifestealRestored,
                cleansedEffects, selfSacrificedHp);
    }

    /** Tạo kết quả cho kỹ năng không gây sát thương trực tiếp hoặc bị trượt. */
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

    /** Xác định kỹ năng tấn công (có sát thương trực tiếp hoặc gây hiệu ứng bất lợi lên địch). */
    private static boolean isOffensiveSkill(Skill skill) {
        if (hasDirectDamage(skill)) return true;
        return !skill.isSelfTarget() && skill.hasAppliedEffect() && EffectService.isHarmfulEffect(skill.getAppliedEffect().getType());
    }

    /** Kiểm tra xem kỹ năng có thông số sát thương trực tiếp hay không. */
    private static boolean hasDirectDamage(Skill skill) {
        return skill.getBasicDamage() > 0.0 || skill.getDamageScale() > 0.0;
    }

    /** Quay số kiểm tra đòn đánh có trúng mục tiêu dựa trên xác suất Chính xác trừ Né tránh. */
    private static boolean hitsTarget(Character attacker, Character target) {
        return RNG.nextDouble() * 100.0 < calculateHitChance(attacker, target);
    }

    /** Tính xác suất trúng đòn giới hạn trong khoảng [0%, 100%]. */
    private static double calculateHitChance(Character attacker, Character target) {
        double hitChance = attacker.getEffectiveAccuracyPercent() - target.getEffectiveDodgePercent();
        if (Double.isNaN(hitChance)) return 0.0;
        return Math.max(0.0, Math.min(100.0, hitChance));
    }

    /** Đánh dấu kỹ năng giới hạn 1 lần/trận đã được sử dụng sau khi hành động hợp lệ. */
    private static void markOnceSkillUsed(Character attacker, Skill skill) {
        if (skill.getSkillMods().isOncePerBattle()) attacker.markOnceSkillAsUsed(skill.getName());
    }

    /** Báo cáo bất biến ghi lại các thay đổi trạng thái do một hành động kỹ năng tạo ra. */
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

        /** Kiểm tra xem kỹ năng đã được thực thi thành công hay chưa. */
        public boolean wasExecuted() {
            return executed;
        }

        /** Kiểm tra xem đòn tấn công có bị trượt hay không. */
        public boolean wasMissed() {
            return missed;
        }

        /** Trả về kết quả tính sát thương chi tiết (hoặc {@code null} nếu không gây sát thương). */
        public DamageResult getDamageResult() {
            return damageResult;
        }

        /** Trả về lượng sát thương đã bị khiên hấp thụ. */
        public int getShieldAbsorbed() {
            return shieldAbsorbed;
        }

        /** Trả về lượng sát thương thực tế trừ vào máu mục tiêu. */
        public int getHealthDamage() {
            return healthDamage;
        }

        /** Trả về lượng máu hồi phục trực tiếp cho người thi triển. */
        public int getHealthRestored() {
            return healthRestored;
        }

        /** Trả về lượng thể lực hồi phục cho người thi triển. */
        public int getStaminaRestored() {
            return staminaRestored;
        }

        /** Trả về lượng máu hồi phục nhờ hút máu. */
        public int getLifestealRestored() {
            return lifestealRestored;
        }

        /** Trả về số hiệu ứng bất lợi đã được thanh tẩy. */
        public int getCleansedEffects() {
            return cleansedEffects;
        }

        /** Trả về lượng máu người thi triển đã hi sinh khi dùng kỹ năng. */
        public int getSelfSacrificedHp() {
            return selfSacrificedHp;
        }
    }
}
