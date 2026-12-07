package source.application.view;

import source.domain.entity.character.Character;
import source.domain.entity.effect.StatusEffect;
import source.domain.entity.elemental.Elemental;
import source.domain.entity.skill.Skill;
import source.domain.entity.skill.SkillMods;

import java.util.ArrayList;
import java.util.List;

/**
 * Mô hình hiển thị bất biến biểu diễn một ô kỹ năng cho nút hành động chiến đấu,
 * chú giải công cụ (tooltip) và bảng chọn kỹ năng tương tác.
 * Người phụ trách: Thành viên 1 (Data Architect & Project Coordinator)
 */
public final class SkillView {
    private final int slotIndex;
    private final String name;
    private final Elemental element;
    private final int staCost;
    private final boolean isOncePerBattle;
    private final boolean canUse;
    private final String lockReason;

    private final boolean isMagic;
    private final boolean isSelfTarget;
    private final String categoryLabel;
    private final String powerFormulaText;
    private final int estimatedDamage;
    private final String effectSummaryText;
    private final String passiveModsText;

    private SkillView(
            int slotIndex,
            String name,
            Elemental element,
            int staCost,
            boolean isOncePerBattle,
            boolean canUse,
            String lockReason,
            boolean isMagic,
            boolean isSelfTarget,
            String categoryLabel,
            String powerFormulaText,
            int estimatedDamage,
            String effectSummaryText,
            String passiveModsText) {
        this.slotIndex = slotIndex;
        this.name = name == null ? "" : name;
        this.element = element == null ? Elemental.NORMAL : element;
        this.staCost = staCost;
        this.isOncePerBattle = isOncePerBattle;
        this.canUse = canUse;
        this.lockReason = lockReason == null ? "" : lockReason;
        this.isMagic = isMagic;
        this.isSelfTarget = isSelfTarget;
        this.categoryLabel = categoryLabel == null
                ? (isOncePerBattle ? "Ultimate [1x]" : (slotIndex == 0 ? "Basic Attack" : "Regular Skill"))
                : categoryLabel;
        this.powerFormulaText = powerFormulaText == null ? "—" : powerFormulaText;
        this.estimatedDamage = estimatedDamage;
        this.effectSummaryText = effectSummaryText == null ? "None" : effectSummaryText;
        this.passiveModsText = passiveModsText == null ? "—" : passiveModsText;
    }

    /**
     * Tạo đối tượng {@link SkillView} bằng cách trích xuất và định dạng toàn bộ thông tin từ {@link Skill}.
     */
    public static SkillView fromSkill(
            int slotIndex,
            Skill skill,
            Character hero,
            boolean canUse,
            String lockReason,
            boolean isBasic) {
        if (skill == null) {
            return new SkillView(
                    slotIndex, "", Elemental.NORMAL, 0, false, false, "Invalid skill",
                    false, false, slotIndex == 0 ? "Basic Attack" : "Regular Skill", "—", 0, "None", "—");
        }

        SkillMods mods = skill.getSkillMods();
        boolean isOnce = mods.isOncePerBattle();
        boolean isMagic = skill.isMagicDamage();
        boolean isSelfTarget = skill.isSelfTarget();
        int basicDmg = (int) Math.round(skill.getBasicDamage());
        double scale = skill.getDamageScale();

        String category = isBasic ? "Basic Attack" : (isOnce ? "Ultimate [1x]" : "Regular Skill");

        String powerFormula;
        if (isSelfTarget && basicDmg == 0 && scale == 0.0) {
            powerFormula = "Self Target";
        } else if (basicDmg > 0 && scale > 0.0) {
            powerFormula = String.format("%d + %.0f%% %s", basicDmg, scale * 100, isMagic ? "MAtk" : "PAtk");
        } else if (basicDmg > 0) {
            powerFormula = String.valueOf(basicDmg);
        } else if (scale > 0.0) {
            powerFormula = String.format("%.0f%% %s", scale * 100, isMagic ? "MAtk" : "PAtk");
        } else {
            powerFormula = "0";
        }

        int estDmg = 0;
        if (!(isSelfTarget && basicDmg == 0 && scale == 0.0)) {
            double stat = 0.0;
            if (hero != null && hero.getStats() != null) {
                stat = isMagic ? hero.getStats().getMagicAttack() : hero.getStats().getPhysicalAttack();
            }
            estDmg = (int) Math.round(basicDmg + scale * stat);
        }

        String effectSummary = "None";
        if (skill.hasAppliedEffect() && skill.getAppliedEffect() != null) {
            StatusEffect eff = skill.getAppliedEffect();
            if (eff.getValue() > 0) {
                effectSummary = String.format("%s (%.0f%%, %d turn%s, val: %d)",
                        eff.getName(), skill.getEffectApplyChancePercent(), eff.getDuration(),
                        eff.getDuration() == 1 ? "" : "s", eff.getValue());
            } else {
                effectSummary = String.format("%s (%.0f%%, %d turn%s)",
                        eff.getName(), skill.getEffectApplyChancePercent(), eff.getDuration(),
                        eff.getDuration() == 1 ? "" : "s");
            }
        }

        List<String> modList = new ArrayList<>();
        if (mods.isOncePerBattle()) {
            modList.add("Once/Battle");
        }
        if (mods.getTargetLowHpDamageBonus() > 0) {
            modList.add(String.format("Execute(<=%.0f%% HP, +%.0f%% DMG)",
                    mods.getTargetLowHpThreshold() * 100, mods.getTargetLowHpDamageBonus() * 100));
        }
        if (mods.getSelfLowHpDamageBonus() > 0) {
            modList.add(String.format("Last Stand(<=%.0f%% HP, +%.0f%% DMG)",
                    mods.getSelfLowHpThreshold() * 100, mods.getSelfLowHpDamageBonus() * 100));
        }
        if (mods.getDetonateEffectType() != null) {
            modList.add(String.format("Detonate(%s, +%.0f%%)",
                    mods.getDetonateEffectType(), mods.getDetonateDamageBonus() * 100));
        }
        if (mods.getLifeStealRatio() > 0) {
            modList.add(String.format("Lifesteal(%.0f%%)", mods.getLifeStealRatio() * 100));
        }
        if (mods.getShieldSynergyDamageBonus() > 0) {
            modList.add(String.format("Shield Synergy(+%.0f%%)", mods.getShieldSynergyDamageBonus() * 100));
        }
        if (mods.getCrowdControlDamageBonus() > 0) {
            modList.add(String.format("CC Punish(+%.0f%%)", mods.getCrowdControlDamageBonus() * 100));
        }
        if (mods.getExtraCritPercent() > 0) {
            modList.add(String.format("Crit Boost(+%.0f%%)", mods.getExtraCritPercent()));
        }
        if (mods.getHpRestoreRatio() > 0) {
            modList.add(String.format("Heal %d%%", (int) Math.round(mods.getHpRestoreRatio() * 100)));
        }
        if (mods.getStaminaRestoreAmount() > 0) {
            modList.add(String.format("STA Restore(%d)", mods.getStaminaRestoreAmount()));
        }
        if (mods.isCleanseSelf()) {
            modList.add("Cleanse");
        }
        if (mods.getSelfSacrificeRatio() > 0) {
            modList.add(String.format("Self Sacrifice(%d%% HP)",
                    (int) Math.round(mods.getSelfSacrificeRatio() * 100)));
        }
        if (mods.getInstantDeathHpThreshold() > 0) {
            modList.add(String.format("Instant Death(<=%.0f%% HP)",
                    mods.getInstantDeathHpThreshold() * 100));
        }
        String passiveMods = modList.isEmpty() ? "—" : String.join(", ", modList);

        return new SkillView(
                slotIndex,
                skill.getName(),
                skill.getElemental(),
                skill.getStaminaCost(),
                isOnce,
                canUse,
                lockReason,
                isMagic,
                isSelfTarget,
                category,
                powerFormula,
                estDmg,
                effectSummary,
                passiveMods);
    }

    /** Trả về tên kỹ năng. */
    public String getName() {
        return name;
    }

    /** Trả về nguyên tố của kỹ năng. */
    public Elemental getElement() {
        return element;
    }

    /** Trả về chi phí thể lực (STA). */
    public int getStaCost() {
        return staCost;
    }

    /** Kiểm tra xem kỹ năng có giới hạn dùng 1 lần mỗi trận hay không. */
    public boolean isOncePerBattle() {
        return isOncePerBattle;
    }

    /** Kiểm tra xem kỹ năng hiện có thể bấm sử dụng hay không. */
    public boolean canUse() {
        return canUse;
    }

    /** Trả về lý do kỹ năng bị khóa (nếu không thể sử dụng). */
    public String getLockReason() {
        return lockReason;
    }

    /** Kiểm tra xem đây có phải kỹ năng phép thuật hay không. */
    public boolean isMagic() {
        return isMagic;
    }

    /** Kiểm tra xem kỹ năng có tự nhắm vào bản thân hay không. */
    public boolean isSelfTarget() {
        return isSelfTarget;
    }

    /** Trả về nhãn phân loại kỹ năng (Basic Attack, Regular Skill, Ultimate [1x]). */
    public String getCategoryLabel() {
        return categoryLabel;
    }

    /** Trả về chuỗi công thức sức mạnh hiển thị trên bảng kỹ năng. */
    public String getPowerFormulaText() {
        return powerFormulaText;
    }

    /** Trả về lượng sát thương ước tính dựa trên chỉ số hiện tại của anh hùng. */
    public int getEstimatedDamage() {
        return estimatedDamage;
    }

    /** Trả về chuỗi tóm tắt hiệu ứng trạng thái đi kèm. */
    public String getEffectSummaryText() {
        return effectSummaryText;
    }

    /** Trả về chuỗi tóm tắt các hệ số nội tại đặc biệt ({@link SkillMods}). */
    public String getPassiveModsText() {
        return passiveModsText;
    }

    /** Trả về nhãn kiểu tác động (Self / Buff, Magic Attack, Physical Attack). */
    public String getTypeLabel() {
        return isSelfTarget ? "Self / Buff" : (isMagic ? "Magic Attack" : "Physical Attack");
    }

    /** Trả về nhãn bậc kỹ năng viết hoa. */
    public String getTierLabel() {
        return isOncePerBattle ? "[ULTIMATE 1x]" : (slotIndex == 0 ? "[BASIC]" : "[REGULAR]");
    }
}
