package source.presentation.gui.ui;

import source.domain.entity.effect.EffectType;
import source.domain.entity.elemental.Elemental;
import source.presentation.gui.asset.AssetProvider;
import source.presentation.gui.asset.AssetRegistry;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JProgressBar;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.image.BufferedImage;
import java.util.Locale;

public final class Theme {

    private Theme() {}

    public static final Color BG_DARKEST = new Color(14, 15, 20);

    public static final Color BG_PANEL = new Color(28, 30, 42);

    public static final Color BG_CARD_NORMAL = new Color(34, 38, 52);

    public static final Color BG_CARD_SELECTED = new Color(46, 52, 74);

    public static final Color BG_CONSOLE = new Color(12, 14, 18);

    public static final Color BG_HERO_CARD = new Color(26, 32, 48);

    public static final Color BG_MONSTER_CARD = new Color(44, 28, 32);

    public static final Color BORDER_NORMAL = new Color(54, 58, 78);

    private static final Color BORDER_LIGHT = new Color(72, 78, 105);

    public static final Color BORDER_GOLD = new Color(212, 175, 55);

    public static final Color BORDER_HERO = new Color(68, 114, 176);

    public static final Color BORDER_MONSTER = new Color(176, 58, 58);

    public static final Color GOLD = new Color(230, 200, 110);

    public static final Color GOLD_BRIGHT = new Color(255, 225, 130);

    public static final Color RUBY = new Color(228, 76, 76);

    public static final Color RUBY_BRIGHT = new Color(255, 115, 115);

    public static final Color SAPPHIRE = new Color(74, 144, 226);

    public static final Color EMERALD = new Color(66, 184, 96);

    public static final Color EMERALD_BRIGHT = new Color(110, 255, 148);

    public static final Color AMBER = new Color(240, 170, 50);

    public static final Color PURPLE = new Color(160, 115, 225);

    public static final Color HP_BAR = new Color(52, 180, 80);

    public static final Color HP_BAR_BG = new Color(34, 46, 36);

    public static final Color STA_BAR = new Color(54, 134, 224);

    public static final Color STA_BAR_BG = new Color(26, 38, 58);

    public static final Color HP_BAR_MONSTER = RUBY;

    public static final Color HP_BAR_MONSTER_BG = new Color(55, 30, 34);

    public static final Color STA_BAR_MONSTER = AMBER;

    public static final Color STA_BAR_MONSTER_BG = new Color(55, 42, 30);

    private static final Color ELEM_FIRE = new Color(235, 87, 54);

    private static final Color ELEM_WIND = new Color(46, 204, 113);

    private static final Color ELEM_HOLY = new Color(241, 196, 15);

    private static final Color ELEM_DARK = new Color(155, 89, 182);

    public static final Color ELEM_NORMAL = new Color(178, 190, 205);

    public static final Color SHIELD_BAR = new Color(90, 165, 250);

    public static final Color FACTION_UNDEAD = new Color(100, 170, 160);

    public static final Color FACTION_ORC = new Color(210, 120, 60);

    public static final Color FACTION_INFERNAL = new Color(230, 70, 60);

    public static final Color FACTION_CITADEL = new Color(160, 100, 220);

    public static final Color BG_SKILL_ENABLED = new Color(42, 54, 78);

    public static final Color BG_SKILL_DISABLED = new Color(24, 26, 36);

    public static final Color TEXT_TITLE = new Color(242, 242, 252);

    public static final Color TEXT_PRIMARY = new Color(225, 228, 240);

    public static final Color TEXT_SECONDARY = new Color(165, 170, 195);

    public static final Color TEXT_MUTED = new Color(158, 163, 190);

    public static final Color TEXT_MONSTER_HP = new Color(255, 170, 170);

    public static final Font FONT_TITLE_LARGE = new Font("SansSerif", Font.BOLD, 32);

    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 24);

    public static final Font FONT_HEADER = new Font("SansSerif", Font.BOLD, 17);

    public static final Font FONT_SUBTITLE = new Font("SansSerif", Font.PLAIN, 15);

    public static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 13);

    public static final Font FONT_BODY_BOLD = new Font("SansSerif", Font.BOLD, 13);

    public static final Font FONT_CAPTION = new Font("SansSerif", Font.PLAIN, 12);

    public static final Font FONT_CAPTION_BOLD = new Font("SansSerif", Font.BOLD, 12);

    public static final Font FONT_MONO = new Font("Monospaced", Font.PLAIN, 13);

    public static final Font FONT_BUTTON = new Font("SansSerif", Font.BOLD, 14);

    public static final Font FONT_BUTTON_LARGE = new Font("SansSerif", Font.BOLD, 15);

    public static Border createPanelBorder() {
        Border skinned = PixelBorders.createPanelBorder();
        if (skinned != null) {
            return skinned;
        }
        return BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_NORMAL, 1, false),
                new EmptyBorder(12, 14, 12, 14));
    }

    public static Border createCardBorder(boolean selected) {
        Border skinned = PixelBorders.createCardBorder(selected);
        if (skinned != null) {
            return skinned;
        }
        return BorderFactory.createCompoundBorder(
                new LineBorder(selected ? BORDER_GOLD : BORDER_NORMAL, selected ? 2 : 1, false),
                new EmptyBorder(16, 14, 16, 14));
    }

    private static Border createCombatantCardBorder(boolean isHero) {
        Border skinned = PixelBorders.createCombatantCardBorder(isHero);
        if (skinned != null) {
            return skinned;
        }
        Color border = isHero ? BORDER_HERO : BORDER_MONSTER;
        return BorderFactory.createCompoundBorder(
                new LineBorder(border, 2, false),
                new EmptyBorder(12, 14, 12, 14));
    }

    public static Border createSkillSlotBorder(int slotIndex, boolean selected) {
        String assetId;
        if (slotIndex == 0) {
            assetId = "slot_basic";
        } else if (slotIndex == 4) {
            assetId = "slot_ultimate";
        } else {
            assetId = "slot_regular";
        }

        NineSlicePainter painter = getUiNineSlice(assetId);
        if (painter == null || painter.getImage() == null) {
            painter = getUiNineSlice("slot_skill_frame");
        }
        if (painter != null && painter.getImage() != null) {
            Border nineSlice = PixelBorders.createNineSliceBorder(painter, new java.awt.Insets(8, 10, 8, 10));
            if (selected) {
                return BorderFactory.createCompoundBorder(new LineBorder(BORDER_GOLD, 2, false), nineSlice);
            }
            return nineSlice;
        }

        Color fallbackColor = selected ? BORDER_GOLD : (slotIndex == 4 ? PURPLE : BORDER_NORMAL);
        return BorderFactory.createCompoundBorder(
                new LineBorder(fallbackColor, selected ? 2 : 1, false),
                new EmptyBorder(8, 10, 8, 10));
    }

    public static Border createInputFieldBorder() {
        NineSlicePainter painter = getUiNineSlice("input_text_field");
        if (painter != null && painter.getImage() != null) {
            return PixelBorders.createNineSliceBorder(painter, new java.awt.Insets(8, 12, 8, 12));
        }
        return BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_LIGHT, 1, false),
                new EmptyBorder(8, 12, 8, 12));
    }

    private static void applyPixelButtonStyle(JButton btn, String assetId, Color bg, Color fg) {
        if (btn == null) {
            return;
        }
        btn.setFont(FONT_BUTTON);
        btn.setForeground(fg);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        PixelButtonUI ui = new PixelButtonUI(assetId);
        ui.setFallbackColors(bg, fg);
        btn.setUI(ui);
        btn.setBorder(new EmptyBorder(8, 18, 8, 18));
    }

    public static void stylePrimaryButton(JButton btn) {
        applyPixelButtonStyle(btn, "btn_primary", new Color(56, 116, 204), Color.WHITE);
    }

    public static void styleSuccessButton(JButton btn) {
        applyPixelButtonStyle(btn, "btn_success", new Color(50, 135, 75), Color.WHITE);
    }

    public static void styleSecondaryButton(JButton btn) {
        applyPixelButtonStyle(btn, "btn_secondary_large", new Color(60, 64, 84), TEXT_PRIMARY);
    }

    public static void styleDangerButton(JButton btn) {
        applyPixelButtonStyle(btn, "btn_danger", new Color(165, 52, 52), Color.WHITE);
    }

    public static NineSlicePainter getUiNineSlice(String assetId) {
        if (assetId == null || assetId.trim().isEmpty()) {
            return null;
        }
        AssetProvider.UiAsset asset = AssetRegistry.getUiAsset(assetId);
        BufferedImage img = AssetRegistry.getUiImage(assetId);
        if (img == null) {
            return null;
        }
        int top = 4;
        int left = 4;
        int bottom = 4;
        int right = 4;
        if (asset != null && asset.hasSliceInsets()) {
            top = asset.computeImageSliceTop(img.getWidth());
            left = asset.computeImageSliceLeft(img.getWidth());
            bottom = asset.computeImageSliceBottom(img.getHeight());
            right = asset.computeImageSliceRight(img.getWidth());
        }
        return new NineSlicePainter(img, top, left, bottom, right);
    }

    public static void styleHpBar(JProgressBar bar) {
        if (bar == null) {
            return;
        }
        bar.setUI(new PixelBarUI("bar_hp_frame", "bar_hp_fill", HP_BAR, HP_BAR_BG));
        bar.setBackground(HP_BAR_BG);
        bar.setForeground(HP_BAR);
        bar.setBorderPainted(false);
    }

    public static void styleMonsterHpBar(JProgressBar bar) {
        if (bar == null) {
            return;
        }
        bar.setUI(new PixelBarUI("bar_hp_frame", null, HP_BAR_MONSTER, HP_BAR_MONSTER_BG));
        bar.setBackground(HP_BAR_MONSTER_BG);
        bar.setForeground(HP_BAR_MONSTER);
        bar.setBorderPainted(false);
    }

    public static void styleStaminaBar(JProgressBar bar) {
        if (bar == null) {
            return;
        }
        bar.setUI(new PixelBarUI("bar_stamina_frame", "bar_stamina_fill", STA_BAR, STA_BAR_BG));
        bar.setBackground(STA_BAR_BG);
        bar.setForeground(STA_BAR);
        bar.setBorderPainted(false);
    }

    public static Color getEffectColor(EffectType effectType) {
        if (effectType == null) {
            return TEXT_SECONDARY;
        }
        return switch (effectType) {
            case ATK_BUFF, REGEN -> EMERALD;
            case DEF_BUFF, DAMAGE_REDUCTION -> SAPPHIRE;
            case SHIELD -> SHIELD_BAR;
            case SPD_BUFF, DODGE_BUFF -> ELEM_WIND;
            case ACCURACY_BUFF, CRIT_BUFF, UNDYING -> ELEM_HOLY;
            case RESISTANCE_BUFF -> GOLD;
            case POISON -> new Color(130, 210, 70);
            case BURN -> ELEM_FIRE;
            case BLEED, WEAKEN, DEF_DOWN, VULNERABLE, INSTANT_DEATH -> RUBY;
            case PARALYZE, BLIND, DODGE_DOWN, CRIT_DOWN -> AMBER;
            case FROST -> new Color(110, 210, 250);
            case RESISTANCE_DOWN -> ELEM_DARK;
        };
    }

    public static Border createFactionCardBorder(Color factionColor, boolean selected) {
        Color border = selected ? BORDER_GOLD : (factionColor != null ? factionColor : BORDER_NORMAL);
        NineSlicePainter painter = getUiNineSlice("card_combatant_frame");
        if (painter == null || painter.getImage() == null) {
            painter = getUiNineSlice("panel_main");
        }
        if (painter != null && painter.getImage() != null) {
            Border nineSlice = PixelBorders.createNineSliceBorder(
                    painter, new java.awt.Insets(12, 10, 12, 10));
            return BorderFactory.createCompoundBorder(
                    new LineBorder(border, selected ? 2 : 1, false), nineSlice);
        }
        return BorderFactory.createCompoundBorder(
                new LineBorder(border, selected ? 2 : 1, false),
                new EmptyBorder(12, 10, 12, 10));
    }

    public static ImageIcon getElementBadgeIcon(Elemental element, int size) {
        if (size <= 0) {
            return null;
        }
        Elemental resolved = (element != null) ? element : Elemental.NORMAL;
        String elemName = resolved.name().toLowerCase(Locale.ROOT);
        String path = "resources/assets/ui/icons/elements/elem_" + elemName + ".png";
        java.io.File f = new java.io.File(path);
        if (!f.exists()) {
            path = "resources/assets/ui/icons/elements/icon_element_" + elemName + ".png";
            f = new java.io.File(path);
        }
        if (!f.exists()) {
            path = "resources/assets/ui/badges/badge_elem_" + elemName + ".png";
            f = new java.io.File(path);
        }
        if (!f.exists()) {
            path = "resources/assets/ui/icons/elements/elem_normal.png";
        }
        return AssetRegistry.getScaledIcon(path, size, size);
    }

    public static ImageIcon getEffectIcon(EffectType effectType, int size) {
        if (effectType == null || size <= 0) {
            return null;
        }
        String typeKey = switch (effectType) {
            case DODGE_BUFF -> "evasion";
            case DODGE_DOWN -> "evasion_down";
            case ACCURACY_BUFF -> "acc_buff";
            case RESISTANCE_BUFF -> "res_buff";
            case RESISTANCE_DOWN -> "res_down";
            default -> effectType.name().toLowerCase(Locale.ROOT);
        };
        String path = "resources/assets/ui/icons/effects/eff_" + typeKey + ".png";
        java.io.File f = new java.io.File(path);
        if (!f.exists()) {
            path = "resources/assets/ui/icons/effects/icon_effect_" + typeKey + ".png";
        }
        return AssetRegistry.getScaledIcon(path, size, size);
    }
}
