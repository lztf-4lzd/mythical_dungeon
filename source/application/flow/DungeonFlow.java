package source.application.flow;

import source.application.view.DungeonView;
import source.domain.entity.character.Character;
import source.domain.entity.skill.Skill;
import source.application.combat.BattleSession;
import source.application.dungeon.DungeonRun;
import source.application.dungeon.FloorCatalog;

import java.util.List;

public class DungeonFlow {

    private DungeonRun dungeonRun;

    private BattleSession currentSession;

    DungeonFlow(Character hero, FloorCatalog.DungeonType dungeonType) {
        this.dungeonRun = new DungeonRun(hero, dungeonType);
    }

    void startRun() {
        dungeonRun.startRun();
    }

    public void setHeroLoadout(List<Skill> tacticalSkills) {
        dungeonRun.setHeroLoadout(tacticalSkills);
    }

    public void confirmLoadout() {
        dungeonRun.confirmLoadout();
    }

    public BattleFlow startNextBattle() {
        currentSession = dungeonRun.startNextBattle();
        return new BattleFlow(currentSession);
    }

    public void concludeCurrentBattle() {
        dungeonRun.concludeBattle();
    }

    public DungeonView getDungeonView() {
        return ViewMapper.toDungeonView(dungeonRun);
    }

    public DungeonRun getDungeonRun() {
        return dungeonRun;
    }

    public Character getHero() {
        return dungeonRun.getHero();
    }

    public boolean isCampfire() {
        return dungeonRun.getState() == DungeonRun.DungeonState.CAMPFIRE;
    }

    public boolean isVictory() {
        return dungeonRun.isVictory();
    }

    public boolean isBetweenEncounters() {
        return dungeonRun.getState() == DungeonRun.DungeonState.BETWEEN_ENCOUNTERS;
    }
}
