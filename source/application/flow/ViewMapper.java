package source.application.flow;

import source.application.view.CombatantView;
import source.application.view.BattleView;
import source.application.view.DungeonView;
import source.application.view.SkillView;
import source.application.view.EffectView;
import source.domain.entity.effect.StatusEffect;
import source.domain.entity.character.Character;
import source.domain.entity.skill.Skill;
import source.application.combat.BattleSession;
import source.application.combat.TurnReport;
import source.application.dungeon.DungeonRun;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Ánh xạ các thực thể domain, trạng thái phiên chiến đấu và báo cáo lượt đấu
 * sang các mô hình hiển thị
 * (View Models) bất biến cho màn hình GUI, ngăn giao diện sửa đổi trực tiếp mô
 * hình bên dưới.
 * Người phụ trách: Thành viên 3 (Luồng Game & Sinh Ngục tối)
 */
public final class ViewMapper {

    private ViewMapper() {
    }

    /**
     * Tạo {@link CombatantView} trực tiếp từ một thực thể {@link Character} đang
     * hoạt động.
     */
    public static CombatantView toCombatantView(Character character) {
        if (character == null)
            return new CombatantView("", "", 1, null, 0, 1, 0, 1, 0, List.of(), false);
        List<EffectView> effectViews = new ArrayList<>();
        for (StatusEffect effect : character.getActiveEffects())
            effectViews.add(EffectView.fromDomain(effect));
        String typeId = character.getTypeId();
        return new CombatantView(character.getName(), typeId, character.getLevel(), character.getElemental(),
                (int) character.getStats().getCurrentHp(), (int) character.getStats().getMaxHp(),
                character.getStats().getCurrentSta(), character.getStats().getMaxSta(),
                character.getStats().getShield(), effectViews, character.isBoss());
    }

    /**
     * Tạo {@link CombatantView} của anh hùng từ ảnh chụp bất biến lưu trong
     * {@link TurnReport}.
     */
    private static CombatantView toHeroView(TurnReport report) {
        if (report == null || report.getHero() == null)
            return toCombatantView(null);
        Character hero = report.getHero();
        List<EffectView> effectViews = new ArrayList<>();
        for (StatusEffect effect : report.getHeroActiveEffects())
            effectViews.add(EffectView.fromDomain(effect));
        return new CombatantView(hero.getName(), hero.getTypeId(), hero.getLevel(), hero.getElemental(),
                (int) hero.getStats().getCurrentHp(), (int) hero.getStats().getMaxHp(), hero.getStats().getCurrentSta(),
                hero.getStats().getMaxSta(), hero.getStats().getShield(), effectViews, false);
    }

    /**
     * Tạo {@link CombatantView} của quái vật từ ảnh chụp bất biến lưu trong
     * {@link TurnReport}.
     */
    private static CombatantView toMonsterView(TurnReport report) {
        if (report == null || report.getMonster() == null)
            return toCombatantView(null);
        Character monster = report.getMonster();
        List<EffectView> effectViews = new ArrayList<>();
        for (StatusEffect effect : report.getMonsterActiveEffects())
            effectViews.add(EffectView.fromDomain(effect));
        return new CombatantView(monster.getName(), monster.getTypeId(), monster.getLevel(), monster.getElemental(),
                (int) monster.getStats().getCurrentHp(), (int) monster.getStats().getMaxHp(),
                monster.getStats().getCurrentSta(),
                monster.getStats().getMaxSta(), monster.getStats().getShield(), effectViews, monster.isBoss());
    }

    /**
     * Ánh xạ toàn bộ 10 kỹ năng trong bể kỹ năng của anh hùng sang danh sách
     * {@link SkillView}
     * phục vụ bảng chọn kỹ năng tương tác.
     */
    public static List<SkillView> toPoolSkillViews(Character hero) {
        if (hero == null)
            return List.of();
        List<Skill> pool = hero.createSkillPool();
        List<SkillView> views = new ArrayList<>(pool.size());
        for (int i = 0; i < pool.size(); i++) {
            Skill skill = pool.get(i);
            views.add(SkillView.fromSkill(i, skill, hero, false, null, false));
        }
        return views;
    }

    /**
     * Ánh xạ các kỹ năng đang trang bị của anh hùng sang danh sách
     * {@link SkillView}
     * kèm trạng thái khả dụng và lý do khóa theo quy tắc của phiên chiến đấu.
     */
    private static List<SkillView> toSkillViews(BattleSession session) {
        if (session == null || session.getHero() == null)
            return List.of();
        Character hero = session.getHero();
        List<Skill> skills = hero.getEquippedSkills();
        List<SkillView> views = new ArrayList<>(skills.size());
        for (int i = 0; i < skills.size(); i++) {
            Skill skill = skills.get(i);
            boolean canUse = session.canHeroUseSkill(i);
            String lockReason = null;
            if (!canUse) {
                if (skill.getSkillMods().isOncePerBattle()
                        && hero.hasUsedOnceSkill(skill.getName())) {
                    lockReason = "Đã sử dụng kỹ năng trong trận";
                } else if (hero.getStats().getCurrentSta() < skill.getStaminaCost()) {
                    lockReason = "Không đủ STA";
                }
            }
            views.add(SkillView.fromSkill(i, skill, hero, canUse, lockReason, i == 0));
        }
        return views;
    }

    /**
     * Xây dựng đối tượng {@link BattleView} tổng hợp cho trạng thái phiên chiến đấu
     * hiện tại.
     */
    static BattleView toBattleView(BattleSession session, List<String> eventLogs) {
        if (session == null)
            return new BattleView(0, null, null, List.of(), List.of());
        TurnReport lastReport = session.getLastReport();
        CombatantView heroView = lastReport != null ? toHeroView(lastReport) : toCombatantView(session.getHero());
        CombatantView monsterView = lastReport != null ? toMonsterView(lastReport)
                : toCombatantView(session.getMonster());
        return new BattleView(session.getRoundNumber(), heroView, monsterView, toSkillViews(session), eventLogs);
    }

    /**
     * Xây dựng đối tượng {@link DungeonView} biểu diễn tiến độ trong chuyến đi hầm
     * ngục hiện tại.
     */
    static DungeonView toDungeonView(DungeonRun run) {
        if (run == null)
            return null;
        CombatantView heroView = toCombatantView(run.getHero());
        return new DungeonView(run.getDungeonType(), run.getCurrentEncounterIndex(), heroView, run.getTotalExpEarned(),
                run.getTotalBattlesWon());
    }
}
