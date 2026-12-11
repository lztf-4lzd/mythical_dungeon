package source.presentation.gui.animation;

import source.application.view.AnimationEvent;
import source.application.combat.TurnReport;

import java.util.List;

public interface AnimationStage {

    AnimationManager getAnimationManager();

    void playActionMotion(
            AnimationEvent actionEvent,
            TurnReport report,
            Runnable onImpact,
            Runnable onComplete);

    void playImpactEvents(List<AnimationEvent> impactEvents, TurnReport report);

    void playDotTick(AnimationEvent dotEvent, Runnable onComplete);

    void clearAnimations();
}
