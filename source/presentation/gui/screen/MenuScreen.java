package source.presentation.gui.screen;

import source.presentation.gui.audio.AudioService;
import source.application.flow.GameFlow;
import source.presentation.gui.ui.Theme;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;

/**
 * Màn hình tiêu đề chính (Main Menu) của trò chơi với phong cách hầm ngục giả tưởng tối.
 * Người phụ trách: Thành viên 5 (Hệ thống Hoạt ảnh Animation & Màn hình Game)
 */
@SuppressWarnings("this-escape")
class MenuScreen extends Screen {
    private static final long serialVersionUID = 1L;

    /** Bộ quản lý điều hướng màn hình. */
    private transient ScreenManager screenManager;
    /** Luồng điều phối trò chơi trung tâm. */
    private transient GameFlow gameFlow;

    /**
     * Khởi tạo màn hình menu chính với các nút Bắt đầu mới, Cài đặt và Thoát.
     *
     * @param screenManager bộ quản lý màn hình
     * @param gameFlow luồng trò chơi
     */
    MenuScreen(ScreenManager screenManager, GameFlow gameFlow) {
        this.screenManager = screenManager;
        this.gameFlow = gameFlow;

        setBackground(Theme.BG_DARKEST);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(80, 40, 80, 40));

        JLabel titleLabel = new JLabel("EPIC TURN-BASED RPG");
        titleLabel.setFont(new Font("Serif", Font.BOLD, 36));
        titleLabel.setForeground(new Color(235, 210, 145));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton startButton = createMenuButton("Bắt đầu mới");
        startButton.addActionListener(e -> {
            gameFlow.startNewGame();
            screenManager.showNameEntry();
        });

        JButton settingsButton = createMenuButton("Cài đặt");
        settingsButton.addActionListener(e -> screenManager.showSettings());

        JButton exitButton = createMenuButton("Thoát");
        exitButton.addActionListener(e -> System.exit(0));

        add(Box.createVerticalGlue());
        add(titleLabel);
        add(Box.createRigidArea(new Dimension(0, 50)));
        add(startButton);
        add(Box.createRigidArea(new Dimension(0, 16)));
        add(settingsButton);
        add(Box.createRigidArea(new Dimension(0, 16)));
        add(exitButton);
        add(Box.createVerticalGlue());
    }

    /** Tạo nút bấm menu đồng bộ kích thước và căn giữa. */
    private JButton createMenuButton(String text) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setPreferredSize(new Dimension(240, 44));
        button.setMaximumSize(new Dimension(240, 44));
        button.setFocusPainted(false);
        return button;
    }

    @Override
    protected void paintComponent(java.awt.Graphics g) {
        super.paintComponent(g);
        java.awt.image.BufferedImage bg = source.presentation.gui.asset.AssetRegistry.getUiImage("bg_main_menu");
        if (bg != null) {
            g.drawImage(bg, 0, 0, getWidth(), getHeight(), null);
        }
    }
}