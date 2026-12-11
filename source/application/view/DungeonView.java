package source.application.view;

import source.application.dungeon.FloorCatalog;

public final class DungeonView {
    private final FloorCatalog.DungeonType dungeonType;
    private final int currentEncounterIndex;
    private final CombatantView hero;
    private final int totalExpEarned;
    private final int totalBattlesWon;

    public DungeonView(
            FloorCatalog.DungeonType dungeonType,
            int currentEncounterIndex,
            CombatantView hero,
            int totalExpEarned,
            int totalBattlesWon) {
        this.dungeonType = dungeonType;
        this.currentEncounterIndex = currentEncounterIndex;
        this.hero = hero;
        this.totalExpEarned = totalExpEarned;
        this.totalBattlesWon = totalBattlesWon;
    }

    public FloorCatalog.DungeonType getDungeonType() {
        return dungeonType;
    }

    public int getCurrentEncounterIndex() {
        return currentEncounterIndex;
    }

    public CombatantView getHero() {
        return hero;
    }

    public int getTotalExpEarned() {
        return totalExpEarned;
    }

    public int getTotalBattlesWon() {
        return totalBattlesWon;
    }
}
