package source.presentation.gui.audio;

enum SoundType {
    BUTTON_CLICK("sfx_button_click.wav"),
    MELEE_HIT("sfx_melee_hit.wav"),
    PROJECTILE_HIT("sfx_projectile_hit.wav"),
    CASTING_HIT("sfx_casting_hit.wav"),
    CRITICAL_HIT("sfx_critical_hit.wav"),
    SHIELD_ABSORB("sfx_shield_absorb.wav"),
    MISS("sfx_miss.wav"),
    HEAL("sfx_heal.wav"),
    BUFF("sfx_buff.wav"),
    DEBUFF("sfx_debuff.wav"),
    DEFEAT("sfx_defeat.wav");

    private final String filename;

    SoundType(String filename) {
        this.filename = filename;
    }

    String getResourcePath() {
        return "/assets/audio/sfx/" + filename;
    }
}
