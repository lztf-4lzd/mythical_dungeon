package source.application.setup;

import source.domain.entity.character.Character;
import source.domain.entity.hero.Hero;
import source.domain.entity.hero.HeroId;
import source.domain.entity.skill.Skill;
import source.domain.util.GameConstants;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Xác thực và trang bị bộ kỹ năng chiến đấu (loadout) cho anh hùng và quái vật.
 * Đảm bảo tính nguyên tử: bộ kỹ năng không hợp lệ sẽ bị từ chối mà không làm thay đổi kỹ năng hiện có.
 * Người phụ trách: Thành viên 1 (Data Architect & Project Coordinator)
 */
public final class LoadoutService {

    /** Kết quả kiểm tra tính hợp lệ của một bộ kỹ năng trang bị. */
    public static final class LoadoutValidationResult {
        private final boolean valid;
        private final String reason;

        private LoadoutValidationResult(boolean valid, String reason) {
            this.valid = valid;
            this.reason = reason == null ? "" : reason;
        }

        /** Tạo kết quả xác thực hợp lệ. */
        private static LoadoutValidationResult success() {
            return new LoadoutValidationResult(true, null);
        }

        /** Tạo kết quả xác thực thất bại kèm lý do. */
        private static LoadoutValidationResult failure(String reason) {
            return new LoadoutValidationResult(false, reason);
        }

        /** Kiểm tra xem bộ kỹ năng có hợp lệ hay không. */
        public boolean isValid() {
            return valid;
        }

        /** Trả về lý do không hợp lệ (hoặc chuỗi rỗng nếu hợp lệ). */
        public String getReason() {
            return reason;
        }
    }

    private LoadoutService() {}

    /**
     * Xác thực danh sách kỹ năng chiến thuật được chọn (kích thước kỳ vọng: 4, gồm 3 thường + 1 tuyệt kỹ)
     * trước khi ghép với đòn đánh thường mặc định của anh hùng.
     *
     * @param hero anh hùng cần kiểm tra
     * @param tacticalSkills danh sách kỹ năng chiến thuật được chọn
     * @return kết quả xác thực
     */
    public static LoadoutValidationResult validateTacticalSkills(Character hero, List<Skill> tacticalSkills) {
        if (hero == null) {
            return LoadoutValidationResult.failure("Hero cannot be null.");
        }
        if (tacticalSkills == null) {
            return LoadoutValidationResult.failure("Tactical skills list cannot be null.");
        }

        if (tacticalSkills.size() != GameConstants.TACTICAL_SKILL_PICKS) {
            return LoadoutValidationResult.failure("Must choose exactly "
                    + GameConstants.TACTICAL_SKILL_PICKS + " tactical skills. Found: " + tacticalSkills.size());
        }

        Skill basicAttack = hero.createDefaultBasicAttack();
        List<Skill> availablePool = hero.createSkillPool();
        Set<String> chosenNames = new HashSet<>();

        int regularCount = 0;
        int ultimateCount = 0;

        for (int i = 0; i < tacticalSkills.size(); i++) {
            Skill skill = tacticalSkills.get(i);
            if (skill == null) {
                return LoadoutValidationResult.failure("Tactical skill at index " + i + " cannot be null.");
            }

            if (basicAttack != null && skill.getName().equalsIgnoreCase(basicAttack.getName())) {
                return LoadoutValidationResult.failure("Tactical skill cannot be the default basic attack: "
                        + basicAttack.getName() + ".");
            }

            String lowerName = skill.getName().toLowerCase(Locale.ROOT);
            if (chosenNames.contains(lowerName)) {
                return LoadoutValidationResult.failure("Duplicate tactical skill: " + skill.getName() + ".");
            }

            if (!isSkillInPool(availablePool, skill)) {
                return LoadoutValidationResult.failure(skill.getName()
                        + " is not in the available skill pool for " + hero.getName() + ".");
            }

            chosenNames.add(lowerName);

            if (skill.getSkillMods() != null && skill.getSkillMods().isOncePerBattle()) {
                ultimateCount++;
            } else {
                regularCount++;
            }
        }

        if (regularCount != GameConstants.REGULAR_SKILL_PICKS || ultimateCount != GameConstants.ULTIMATE_SKILL_PICKS) {
            return LoadoutValidationResult.failure("Must choose exactly "
                    + GameConstants.REGULAR_SKILL_PICKS + " regular skills and "
                    + GameConstants.ULTIMATE_SKILL_PICKS + " ultimate skill. Found: "
                    + regularCount + " regular and " + ultimateCount + " ultimate.");
        }

        return LoadoutValidationResult.success();
    }

    /**
     * Xác thực 4 kỹ năng chiến thuật, ghép đòn đánh thường mặc định vào đầu và trang bị cho anh hùng.
     * Nếu không hợp lệ, ném {@link IllegalArgumentException} và giữ nguyên kỹ năng hiện có.
     *
     * @param hero anh hùng nhận bộ kỹ năng
     * @param tacticalSkills 4 kỹ năng chiến thuật phân biệt từ bể kỹ năng
     */
    public static void applyTacticalSkills(Character hero, List<Skill> tacticalSkills) {
        LoadoutValidationResult result = validateTacticalSkills(hero, tacticalSkills);
        if (!result.isValid()) {
            throw new IllegalArgumentException(result.getReason());
        }

        List<Skill> fullLoadout = new ArrayList<>(1 + tacticalSkills.size());
        fullLoadout.add(hero.createDefaultBasicAttack());
        fullLoadout.addAll(tacticalSkills);
        hero.replaceEquippedSkills(fullLoadout);
    }

    /**
     * Trang bị bộ kỹ năng mặc định cho anh hùng gồm đòn đánh thường, 3 kỹ năng thường đầu tiên
     * và 1 tuyệt kỹ đầu tiên trong bể kỹ năng (hoặc bộ chuẩn riêng của Paladin).
     *
     * @param hero anh hùng nhận bộ kỹ năng mặc định
     */
    public static void assignDefaultHeroLoadout(Character hero) {
        if (hero == null) {
            throw new IllegalArgumentException("Hero cannot be null.");
        }
        List<Skill> pool = hero.createSkillPool();
        if (hero instanceof Hero concreteHero && concreteHero.getHeroId() == HeroId.PALADIN) {
            Skill smite = findSkillByName(pool, "Holy Smite");
            Skill brand = findSkillByName(pool, "Radiant Brand");
            Skill shield = findSkillByName(pool, "Shield of Dawn");
            Skill ult = findSkillByName(pool, "Judgment of Light");
            if (smite != null && brand != null && shield != null && ult != null) {
                applyTacticalSkills(hero, List.of(smite, brand, shield, ult));
                return;
            }
        }
        List<Skill> chosenRegular = new ArrayList<>();
        List<Skill> chosenUltimate = new ArrayList<>();
        for (Skill skill : pool) {
            if (skill.getSkillMods() != null && skill.getSkillMods().isOncePerBattle()) {
                if (chosenUltimate.size() < GameConstants.ULTIMATE_SKILL_PICKS) {
                    chosenUltimate.add(skill);
                }
            } else {
                if (chosenRegular.size() < GameConstants.REGULAR_SKILL_PICKS) {
                    chosenRegular.add(skill);
                }
            }
        }
        List<Skill> chosen = new ArrayList<>(GameConstants.TACTICAL_SKILL_PICKS);
        chosen.addAll(chosenRegular);
        chosen.addAll(chosenUltimate);
        applyTacticalSkills(hero, chosen);
    }

    /** Tìm kỹ năng theo tên trong danh sách bể kỹ năng (không phân biệt hoa thường). */
    private static Skill findSkillByName(List<Skill> pool, String name) {
        if (pool == null || name == null) {
            return null;
        }
        for (Skill s : pool) {
            if (s.getName().equalsIgnoreCase(name)) {
                return s;
            }
        }
        return null;
    }

    /**
     * Trang bị tự động bộ 4 kỹ năng chiến đấu cho quái vật (thường hoặc Boss).
     *
     * @param monster quái vật nhận bộ kỹ năng
     */
    public static void assignMonsterSkills(Character monster) {
        if (monster == null) {
            throw new IllegalArgumentException("Monster cannot be null.");
        }
        Skill defaultBasic = monster.createDefaultBasicAttack();
        List<Skill> chosenLoadout = new ArrayList<>();
        if (defaultBasic != null) {
            chosenLoadout.add(defaultBasic);
        }

        List<Skill> availableSkills = monster.createSkillPool();
        if (monster.isBoss()) {
            int signatureSkillCount = Math.min(
                    GameConstants.BOSS_SIGNATURE_SKILLS,
                    availableSkills.size());
            for (int skillIndex = 0; skillIndex < signatureSkillCount; skillIndex++) {
                chosenLoadout.add(availableSkills.get(skillIndex));
            }
            Skill bossUltimate = monster.createBossUltimate();
            if (bossUltimate != null) {
                chosenLoadout.add(bossUltimate);
            }
        } else {
            int regularSkillCount = Math.min(
                    GameConstants.MONSTER_BATTLE_SKILLS - 1,
                    availableSkills.size());
            for (int skillIndex = 0; skillIndex < regularSkillCount; skillIndex++) {
                chosenLoadout.add(availableSkills.get(skillIndex));
            }
        }
        monster.replaceEquippedSkills(chosenLoadout);
    }

    /** Kiểm tra xem một kỹ năng có nằm trong bể kỹ năng cho phép hay không (theo tên). */
    private static boolean isSkillInPool(List<Skill> pool, Skill target) {
        if (pool == null || target == null) {
            return false;
        }
        for (Skill candidate : pool) {
            if (candidate.getName().equalsIgnoreCase(target.getName())) {
                return true;
            }
        }
        return false;
    }
}
