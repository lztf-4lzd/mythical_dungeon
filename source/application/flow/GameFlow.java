package source.application.flow;

import source.application.view.CombatantView;
import source.domain.entity.character.Character;
import source.application.dungeon.FloorCatalog;
import source.application.setup.HeroFactory;

import java.util.List;

public class GameFlow {

    private enum FlowState {
        MAIN_MENU,
        NAME_ENTRY,
        CLASS_SELECTION,
        DUNGEON_SELECTION,
        EXPLORATION
    }

    private FlowState state;

    private String heroName;

    private Character hero;

    private DungeonFlow activeDungeonFlow;

    public GameFlow() {
        this.state = FlowState.MAIN_MENU;
        this.heroName = "";
        this.hero = null;
        this.activeDungeonFlow = null;
    }

    public void startNewGame() {
        this.state = FlowState.NAME_ENTRY;
    }

    public void submitHeroName(String name) {
        if (state != FlowState.NAME_ENTRY)
            throw new IllegalStateException("Not currently entering hero name. Current state: " + state);
        if (name == null || name.trim().isEmpty())
            throw new IllegalArgumentException("Hero name cannot be null or blank.");
        this.heroName = name.trim();
        this.state = FlowState.CLASS_SELECTION;
    }

    public List<Character> getHeroChoices() {
        if (heroName.isEmpty())
            throw new IllegalStateException("Hero name has not been set yet.");
        return HeroFactory.createHeroChoices(heroName);
    }

    public Character selectHeroClass(HeroFactory.HeroClass heroClass) {
        if (state != FlowState.CLASS_SELECTION)
            throw new IllegalStateException("Not currently selecting hero class. Current state: " + state);
        this.hero = HeroFactory.createHero(heroClass, heroName);
        this.state = FlowState.DUNGEON_SELECTION;
        return hero;
    }

    public DungeonFlow enterDungeon(FloorCatalog.DungeonType dungeonType) {
        if (state != FlowState.DUNGEON_SELECTION && state != FlowState.EXPLORATION)
            throw new IllegalStateException("Cannot enter dungeon in state: " + state);
        if (hero == null)
            throw new IllegalStateException("Hero has not been created yet.");
        this.activeDungeonFlow = new DungeonFlow(hero, dungeonType);
        this.activeDungeonFlow.startRun();
        return activeDungeonFlow;
    }

    public void returnToClassSelection() {
        this.activeDungeonFlow = null;
        this.hero = null;
        this.state = FlowState.CLASS_SELECTION;
    }

    public void returnToNameEntry() {
        this.activeDungeonFlow = null;
        this.hero = null;
        this.state = FlowState.NAME_ENTRY;
    }

    public void returnToDungeonSelection() {
        this.activeDungeonFlow = null;
        this.state = FlowState.DUNGEON_SELECTION;
    }

    public void returnToMainMenu() {
        this.state = FlowState.MAIN_MENU;
        this.heroName = "";
        this.hero = null;
        this.activeDungeonFlow = null;
    }

    public String getHeroName() {
        return heroName;
    }

    public Character getHero() {
        return hero;
    }

    public CombatantView getHeroView() {
        return ViewMapper.toCombatantView(hero);
    }

    public DungeonFlow getActiveDungeonFlow() {
        return activeDungeonFlow;
    }
}
