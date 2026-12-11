package source.application.setup;

import source.domain.calculator.DamageCalculator;
import source.domain.entity.character.Character;
import source.domain.entity.hero.HeroCatalogue;
import source.domain.entity.hero.HeroId;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class HeroFactory {

    public enum HeroClass {

        WARRIOR("Warrior"),

        MAGE("Mage"),

        PALADIN("Paladin"),

        ARCHER("Archer");

        private final String displayName;

        HeroClass(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    private HeroFactory() {
    }

    public static Character createHero(HeroClass heroClass, String name) {
        if (heroClass == null) {
            throw new IllegalArgumentException("HeroClass cannot be null.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Hero name cannot be null or blank.");
        }
        String trimmedName = name.trim();
        HeroId heroId = switch (heroClass) {
            case WARRIOR -> HeroId.WARRIOR;
            case MAGE -> HeroId.MAGE;
            case PALADIN -> HeroId.PALADIN;
            case ARCHER -> HeroId.ARCHER;
        };
        Character hero = HeroCatalogue.createHero(heroId, trimmedName);
        initializeHero(hero);
        return hero;
    }

    public static List<Character> createHeroChoices(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Hero name cannot be null or blank.");
        }
        List<Character> choices = new ArrayList<>(HeroClass.values().length);
        for (HeroClass heroClass : HeroClass.values()) {
            choices.add(createHero(heroClass, name));
        }
        return Collections.unmodifiableList(choices);
    }

    private static void initializeHero(Character hero) {
        DamageCalculator.recalculateStats(hero);
        hero.getStats().restoreFullHealthAndStamina();
    }
}
