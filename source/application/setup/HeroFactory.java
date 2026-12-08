package source.application.setup;

import source.domain.calculator.DamageCalculator;
import source.domain.entity.character.Character;
import source.domain.entity.hero.HeroCatalogue;
import source.domain.entity.hero.HeroId;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Nhà máy khởi tạo các nhân vật anh hùng cho người chơi với chỉ số dẫn xuất đã tính toán
 * và đầy đủ máu/thể lực ban đầu.
 * Người phụ trách: Thành viên 1 (Data Architect & Project Coordinator)
 */
public final class HeroFactory {

    /** Các lớp nhân vật anh hùng có thể chọn. */
    public enum HeroClass {
        /** Chiến Binh. */
        WARRIOR("Warrior"),
        /** Pháp Sư. */
        MAGE("Mage"),
        /** Hiệp Sĩ. */
        PALADIN("Paladin"),
        /** Cung Thủ. */
        ARCHER("Archer");

        private final String displayName;

        HeroClass(String displayName) {
            this.displayName = displayName;
        }

        /** Trả về tên hiển thị của lớp anh hùng. */
        public String getDisplayName() {
            return displayName;
        }
    }

    private HeroFactory() {
    }

    /**
     * Khởi tạo một anh hùng thuộc lớp chỉ định, tính lại chỉ số dẫn xuất và hồi đầy HP/STA.
     *
     * @param heroClass enum lớp anh hùng
     * @param name tên hiển thị của anh hùng
     * @return cá thể anh hùng đã khởi tạo hoàn chỉnh
     * @throws IllegalArgumentException nếu {@code heroClass} là {@code null} hoặc tên rỗng
     */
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

    /**
     * Tạo danh sách gồm 4 cá thể anh hùng đại diện cho 4 lớp nhân vật để hiển thị trên màn hình chọn lớp.
     *
     * @param name tên hiển thị của anh hùng
     * @return danh sách bất biến gồm Warrior, Mage, Paladin, Archer
     * @throws IllegalArgumentException nếu tên là {@code null} hoặc rỗng
     */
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

    /** Tính toán lại chỉ số dẫn xuất và hồi đầy máu cùng thể lực. */
    private static void initializeHero(Character hero) {
        DamageCalculator.recalculateStats(hero);
        hero.getStats().restoreFullHealthAndStamina();
    }
}
