package source.application.flow;

import source.application.view.AnimationEvent;
import source.application.view.BattleView;
import source.application.combat.BattleSession;
import source.application.combat.TurnReport;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BattleFlow {

    public static final class BattleStepResult {
        private TurnReport report;
        private List<AnimationEvent> animationEvents;
        private BattleView battleView;

        private BattleStepResult(
                TurnReport report,
                List<AnimationEvent> animationEvents,
                BattleView battleView) {
        this.report = report;
        this.animationEvents = animationEvents == null ? List.of() : Collections.unmodifiableList(new ArrayList<>(animationEvents));
        this.battleView = battleView;
    }

        public TurnReport getReport() {
        return report;
    }

        public List<AnimationEvent> getAnimationEvents() {
        return animationEvents;
    }

        public BattleView getBattleView() {
        return battleView;
    }
    }

    private BattleSession session;

    private List<String> accumulatedLogs;

    BattleFlow(BattleSession session) {
        if (session == null)
        throw new IllegalArgumentException("BattleSession cannot be null.");
        this.session = session;
        this.accumulatedLogs = new ArrayList<>();
    }

    public BattleStepResult startBattle() {
        TurnReport report = session.start();
        recordReportLogs(report);
        List<AnimationEvent> events = EventMapper.toAnimationEvents(report);
        return new BattleStepResult(report, events, getView());
    }

    public BattleStepResult executePlayerAction(int skillSlotIndex) {
        TurnReport report = session.executePlayerActionOnly(skillSlotIndex);
        recordReportLogs(report);
        List<AnimationEvent> events = EventMapper.toAnimationEvents(report);
        return new BattleStepResult(report, events, getView());
    }

    public BattleStepResult executeMonsterAction() {
        TurnReport report = session.executeMonsterActionOnly();
        recordReportLogs(report);
        List<AnimationEvent> events = EventMapper.toAnimationEvents(report);
        return new BattleStepResult(report, events, getView());
    }

    public BattleView getView() {
        return ViewMapper.toBattleView(session, accumulatedLogs);
    }

    public boolean isAwaitingPlayerAction() {
        return session.isAwaitingPlayerAction();
    }

    public boolean isAwaitingMonsterAction() {
        return session.isAwaitingMonsterAction();
    }

    public boolean isGameOver() {
        return session.isGameOver();
    }

    public boolean isVictory() {
        return session.isVictory();
    }

    private void recordReportLogs(TurnReport report) {
        if (report != null && report.getMessages() != null)
        accumulatedLogs.addAll(report.getMessages());
    }
}
