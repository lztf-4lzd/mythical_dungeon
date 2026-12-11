package source.application.combat;

import java.util.List;
import source.domain.entity.character.Character;
import source.domain.entity.effect.StatusEffect;
import source.domain.entity.skill.Skill;

public class TurnReport {

    private BattleSession.BattleState battleState;

    private List<String> messages;

    private List<ActionRecord> actionRecords;

    private Character hero;

    private Character monster;

    private int heroHp;
    private int heroMaxHp;
    private int heroSta;
    private int heroMaxSta;
    private int heroShield;
    private List<StatusEffect> heroActiveEffects;

    private int monsterHp;
    private int monsterMaxHp;
    private int monsterSta;
    private int monsterMaxSta;
    private int monsterShield;
    private List<StatusEffect> monsterActiveEffects;

    TurnReport(
            BattleSession.BattleState battleState,
            List<String> messages,
            List<ActionRecord> actionRecords,
            Character hero,
            Character monster) {
        this.battleState = battleState;
        this.messages = messages == null ? List.of() : List.copyOf(messages);
        this.actionRecords = actionRecords == null ? List.of() : List.copyOf(actionRecords);
        this.hero = hero;
        this.monster = monster;
        if (hero != null && hero.getStats() != null){
            this.heroHp = (int) Math.ceil(hero.getStats().getCurrentHp());
            this.heroMaxHp = (int) Math.ceil(hero.getStats().getMaxHp());
            this.heroSta = hero.getStats().getCurrentSta();
            this.heroMaxSta = hero.getStats().getMaxSta();
            this.heroShield = hero.getStats().getShield();
            this.heroActiveEffects = List.copyOf(hero.getActiveEffects());
        }
        else{
            this.heroHp = 0;
            this.heroMaxHp = 0;
            this.heroSta = 0;
            this.heroShield = 0;
            this.heroMaxSta = 0;
            this.heroActiveEffects = List.of();
        }

        if (monster != null && monster.getStats() != null){
            this.monsterHp = (int) Math.ceil(monster.getStats().getCurrentHp());
            this.monsterMaxHp = (int) Math.ceil(monster.getStats().getMaxHp());
            this.monsterSta = monster.getStats().getCurrentSta();
            this.monsterMaxSta = monster.getStats().getMaxSta();
            this.monsterShield = monster.getStats().getShield();
            this.monsterActiveEffects = List.copyOf(monster.getActiveEffects());
        }
        else{
            this.monsterHp = 0;
            this.monsterMaxHp = 0;
            this.monsterSta = 0;
            this.monsterShield = 0;
            this.monsterMaxSta = 0;
            this.monsterActiveEffects = List.of();
        }

    }

    public List<String> getMessages() {
        return messages;
    }

    public List<ActionRecord> getActionRecords() {
        return actionRecords;
    }

    public Character getHero() {
        return hero;
    }

    public Character getMonster() {
        return monster;
    }

    public boolean isVictory() {
        return battleState == BattleSession.BattleState.VICTORY && (monster == null || monster.getStats() == null || monster.getStats().getCurrentHp() <= 0);
    }

    public boolean isDefeat() {
        return battleState == BattleSession.BattleState.DEFEAT && (hero == null || hero.getStats() == null || hero.getStats().getCurrentHp() <= 0);
    }

    public int getHeroHp() {
        return heroHp;
    }

    public int getHeroMaxHp() {
        return heroMaxHp;
    }

    public int getHeroSta() {
        return heroSta;
    }

    public int getHeroMaxSta() {
        return heroMaxSta;
    }

    public int getHeroShield() {
        return heroShield;
    }

    public List<StatusEffect> getHeroActiveEffects() {
        return heroActiveEffects;
    }

    public int getMonsterHp() {
        return monsterHp;
    }

    public int getMonsterMaxHp() {
        return monsterMaxHp;
    }

    public int getMonsterSta() {
        return monsterSta;
    }

    public int getMonsterMaxSta() {
        return monsterMaxSta;
    }

    public int getMonsterShield() {
        return monsterShield;
    }

    public List<StatusEffect> getMonsterActiveEffects() {
        return monsterActiveEffects;
    }

    public static class ActionRecord {
        private String attackerName;
        private String targetName;
        private String attackerClass;
        private Skill skill;
        private EffectService.TurnStartResult turnStartResult;
        private ActionService.ActionResult actionResult;
        private EffectService.AppliedEffect appliedEffect;

        ActionRecord(
                Character attacker,
                Character target,
                Skill skill,
                EffectService.TurnStartResult turnStartResult,
                ActionService.ActionResult actionResult,
                EffectService.AppliedEffect appliedEffect) {
            this.attackerName = attacker != null ? attacker.getName() : "";
            this.targetName = target != null ? target.getName() : "";
            this.attackerClass = attacker != null ? attacker.getClass().getSimpleName() : "";
            this.skill = skill;
            this.turnStartResult = turnStartResult;
            this.actionResult = actionResult;
            this.appliedEffect = appliedEffect;
        }

        public String getAttackerName() {
        return attackerName;
    }

        public String getTargetName() {
        return targetName;
    }

        public String getAttackerClass() {
        return attackerClass;
    }

        public Skill getSkill() {
        return skill;
    }

        public EffectService.TurnStartResult getTurnStartResult() {
        return turnStartResult;
    }

        public ActionService.ActionResult getActionResult() {
        return actionResult;
    }

        public EffectService.AppliedEffect getAppliedEffect() {
        return appliedEffect;
    }
    }
}
