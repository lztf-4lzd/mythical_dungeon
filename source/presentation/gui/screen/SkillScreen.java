package source.presentation.gui.screen;

import source.application.flow.BattleFlow;
import source.application.flow.DungeonFlow;
import source.application.flow.GameFlow;
import source.application.flow.ViewMapper;
import source.application.setup.LoadoutService;
import source.application.view.SkillView;
import source.domain.entity.character.Character;
import source.domain.entity.skill.Skill;
import source.domain.util.GameConstants;
import source.presentation.gui.ui.HtmlLabels;
import source.presentation.gui.ui.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Màn hình chọn kỹ năng tương tác hiển thị thanh trang bị 5 ô kỹ năng,
 * bảng danh sách kỹ năng 7 cột ({@link JTable}) và khung tra cứu chi tiết cơ chế kỹ năng.
 * Người phụ trách: Thành viên 5 (Hệ thống Hoạt ảnh Animation & Màn hình Game)
 */
@SuppressWarnings("this-escape")
class SkillScreen extends Screen {
    private static final long serialVersionUID = 1L;

    /** Bộ quản lý điều hướng màn hình. */
    private transient ScreenManager screenManager;
    /** Luồng điều phối trò chơi trung tâm. */
    private transient GameFlow gameFlow;
    /** Luồng hầm ngục hiện hành. */
    private transient DungeonFlow dungeonFlow;
    /** Cờ xác định đang chọn kỹ năng tại điểm nghỉ lửa trại hay đầu chuyến thám hiểm. */
    private boolean isCampfire;

    // Thành phần phần đầu (Header)
    private JLabel titleLabel;
    private JLabel statusCounterLabel;
    private final JLabel[] loadoutSlotLabels = new JLabel[GameConstants.HERO_BATTLE_SKILLS];
    private final JPanel[] loadoutSlotPanels = new JPanel[GameConstants.HERO_BATTLE_SKILLS];

    // Thành phần bảng kỹ năng ở giữa
    private JTable skillTable;
    private SkillTableModel tableModel;
    private final transient List<Skill> availablePool = new ArrayList<>();
    private final transient List<SkillView> poolViews = new ArrayList<>();

    // Thành phần khung chi tiết và chân trang (Inspector & Footer)
    private JLabel inspectorHeaderLabel;
    private JLabel inspectorDetailsLabel;
    private JLabel errorLabel;
    private JButton backToDungeonsButton;
    private JButton keepCurrentButton;
    private JButton equipButton;

    /**
     * Khởi tạo màn hình chọn bộ kỹ năng cho anh hùng.
     *
     * @param screenManager bộ quản lý màn hình
     * @param gameFlow luồng trò chơi
     */
    SkillScreen(ScreenManager screenManager, GameFlow gameFlow) {
        this.screenManager = screenManager;
        this.gameFlow = gameFlow;

        setBackground(Theme.BG_DARKEST);
        setLayout(new BorderLayout(0, 10));
        setBorder(new EmptyBorder(16, 24, 16, 24));

        // =========================================================================
        // 1. Header: Tiêu đề, bộ đếm và thanh 5 ô trang bị kỹ năng
        // =========================================================================
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setOpaque(false);

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);

        titleLabel = new JLabel("Prepare Your Skill Loadout");
        titleLabel.setFont(Theme.FONT_HEADER);
        titleLabel.setForeground(new Color(235, 210, 145));

        statusCounterLabel = new JLabel("Selected: 0 / " + GameConstants.TACTICAL_SKILL_PICKS);
        statusCounterLabel.setForeground(Color.LIGHT_GRAY);

        titleRow.add(titleLabel, BorderLayout.WEST);
        titleRow.add(statusCounterLabel, BorderLayout.EAST);

        JPanel slotsPanel = new JPanel(new GridLayout(1, GameConstants.HERO_BATTLE_SKILLS, 8, 0));
        slotsPanel.setOpaque(false);
        for (int i = 0; i < GameConstants.HERO_BATTLE_SKILLS; i++) {
            JPanel slotPanel = new JPanel(new BorderLayout());
            slotPanel.setBackground(Theme.BG_CARD_NORMAL);
            slotPanel.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 1));
            slotPanel.setPreferredSize(new Dimension(120, 44));

            JLabel slotLabel = new JLabel("Slot " + (i + 1) + ": Empty", JLabel.CENTER);
            slotLabel.setForeground(Color.LIGHT_GRAY);
            slotPanel.add(slotLabel, BorderLayout.CENTER);

            loadoutSlotPanels[i] = slotPanel;
            loadoutSlotLabels[i] = slotLabel;
            slotsPanel.add(slotPanel);
        }

        headerPanel.add(titleRow);
        headerPanel.add(Box.createVerticalStrut(8));
        headerPanel.add(slotsPanel);
        add(headerPanel, BorderLayout.NORTH);

        // =========================================================================
        // 2. Center: Bảng kỹ năng 7 cột
        // =========================================================================
        tableModel = new SkillTableModel();
        skillTable = new JTable(tableModel);
        skillTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        skillTable.setRowHeight(28);
        skillTable.setBackground(Theme.BG_CARD_NORMAL);
        skillTable.setForeground(Color.WHITE);
        skillTable.setGridColor(new Color(60, 60, 70));
        skillTable.setFillsViewportHeight(true);

        JTableHeader tableHeader = skillTable.getTableHeader();
        tableHeader.setReorderingAllowed(false);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        skillTable.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
        skillTable.getColumnModel().getColumn(0).setMaxWidth(60);
        skillTable.getColumnModel().getColumn(3).setMaxWidth(60);

        skillTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateInspector(skillTable.getSelectedRow());
            }
        });

        JScrollPane scrollPane = new JScrollPane(skillTable);
        scrollPane.getViewport().setBackground(Theme.BG_CARD_NORMAL);
        add(scrollPane, BorderLayout.CENTER);

        // =========================================================================
        // 3. Bottom: Khung Inspector & thanh nút bấm Footer
        // =========================================================================
        JPanel bottomPanel = new JPanel(new BorderLayout(0, 8));
        bottomPanel.setOpaque(false);

        JPanel inspectorPanel = new JPanel();
        inspectorPanel.setLayout(new BoxLayout(inspectorPanel, BoxLayout.Y_AXIS));
        inspectorPanel.setBackground(Theme.BG_CARD_NORMAL);
        inspectorPanel.setBorder(new EmptyBorder(10, 12, 10, 12));

        inspectorHeaderLabel = new JLabel("Select a skill above to inspect its combat mechanics.");
        inspectorHeaderLabel.setForeground(new Color(235, 210, 145));
        inspectorHeaderLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        inspectorDetailsLabel = new JLabel(" ");
        inspectorDetailsLabel.setForeground(Color.LIGHT_GRAY);
        inspectorDetailsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        inspectorPanel.add(inspectorHeaderLabel);
        inspectorPanel.add(Box.createVerticalStrut(4));
        inspectorPanel.add(inspectorDetailsLabel);

        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setOpaque(false);

        errorLabel = new JLabel(" ");
        errorLabel.setForeground(new Color(228, 76, 76));

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonsPanel.setOpaque(false);

        backToDungeonsButton = new JButton("Back to Dungeons");
        backToDungeonsButton.setFocusPainted(false);
        backToDungeonsButton.addActionListener(e -> {
            gameFlow.returnToDungeonSelection();
            screenManager.showDungeonSelect();
        });

        keepCurrentButton = new JButton("Keep Current");
        keepCurrentButton.setFocusPainted(false);
        keepCurrentButton.addActionListener(e -> handleKeepCurrent());

        equipButton = new JButton("Equip & Enter Battle");
        equipButton.setFocusPainted(false);
        equipButton.addActionListener(e -> handleEquip());

        buttonsPanel.add(backToDungeonsButton);
        buttonsPanel.add(keepCurrentButton);
        buttonsPanel.add(equipButton);

        footerPanel.add(errorLabel, BorderLayout.WEST);
        footerPanel.add(buttonsPanel, BorderLayout.EAST);

        bottomPanel.add(inspectorPanel, BorderLayout.CENTER);
        bottomPanel.add(footerPanel, BorderLayout.SOUTH);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    /**
     * Thiết lập luồng hầm ngục và cờ lửa trại trước khi mở màn hình chọn kỹ năng.
     *
     * @param dungeonFlow luồng hầm ngục hiện hành
     * @param isCampfire {@code true} nếu mở tại điểm nghỉ lửa trại sau trận thứ 3
     */
    void setup(DungeonFlow dungeonFlow, boolean isCampfire) {
        this.dungeonFlow = dungeonFlow;
        this.isCampfire = isCampfire;
    }

    @Override
    void onEnter() {
        if (dungeonFlow == null) {
            return;
        }
        Character hero = dungeonFlow.getHero() != null
                ? dungeonFlow.getHero()
                : (this.gameFlow != null ? this.gameFlow.getHero() : null);
        if (hero == null) {
            return;
        }

        titleLabel.setText(isCampfire
                ? "Campfire Rest — Adjust Your Skill Loadout"
                : "Prepare Your Skill Loadout");
        backToDungeonsButton.setVisible(!isCampfire);
        keepCurrentButton.setVisible(isCampfire);
        keepCurrentButton.setEnabled(true);
        errorLabel.setText(" ");

        availablePool.clear();
        poolViews.clear();

        List<Skill> pool = hero.createSkillPool();
        if (pool != null) {
            availablePool.addAll(pool);
        }
        List<SkillView> views = ViewMapper.toPoolSkillViews(hero);
        if (views != null) {
            poolViews.addAll(views);
        }
        List<Skill> currentEquipped = hero.getEquippedSkills();
        boolean[] preselect = new boolean[availablePool.size()];
        for (int i = 0; i < availablePool.size(); i++) {
            preselect[i] = containsMatchingSkill(currentEquipped, availablePool.get(i));
        }

        tableModel.setData(poolViews, preselect);
        updateLoadoutState();
        updateInspector(poolViews.isEmpty() ? -1 : 0);
    }

    /** Kiểm tra danh sách kỹ năng có chứa kỹ năng trùng khớp (theo tên chuẩn hóa) hay không. */
    private boolean containsMatchingSkill(List<Skill> skills, Skill target) {
        if (skills == null || target == null) {
            return false;
        }
        for (Skill s : skills) {
            if (isSameSkill(s, target)) {
                return true;
            }
        }
        return false;
    }

    /** So sánh hai đối tượng Skill theo tham chiếu hoặc tên đã chuẩn hóa (không phân biệt hoa thường). */
    private boolean isSameSkill(Skill a, Skill b) {
        if (a == b) {
            return true;
        }
        if (a == null || b == null || a.getName() == null || b.getName() == null) {
            return false;
        }
        return a.getName().trim().toLowerCase(Locale.ROOT)
                .equals(b.getName().trim().toLowerCase(Locale.ROOT));
    }

    /** Cập nhật khung tra cứu chi tiết khi người chơi chọn một dòng kỹ năng trong bảng. */
    private void updateInspector(int row) {
        if (row < 0 || row >= poolViews.size()) {
            inspectorHeaderLabel.setIcon(null);
            inspectorHeaderLabel.setText("Select a skill above to inspect its combat mechanics.");
            inspectorDetailsLabel.setText(" ");
            return;
        }
        SkillView sv = poolViews.get(row);
        inspectorHeaderLabel.setText(sv.getName() + " [" + sv.getTierLabel() + "] — STA: " + sv.getStaCost());
        inspectorDetailsLabel.setText("<html>" + sv.getEffectSummaryText() + " " + sv.getPassiveModsText() + "</html>");
    }

    /** Cập nhật thanh 5 ô kỹ năng, bộ đếm số lượng và trạng thái hợp lệ của nút Trang bị theo thời gian thực. */
    private void updateLoadoutState() {
        int regCount = 0;
        int ultCount = 0;
        List<Skill> selectedRegular = new ArrayList<>();
        Skill selectedUltimate = null;

        for (int i = 0; i < availablePool.size(); i++) {
            if (tableModel.isSelected(i)) {
                Skill skill = availablePool.get(i);
                SkillView sv = poolViews.get(i);
                if (sv.isOncePerBattle()) {
                    ultCount++;
                    selectedUltimate = skill;
                } else {
                    regCount++;
                    selectedRegular.add(skill);
                }
            }
        }

        // Cập nhật 5 ô hiển thị trang bị (Ô 0: Đòn đánh cơ bản, Ô 1..3: Kỹ năng thường, Ô 4: Tuyệt kỹ)
        if (loadoutSlotLabels.length > 0) {
            loadoutSlotLabels[0].setText("Basic Attack");
        }
        for (int i = 1; i < loadoutSlotLabels.length - 1; i++) {
            int regIdx = i - 1;
            if (regIdx < selectedRegular.size()) {
                loadoutSlotLabels[i].setText(selectedRegular.get(regIdx).getName());
                loadoutSlotPanels[i].setBackground(Theme.BG_CARD_SELECTED);
            } else {
                loadoutSlotLabels[i].setText("Empty Slot");
                loadoutSlotPanels[i].setBackground(Theme.BG_CARD_NORMAL);
            }
        }
        int ultSlot = loadoutSlotLabels.length - 1;
        if (ultSlot >= 0) {
            if (selectedUltimate != null) {
                loadoutSlotLabels[ultSlot].setText("[ULT] " + selectedUltimate.getName());
                loadoutSlotPanels[ultSlot].setBackground(Theme.BG_CARD_SELECTED);
            } else {
                loadoutSlotLabels[ultSlot].setText("Ultimate: Empty");
                loadoutSlotPanels[ultSlot].setBackground(Theme.BG_CARD_NORMAL);
            }
        }

        int totalSelected = regCount + ultCount;
        boolean valid = regCount == GameConstants.REGULAR_SKILL_PICKS
                && ultCount == GameConstants.ULTIMATE_SKILL_PICKS
                && totalSelected == GameConstants.TACTICAL_SKILL_PICKS;
        statusCounterLabel.setText("Selected: " + totalSelected + " / " + GameConstants.TACTICAL_SKILL_PICKS
                + " (Regular: " + regCount + "/" + GameConstants.REGULAR_SKILL_PICKS
                + ", Ultimate: " + ultCount + "/" + GameConstants.ULTIMATE_SKILL_PICKS + ")");
        equipButton.setEnabled(valid);
        if (valid) {
            errorLabel.setText(" ");
        }
    }

    /** Giữ nguyên bộ kỹ năng hiện tại và bắt đầu ngay trận đấu tiếp theo. */
    private void handleKeepCurrent() {
        keepCurrentButton.setEnabled(false);
        equipButton.setEnabled(false);
        try {
            dungeonFlow.confirmLoadout();
            BattleFlow battleFlow = dungeonFlow.startNextBattle();
            screenManager.showBattle(dungeonFlow, battleFlow);
        } catch (IllegalArgumentException | IllegalStateException e) {
            errorLabel.setText(e.getMessage() != null ? e.getMessage() : "Cannot start next battle.");
            keepCurrentButton.setEnabled(true);
            updateLoadoutState();
        }
    }

    /** Kiểm tra hợp lệ, trang bị bộ kỹ năng đã đánh dấu và bắt đầu trận đấu tiếp theo. */
    private void handleEquip() {
        int regCount = 0;
        int ultCount = 0;
        List<Skill> selected = new ArrayList<>();
        for (int i = 0; i < availablePool.size(); i++) {
            if (tableModel.isSelected(i)) {
                selected.add(availablePool.get(i));
                if (poolViews.get(i).isOncePerBattle()) {
                    ultCount++;
                } else {
                    regCount++;
                }
            }
        }
        if (regCount != GameConstants.REGULAR_SKILL_PICKS
                || ultCount != GameConstants.ULTIMATE_SKILL_PICKS
                || selected.size() != GameConstants.TACTICAL_SKILL_PICKS) {
            errorLabel.setText("Select " + GameConstants.REGULAR_SKILL_PICKS + " regular skills and "
                    + GameConstants.ULTIMATE_SKILL_PICKS + " ultimate skill.");
            return;
        }

        equipButton.setEnabled(false);
        keepCurrentButton.setEnabled(false);
        try {
            dungeonFlow.setHeroLoadout(selected);
            BattleFlow battleFlow = dungeonFlow.startNextBattle();
            screenManager.showBattle(dungeonFlow, battleFlow);
        } catch (IllegalArgumentException | IllegalStateException e) {
            errorLabel.setText(e.getMessage() != null ? e.getMessage() : "Invalid skill loadout.");
            equipButton.setEnabled(true);
            if (isCampfire) {
                keepCurrentButton.setEnabled(true);
            }
        }
    }

    // =========================================================================
    // Mô hình dữ liệu cho bảng kỹ năng 7 cột
    // =========================================================================

    /** Mô hình bảng quản lý danh sách hiển thị kỹ năng và trạng thái hộp kiểm chọn. */
    private class SkillTableModel extends AbstractTableModel {
        private static final long serialVersionUID = 1L;

        private final String[] columnNames = {
                "Select",
                "Skill Name & Tier",
                "Type & Elemental",
                "STA",
                "Power & Est. DMG",
                "Status Effect",
                "Special Mechanics"
        };

        private final transient List<SkillView> rows = new ArrayList<>();
        private final transient List<Boolean> selectedState = new ArrayList<>();

        /** Gán danh sách kỹ năng và mảng trạng thái chọn ban đầu vào bảng. */
        private void setData(List<SkillView> views, boolean[] preselect) {
            rows.clear();
            selectedState.clear();
            for (int i = 0; i < views.size(); i++) {
                rows.add(views.get(i));
                selectedState.add(i < preselect.length && preselect[i]);
            }
            fireTableDataChanged();
        }

        /** Kiểm tra dòng tại chỉ số {@code row} có đang được tích chọn hay không. */
        private boolean isSelected(int row) {
            return row >= 0 && row < selectedState.size() && selectedState.get(row);
        }

        @Override
        public int getRowCount() {
            return rows.size();
        }

        @Override
        public int getColumnCount() {
            return columnNames.length;
        }

        @Override
        public String getColumnName(int column) {
            return columnNames[column];
        }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            if (columnIndex == 0) {
                return Boolean.class;
            }
            return String.class;
        }

        @Override
        public boolean isCellEditable(int rowIndex, int columnIndex) {
            return columnIndex == 0;
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            if (rowIndex < 0 || rowIndex >= rows.size()) {
                return null;
            }
            SkillView sv = rows.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> selectedState.get(rowIndex);
                case 1 -> sv.getName() + "  " + sv.getTierLabel();
                case 2 -> (sv.isSelfTarget() ? "Self" : (sv.isMagic() ? "Magic" : "Physical")) + " / " + sv.getElement();
                case 3 -> String.valueOf(sv.getStaCost());
                case 4 -> sv.getPowerFormulaText() + " (~" + sv.getEstimatedDamage() + ")";
                case 5 -> sv.getEffectSummaryText();
                case 6 -> sv.getPassiveModsText();
                default -> "";
            };
        }

        @Override
        public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
            if (columnIndex == 0 && aValue instanceof Boolean b) {
                selectedState.set(rowIndex, b);
                fireTableCellUpdated(rowIndex, columnIndex);
                updateLoadoutState();
            }
        }
    }
}