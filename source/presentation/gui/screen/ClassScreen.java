package source.presentation.gui.screen;

import source.application.flow.GameFlow;
import source.presentation.gui.asset.AssetRegistry;
import source.presentation.gui.ui.HtmlLabels;
import source.presentation.gui.ui.Theme;
import source.domain.entity.character.Character;
import source.application.setup.HeroFactory;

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
import java.util.List;

/**
 * Màn hình cho phép người chơi chọn 1 trong 4 lớp nhân vật anh hùng.
 * Hỗ trợ nhấp chuột trực tiếp vào bất kỳ phần nào trên thẻ lớp hoặc nhấp đúp để xác nhận nhanh.
 * Người phụ trách: Thành viên 5 (Hệ thống Hoạt ảnh Animation & Màn hình Game)
 */
@SuppressWarnings("this-escape")
class ClassScreen extends Screen {
    private static final long serialVersionUID = 1L;

    /** Bộ quản lý điều hướng màn hình. */
    private transient ScreenManager screenManager;
    /** Luồng điều phối trò chơi trung tâm. */
    private transient GameFlow gameFlow;
    /** Nhãn tiêu đề màn hình. */
    private JLabel headerLabel;
    /** Khung chứa 4 thẻ lớp nhân vật. */
    private JPanel cardsPanel;
    /** Nút xác nhận lớp nhân vật đã chọn. */
    private JButton confirmButton;

    /** Lớp nhân vật đang được chọn hiện tại. */
    private HeroFactory.HeroClass selectedClass = HeroFactory.HeroClass.WARRIOR;
    /** Mảng các khung thẻ ứng với 4 lớp nhân vật. */
    private final JPanel[] classCards = new JPanel[4];
    /** Mảng các nút chọn trên 4 thẻ lớp nhân vật. */
    private final JButton[] selectButtons = new JButton[4];

    /**
     * Khởi tạo màn hình chọn lớp nhân vật.
     *
     * @param screenManager bộ quản lý màn hình
     * @param gameFlow luồng trò chơi
     */
    ClassScreen(ScreenManager screenManager, GameFlow gameFlow) {
        this.screenManager = screenManager;
        this.gameFlow = gameFlow;

        setBackground(Theme.BG_DARKEST);
        setLayout(new BorderLayout(0, 20));
        setBorder(new EmptyBorder(36, 36, 36, 36));

        headerLabel = new JLabel("Choose Your Hero Class", JLabel.CENTER);
        headerLabel.setFont(Theme.FONT_HEADER);
        headerLabel.setForeground(new Color(235, 210, 145));
        add(headerLabel, BorderLayout.NORTH);

        cardsPanel = new JPanel(new GridLayout(1, 4, 16, 0));
        cardsPanel.setOpaque(false);
        add(cardsPanel, BorderLayout.CENTER);

        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        footerPanel.setOpaque(false);

        JButton backButton = new JButton("Back");
        backButton.setPreferredSize(new Dimension(130, 40));
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            gameFlow.returnToNameEntry();
            screenManager.showNameEntry();
        });

        confirmButton = new JButton("Confirm Class");
        confirmButton.setPreferredSize(new Dimension(160, 40));
        confirmButton.setFocusPainted(false);
        confirmButton.addActionListener(e -> confirmClass());

        footerPanel.add(backButton);
        footerPanel.add(confirmButton);
        add(footerPanel, BorderLayout.SOUTH);
    }

    /** Đặt lớp nhân vật được chọn và cập nhật hiệu ứng nổi bật trên thẻ. */
    private void selectClass(HeroFactory.HeroClass hc) {
        this.selectedClass = hc;
        updateCardSelection();
    }

    /** Xác nhận lớp nhân vật đã chọn và chuyển sang màn hình chọn hầm ngục. */
    private void confirmClass() {
        if (!confirmButton.isEnabled()) {
            return;
        }
        confirmButton.setEnabled(false);
        this.gameFlow.selectHeroClass(selectedClass);
        this.screenManager.showDungeonSelect();
    }

    @Override
    void onEnter() {
        confirmButton.setEnabled(true);
        headerLabel.setText("Choose Class for " + gameFlow.getHeroName());
        cardsPanel.removeAll();

        List<Character> choices = gameFlow.getHeroChoices();
        HeroFactory.HeroClass[] classes = HeroFactory.HeroClass.values();
        int count = Math.min(Math.min(choices.size(), classes.length), classCards.length);

        for (int i = 0; i < count; i++) {
            JPanel card = createClassCard(i, classes[i], choices.get(i));
            classCards[i] = card;
            cardsPanel.add(card);
        }

        updateCardSelection();
        cardsPanel.revalidate();
        cardsPanel.repaint();
    }

    /** Ánh xạ lớp nhân vật sang ID ảnh UI tương ứng trong manifest. */
    private static String getClassAssetId(HeroFactory.HeroClass hc) {
        return switch (hc) {
            case WARRIOR -> "card_class_warrior";
            case MAGE -> "card_class_mage";
            case PALADIN -> "card_class_paladin";
            case ARCHER -> "card_class_archer";
        };
    }

    /** Tạo thẻ hiển thị thông tin, ảnh minh họa và bảng chỉ số của một lớp nhân vật. */
    private JPanel createClassCard(int index, HeroFactory.HeroClass hc, Character hero) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Theme.BG_CARD_NORMAL);
        card.setBorder(Theme.createCardBorder(false));

        JLabel nameLbl = new JLabel(hc.getDisplayName());
        nameLbl.setFont(Theme.FONT_HEADER);
        nameLbl.setForeground(Color.WHITE);
        nameLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Ảnh minh họa lớp nhân vật theo ID manifest
        JLabel spriteLbl = new JLabel();
        spriteLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        String assetId = getClassAssetId(hc);
        BufferedImage img = AssetRegistry.hasUiAsset(assetId) ? AssetRegistry.getUiImage(assetId) : null;
        if (img != null) {
            Image scaled = img.getScaledInstance(96, 96, Image.SCALE_SMOOTH);
            spriteLbl.setIcon(new ImageIcon(scaled));
        }

        // Bảng chỉ số cơ bản của nhân vật
        String statsHtml = "<html><div style='text-align:center;'>"
                + "Level: " + hero.getLevel() + "<br>"
                + "Element: " + hero.getElemental()
                + "</div></html>";
        JLabel statsLbl = new JLabel(statsHtml);
        statsLbl.setForeground(Color.LIGHT_GRAY);
        statsLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton selectBtn = new JButton("Select");
        selectBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        selectBtn.setMaximumSize(new Dimension(140, 34));
        selectBtn.setFocusPainted(false);
        selectBtn.addActionListener(e -> selectClass(hc));
        selectButtons[index] = selectBtn;

        card.add(Box.createVerticalStrut(12));
        card.add(nameLbl);
        card.add(Box.createVerticalStrut(12));
        card.add(spriteLbl);
        card.add(Box.createVerticalStrut(12));
        card.add(statsLbl);
        card.add(Box.createVerticalGlue());
        card.add(selectBtn);
        card.add(Box.createVerticalStrut(12));

        MouseAdapter clickHandler = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                selectClass(hc);
                if (e.getClickCount() >= 2) {
                    confirmClass();
                }
            }
        };
        attachCardClickListener(card, clickHandler);

        return card;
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

    /** Cập nhật màu nền, khung viền và chữ nút bấm theo lớp nhân vật đang được chọn. */
    private void updateCardSelection() {
        HeroFactory.HeroClass[] classes = HeroFactory.HeroClass.values();
        int count = Math.min(classes.length, classCards.length);
        for (int i = 0; i < count; i++) {
            boolean isSelected = (classes[i] == selectedClass);
            if (classCards[i] != null) {
                classCards[i].setBackground(isSelected ? Theme.BG_CARD_SELECTED : Theme.BG_CARD_NORMAL);
                classCards[i].setBorder(Theme.createCardBorder(isSelected));
                classCards[i].repaint();
            }
            if (selectButtons[i] != null) {
                selectButtons[i].setText(isSelected ? "Selected" : "Select");
            }
        }
    }
}