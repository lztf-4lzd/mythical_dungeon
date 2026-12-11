package source.application.combat;

import java.util.ArrayList;
import java.util.List;
import source.domain.calculator.DamageCalculator;
import source.domain.entity.character.Character;
import source.domain.entity.skill.Skill;
import source.domain.util.GameConstants;

public class BattleSession {

    enum BattleState {

        READY,

        AWAITING_PLAYER_ACTION,

        AWAITING_MONSTER_ACTION,

        VICTORY,

        DEFEAT
    }

    private Character hero;

    private Character monster;

    private int roundNumber;

    private BattleState state;

    private boolean heroActsFirstInRound;

    private boolean monsterActedThisRound;

    private TurnReport lastReport;

    private EffectService.TurnStartResult pendingHeroTurnStart;

    private boolean enrageLogged;

    public BattleSession(Character hero, Character monster) {
        if (hero == null || monster == null) throw new IllegalArgumentException("Combatants cannot be null.");
        this.hero = hero;
        this.monster = monster;
        this.roundNumber = 0;
        this.state = BattleState.READY;
        DamageCalculator.recalculateStats(monster);
        monster.getStats().restoreFullHealthAndStamina();
        hero.resetUsedOnceSkills();
        monster.resetUsedOnceSkills();
    }

    public TurnReport start() {
        if (state != BattleState.READY) return lastReport != null ? lastReport : buildReport(List.of(), List.of());
        List<String> messages = new ArrayList<>();
        List<TurnReport.ActionRecord> actionRecords = new ArrayList<>();
        startRoundGranular(messages, actionRecords);
        return buildReport(messages, actionRecords);
    }

    public TurnReport executePlayerActionOnly(int skillSlotIndex) {
        if (state == BattleState.VICTORY || state == BattleState.DEFEAT) return buildReport(List.of("Battle is already over."), List.of());
        if (state != BattleState.AWAITING_PLAYER_ACTION) return buildReport(List.of("Not awaiting player action."), List.of());
        if (!canHeroUseSkill(skillSlotIndex)) {
            return buildReport(List.of("That skill cannot be used."), List.of());
        }

        List<String> messages = new ArrayList<>();
        List<TurnReport.ActionRecord> actionRecords = new ArrayList<>();

        Skill chosenSkill = hero.getEquippedSkills().get(skillSlotIndex);
        EffectService.TurnStartResult turnStartResult = pendingHeroTurnStart;
        pendingHeroTurnStart = null;
        executeSkill(hero, monster, chosenSkill, turnStartResult, messages, actionRecords);
        if (monster.getStats().getCurrentHp() <= 0) {
            endBattle(true, messages);
        }
        else if (hero.getStats().getCurrentHp() <= 0) {
            endBattle(false, messages);
        }
        else if (heroActsFirstInRound) {
            state = BattleState.AWAITING_MONSTER_ACTION;
        }
        else {
            startRoundGranular(messages, actionRecords);
        }
        return buildReport(messages, actionRecords);
    }

    public TurnReport executeMonsterActionOnly() {
        if (state == BattleState.VICTORY || state == BattleState.DEFEAT) return buildReport(List.of("Battle is already over."), List.of());
        if (state != BattleState.AWAITING_MONSTER_ACTION) return buildReport(List.of("Not awaiting monster action."), List.of());
        List<String> messages = new ArrayList<>();
        List<TurnReport.ActionRecord> actionRecords = new ArrayList<>();

        processMonsterTurn(messages, actionRecords);

        if (state == BattleState.VICTORY || state == BattleState.DEFEAT) {
            return buildReport(messages, actionRecords);
        }

        if (heroActsFirstInRound) {
            startRoundGranular(messages, actionRecords);
        }
        else if (processHeroTurnStart(messages, actionRecords)) {
            state = BattleState.AWAITING_PLAYER_ACTION;
        }
        else if (state != BattleState.DEFEAT) {
            startRoundGranular(messages, actionRecords);
        }
        return buildReport(messages, actionRecords);
    }

    public boolean canHeroUseSkill(int skillSlotIndex) {
        List<Skill> skills = hero.getEquippedSkills();
        if (skillSlotIndex < 0 || skillSlotIndex >= skills.size()) return false;
        Skill skill = skills.get(skillSlotIndex);
        if (skill.getSkillMods().isOncePerBattle() && hero.hasUsedOnceSkill(skill.getName())) return false;
        return hero.getStats().getCurrentSta() >= skill.getStaminaCost();
    }

    private void startRoundGranular(List<String> messages, List<TurnReport.ActionRecord> actionRecords) {
        if (state == BattleState.VICTORY || state == BattleState.DEFEAT) return;
        roundNumber++;
        messages.add("Round " + roundNumber);
        checkAndLogEnrage(messages);
        RecoveryService.recoverRoundStamina(hero);
        RecoveryService.recoverRoundStamina(monster);

        monsterActedThisRound = false;
        heroActsFirstInRound = EffectService.getEffectiveSpd(hero) >= EffectService.getEffectiveSpd(monster);

        if (heroActsFirstInRound && processHeroTurnStart(messages, actionRecords)) {
            state = BattleState.AWAITING_PLAYER_ACTION;
        }
        else if (state != BattleState.DEFEAT){
            state = BattleState.AWAITING_MONSTER_ACTION;
        }
    }

    private boolean processHeroTurnStart(List<String> messages, List<TurnReport.ActionRecord> actionRecords) {
        messages.add(hero.getName() + "'s turn.");
        EffectService.TurnStartResult turnStartResult = EffectService.processTurnStartEffectsWithResult(hero);
        CombatFormatter.formatTurnStartEffects(hero, turnStartResult, messages);
        if (hero.getStats().getCurrentHp() <= 0) {
            pendingHeroTurnStart = null;
            endBattle(false, messages);
            return false;
        }
        if (turnStartResult.isParalyzed()) {
            messages.add(hero.getName() + " is paralyzed and cannot act.");
            actionRecords.add(new TurnReport.ActionRecord(hero, monster, null, turnStartResult, null, null));
            pendingHeroTurnStart = null;
            return false;
        }
        pendingHeroTurnStart = turnStartResult;
        return true;

    }

    private void processMonsterTurn(List<String> messages, List<TurnReport.ActionRecord> actionRecords) {
        messages.add(monster.getName() + "'s turn.");
        EffectService.TurnStartResult turnStartResult = EffectService.processTurnStartEffectsWithResult(monster);
        CombatFormatter.formatTurnStartEffects(monster, turnStartResult, messages);
        if (monster.getStats().getCurrentHp() <= 0){
            endBattle(true, messages);
            return;
        }
        if (turnStartResult.isParalyzed()) {
            messages.add(monster.getName() + " is paralyzed and cannot act.");
            actionRecords.add(new TurnReport.ActionRecord(monster, hero, null, turnStartResult, null, null));
            return;
        }
        Skill monsterSkill = DecisionService.chooseMonsterSkill(monster, hero);
        executeSkill(monster, hero, monsterSkill, turnStartResult, messages, actionRecords);
        if (hero.getStats().getCurrentHp() <= 0) {
            endBattle(false, messages);
        }
        monsterActedThisRound = true;
    }

    private void executeSkill(
            Character actingCharacter,
            Character targetCharacter,
            Skill chosenSkill,
            EffectService.TurnStartResult turnStartResult,
            List<String> messages,
            List<TurnReport.ActionRecord> actionRecords) {
        double enrageMultiplier = getEnrageDamageMultiplier();
        ActionService.ActionResult actionResult = ActionService.executeSkillActionWithResult(actingCharacter,targetCharacter,chosenSkill, enrageMultiplier);
        if (!actionResult.wasExecuted()) {
            messages.add(actingCharacter.getName() + " cannot use " + chosenSkill.getName() + ".");
        }
        CombatFormatter.formatActionResult(actingCharacter, targetCharacter, actionResult, messages);
        EffectService.AppliedEffect appliedEffect = null;
        if (actionResult.wasExecuted() && !actionResult.wasMissed()){
            appliedEffect = EffectService.applySkillEffectWithResult(actingCharacter, targetCharacter, chosenSkill);
            CombatFormatter.formatAppliedEffect(appliedEffect, messages);
        }
        actionRecords.add(new TurnReport.ActionRecord(actingCharacter, targetCharacter, chosenSkill,turnStartResult, actionResult, appliedEffect));
    }

    private void endBattle(boolean heroWon, List<String> messages) {
        try {
            if (monster.getStats().getCurrentHp() <= 0) {
                messages.add(monster.getName() + " has been defeated.");
            }
            if (hero.getStats().getCurrentHp() <= 0) {
                messages.add(hero.getName() + " has been defeated.");
            }
        }
        finally {
            if (heroWon && hero.getStats().getCurrentHp() > 0 && monster.getStats().getCurrentHp() <= 0) {
                state = BattleState.VICTORY;
            }
            else if (hero.getStats().getCurrentHp() <= 0) {
                state = BattleState.DEFEAT;
            }
            hero.resetBattleShield();
            monster.resetBattleShield();
        }
    }

    private TurnReport buildReport(
            List<String> messages,
            List<TurnReport.ActionRecord> actionRecords) {
        lastReport = new TurnReport(state,messages,actionRecords,hero,monster);
        return lastReport;
    }

    private void checkAndLogEnrage(List<String> messages) {
        if (roundNumber > GameConstants.ENRAGE_START_ROUND && !enrageLogged) {
            enrageLogged = true;
            messages.add("Enrage is active! Direct damage is escalating!");
        }
    }

    private double getEnrageDamageMultiplier() {
        if (roundNumber <= GameConstants.ENRAGE_START_ROUND) return 1.0;
        return 1.0 + GameConstants.ENRAGE_MULTIPLIER_STEP * (roundNumber - GameConstants.ENRAGE_START_ROUND);
    }

    public Character getHero() {
        return hero;
    }

    public Character getMonster() {
        return monster;
    }

    public int getRoundNumber() {
        return roundNumber;
    }

    public BattleState getState() {
        return state;
    }

    public boolean isAwaitingPlayerAction() {
        return state == BattleState.AWAITING_PLAYER_ACTION;
    }

    public boolean isAwaitingMonsterAction() {
        return state == BattleState.AWAITING_MONSTER_ACTION;
    }

    public boolean isGameOver() {
        return isVictory() || isDefeat() || hero.getStats().getCurrentHp() <= 0 || monster.getStats().getCurrentHp() <= 0;
    }

    public boolean isVictory() {
        return state == BattleState.VICTORY && monster.getStats().getCurrentHp() <= 0 && hero.getStats().getCurrentHp() > 0;
    }

    public boolean isDefeat() {
        return state == BattleState.DEFEAT && hero.getStats().getCurrentHp() <= 0;
    }

    public TurnReport getLastReport() {
        return lastReport;
    }
}
