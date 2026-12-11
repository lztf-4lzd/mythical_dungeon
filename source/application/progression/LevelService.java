package source.application.progression;

import source.domain.calculator.DamageCalculator;
import source.domain.entity.character.Attributes;
import source.domain.entity.character.Character;
import source.domain.util.GameConstants;

public final class LevelService {

    private LevelService() {}

    private static int getExpRequired(int level) {
        return level * GameConstants.BASE_EXP;
    }

    public static void processExpGain(Character hero, int expGained) {
        if (hero == null) {
            return;
        }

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

        hero.getStats().setCurrentExp(
                hero.getLevel() >= GameConstants.MAX_LEVEL ? 0 : totalExp);
    }

    private static void levelUp(Character hero) {
        if (hero.getLevel() >= GameConstants.MAX_LEVEL) {
            return;
        }

        Attributes attributes = hero.getAttributes();
        int beforeSum = sumAttributes(attributes);

        hero.setLevel(hero.getLevel() + 1);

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
