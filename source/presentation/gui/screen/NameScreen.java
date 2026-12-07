package source.presentation.gui.screen;

import source.application.flow.GameFlow;
import source.presentation.gui.ui.Theme;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

/**
 * Màn hình cho phép người chơi nhập và kiểm tra tính hợp lệ của tên nhân vật anh hùng.
 * Người phụ trách: Thành viên 5 (Hệ thống Hoạt ảnh Animation & Màn hình Game)
 */
@SuppressWarnings("this-escape")
class NameScreen extends Screen {
    private static final long serialVersionUID = 1L;

    /** Bộ quản lý điều hướng màn hình. */
    private transient ScreenManager screenManager;
    /** Luồng điều phối trò chơi trung tâm. */
    private transient GameFlow gameFlow;
    /** Ô văn bản nhập tên nhân vật. */
    private JTextField nameField;
    /** Nhãn hiển thị thông báo lỗi khi tên không hợp lệ. */
    private JLabel errorLabel;
    /** Nút xác nhận chuyển sang bước tiếp theo. */
    private JButton nextButton;

    /**
     * Khởi tạo màn hình nhập tên nhân vật.
     *
     * @param screenManager bộ quản lý màn hình
     * @param gameFlow luồng trò chơi
     */
    NameScreen(ScreenManager screenManager, GameFlow gameFlow) {
        this.screenManager = screenManager;
        this.gameFlow = gameFlow;

        setBackground(Theme.BG_DARKEST);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(80, 40, 80, 40));

        JLabel headerLabel = new JLabel("Create Your Character");
        headerLabel.setFont(new Font("Serif", Font.BOLD, 30));
        headerLabel.setForeground(new Color(235, 210, 145));
        headerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel promptLabel = new JLabel("Enter your hero's name:");
        promptLabel.setForeground(Color.LIGHT_GRAY);
        promptLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        nameField = new JTextField(20);
        nameField.setMaximumSize(new Dimension(280, 36));
        nameField.setPreferredSize(new Dimension(280, 36));
        nameField.setAlignmentX(Component.CENTER_ALIGNMENT);
        nameField.addActionListener(e -> handleSubmit());

        errorLabel = new JLabel(" ");
        errorLabel.setForeground(new Color(228, 76, 76));
        errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setMaximumSize(new Dimension(320, 48));

        JButton backButton = new JButton("Back");
        backButton.setPreferredSize(new Dimension(120, 38));
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> screenManager.showMainMenu());

        nextButton = new JButton("Next");
        nextButton.setPreferredSize(new Dimension(120, 38));
        nextButton.setFocusPainted(false);
        nextButton.addActionListener(e -> handleSubmit());

        buttonPanel.add(backButton);
        buttonPanel.add(nextButton);

        add(Box.createVerticalGlue());
        add(headerLabel);
        add(Box.createRigidArea(new Dimension(0, 24)));
        add(promptLabel);
        add(Box.createRigidArea(new Dimension(0, 10)));
        add(nameField);
        add(Box.createRigidArea(new Dimension(0, 10)));
        add(errorLabel);
        add(Box.createRigidArea(new Dimension(0, 20)));
        add(buttonPanel);
        add(Box.createVerticalGlue());
    }

    /** Kiểm tra tên đã nhập và chuyển sang màn hình chọn lớp nhân vật nếu hợp lệ. */
private void handleSubmit() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            errorLabel.setText("Hero name cannot be empty.");
            return;
        }

        nextButton.setEnabled(false);
    JButton backButton = new JButton("Back");
backButton.setPreferredSize(new Dimension(120, 38));
backButton.setFocusPainted(false);
backButton.addActionListener(e -> {
    gameFlow.returnToMainMenu();
    screenManager.showMainMenu();
});
        try {
            gameFlow.submitHeroName(name);
            errorLabel.setText(" ");
            screenManager.showClassSelection();
        } catch (IllegalArgumentException e) {
            errorLabel.setText(e.getMessage() != null ? e.getMessage() : "Invalid hero name.");
            nextButton.setEnabled(true);
        } catch (Exception e) {
            e.printStackTrace(); // In lỗi thật ra Terminal để kiểm tra
            errorLabel.setText("Error: " + e.getClass().getSimpleName());
            nextButton.setEnabled(true);
        }
    }

    @Override
    void onEnter() {
        nextButton.setEnabled(true);
        errorLabel.setText(" ");
        nameField.requestFocusInWindow();
        nameField.selectAll();
    }
}
