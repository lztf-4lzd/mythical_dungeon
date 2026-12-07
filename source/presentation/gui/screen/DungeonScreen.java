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

/**
 * Màn hình cho phép người chơi chọn một trong 4 hầm ngục phe phái để bắt đầu chuyến thám hiểm.
 * Hỗ trợ nhấp chuột trực tiếp trên thẻ hầm ngục hoặc nhấp đúp để tiến vào nhanh.
 * Người phụ trách: Thành viên 5 (Hệ thống Hoạt ảnh Animation & Màn hình Game)
 */
@SuppressWarnings("this-escape")
class DungeonScreen extends Screen {
    private static final long serialVersionUID = 1L;

    /** Bộ quản lý điều hướng màn hình. */
    private transient ScreenManager screenManager;
    /** Luồng điều phối trò chơi trung tâm. */
    private transient GameFlow gameFlow;
    /** Nhãn tóm tắt thông tin nhân vật anh hùng ở đầu màn hình. */
    private JLabel heroSummaryLabel;
    /** Nút xác nhận bước vào hầm ngục đã chọn. */
    private JButton enterButton;
    /** Loại hầm ngục đang được chọn hiện tại. */
    private FloorCatalog.DungeonType selectedType = FloorCatalog.DungeonType.UNDEAD_CRYPT;
    /** Mảng 4 thẻ hiển thị hầm ngục phe phái. */
    private final JPanel[] dungeonCards = new JPanel[4];
    /** Mảng 4 nút chọn trên các thẻ hầm ngục. */
    private final JButton[] selectButtons = new JButton[4];
    /** Màu chủ đề đặc trưng cho từng hầm ngục phe phái. */
    private final Color[] factionColors = {
            Theme.FACTION_UNDEAD,
            Theme.FACTION_ORC,
            Theme.FACTION_INFERNAL,
            Theme.FACTION_CITADEL
    };

    /**
     * Khởi tạo màn hình chọn hầm ngục phe phái.
     *
     * @param screenManager bộ quản lý màn hình
     * @param gameFlow luồng trò chơi
     */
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
        String[] titles = {"Undead Crypt", "Orc Stronghold", "Infernal Depth", "Dark Citadel"};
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

    /** Đặt hầm ngục đang chọn và cập nhật hiệu ứng nổi bật trên thẻ. */
    private void selectDungeon(FloorCatalog.DungeonType type) {
        this.selectedType = type;
        updateCardHighlights();
    }
private String getDungeonAssetId(FloorCatalog.DungeonType type) {
    return switch (type) {
        case UNDEAD_CRYPT -> "card_dungeon_undead";
        case ORC_STRONGHOLD -> "card_dungeon_orc";
        case INFERNAL_ABYSS -> "card_dungeon_infernal";
        case DARK_CITADEL -> "card_dungeon_citadel";
    };
}
    /** Bắt đầu chuyến thám hiểm hầm ngục đã chọn và chuyển tới màn hình chọn kỹ năng. */
    private void enterExpedition() {
        if (!enterButton.isEnabled()) {
            return;
        }
        enterButton.setEnabled(false);
        DungeonFlow dungeonFlow = this.gameFlow.enterDungeon(selectedType);
        this.screenManager.showSkillSelect(dungeonFlow, false);
    }

    /** Tạo thẻ hiển thị thông tin, danh sách quái, trùm cuối và phần thưởng EXP của một hầm ngục. */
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
BufferedImage img = AssetRegistry.getUiImage(assetId);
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
        private String getDungeonAssetId(FloorCatalog.DungeonType type) {
    return switch (type) {
        case UNDEAD_CRYPT -> "bg_dungeon_undead";
        case ORC_STRONGHOLD -> "bg_dungeon_orc";
        case INFERNAL_DEPTHS -> "bg_dungeon_infernal";
        case DARK_CITADEL -> "bg_dungeon_citadel";
    };
}

    /** Đính kèm bộ lắng nghe nhấp chuột đệ quy cho toàn bộ thành phần con trên thẻ (trừ nút bấm). */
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

    /** Cập nhật viền sáng và trạng thái nút bấm theo thẻ hầm ngục đang được chọn. */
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
