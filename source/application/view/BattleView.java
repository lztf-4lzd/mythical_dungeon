package source.application.view;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class BattleView {
    private final int roundNumber;
    private final CombatantView hero;
    private final CombatantView monster;
    private final List<SkillView> heroSkills;
    private final List<String> eventLogs;

    public BattleView(
            int roundNumber,
            CombatantView hero,
            CombatantView monster,
            List<SkillView> heroSkills,
            List<String> eventLogs) {
        this.roundNumber = roundNumber;
        this.hero = hero;
        this.monster = monster;
        this.heroSkills = heroSkills == null
                ? List.of()
                : Collections.unmodifiableList(new ArrayList<>(heroSkills));
        this.eventLogs = eventLogs == null
                ? List.of()
                : Collections.unmodifiableList(new ArrayList<>(eventLogs));
    }

    public int getRoundNumber() {
        return roundNumber;
    }

    public CombatantView getHero() {
        return hero;
    }

    public CombatantView getMonster() {
        return monster;
    }

    public List<SkillView> getHeroSkills() {
        return heroSkills;
    }

    public List<String> getEventLogs() {
        return eventLogs;
    }
}
