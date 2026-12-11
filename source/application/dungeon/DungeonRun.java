package source.application.dungeon;

import source.domain.entity.character.Character;
import source.domain.entity.skill.Skill;
import source.domain.util.GameConstants;
import source.domain.calculator.DamageCalculator;
import source.application.combat.BattleSession;
import source.application.progression.LevelService;
import source.application.setup.LoadoutService;

import java.util.Collections;
import java.util.List;

public class DungeonRun {

    public enum DungeonState {

        READY,

        AWAITING_LOADOUT,

        AWAITING_BATTLE,

        IN_BATTLE,

        BETWEEN_ENCOUNTERS,

        CAMPFIRE,

        VICTORY,

        DEFEAT
    }

    private Character hero;

    private FloorCatalog.DungeonType dungeonType;

    private DungeonState state;

    private int currentFloor;

    private int currentEncounterIndex;

    private List<? extends Character> currentFloorMonsters;

    private BattleSession currentBattleSession;

    private static final List<Integer> ENCOUNTER_EXP_REWARDS = List.of(100, 150, 200, 300, 500);

    private int totalExpEarned;

    private int totalBattlesWon;

    public DungeonRun(Character hero, FloorCatalog.DungeonType dungeonType) {
        if (hero == null)
            throw new IllegalArgumentException("Hero cannot be null.");
        if (dungeonType == null)
            throw new IllegalArgumentException("DungeonType cannot be null.");
        this.hero = hero;
        this.dungeonType = dungeonType;
        this.state = DungeonState.READY;
    }

    public void startRun() {
        if (state != DungeonState.READY)
            throw new IllegalStateException("Run has already been started.");
        restoreHeroForFloor();
        this.currentFloor = 1;
        this.currentFloorMonsters = FloorCatalog.createMonsters(dungeonType);
        this.currentEncounterIndex = 0;
        this.state = DungeonState.AWAITING_LOADOUT;
    }

    public void setHeroLoadout(List<Skill> tacticalSkills) {
        if (state != DungeonState.AWAITING_LOADOUT && state != DungeonState.CAMPFIRE)
            throw new IllegalStateException("Cannot change loadout in state: " + state);
        LoadoutService.applyTacticalSkills(hero, tacticalSkills);
        this.state = DungeonState.AWAITING_BATTLE;
    }

    public void confirmLoadout() {
        if (state != DungeonState.AWAITING_LOADOUT && state != DungeonState.CAMPFIRE)
            throw new IllegalStateException("Cannot confirm loadout in state: " + state);
        if (hero.getEquippedSkills().size() < GameConstants.HERO_BATTLE_SKILLS)
            LoadoutService.assignDefaultHeroLoadout(hero);
        this.state = DungeonState.AWAITING_BATTLE;
    }

    public BattleSession startNextBattle() {
        if (state == DungeonState.VICTORY || state == DungeonState.DEFEAT)
            throw new IllegalStateException("Cannot start battle: dungeon run is over (" + state + ").");
        if (state == DungeonState.CAMPFIRE || state == DungeonState.AWAITING_LOADOUT)
            confirmLoadout();
        if (state != DungeonState.AWAITING_BATTLE && state != DungeonState.BETWEEN_ENCOUNTERS)
            throw new IllegalStateException("Not currently awaiting battle. Current state: " + state);
        Character monster = currentFloorMonsters.get(currentEncounterIndex);
        prepareEncounter(monster);
        currentBattleSession = new BattleSession(hero, monster);
        state = DungeonState.IN_BATTLE;
        return currentBattleSession;
    }

    public void concludeBattle(boolean heroWon) {
        if (state != DungeonState.IN_BATTLE)
            throw new IllegalStateException(
                    "Cannot conclude battle: not currently in battle.");
        if (!heroWon) {
            state = DungeonState.DEFEAT;
            return;
        }

        int exp = ENCOUNTER_EXP_REWARDS.get(currentEncounterIndex);
        awardExperience(exp);

        totalBattlesWon++;
        if (totalBattlesWon == 3) {
            restAtCampfire();
            state = DungeonState.CAMPFIRE;
            currentEncounterIndex++;
            return;
        } else {
            recoverAfterBattle();
        }

        currentEncounterIndex++;

        if (currentEncounterIndex >= currentFloorMonsters.size()) {
            state = DungeonState.VICTORY;
        } else {
            state = DungeonState.AWAITING_BATTLE;
        }
    }

    public void concludeBattle() {
        if (currentBattleSession == null || !currentBattleSession.isGameOver()) {
            throw new IllegalStateException("Current battle has not ended yet");
        }
        concludeBattle(currentBattleSession.isVictory());
    }

    private void restoreHeroForFloor() {
        hero.getStats().setCurrentHp(hero.getStats().getMaxHp());
        hero.getStats().setCurrentStamina(hero.getStats().getMaxSta());
        hero.clearActiveEffects();
    }

    private void prepareEncounter(Character monster) {
        hero.clearActiveEffects();
        monster.setLevel(hero.getLevel());
        DamageCalculator.recalculateStats(monster);
        monster.getStats().restoreFullHealthAndStamina();
        LoadoutService.assignMonsterSkills(monster);
    }

    private void recoverAfterBattle() {
        int maxHp = (int) hero.getStats().getMaxHp();
        int maxSta = hero.getStats().getMaxSta();
        int recoveredHp = (int) (maxHp * FloorCatalog.AFTER_BATTLE_HP_RECOVERY_RATIO);
        int recoveredSta = (int) (maxSta * FloorCatalog.AFTER_BATTLE_STA_RECOVERY_RATIO);
        double currentHp = hero.getStats().getCurrentHp();
        int currentSta = hero.getStats().getCurrentSta();
        hero.getStats().setCurrentHp(Math.min(maxHp, currentHp + recoveredHp));
        hero.getStats().setCurrentStamina(Math.min(maxSta, currentSta + recoveredSta));
    }

    private void restAtCampfire() {
        int maxHp = (int) hero.getStats().getMaxHp();
        int maxSta = hero.getStats().getMaxSta();
        int recoveredHp = (int) (maxHp * FloorCatalog.CAMPFIRE_HP_RECOVERY_RATIO);
        int recoveredSta = (int) (maxSta * FloorCatalog.CAMPFIRE_STA_RECOVERY_RATIO);
        double currentHp = hero.getStats().getCurrentHp();
        int currentSta = hero.getStats().getCurrentSta();
        hero.getStats().setCurrentHp(Math.min(maxHp, currentHp + recoveredHp));
        hero.getStats().setCurrentStamina(Math.min(maxSta, currentSta + recoveredSta));
    }

    private void awardExperience(int expGained) {
        LevelService.processExpGain(hero, expGained);
        this.totalExpEarned += expGained;
    }

    public Character getHero() {
        return hero;
    }

    public FloorCatalog.DungeonType getDungeonType() {
        return dungeonType;
    }

    public DungeonState getState() {
        return state;
    }

    public int getCurrentFloor() {
        return currentFloor;
    }

    public int getCurrentEncounterIndex() {
        return currentEncounterIndex;
    }

    public Character getCurrentMonster() {
        return currentFloorMonsters.get(currentEncounterIndex);
    }

    public int getTotalEncounters() {
        return currentFloorMonsters != null ? currentFloorMonsters.size() : 0;
    }

    public int getTotalExpEarned() {
        return totalExpEarned;
    }

    public int getTotalBattlesWon() {
        return totalBattlesWon;
    }

    public boolean isGameOver() {
        return state == DungeonState.VICTORY || state == DungeonState.DEFEAT;
    }

    public boolean isVictory() {
        return state == DungeonState.VICTORY;
    }

    public boolean isDefeat() {
        return state == DungeonState.DEFEAT;
    }
}
