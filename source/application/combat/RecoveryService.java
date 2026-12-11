package source.application.combat;

import source.domain.entity.character.Character;
import source.domain.util.GameConstants;

final class RecoveryService {

    private static final int ROUND_STAMINA_RECOVERY = GameConstants.ROUND_STAMINA_RECOVERY;

    private RecoveryService() {}

    static void recoverRoundStamina(Character character) {
        int maxSta = character.getStats().getMaxSta();
        int currentSta = character.getStats().getCurrentSta();
        character.getStats().setCurrentStamina(Math.min(maxSta, currentSta + ROUND_STAMINA_RECOVERY));
    }
}
