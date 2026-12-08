package source.application.progression;

import source.domain.calculator.DamageCalculator;
import source.domain.entity.character.Attributes;
import source.domain.entity.character.Character;
import source.domain.util.GameConstants;

/**
 * Chuyển đổi kinh nghiệm nhận được thành các lần lên cấp và áp dụng tốc độ tăng trưởng thuộc tính của nhân vật.
 * Người phụ trách: Thành viên 1 (Data Architect & Project Coordinator)
 */
public final class LevelService {

    private LevelService() {}

    /**
     * Trả về lượng kinh nghiệm cần thiết để lên cấp tiếp theo từ cấp độ hiện tại (100 EXP mỗi cấp).
     */
    private static int getExpRequired(int level) {
        return level * GameConstants.BASE_EXP;
    }

    /**
     * Cộng kinh nghiệm và xử lý toàn bộ các lần lên cấp nếu đủ ngưỡng.
     * Khi lên cấp, cập nhật cấp độ, thuộc tính gốc, chỉ số dẫn xuất và hồi đầy HP/STA.
     *
     * @param hero nhân vật nhận kinh nghiệm
     * @param expGained lượng kinh nghiệm nhận được
     */
    public static void processExpGain(Character hero, int expGained) {
        if (hero == null) {
            return;
        }
        // Khi đã đạt cấp tối đa, mọi kinh nghiệm dư đều bị hủy bỏ.
        if (hero.getLevel() >= GameConstants.MAX_LEVEL) {
            hero.getStats().setCurrentExp(0);
            return;
        }
        if (expGained <= 0) {
            return;
        }

        int totalExp = Math.max(0, hero.getStats().getCurrentExp() + expGained);
        int reqExp = getExpRequired(hero.getLevel());

        while (hero.getLevel() < GameConstants.MAX_LEVEL
                && totalExp >= reqExp) {
            totalExp -= reqExp;
            levelUp(hero);
            reqExp = getExpRequired(hero.getLevel());
        }
        // Nếu vừa chạm trần cấp độ tối đa, xóa luôn phần kinh nghiệm dư còn lại.
        hero.getStats().setCurrentExp(
                hero.getLevel() >= GameConstants.MAX_LEVEL ? 0 : totalExp);
    }

    /** Tăng 1 cấp, cộng mức tăng trưởng thuộc tính của lớp nhân vật, tính lại chỉ số và hồi đầy HP/STA. */
    private static void levelUp(Character hero) {
        if (hero.getLevel() >= GameConstants.MAX_LEVEL) {
            return;
        }

        Attributes attributes = hero.getAttributes();
        int beforeSum = sumAttributes(attributes);

        hero.setLevel(hero.getLevel() + 1);

        // Cộng mức tăng trưởng của từng thuộc tính gốc nếu setLevel() chưa tự động cập nhật (Hero/Monster đã tự scale).
        if (sumAttributes(attributes) == beforeSum) {
            Attributes growthRate = hero.getGrowthRate();
            attributes.setStrength(attributes.getStrength() + growthRate.getStrength());
            attributes.setDexterity(attributes.getDexterity() + growthRate.getDexterity());
            attributes.setIntelligence(attributes.getIntelligence() + growthRate.getIntelligence());
            attributes.setMind(attributes.getMind() + growthRate.getMind());
            attributes.setVitality(attributes.getVitality() + growthRate.getVitality());
            attributes.setEndurance(attributes.getEndurance() + growthRate.getEndurance());
        }

        DamageCalculator.recalculateStats(hero);
        hero.getStats().restoreFullHealthAndStamina();
    }

    private static int sumAttributes(Attributes attributes) {
        if (attributes == null) {
            return 0;
        }
        return attributes.getStrength()
                + attributes.getDexterity()
                + attributes.getIntelligence()
                + attributes.getMind()
                + attributes.getVitality()
                + attributes.getEndurance();
    }
}
