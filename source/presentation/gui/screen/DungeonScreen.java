package source.presentation.gui.screen;

import source.application.dungeon.FloorCatalog;
import source.application.flow.DungeonFlow;
import source.application.flow.GameFlow;
import source.application.view.CombatantView;
import source.presentation.gui.asset.AssetRegistry;
import source.presentation.gui.ui.HtmlLabels;
import source.presentation.gui.ui.Theme;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

@SuppressWarnings("this-escape")
class DungeonScreen extends Screen {
    private static final long serialVersionUID = 1L;

    private transient ScreenManager screenManager;

    private transient GameFlow gameFlow;

    private JLabel heroSummaryLabel;

    private JButton enterButton;

    private FloorCatalog.DungeonType selectedType = FloorCatalog.DungeonType.UNDEAD_CRYPT;

    private final JPanel[] dungeonCards = new JPanel[4];

    private final JButton[] selectButtons = new JButton[4];

    private final Color[] factionColors = {
            Theme.FACTION_UNDEAD,
            Theme.FACTION_ORC,
            Theme.FACTION_INFERNAL,
            Theme.FACTION_CITADEL
    };

    DungeonScreen(ScreenManager screenManager, GameFlow gameFlow) {
        this.screenManager = screenManager;
        this.gameFlow = gameFlow;

        setBackground(Theme.BG_DARKEST);
        setLayout(new BorderLayout(0, 24));
        setBorder(new EmptyBorder(36, 36, 36, 36));

        JPanel topPanel = new JPanel(new GridLayout(0, 1, 0, 8));
        topPanel.setOpaque(false);

        JLabel headerLabel = new JLabel("Choose Your Expedition", JLabel.CENTER);
        headerLabel.setFont(Theme.FONT_HEADER);
        headerLabel.setForeground(new Color(235, 210, 145));

        heroSummaryLabel = new JLabel(" ", JLabel.CENTER);
        heroSummaryLabel.setForeground(Color.LIGHT_GRAY);

        topPanel.add(headerLabel);
        topPanel.add(heroSummaryLabel);
        add(topPanel, BorderLayout.NORTH);

        JPanel cardsPanel = new JPanel(new GridLayout(1, 4, 16, 0));
        cardsPanel.setOpaque(false);

        FloorCatalog.DungeonType[] types = FloorCatalog.DungeonType.values();
        String[] titles = {"Undead Crypt", "Orc Stronghold", "Infernal Abyss", "Dark Citadel"};
        String[] bosses = {"Lich King", "Orc Warlord", "Demon Lord", "Citadel Warden"};
        String[] monsters = {
                "Skeleton, Ghoul, Wraith",
                "Goblin, Orc Brute, Shaman",
                "Imp, Hellhound, Pyro Fiend",
                "Dark Knight, Gargoyle, Cultist"
        };
        String[] expInfos = {"EXP: 100 - 150", "EXP: 150 - 220", "EXP: 220 - 300", "EXP: 300 - 400"};

        int count = Math.min(types.length, dungeonCards.length);
        for (int i = 0; i < count; i++) {
            JPanel card = createDungeonCard(
                    i,
                    types[i],
                    titles[i],
                    bosses[i],
                    monsters[i],
                    expInfos[i]);
            dungeonCards[i] = card;
            cardsPanel.add(card);
        }
        add(cardsPanel, BorderLayout.CENTER);

        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        footerPanel.setOpaque(false);

        JButton backButton = new JButton("Back");
        backButton.setPreferredSize(new Dimension(130, 40));
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            gameFlow.returnToClassSelection();
            screenManager.showClassSelection();
        });

        enterButton = new JButton("Enter Dungeon");
        enterButton.setPreferredSize(new Dimension(170, 40));
        enterButton.setFocusPainted(false);
        enterButton.addActionListener(e -> enterExpedition());

        footerPanel.add(backButton);
        footerPanel.add(enterButton);
        add(footerPanel, BorderLayout.SOUTH);

        updateCardHighlights();
    }

    private void selectDungeon(FloorCatalog.DungeonType type) {
        this.selectedType = type;
        updateCardHighlights();
    }

    private void enterExpedition() {
        if (!enterButton.isEnabled()) {
            return;
        }
        enterButton.setEnabled(false);
        DungeonFlow dungeonFlow = this.gameFlow.enterDungeon(selectedType);
        this.screenManager.showSkillSelect(dungeonFlow, false);
    }

    private static String getDungeonAssetId(FloorCatalog.DungeonType type) {
        return switch (type) {
            case UNDEAD_CRYPT -> "card_dungeon_undead";
            case ORC_STRONGHOLD -> "card_dungeon_orc";
            case INFERNAL_ABYSS -> "card_dungeon_infernal";
            case DARK_CITADEL -> "card_dungeon_citadel";
        };
    }

    private JPanel createDungeonCard(
            int index,
            FloorCatalog.DungeonType type,
            String title,
            String bossName,
            String monsterList,
            String expInfo) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Theme.BG_CARD_NORMAL);
        card.setBorder(Theme.createFactionCardBorder(factionColors[index], false));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(Theme.FONT_HEADER);
        titleLbl.setForeground(factionColors[index]);
        titleLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel iconLbl = new JLabel();
        iconLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        String assetId = getDungeonAssetId(type);
        BufferedImage img = AssetRegistry.hasUiAsset(assetId) ? AssetRegistry.getUiImage(assetId) : null;
        if (img != null) {
            Image scaled = img.getScaledInstance(96, 96, Image.SCALE_SMOOTH);
            iconLbl.setIcon(new ImageIcon(scaled));
        }

        String infoHtml = "<html><div style='text-align:center; padding: 0 8px;'>"
                + "<b>Boss:</b> " + bossName + "<br><br>"
                + "<b>Enemies:</b><br>" + monsterList + "<br><br>"
                + "<b>" + expInfo + "</b>"
                + "</div></html>";
        JLabel infoLbl = new JLabel(infoHtml);
        infoLbl.setForeground(Color.LIGHT_GRAY);
        infoLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton selectBtn = new JButton("Select");
        selectBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        selectBtn.setMaximumSize(new Dimension(140, 34));
        selectBtn.setFocusPainted(false);
        selectBtn.addActionListener(e -> selectDungeon(type));
        selectButtons[index] = selectBtn;

        card.add(Box.createVerticalStrut(12));
        card.add(titleLbl);
        card.add(Box.createVerticalStrut(12));
        card.add(iconLbl);
        card.add(Box.createVerticalStrut(12));
        card.add(infoLbl);
        card.add(Box.createVerticalGlue());
        card.add(selectBtn);
        card.add(Box.createVerticalStrut(12));

        MouseAdapter clickHandler = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                selectDungeon(type);
                if (e.getClickCount() >= 2) {
                    enterExpedition();
                }
            }
        };
        attachCardClickListener(card, clickHandler);

        return card;
    }

    private void attachCardClickListener(Component comp, MouseAdapter handler) {
        if (comp instanceof JButton) {
            return;
        }
        comp.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        comp.addMouseListener(handler);
        if (comp instanceof Container cont) {
            for (Component child : cont.getComponents()) {
                attachCardClickListener(child, handler);
            }
        }
    }

    private void updateCardHighlights() {
        FloorCatalog.DungeonType[] types = FloorCatalog.DungeonType.values();
        for (int i = 0; i < types.length; i++) {
            boolean isSelected = (types[i] == selectedType);
            if (i < dungeonCards.length && dungeonCards[i] != null) {
                dungeonCards[i].setBackground(isSelected ? Theme.BG_CARD_SELECTED : Theme.BG_CARD_NORMAL);
                dungeonCards[i].setBorder(Theme.createFactionCardBorder(factionColors[i], isSelected));
                dungeonCards[i].repaint();
            }
            if (i < selectButtons.length && selectButtons[i] != null) {
                selectButtons[i].setText(isSelected ? "Selected" : "Select");
            }
        }
    }

    @Override
    void onEnter() {
        enterButton.setEnabled(true);
        CombatantView hero = gameFlow.getHeroView();
        if (hero != null) {
            heroSummaryLabel.setText(hero.getName() + " the " + hero.getClassName()
                    + " | HP: " + hero.getCurrentHp() + "/" + hero.getMaxHp()
                    + " | STA: " + hero.getCurrentSta() + "/" + hero.getMaxSta());
        }
        updateCardHighlights();
    }
}
