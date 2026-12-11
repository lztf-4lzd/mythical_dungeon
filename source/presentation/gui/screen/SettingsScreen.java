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

@SuppressWarnings("this-escape")
class SettingsScreen extends Screen {
    private static final long serialVersionUID = 1L;

    private transient ScreenManager screenManager;

    private JSlider masterSlider;

    private JSlider bgmSlider;

    private JSlider sfxSlider;

    private JCheckBox bgmMuteCheckbox;

    private JCheckBox sfxMuteCheckbox;

    private JLabel masterValueLabel;

    private JLabel bgmValueLabel;

    private JLabel sfxValueLabel;

    private boolean updatingUi = false;

    SettingsScreen(ScreenManager screenManager) {
        this.screenManager = screenManager;
        setBackground(Theme.BG_DARKEST);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(40, 60, 40, 60));

        JLabel titleLabel = new JLabel("SETTINGS");
        titleLabel.setFont(Theme.FONT_TITLE);
        titleLabel.setForeground(Theme.GOLD);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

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

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0;
        controlsPanel.add(createFieldLabel("Master Volume"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        controlsPanel.add(masterSlider, gbc);
        gbc.gridx = 2; gbc.weightx = 0.0;
        controlsPanel.add(masterValueLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        controlsPanel.add(createFieldLabel("Music (BGM)"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        controlsPanel.add(bgmSlider, gbc);
        gbc.gridx = 2; gbc.weightx = 0.0;
        controlsPanel.add(bgmValueLabel, gbc);

        gbc.gridx = 1; gbc.gridy = 2; gbc.gridwidth = 2;
        controlsPanel.add(bgmMuteCheckbox, gbc);
        gbc.gridwidth = 1;

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.0;
        controlsPanel.add(createFieldLabel("Sound Effects (SFX)"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        controlsPanel.add(sfxSlider, gbc);
        gbc.gridx = 2; gbc.weightx = 0.0;
        controlsPanel.add(sfxValueLabel, gbc);

        gbc.gridx = 1; gbc.gridy = 4; gbc.gridwidth = 2;
        controlsPanel.add(sfxMuteCheckbox, gbc);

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

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setMaximumSize(new Dimension(420, 52));

        JButton resetButton = new JButton("Reset Defaults");
        resetButton.setPreferredSize(new Dimension(160, 40));
        resetButton.setFocusPainted(false);
        resetButton.addActionListener(e -> {
            AudioSettings s = AudioService.getInstance().getSettings();
            if (s != null) {
                s.resetDefaults();
            }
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

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.FONT_BODY);
        label.setForeground(Theme.TEXT_PRIMARY);
        return label;
    }

    private JLabel createValueLabel(String text) {
        JLabel label = new JLabel(text, JLabel.RIGHT);
        label.setFont(Theme.FONT_BODY_BOLD);
        label.setForeground(Theme.GOLD);
        label.setPreferredSize(new Dimension(50, 24));
        return label;
    }

    private JSlider createSlider(int initial) {
        JSlider slider = new JSlider(0, 100, initial);
        slider.setOpaque(false);
        slider.setBackground(Theme.BG_DARKEST);
        slider.setForeground(Theme.GOLD);
        slider.setMajorTickSpacing(25);
        slider.setPaintTicks(false);
        return slider;
    }

    private JCheckBox createCheckbox(String text, boolean initial) {
        JCheckBox box = new JCheckBox(text, initial);
        box.setOpaque(false);
        box.setFont(Theme.FONT_BODY);
        box.setForeground(Theme.TEXT_SECONDARY);
        box.setFocusPainted(false);
        return box;
    }
}
