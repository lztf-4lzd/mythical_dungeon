package source.application.dungeon;

import source.domain.entity.monster.Monster;
import source.domain.entity.monster.MonsterCatalogue;
import source.domain.entity.monster.MonsterId;

import java.util.ArrayList;
import java.util.List;

public final class FloorCatalog {

    private static final List<Integer> ENCOUNTER_EXP_REWARDS = List.of(100, 150, 200, 300, 500);

    static final double AFTER_BATTLE_HP_RECOVERY_RATIO = 0.20;

    static final double AFTER_BATTLE_STA_RECOVERY_RATIO = 0.40;

    static final double CAMPFIRE_HP_RECOVERY_RATIO = 0.50;

    static final double CAMPFIRE_STA_RECOVERY_RATIO = 0.70;

    public enum DungeonType {

        UNDEAD_CRYPT("Undead Crypt"),

        ORC_STRONGHOLD("Orc Stronghold"),

        INFERNAL_ABYSS("Infernal Abyss"),

        DARK_CITADEL("Dark Citadel");

        private String displayName;

        DungeonType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    private FloorCatalog() {

    }

    static int getEncounterExp(int encounterIndex) {
        if (encounterIndex < 0 || encounterIndex >= ENCOUNTER_EXP_REWARDS.size())
            throw new IllegalArgumentException("Invalid encounter index: " + encounterIndex);
        return ENCOUNTER_EXP_REWARDS.get(encounterIndex);
    }

    private static List<Monster> createUndeadCryptMonsters() {
        List<Monster> monsters = new ArrayList<>(5);
        monsters.add(MonsterCatalogue.createMonster(MonsterId.SKELETON, false));
        monsters.add(MonsterCatalogue.createMonster(MonsterId.SKELETON_ARCHER, false));
        monsters.add(MonsterCatalogue.createMonster(MonsterId.ARMORED_SKELETON, false));
        monsters.add(MonsterCatalogue.createMonster(MonsterId.GREATSWORD_SKELETON, true));
        monsters.add(MonsterCatalogue.createMonster(MonsterId.GHOSTFIRE, true));
        return monsters;
    }

    private static List<Monster> createOrcStrongholdMonsters() {
        List<Monster> monsters = new ArrayList<>(5);
        monsters.add(MonsterCatalogue.createMonster(MonsterId.BAT, false));
        monsters.add(MonsterCatalogue.createMonster(MonsterId.ORC, false));
        monsters.add(MonsterCatalogue.createMonster(MonsterId.ARMORED_ORC, false));
        monsters.add(MonsterCatalogue.createMonster(MonsterId.WEREBEAR, true));
        monsters.add(MonsterCatalogue.createMonster(MonsterId.ELITE_ORC, true));
        return monsters;
    }

    private static List<Monster> createInfernalAbyssMonsters() {
        List<Monster> monsters = new ArrayList<>(5);
        monsters.add(MonsterCatalogue.createMonster(MonsterId.HELLBAT, false));
        monsters.add(MonsterCatalogue.createMonster(MonsterId.DEMON_A, false));
        monsters.add(MonsterCatalogue.createMonster(MonsterId.DEMON_B, false));
        monsters.add(MonsterCatalogue.createMonster(MonsterId.DEMON_C, true));
        monsters.add(MonsterCatalogue.createMonster(MonsterId.FLAME_GOLEM, true));
        return monsters;
    }

    private static List<Monster> createDarkCitadelMonsters() {
        List<Monster> monsters = new ArrayList<>(5);
        monsters.add(MonsterCatalogue.createMonster(MonsterId.SLIME, false));
        monsters.add(MonsterCatalogue.createMonster(MonsterId.EYEBALL_MONSTER, false));
        monsters.add(MonsterCatalogue.createMonster(MonsterId.BLACK_KNIGHT_A, false));
        monsters.add(MonsterCatalogue.createMonster(MonsterId.WARLOCK, true));
        monsters.add(MonsterCatalogue.createMonster(MonsterId.BLACK_KNIGHT_C, true));
        return monsters;
    }

    public static List<Monster> createMonsters(DungeonType dungeonType) {
        if (dungeonType == null) {
            throw new IllegalArgumentException("DungeonType cannot be null.");
        }
        return switch (dungeonType) {
            case UNDEAD_CRYPT -> createUndeadCryptMonsters();
            case ORC_STRONGHOLD -> createOrcStrongholdMonsters();
            case INFERNAL_ABYSS -> createInfernalAbyssMonsters();
            case DARK_CITADEL -> createDarkCitadelMonsters();
        };
    }
}
