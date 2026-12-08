package source.application.combat;

import java.util.ArrayList;
import java.util.List;
import source.domain.calculator.DamageCalculator;
import source.domain.entity.character.Character;
import source.domain.entity.skill.Skill;
import source.domain.util.GameConstants;

/**
 * Phiên chiến đấu theo từng bước rời rạc quản lý thứ tự lượt, hồi phục đầu vòng,
 * thực thi kỹ năng và chuyển đổi trạng thái cho hoạt ảnh GUI.
 * Người phụ trách: Thành viên 2 (Combat Engine & AI Quái vật)
 */
public class BattleSession {

    /** Các trạng thái của phiên chiến đấu. */
    enum BattleState {
        /** Sẵn sàng bắt đầu trận đánh. */
        READY,
        /** Đang chờ người chơi chọn kỹ năng. */
        AWAITING_PLAYER_ACTION,
        /** Đang chờ thực thi hành động của quái vật. */
        AWAITING_MONSTER_ACTION,
        /** Người chơi giành chiến thắng. */
        VICTORY,
        /** Người chơi thất bại. */
        DEFEAT
    }

    /** Nhân vật anh hùng của người chơi. */
    private Character hero;
    /** Quái vật đối thủ trong trận đánh. */
    private Character monster;
    /** Số thứ tự vòng đấu hiện tại (bắt đầu từ 1 khi vào trận). */
    private int roundNumber;
    /** Trạng thái hiện tại của phiên chiến đấu. */
    private BattleState state;
    /** Cờ đánh dấu anh hùng được đi trước trong vòng hiện tại. */
    private boolean heroActsFirstInRound;
    /** Cờ đánh dấu quái vật đã hành động trong vòng hiện tại hay chưa. */
    private boolean monsterActedThisRound;
    /** Báo cáo kết quả của bước xử lý gần nhất. */
    private TurnReport lastReport;
    /** Kết quả xử lý hiệu ứng đầu lượt của anh hùng đang chờ gắn vào bản ghi hành động. */
    private EffectService.TurnStartResult pendingHeroTurnStart;
    /** Cờ đánh dấu đã ghi nhận thông báo trạng thái Cuồng Nộ (Enrage) hay chưa. */
    private boolean enrageLogged;

    /**
     * Khởi tạo phiên chiến đấu, tính lại chỉ số của quái vật và hồi đầy HP/STA cho quái
     * trong khi giữ nguyên trạng thái hiện có của anh hùng.
     *
     * @param hero nhân vật người chơi
     * @param monster quái vật đối thủ
     */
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

    /**
     * Bắt đầu phiên chiến đấu, mở vòng 1.
     * Nếu anh hùng đi trước, chuyển sang {@code AWAITING_PLAYER_ACTION}.
     * Nếu quái vật đi trước, dừng ở {@code AWAITING_MONSTER_ACTION} để chờ xử lý.
     *
     * @return báo cáo mở đầu trận đánh
     */
    public TurnReport start() {
        if (state != BattleState.READY) return lastReport != null ? lastReport : buildReport(List.of(), List.of());
        List<String> messages = new ArrayList<>();
        List<TurnReport.ActionRecord> actionRecords = new ArrayList<>();
        startRoundGranular(messages, actionRecords);
        return buildReport(messages, actionRecords);
    }

    /**
     * Chỉ thực thi hành động của người chơi ở chế độ rời rạc.
     * Không tự động chạy lượt của quái vật để giao diện có thể phát hoạt ảnh riêng cho từng bên.
     *
     * @param skillSlotIndex chỉ số ô kỹ năng (bắt đầu từ 0)
     * @return báo cáo kết quả hành động của người chơi
     */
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
        executeSkill(hero, monster, chosenSkill, pendingHeroTurnStart, messages, actionRecords);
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

    /**
     * Thực thi riêng lượt của quái vật khi đang ở trạng thái {@code AWAITING_MONSTER_ACTION}.
     * Nếu quái vật đi trước trong vòng, chuyển sang {@code AWAITING_PLAYER_ACTION} sau khi xong.
     * Nếu quái vật đi sau, khép lại vòng hiện tại và mở vòng mới ở chế độ rời rạc.
     *
     * @return báo cáo kết quả hành động của quái vật
     */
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

    /** Kiểm tra xem ô kỹ năng chỉ định của anh hùng hiện có thể sử dụng hay không. */
    public boolean canHeroUseSkill(int skillSlotIndex) {
        List<Skill> skills = hero.getEquippedSkills();
        if (skillSlotIndex < 0 || skillSlotIndex >= skills.size()) return false;
        Skill skill = skills.get(skillSlotIndex);
        if (skill.getSkillMods().isOncePerBattle() && hero.hasUsedOnceSkill(skill.getName())) return false;
        return hero.getStats().getCurrentSta() >= skill.getStaminaCost();
    }

    // =========================================================================
    // Máy trạng thái nội bộ & Xử lý chiến đấu
    // =========================================================================

    /**
     * Khởi tạo vòng đấu mới ở chế độ rời rạc mà không tự động thực thi hành động của quái vật.
     * Hồi phục thể lực đầu vòng, so sánh tốc độ hiệu dụng và chuyển sang trạng thái chờ tương ứng.
     */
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

    /** Xử lý hiệu ứng đầu lượt của anh hùng và trả về {@code true} nếu anh hùng có thể hành động. */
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

    /** Xử lý trọn vẹn lượt của quái vật gồm hiệu ứng đầu lượt, chọn kỹ năng AI và thực thi. */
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

    /** Thực thi kỹ năng đã chọn, áp dụng hiệu ứng đi kèm và lưu bản ghi hành động. */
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

    /** Khép lại trận đánh, cập nhật trạng thái thắng/thua và xóa khiên tạm thời của hai bên. */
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
    /** Đóng gói trạng thái hiện tại và danh sách thông điệp thành đối tượng {@link TurnReport}. */
    private TurnReport buildReport(
            List<String> messages,
            List<TurnReport.ActionRecord> actionRecords) {
        lastReport = new TurnReport(state,messages,actionRecords,hero,monster);
        return lastReport;
    }

    /** Kiểm tra và ghi thông điệp kích hoạt Cuồng Nộ khi số vòng vượt ngưỡng quy định. */
    private void checkAndLogEnrage(List<String> messages) {
        if (roundNumber > GameConstants.ENRAGE_START_ROUND && !enrageLogged) {
            enrageLogged = true;
            messages.add("Enrage is active! Direct damage is escalating!");
        }
    }

    /**
     * Trả về hệ số nhân sát thương Cuồng Nộ cho vòng hiện tại
     * (vòng <= 60 là 1.0; vòng > 60 tăng thêm 0.10 mỗi vòng).
     */
    private double getEnrageDamageMultiplier() {
        if (roundNumber <= GameConstants.ENRAGE_START_ROUND) return 1.0;
        return 1.0 + GameConstants.ENRAGE_MULTIPLIER_STEP * (roundNumber - GameConstants.ENRAGE_START_ROUND);
    }

    // =========================================================================
    // Các phương thức truy vấn (Getters)
    // =========================================================================

    /** Trả về nhân vật anh hùng của người chơi. */
    public Character getHero() {
        return hero;
    }

    /** Trả về quái vật đối thủ trong phiên. */
    public Character getMonster() {
        return monster;
    }

    /** Trả về số thứ tự vòng đấu hiện tại. */
    public int getRoundNumber() {
        return roundNumber;
    }

    /** Trả về trạng thái hiện tại của phiên chiến đấu. */
    public BattleState getState() {
        return state;
    }

    /** Kiểm tra xem phiên có đang chờ hành động của người chơi hay không. */
    public boolean isAwaitingPlayerAction() {
        return state == BattleState.AWAITING_PLAYER_ACTION;
    }

    /** Kiểm tra xem phiên có đang chờ hành động của quái vật hay không. */
    public boolean isAwaitingMonsterAction() {
        return state == BattleState.AWAITING_MONSTER_ACTION;
    }

    /** Kiểm tra xem trận đánh đã kết thúc (thắng, thua hoặc một bên hết HP) hay chưa. */
    public boolean isGameOver() {
        return isVictory() || isDefeat() || hero.getStats().getCurrentHp() <= 0 || monster.getStats().getCurrentHp() <= 0;
    }

    /** Kiểm tra xem người chơi đã giành chiến thắng hợp lệ hay chưa. */
    public boolean isVictory() {
        return state == BattleState.VICTORY && monster.getStats().getCurrentHp() <= 0 && hero.getStats().getCurrentHp() > 0;
    }

    /** Kiểm tra xem người chơi đã bị đánh bại hay chưa. */
    public boolean isDefeat() {
        return state == BattleState.DEFEAT && hero.getStats().getCurrentHp() <= 0;
    }

    /** Trả về báo cáo kết quả của bước xử lý gần nhất. */
    public TurnReport getLastReport() {
        return lastReport;
    }
}
