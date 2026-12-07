package source.presentation.gui.screen;

import source.presentation.gui.audio.AudioService;
import source.presentation.gui.audio.AudioSettings;
import source.presentation.gui.ui.Theme;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.border.EmptyBorder;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * Màn hình cài đặt cho phép điều chỉnh thanh trượt âm lượng tổng, nhạc nền (BGM), hiệu ứng (SFX),
 * bật/tắt tiếng theo thời gian thực và khôi phục cài đặt gốc.
 * Người phụ trách: Thành viên 5 (Hệ thống Hoạt ảnh Animation & Màn hình Game)
 */
@SuppressWarnings("this-escape")
class SettingsScreen extends Screen {
    private static final long serialVersionUID = 1L;

    /** Bộ quản lý điều hướng màn hình. */
    private transient ScreenManager screenManager;
    /** Thanh trượt âm lượng tổng. */
    private JSlider masterSlider;
    /** Thanh trượt âm lượng nhạc nền. */
    private JSlider bgmSlider;
    /** Thanh trượt âm lượng hiệu ứng. */
    private JSlider sfxSlider;
    /** Hộp kiểm tắt tiếng nhạc nền. */
    private JCheckBox bgmMuteCheckbox;
    /** Hộp kiểm tắt tiếng hiệu ứng. */
    private JCheckBox sfxMuteCheckbox;
    /** Nhãn hiển thị phần trăm âm lượng tổng. */
    private JLabel masterValueLabel;
    /** Nhãn hiển thị phần trăm âm lượng nhạc nền. */
    private JLabel bgmValueLabel;
    /** Nhãn hiển thị phần trăm âm lượng hiệu ứng. */
    private JLabel sfxValueLabel;
    /** Cờ tránh kích hoạt listener khi đang đồng bộ UI từ cài đặt. */
    private boolean updatingUi = false;

    /**
     * Khởi tạo màn hình cài đặt âm thanh.
     *
     * @param screenManager bộ quản lý màn hình
     */
    SettingsScreen(ScreenManager screenManager) {
        this.screenManager = screenManager;
        setBackground(Theme.BG_DARKEST);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(40, 60, 40, 60));

        // 1. Tiêu đề
        JLabel titleLabel = new JLabel("SETTINGS");
        titleLabel.setFont(Theme.FONT_TITLE);
        titleLabel.setForeground(Theme.GOLD);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 2. Bảng điều chỉnh âm lượng
        JPanel controlsPanel = new JPanel(new GridBagLayout());
        controlsPanel.setBackground(Theme.BG_CARD_NORMAL);
        controlsPanel.setBorder(new EmptyBorder(24, 32, 24, 32));
        controlsPanel.setMaximumSize(new Dimension(560, 260));
        controlsPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        masterSlider = createSlider(100);
        bgmSlider = createSlider(100);
        sfxSlider = createSlider(100);

        masterValueLabel = createValueLabel("100%");
        bgmValueLabel = createValueLabel("100%");
        sfxValueLabel = createValueLabel("100%");

        bgmMuteCheckbox = createCheckbox("Mute BGM", false);
        sfxMuteCheckbox = createCheckbox("Mute SFX", false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Hàng 0: Master Volume
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0;
        controlsPanel.add(createFieldLabel("Master Volume"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        controlsPanel.add(masterSlider, gbc);
        gbc.gridx = 2; gbc.weightx = 0.0;
        controlsPanel.add(masterValueLabel, gbc);

        // Hàng 1: BGM Volume
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        controlsPanel.add(createFieldLabel("Music (BGM)"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        controlsPanel.add(bgmSlider, gbc);
        gbc.gridx = 2; gbc.weightx = 0.0;
        controlsPanel.add(bgmValueLabel, gbc);

        // Hàng 2: Mute BGM
        gbc.gridx = 1; gbc.gridy = 2; gbc.gridwidth = 2;
        controlsPanel.add(bgmMuteCheckbox, gbc);
        gbc.gridwidth = 1;

        // Hàng 3: SFX Volume
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.0;
        controlsPanel.add(createFieldLabel("Sound Effects (SFX)"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        controlsPanel.add(sfxSlider, gbc);
        gbc.gridx = 2; gbc.weightx = 0.0;
        controlsPanel.add(sfxValueLabel, gbc);

        // Hàng 4: Mute SFX
        gbc.gridx = 1; gbc.gridy = 4; gbc.gridwidth = 2;
        controlsPanel.add(sfxMuteCheckbox, gbc);

        // Gắn listener cập nhật theo thời gian thực
// Gắn listener cập nhật theo thời gian thực
        masterSlider.addChangeListener(e -> {
            if (updatingUi) return;
            int val = masterSlider.getValue();
            masterValueLabel.setText(val + "%");
            AudioService.getInstance().getSettings().setMasterVolume(val / 100.0f);
            AudioService.getInstance().applySettings();
        });

        bgmSlider.addChangeListener(e -> {
            if (updatingUi) return;
            int val = bgmSlider.getValue();
            bgmValueLabel.setText(val + "%");
            AudioService.getInstance().getSettings().setBgmVolume(val / 100.0f);
            AudioService.getInstance().applySettings();
        });

        sfxSlider.addChangeListener(e -> {
            if (updatingUi) return;
            int val = sfxSlider.getValue();
            sfxValueLabel.setText(val + "%");
            AudioService.getInstance().getSettings().setSfxVolume(val / 100.0f);
            AudioService.getInstance().applySettings();
        });

        bgmMuteCheckbox.addActionListener(e -> {
            if (updatingUi) return;
            AudioService.getInstance().getSettings().setBgmMuted(bgmMuteCheckbox.isSelected());
            AudioService.getInstance().applySettings();
        });

        sfxMuteCheckbox.addActionListener(e -> {
            if (updatingUi) return;
            AudioService.getInstance().getSettings().setSfxMuted(sfxMuteCheckbox.isSelected());
            AudioService.getInstance().applySettings();
        });

        // 3. Thanh nút bấm (Khôi phục mặc định & Quay lại)
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setMaximumSize(new Dimension(420, 52));

        JButton resetButton = new JButton("Reset Defaults");
        resetButton.setPreferredSize(new Dimension(160, 40));
        resetButton.setFocusPainted(false);
        resetButton.addActionListener(e -> {
            AudioSettings s = AudioService.getInstance().getSettings();
            s.setMasterVolume(1.0f);
            s.setBgmVolume(1.0f);
            s.setSfxVolume(1.0f);
            s.setBgmMuted(false);
            s.setSfxMuted(false);
            AudioService.getInstance().applySettings();
            refreshUiFromSettings();
        });
        JButton backButton = new JButton("Back");
        backButton.setPreferredSize(new Dimension(140,40));
        backButton.setFocusPainted(false);
        backButton.addActionListener(e->{
            AudioService.getInstance().playButtonClick();
            screenManager.showMainMenu();
        });
        buttonPanel.add(resetButton);
        buttonPanel.add(backButton);

        add(Box.createVerticalGlue());
        add(titleLabel);
        add(Box.createRigidArea(new Dimension(0, 28)));
        add(controlsPanel);
        add(Box.createRigidArea(new Dimension(0, 28)));
        add(buttonPanel);
        add(Box.createVerticalGlue());
    }

    @Override
    void onEnter() {
        refreshUiFromSettings();
    }

    /** Đồng bộ lại giá trị các thanh trượt và hộp kiểm từ đối tượng {@link AudioSettings}. */
    private void refreshUiFromSettings() {
        updatingUi = true;
        try {
            AudioSettings settings = AudioService.getInstance().getSettings();
            if (settings == null) {
                return;
            }
            masterSlider.setValue(Math.round(settings.getMasterVolume() * 100));
            masterValueLabel.setText(masterSlider.getValue() + "%");

            bgmSlider.setValue(Math.round(settings.getBgmVolume() * 100));
            bgmValueLabel.setText(bgmSlider.getValue() + "%");

            sfxSlider.setValue(Math.round(settings.getSfxVolume() * 100));
            sfxValueLabel.setText(sfxSlider.getValue() + "%");

            bgmMuteCheckbox.setSelected(settings.isBgmMuted());
            sfxMuteCheckbox.setSelected(settings.isSfxMuted());
        } finally {
            updatingUi = false;
        }
    }

    /** Tạo nhãn tên trường cài đặt. */
    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.FONT_BODY);
        label.setForeground(Theme.TEXT_PRIMARY);
        return label;
    }

    /** Tạo nhãn hiển thị con số phần trăm âm lượng. */
    private JLabel createValueLabel(String text) {
        JLabel label = new JLabel(text, JLabel.RIGHT);
        label.setFont(Theme.FONT_BODY_BOLD);
        label.setForeground(Theme.GOLD);
        label.setPreferredSize(new Dimension(50, 24));
        return label;
    }

    /** Tạo thanh trượt âm lượng từ 0 đến 100. */
    private JSlider createSlider(int initial) {
        JSlider slider = new JSlider(0, 100, initial);
        slider.setOpaque(false);
        slider.setBackground(Theme.BG_DARKEST);
        slider.setForeground(Theme.GOLD);
        slider.setMajorTickSpacing(25);
        slider.setPaintTicks(false);
        return slider;
    }

    /** Tạo hộp kiểm tắt/bật tiếng. */
    private JCheckBox createCheckbox(String text, boolean initial) {
        JCheckBox box = new JCheckBox(text, initial);
        box.setOpaque(false);
        box.setFont(Theme.FONT_BODY);
        box.setForeground(Theme.TEXT_SECONDARY);
        box.setFocusPainted(false);
        return box;
    }
}