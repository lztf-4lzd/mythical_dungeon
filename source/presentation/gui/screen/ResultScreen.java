package source.presentation.gui.screen;

import source.application.flow.DungeonFlow;
import source.application.flow.GameFlow;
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
import java.awt.FlowLayout;

@SuppressWarnings("this-escape")
class ResultScreen extends Screen {
    private static final long serialVersionUID = 1L;

    private transient ScreenManager screenManager;

    private transient GameFlow gameFlow;

    private transient DungeonFlow dungeonFlow;

    private boolean isVictory;

    private JLabel outcomeLabel;

    private JLabel subtitleLabel;

    private JLabel statsLabel;

    private JButton dungeonSelectButton;

    private JButton mainMenuButton;

    ResultScreen(ScreenManager screenManager, GameFlow gameFlow) {
        this.screenManager = screenManager;
        this.gameFlow = gameFlow;

        setBackground(Theme.BG_DARKEST);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(60, 40, 60, 40));

        outcomeLabel = new JLabel("EXPEDITION COMPLETED", JLabel.CENTER);
        outcomeLabel.setFont(Theme.FONT_TITLE);
        outcomeLabel.setForeground(new Color(235, 210, 145));
        outcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        subtitleLabel = new JLabel(" ", JLabel.CENTER);
        subtitleLabel.setForeground(Color.LIGHT_GRAY);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel statsCard = new JPanel();
        statsCard.setLayout(new BoxLayout(statsCard, BoxLayout.Y_AXIS));
        statsCard.setBackground(Theme.BG_CARD_NORMAL);
        statsCard.setBorder(new EmptyBorder(20, 32, 20, 32));
        statsCard.setMaximumSize(new Dimension(540, 140));
        statsCard.setAlignmentX(Component.CENTER_ALIGNMENT);

        statsLabel = new JLabel(" ", JLabel.CENTER);
        statsLabel.setForeground(Color.WHITE);
        statsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statsCard.add(statsLabel);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setMaximumSize(new Dimension(420, 52));

        dungeonSelectButton = new JButton("Choose Dungeon");
        dungeonSelectButton.setPreferredSize(new Dimension(170, 42));
        dungeonSelectButton.setFocusPainted(false);
        dungeonSelectButton.addActionListener(e -> {
            dungeonSelectButton.setEnabled(false);
            mainMenuButton.setEnabled(false);
            gameFlow.returnToDungeonSelection();
            screenManager.showDungeonSelect();
        });

        mainMenuButton = new JButton("Main Menu");
        mainMenuButton.setPreferredSize(new Dimension(170, 42));
        mainMenuButton.setFocusPainted(false);
        mainMenuButton.addActionListener(e -> {
            dungeonSelectButton.setEnabled(false);
            mainMenuButton.setEnabled(false);
            gameFlow.returnToMainMenu();
            screenManager.showMainMenu();
        });

        buttonPanel.add(dungeonSelectButton);
        buttonPanel.add(mainMenuButton);

        add(Box.createVerticalGlue());
        add(outcomeLabel);
        add(Box.createRigidArea(new Dimension(0, 12)));
        add(subtitleLabel);
        add(Box.createRigidArea(new Dimension(0, 28)));
        add(statsCard);
        add(Box.createRigidArea(new Dimension(0, 32)));
        add(buttonPanel);
        add(Box.createVerticalGlue());
    }

    void setup(DungeonFlow dungeonFlow, boolean isVictory) {
        this.dungeonFlow = dungeonFlow;
        this.isVictory = isVictory;
    }

    @Override
    void onEnter() {
        dungeonSelectButton.setEnabled(true);
        mainMenuButton.setEnabled(true);
        if (dungeonFlow == null) {
            return;
        }
        DungeonView view = dungeonFlow.getDungeonView();
        if (view == null) {
            return;
        }

        if (isVictory) {
            outcomeLabel.setText("VICTORY!");
            outcomeLabel.setForeground(new Color(90, 210, 120));
            subtitleLabel.setText("You have conquered the dungeon and defeated its final boss.");
        } else {
            outcomeLabel.setText("DEFEAT");
            outcomeLabel.setForeground(new Color(228, 76, 76));
            subtitleLabel.setText("Your hero has fallen in battle. Regroup and try again.");
        }

        CombatantView hero = view.getHero();
        String heroInfo = hero != null
                ? hero.getName() + " (LV " + hero.getLevel() + ")"
                : "Hero";
        statsLabel.setText("<html><div style='text-align:center;'>"
                + heroInfo + "<br><br>"
                + "Encounters Cleared: " + view.getTotalBattlesWon()
                + " &nbsp;|&nbsp; Total EXP Earned: " + view.getTotalExpEarned()
                + "</div></html>");
    }

    @Override
    protected void paintComponent(java.awt.Graphics g) {
        super.paintComponent(g);
        String bgId = isVictory ? "bg_victory" : "bg_defeat";
        java.awt.image.BufferedImage bg = source.presentation.gui.asset.AssetRegistry.getUiImage(bgId);
        if (bg != null) {
            g.drawImage(bg, 0, 0, getWidth(), getHeight(), null);
        }
    }
}
