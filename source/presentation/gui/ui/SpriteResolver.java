package source.presentation.gui.ui;

import source.application.view.CombatantView;
import source.domain.entity.monster.MonsterId;

import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Bộ phân giải đường dẫn ảnh tĩnh và sprite sheet cho chiến binh ở các trạng thái
 * đứng yên (idle), tấn công (attack), trúng đòn (hurt) và gục ngã (death).
 * Người phụ trách: Thành viên 4 (UI Pixel & Custom Components)
 */
final class SpriteResolver {

    /** Bảng ánh xạ từ tên chuẩn hóa sang mã định danh chuẩn của 33 quái vật. */
    private static final Map<String, String> CANONICAL_IDS_MAP;

    static {
        Map<String, String> map = new HashMap<>();
        for (MonsterId mid : MonsterId.values()) {
            String canonicalId = mid.getId();
            map.put(canonicalId, canonicalId);
            map.put(mid.name().toLowerCase(Locale.ROOT), canonicalId);
            String sanitizedAsset = sanitize(mid.getAssetName());
            if (!sanitizedAsset.isEmpty()) {
                map.put(sanitizedAsset, canonicalId);
            }
            String sanitizedDisplay = sanitize(mid.getDisplayName());
            if (!sanitizedDisplay.isEmpty()) {
                map.put(sanitizedDisplay, canonicalId);
            }
            String sanitizedBoss = sanitize(mid.getBossDisplayName());
            if (!sanitizedBoss.isEmpty()) {
                map.put(sanitizedBoss, canonicalId);
            }
        }
        CANONICAL_IDS_MAP = Collections.unmodifiableMap(map);
    }

    /** Ngăn khởi tạo lớp tiện ích tĩnh. */
    private SpriteResolver() {}

    /** Chuẩn hóa chuỗi tên về dạng chữ thường nối bằng dấu gạch dưới. */
    private static String sanitize(String input) {
        if (input == null || input.trim().isEmpty()){
            return "";
        }
        String clean = input.toLowerCase(Locale.ROOT).replaceAll("\\[.*?\\]", "").trim();
        return clean.replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");
    }

    /**
     * Phân giải đường dẫn ảnh sprite tĩnh của anh hùng theo tên hệ nghề.
     */
    static String resolveHeroSpritePath(CombatantView hero) {
        if (hero == null)
            return "assets/heroes/warrior_idle.png";
        String cls = hero.getClassName();
        if (cls == null || cls.trim().isEmpty())
            cls = "warrior";
        return "assets/heroes/" + cls.trim().toLowerCase(Locale.ROOT) + "_idle.png";
    }

    /**
     * Phân giải đường dẫn sprite sheet đứng yên (idle) của anh hùng.
     */
    static String resolveHeroIdleSheetPath(CombatantView hero) {
        if (hero == null){
            return "assets/heroes/warrior_idle_sheet.png";
        }
        String cls = hero.getClassName();
        if (cls == null || cls.trim().isEmpty()){
            cls = "warrior";
        }
        return "assets/heroes/" + cls.trim().toLowerCase(Locale.ROOT) + "_idle_sheet.png";
        
    }

    /**
     * Phân giải đường dẫn sprite sheet tấn công (attack) của anh hùng.
     */
    static String resolveHeroAttackSheetPath(CombatantView hero) {
        if (hero == null){
            return "assets/heroes/warrior_attack_sheet.png";
        }
        String cls = hero.getClassName();
        if (cls == null || cls.trim().isEmpty()){
            cls = "warrior";
        }
        
        return "assets/heroes/" + cls.trim().toLowerCase(Locale.ROOT) + "_attack_sheet.png";
    }

    /**
     * Phân giải đường dẫn sprite sheet trúng đòn (hurt) của anh hùng.
     */
    static String resolveHeroHurtSheetPath(CombatantView hero) {
        if (hero == null){
            return "assets/heroes/warrior_hurt_sheet.png";
        }
        String cls = hero.getClassName();
        if (cls == null || cls.trim().isEmpty()){
            cls = "warrior";
        }
        return "assets/heroes/" + cls.trim().toLowerCase(Locale.ROOT) + "_hurt_sheet.png";
    }

    /**
     * Phân giải đường dẫn sprite sheet gục ngã (death) của anh hùng.
     */
    static String resolveHeroDeathSheetPath(CombatantView hero) {
        if (hero == null){
            
            return "assets/heroes/warrior_death_sheet.png";
        }
        String cls = hero.getClassName();
        if (cls == null || cls.trim().isEmpty()){
            cls = "warrior";
        }
        return "assets/heroes/" + cls.trim().toLowerCase(Locale.ROOT) + "_death_sheet.png";
    }

    /**
     * Phân giải mã định danh gốc dùng cho tài nguyên sprite của quái vật theo thứ tự ưu tiên chuẩn.
     *
     * @param monster thông tin hiển thị của quái vật
     * @return chuỗi định danh tệp sprite quái vật
     */
    private static String resolveMonsterIdentifier(CombatantView monster) {
        if (monster == null) {
            return "goblin";
        }
        String typeId = monster.getTypeIdentifier();
        if (typeId == null || typeId.trim().isEmpty()) {
            typeId = monster.getClassName();
        }
        String sanitizedTypeId = sanitize(typeId);
        if (!sanitizedTypeId.isEmpty() && CANONICAL_IDS_MAP.containsKey(sanitizedTypeId)) {
            return CANONICAL_IDS_MAP.get(sanitizedTypeId);
        }

        String sanitizedName = sanitize(monster.getName());
        if (!sanitizedName.isEmpty() && CANONICAL_IDS_MAP.containsKey(sanitizedName)) {
            return CANONICAL_IDS_MAP.get(sanitizedName);
        }

        String sanitizedDisplay = sanitize(monster.getDisplayName());
        if (!sanitizedDisplay.isEmpty() && CANONICAL_IDS_MAP.containsKey(sanitizedDisplay)) {
            return CANONICAL_IDS_MAP.get(sanitizedDisplay);
        }

        if (!sanitizedTypeId.isEmpty()) {
            return sanitizedTypeId;
        }
        if (!sanitizedName.isEmpty()) {
            return sanitizedName;
        }
        return "goblin";
    }

    /**
     * Phân giải đường dẫn ảnh sprite tĩnh của quái vật từ {@link CombatantView}.
     */
    static String resolveMonsterSpritePath(CombatantView monster) {
        return "assets/monsters/" + resolveMonsterIdentifier(monster) + ".png";
    }

    /**
     * Phân giải đường dẫn sprite sheet đứng yên (idle) của quái vật từ {@link CombatantView}.
     */
    static String resolveMonsterIdleSheetPath(CombatantView monster) {
        return "assets/monsters/" + resolveMonsterIdentifier(monster) + "_idle_sheet.png";
    }

    /**
     * Phân giải đường dẫn sprite sheet tấn công (attack) của quái vật từ {@link CombatantView}.
     */
    static String resolveMonsterAttackSheetPath(CombatantView monster) {
        return "assets/monsters/" + resolveMonsterIdentifier(monster) + "_attack_sheet.png";
    }

    /**
     * Phân giải đường dẫn sprite sheet trúng đòn (hurt) của quái vật từ {@link CombatantView}.
     */
    static String resolveMonsterHurtSheetPath(CombatantView monster) {
        return "assets/monsters/" + resolveMonsterIdentifier(monster) + "_hurt_sheet.png";
    }

    /**
     * Phân giải đường dẫn sprite sheet gục ngã (death) của quái vật từ {@link CombatantView}.
     */
    static String resolveMonsterDeathSheetPath(CombatantView monster) {
        return "assets/monsters/" + resolveMonsterIdentifier(monster) + "_death_sheet.png";
    }
}
