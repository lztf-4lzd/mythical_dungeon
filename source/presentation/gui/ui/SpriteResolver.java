package source.presentation.gui.ui;

import source.application.view.CombatantView;
import source.domain.entity.monster.MonsterId;

import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

final class SpriteResolver {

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

    private SpriteResolver() {}

    private static String sanitize(String input) {
        if (input == null || input.trim().isEmpty()){
            return "";
        }
        String clean = input.toLowerCase(Locale.ROOT).replaceAll("\\[.*?\\]", "").trim();
        return clean.replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");
    }

    static String resolveHeroSpritePath(CombatantView hero) {
        if (hero == null)
            return "assets/heroes/warrior_idle.png";
        String cls = hero.getClassName();
        if (cls == null || cls.trim().isEmpty())
            cls = "warrior";
        return "assets/heroes/" + cls.trim().toLowerCase(Locale.ROOT) + "_idle.png";
    }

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

    static String resolveMonsterSpritePath(CombatantView monster) {
        return "assets/monsters/" + resolveMonsterIdentifier(monster) + ".png";
    }

    static String resolveMonsterIdleSheetPath(CombatantView monster) {
        return "assets/monsters/" + resolveMonsterIdentifier(monster) + "_idle_sheet.png";
    }

    static String resolveMonsterAttackSheetPath(CombatantView monster) {
        return "assets/monsters/" + resolveMonsterIdentifier(monster) + "_attack_sheet.png";
    }

    static String resolveMonsterHurtSheetPath(CombatantView monster) {
        return "assets/monsters/" + resolveMonsterIdentifier(monster) + "_hurt_sheet.png";
    }

    static String resolveMonsterDeathSheetPath(CombatantView monster) {
        return "assets/monsters/" + resolveMonsterIdentifier(monster) + "_death_sheet.png";
    }
}
