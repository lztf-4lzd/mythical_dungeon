package source.presentation.gui.screen;

import source.application.flow.BattleFlow;
import source.application.flow.DungeonFlow;
import source.application.view.CombatantView;
import source.application.view.DungeonView;
import source.presentation.gui.ui.Theme;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;

/**
 * Màn hình phần thưởng xuất hiện giữa các trận chạm trán trong cùng tầng hầm ngục,
 * hiển thị lượng hồi phục sau trận, tổng EXP đạt được và nút tiến sang trận tiếp theo.
 * Người phụ trách: Thành viên 5 (Hệ thống Hoạt ảnh Animation & Màn hình Game)
 */
@SuppressWarnings("this-escape")
class RewardScreen extends Screen {
    private static final long serialVersionUID = 1L;

    /** Bộ quản lý điều hướng màn hình. */
    private transient ScreenManager screenManager;
    /** Luồng hầm ngục hiện hành. */
    private transient DungeonFlow dungeonFlow;

    /** Nhãn tiêu đề thông báo thắng trận chạm trán. */
    private JLabel titleLabel;
    /** Nhãn mô tả tỷ lệ hồi máu và thể lực sau trận. */
    private JLabel recoveryLabel;
    /** Nhãn hiển thị cấp độ, HP và STA hiện tại của anh hùng. */
    private JLabel heroStatsLabel;
    /** Nhãn tổng kết lượng EXP đã tích lũy trong chuyến đi. */
    private JLabel expSummaryLabel;
    /** Nút bắt đầu trận chạm trán kế tiếp. */
    private JButton nextEncounterButton;

    /**
     * Khởi tạo màn hình phần thưởng giữa các trận đấu.
     *
     * @param screenManager bộ quản lý màn hình
     */
    RewardScreen(ScreenManager screenManager) {
        this.screenManager = screenManager;
        setBackground(Theme.BG_DARKEST);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(60, 40, 60, 40));

        titleLabel = new JLabel("Encounter Victory!", JLabel.CENTER);
        titleLabel.setFont(Theme.FONT_TITLE);
        titleLabel.setForeground(new Color(235, 210, 145));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel summaryCard = new JPanel();
        summaryCard.setLayout(new BoxLayout(summaryCard, BoxLayout.Y_AXIS));
        summaryCard.setBackground(Theme.BG_CARD_NORMAL);
        summaryCard.setBorder(new EmptyBorder(20, 32, 20, 32));
        summaryCard.setMaximumSize(new Dimension(520, 180));
        summaryCard.setAlignmentX(Component.CENTER_ALIGNMENT);

        recoveryLabel = new JLabel("Post-battle recovery applied.", JLabel.CENTER);
        recoveryLabel.setForeground(new Color(90, 210, 120));
        recoveryLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        heroStatsLabel = new JLabel(" ", JLabel.CENTER);
        heroStatsLabel.setForeground(Color.WHITE);
        heroStatsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        expSummaryLabel = new JLabel(" ", JLabel.CENTER);
        expSummaryLabel.setForeground(new Color(235, 210, 145));
        expSummaryLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        summaryCard.add(recoveryLabel);
        summaryCard.add(Box.createVerticalStrut(12));
        summaryCard.add(heroStatsLabel);
        summaryCard.add(Box.createVerticalStrut(12));
        summaryCard.add(expSummaryLabel);

        nextEncounterButton = new JButton("Next Encounter");
        nextEncounterButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        nextEncounterButton.setPreferredSize(new Dimension(220, 44));
        nextEncounterButton.setMaximumSize(new Dimension(220, 44));
        nextEncounterButton.setFocusPainted(false);
        nextEncounterButton.addActionListener(e -> handleNextEncounter());

        add(Box.createVerticalGlue());
        add(titleLabel);
        add(Box.createRigidArea(new Dimension(0, 28)));
        add(summaryCard);
        add(Box.createRigidArea(new Dimension(0, 32)));
        add(nextEncounterButton);
        add(Box.createVerticalGlue());
    }

    /**
     * Gán luồng hầm ngục hiện hành trước khi hiển thị màn hình phần thưởng.
     *
     * @param dungeonFlow luồng hầm ngục
     */
    void setup(DungeonFlow dungeonFlow) {
        this.dungeonFlow = dungeonFlow;
    }

    /** Chuyển sang điểm nghỉ lửa trại (nếu có) hoặc bắt đầu trận chạm trán tiếp theo. */
    private void handleNextEncounter() {
        if (dungeonFlow == null || !nextEncounterButton.isEnabled()) {
            return;
        }
        nextEncounterButton.setEnabled(false);
        if (dungeonFlow.isCampfire()) {
            screenManager.showSkillSelect(dungeonFlow, true);
        } else {
            BattleFlow nextBattle = dungeonFlow.startNextBattle();
            screenManager.showBattle(dungeonFlow, nextBattle);
        }
    }

    @Override
    void onEnter() {
        nextEncounterButton.setEnabled(true);
        if (dungeonFlow == null) {
            return;
        }
        DungeonView view = dungeonFlow.getDungeonView();
        if (view == null) {
            return;
        }

        CombatantView hero = view.getHero();
        if (hero != null) {
            heroStatsLabel.setText(hero.getName()
                    + " | LV: " + hero.getLevel()
                    + " | HP: " + hero.getCurrentHp() + "/" + hero.getMaxHp()
                    + " | STA: " + hero.getCurrentSta() + "/" + hero.getMaxSta());
        }

        recoveryLabel.setText("Restored HP & Stamina after clearing the encounter.");
        expSummaryLabel.setText("Total Expedition EXP: " + view.getTotalExpEarned());
        nextEncounterButton.setText(dungeonFlow.isCampfire()
                ? "Rest at Campfire"
                : "Next Encounter");
    }

    @Override
    protected void paintComponent(java.awt.Graphics g) {
        super.paintComponent(g);
        java.awt.image.BufferedImage bg = source.presentation.gui.asset.AssetRegistry.getUiImage("bg_reward");
        if (bg != null) {
            g.drawImage(bg, 0, 0, getWidth(), getHeight(), null);
        }
    }
}