package source.presentation.gui.screen;

import source.presentation.gui.animation.TurnSequencer;
import source.presentation.gui.audio.AudioService;
import source.presentation.gui.audio.AudioMapper;
import source.application.flow.BattleFlow;
import source.application.flow.DungeonFlow;
import source.application.view.BattleView;
import source.application.view.CombatantView;
import source.application.view.SkillView;
import source.application.view.EffectView;
import source.presentation.gui.asset.AssetRegistry;
import source.presentation.gui.ui.StageCanvas;
import source.presentation.gui.ui.HtmlLabels;
import source.presentation.gui.ui.Theme;
import source.domain.util.GameConstants;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.List;

@SuppressWarnings("this-escape")
class BattleScreen extends Screen {
    private static final long serialVersionUID = 1L;

    private transient ScreenManager screenManager;

    private transient DungeonFlow dungeonFlow;

    private transient BattleFlow battleFlow;

    private transient BattleFlow startedBattleFlow;

    private JLabel encounterHeaderLabel;

    private JLabel turnStatusLabel;

    private JLabel heroPortraitLabel;
    private JLabel heroNameLabel;
    private JLabel heroElementLabel;
    private JProgressBar heroHpBar;
    private JLabel heroHpText;
    private JProgressBar heroStaBar;
    private JLabel heroStaText;
    private JLabel heroShieldLabel;
    private JLabel heroEffectsLabel;

    private JLabel monsterNameLabel;
    private JLabel monsterElementLabel;
    private JProgressBar monsterHpBar;
    private JLabel monsterHpText;
    private JProgressBar monsterStaBar;
    private JLabel monsterStaText;
    private JLabel monsterShieldLabel;
    private JLabel monsterEffectsLabel;

    private JTextArea logArea;
    private StageCanvas battleStageCanvas;
    private transient TurnSequencer sequencer;

    private final JButton[] skillButtons = new JButton[GameConstants.HERO_BATTLE_SKILLS];
    private JButton continueButton;
    private JPanel actionPanel;

    BattleScreen(ScreenManager screenManager) {
        this.screenManager = screenManager;
        setBackground(Theme.BG_DARKEST);
        setLayout(new BorderLayout(0, 6));
        setBorder(new EmptyBorder(8, 14, 8, 14));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);

        encounterHeaderLabel = new JLabel("Floor 1, Encounter 1 | Round 1");
        encounterHeaderLabel.setFont(Theme.FONT_HEADER);
        encounterHeaderLabel.setForeground(new Color(235, 210, 145));

        turnStatusLabel = new JLabel("Your Turn", JLabel.RIGHT);
        turnStatusLabel.setFont(Theme.FONT_HEADER);
        turnStatusLabel.setForeground(Theme.SAPPHIRE);

        topPanel.add(encounterHeaderLabel, BorderLayout.WEST);
        topPanel.add(turnStatusLabel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 8));
        centerPanel.setOpaque(false);

        JPanel statsRow = new JPanel(new GridLayout(1, 2, 14, 0));
        statsRow.setOpaque(false);
        statsRow.add(buildHeroCard());
        statsRow.add(buildMonsterCard());

        battleStageCanvas = new StageCanvas();
        battleStageCanvas.setPreferredSize(new Dimension(760, 260));
        sequencer = new TurnSequencer(battleStageCanvas);
        sequencer.setInputLockCallback(locked -> {
            if (locked) {
                disableSkillButtons();
            }
        });

        centerPanel.add(statsRow, BorderLayout.NORTH);
        centerPanel.add(battleStageCanvas, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout(0, 6));
        bottomPanel.setOpaque(false);

        logArea = new JTextArea(4, 60);
        logArea.setEditable(false);
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);
        logArea.setBackground(Theme.BG_CARD_NORMAL);
        logArea.setForeground(Color.LIGHT_GRAY);
        logArea.setBorder(new EmptyBorder(6, 8, 6, 8));

        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setPreferredSize(new Dimension(760, 88));
        logScroll.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));

        actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        actionPanel.setOpaque(false);
        for (int i = 0; i < skillButtons.length; i++) {
            final int slotIndex = i;
            JButton btn = new JButton("Skill " + (i + 1));
            btn.setPreferredSize(new Dimension(145, 48));
            btn.setFocusPainted(false);
            btn.setOpaque(true);
btn.setContentAreaFilled(true);
btn.setBackground(Theme.BG_SKILL_DISABLED);
btn.setForeground(Theme.TEXT_MUTED);
btn.setBorder(Theme.createSkillSlotBorder(i, false));
            btn.addActionListener(e -> handlePlayerAction(slotIndex));
            skillButtons[i] = btn;
            actionPanel.add(btn);
        }

        continueButton = new JButton("Continue");
        continueButton.setOpaque(true);
        continueButton.setContentAreaFilled(true);
        Theme.styleSuccessButton(continueButton);
        continueButton.setPreferredSize(new Dimension(160, 48));
        continueButton.setFocusPainted(false);
        continueButton.setVisible(false);
        continueButton.setEnabled(false);
        continueButton.addActionListener(e -> handleContinue());
        actionPanel.add(continueButton);

        bottomPanel.add(logScroll, BorderLayout.NORTH);
        bottomPanel.add(actionPanel, BorderLayout.SOUTH);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JPanel buildHeroCard() {
        JPanel card = new JPanel(new BorderLayout(10, 0));
        card.setBackground(Theme.BG_CARD_NORMAL);
        card.setBorder(new EmptyBorder(8, 10, 8, 10));

        heroPortraitLabel = new JLabel();
        heroPortraitLabel.setPreferredSize(new Dimension(64, 64));
        card.add(heroPortraitLabel, BorderLayout.WEST);

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);

        heroNameLabel = new JLabel("Hero");
        heroNameLabel.setForeground(Color.WHITE);
        heroElementLabel = new JLabel("Element: NORMAL");
        heroElementLabel.setForeground(Color.LIGHT_GRAY);

        heroHpText = new JLabel("HP: 0/0");
        heroHpText.setForeground(Color.LIGHT_GRAY);
        heroHpBar = createProgressBar(new Color(210, 60, 60), new Color(55, 25, 25));

        heroStaText = new JLabel("STA: 0/0");
        heroStaText.setForeground(Color.LIGHT_GRAY);
        heroStaBar = createProgressBar(new Color(65, 145, 230), new Color(25, 40, 60));

        heroShieldLabel = new JLabel(" ");
        heroShieldLabel.setForeground(new Color(140, 210, 255));
        heroEffectsLabel = new JLabel(" ");
        heroEffectsLabel.setForeground(new Color(235, 210, 145));

        info.add(heroNameLabel);
        info.add(heroElementLabel);
        info.add(heroHpText);
        info.add(heroHpBar);
        info.add(Box.createVerticalStrut(3));
        info.add(heroStaText);
        info.add(heroStaBar);
        info.add(heroShieldLabel);
        info.add(heroEffectsLabel);

        card.add(info, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildMonsterCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Theme.BG_CARD_NORMAL);
        card.setBorder(new EmptyBorder(8, 10, 8, 10));

        monsterNameLabel = new JLabel("Monster");
        monsterNameLabel.setForeground(Color.WHITE);
        monsterElementLabel = new JLabel("Element: NORMAL");
        monsterElementLabel.setForeground(Color.LIGHT_GRAY);

        monsterHpText = new JLabel("HP: 0/0");
        monsterHpText.setForeground(Color.LIGHT_GRAY);
        monsterHpBar = createProgressBar(new Color(210, 60, 60), new Color(55, 25, 25));

        monsterStaText = new JLabel("STA: 0/0");
        monsterStaText.setForeground(Color.LIGHT_GRAY);
        monsterStaBar = createProgressBar(new Color(65, 145, 230), new Color(25, 40, 60));

        monsterShieldLabel = new JLabel(" ");
        monsterShieldLabel.setForeground(new Color(140, 210, 255));
        monsterEffectsLabel = new JLabel(" ");
        monsterEffectsLabel.setForeground(new Color(235, 210, 145));

        card.add(monsterNameLabel);
        card.add(monsterElementLabel);
        card.add(monsterHpText);
        card.add(monsterHpBar);
        card.add(Box.createVerticalStrut(3));
        card.add(monsterStaText);
        card.add(monsterStaBar);
        card.add(monsterShieldLabel);
        card.add(monsterEffectsLabel);

        return card;
    }

    void setup(DungeonFlow dungeonFlow, BattleFlow battleFlow) {
        this.dungeonFlow = dungeonFlow;
        this.battleFlow = battleFlow;
    }

    @Override
    void onEnter() {
        sequencer.cancel();
        battleStageCanvas.clearAnimations();
        if (dungeonFlow != null && dungeonFlow.getDungeonView() != null) {
            battleStageCanvas.setDungeonType(dungeonFlow.getDungeonView().getDungeonType());
        }
        if (battleFlow == null) {
            return;
        }
        logArea.setText("");
        continueButton.setVisible(false);
        continueButton.setEnabled(false);

BattleView initialView;
if (startedBattleFlow != battleFlow) {
    startedBattleFlow = battleFlow;
    battleFlow.startBattle();
}
initialView = battleFlow.getView();

        renderView(initialView);
        updateTurnControls();
        triggerMonsterTurnIfNeeded();
        if (battleFlow.isGameOver()) {
             showContinueButton();
}
    }

    @Override
    void onExit() {
        sequencer.cancel();
        battleStageCanvas.clearAnimations();
    }

    private void triggerMonsterTurnIfNeeded() {
        if (battleFlow == null) {
            return;
        }
        if (battleFlow.isGameOver()) {
            showContinueButton();
            return;
        }
        if (battleFlow.isAwaitingMonsterAction()) {
            disableSkillButtons();
            turnStatusLabel.setText("Enemy's Turn...");
            turnStatusLabel.setForeground(new Color(228, 76, 76));

            var monsterResult = battleFlow.executeMonsterAction();
            if (monsterResult == null) {
                renderView(battleFlow.getView());
                updateTurnControls();
                return;
            }

            sequencer.sequenceActionEvents(
                    monsterResult.getAnimationEvents(),
                    monsterResult.getReport(),
                    () -> {
                        AudioMapper.playCombatEvents(monsterResult.getAnimationEvents(), AudioService.getInstance());
                        renderView(battleFlow.getView());
                    },
                    () -> {
                        renderView(battleFlow.getView());
                        updateTurnControls();
                        triggerMonsterTurnIfNeeded();
                    }
            );
        }
    }

    private void handlePlayerAction(int slotIndex) {
        if (battleFlow == null || !battleFlow.isAwaitingPlayerAction() || sequencer.isRunning()) {
            return;
        }
        AudioService.getInstance().playButtonClick();
        disableSkillButtons();
        turnStatusLabel.setText("Hero's Turn...");
        turnStatusLabel.setForeground(Theme.SAPPHIRE);

        var playerResult = battleFlow.executePlayerAction(slotIndex);
        if (playerResult == null) {
            updateTurnControls();
            return;
        }

        sequencer.sequenceActionEvents(
                playerResult.getAnimationEvents(),
                playerResult.getReport(),
                () -> {
                    AudioMapper.playCombatEvents(playerResult.getAnimationEvents(), AudioService.getInstance());
                    renderView(battleFlow.getView());
                },
                () -> {
                    renderView(battleFlow.getView());
                    if (battleFlow.isGameOver()) {
                        showContinueButton();
                    } else if (battleFlow.isAwaitingMonsterAction()) {
                        triggerMonsterTurnIfNeeded();
                    } else {
                        updateTurnControls();
                    }
                }
        );
    }

    private void updateTurnControls() {
        if (battleFlow == null) {
            return;
        }
        if (battleFlow.isGameOver()) {
            showContinueButton();
        } else if (battleFlow.isAwaitingPlayerAction()) {
            turnStatusLabel.setText("Your Turn");
            turnStatusLabel.setForeground(Theme.SAPPHIRE);

            BattleView view = battleFlow.getView();
            List<SkillView> skills = view != null ? view.getHeroSkills() : null;
            for (int i = 0; i < skillButtons.length; i++) {
                JButton btn = skillButtons[i];
                if (skills != null && i < skills.size()) {
                SkillView sv = skills.get(i);
boolean usable = sv.canUse();
String textColor = usable ? "#FFFFFF" : "#7A8296";
btn.setText("<html><center><font color='" + textColor + "'>" + sv.getName() + "<br>(STA: " + sv.getStaCost() + ")</font></center></html>");
btn.setEnabled(usable);
btn.setOpaque(true);
btn.setBackground(usable ? Theme.BG_SKILL_ENABLED : Theme.BG_SKILL_DISABLED);
btn.setForeground(usable ? Theme.TEXT_PRIMARY : Theme.TEXT_MUTED);
btn.setBorder(Theme.createSkillSlotBorder(i, false));
btn.setVisible(true);
                } else {
                    btn.setEnabled(false);
                    btn.setVisible(false);
                }
            }
        } else {
            disableSkillButtons();
        }
    }

private void disableSkillButtons() {
    for (int i = 0; i < skillButtons.length; i++) {
        JButton btn = skillButtons[i];
        btn.setEnabled(false);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBackground(Theme.BG_SKILL_DISABLED);
        btn.setForeground(Theme.TEXT_MUTED);
        btn.setText(btn.getText().replace("#FFFFFF", "#7A8296"));
        btn.setBorder(Theme.createSkillSlotBorder(i, false));
    }
}

private void showContinueButton() {
    if (battleFlow == null || !battleFlow.isGameOver()) {
        return;
    }
    disableSkillButtons();
    for (JButton button : skillButtons) {
        button.setVisible(false);
    }
    continueButton.setEnabled(true);
    continueButton.setVisible(true);
    actionPanel.revalidate();
    actionPanel.repaint();

    if (battleFlow.isVictory()) {
        turnStatusLabel.setText("Victory!");
        turnStatusLabel.setForeground(new Color(90, 210, 120));
    } else {
        turnStatusLabel.setText("Defeat...");
        turnStatusLabel.setForeground(new Color(228, 76, 76));
    }
    renderView(battleFlow.getView());
}

    private void handleContinue() {
        sequencer.cancel();
        battleStageCanvas.clearAnimations();
        continueButton.setEnabled(false);
        if (dungeonFlow == null || battleFlow == null) {
            return;
        }
        if (battleFlow.isVictory()) {
            dungeonFlow.concludeCurrentBattle();
            if (dungeonFlow.isVictory()) {
                screenManager.showResult(dungeonFlow, true);
            } else {
                screenManager.showReward(dungeonFlow);
            }
        } else {
            dungeonFlow.concludeCurrentBattle();
            screenManager.showResult(dungeonFlow, false);
        }
    }

    private void renderView(BattleView view) {
        if (view == null) {
            return;
        }
        if (dungeonFlow != null && dungeonFlow.getDungeonRun() != null) {
            encounterHeaderLabel.setText("Floor " + dungeonFlow.getDungeonRun().getCurrentFloor()
                    + ", Encounter " + (dungeonFlow.getDungeonRun().getCurrentEncounterIndex() + 1)
                    + " of " + dungeonFlow.getDungeonRun().getTotalEncounters()
                    + " | Round " + view.getRoundNumber());
        }

        CombatantView hero = view.getHero();
        if (hero != null) {
            heroNameLabel.setText(hero.getName() + " (" + hero.getClassName() + ")");
            heroElementLabel.setText("Element: " + hero.getElement());
            updateBar(heroHpBar, heroHpText, "HP", hero.getCurrentHp(), hero.getMaxHp());
            updateBar(heroStaBar, heroStaText, "STA", hero.getCurrentSta(), hero.getMaxSta());
            heroShieldLabel.setText(hero.getShield() > 0 ? "Shield: " + hero.getShield() : " ");
            heroEffectsLabel.setText(formatEffects(hero.getActiveEffects()));

            BufferedImage portrait = AssetRegistry.getImage(resolveHeroPortraitPath(hero));
            if (portrait != null) {
                heroPortraitLabel.setIcon(new ImageIcon(portrait.getScaledInstance(64, 64, Image.SCALE_SMOOTH)));
            }
        }

        CombatantView monster = view.getMonster();
        if (monster != null) {
            monsterNameLabel.setText(monster.getName());
            monsterElementLabel.setText("Element: " + monster.getElement());
            updateBar(monsterHpBar, monsterHpText, "HP", monster.getCurrentHp(), monster.getMaxHp());
            updateBar(monsterStaBar, monsterStaText, "STA", monster.getCurrentSta(), monster.getMaxSta());
            monsterShieldLabel.setText(monster.getShield() > 0 ? "Shield: " + monster.getShield() : " ");
            monsterEffectsLabel.setText(formatEffects(monster.getActiveEffects()));
        }

        int floor = (dungeonFlow != null && dungeonFlow.getDungeonRun() != null)
                ? dungeonFlow.getDungeonRun().getCurrentFloor() : 1;
        battleStageCanvas.updateState(hero, monster, floor, battleFlow.isAwaitingPlayerAction(), battleFlow.isGameOver());

        List<String> logs = view.getEventLogs();
        if (logs != null) {
            logArea.setText(String.join("\n", logs));
            logArea.setCaretPosition(logArea.getDocument().getLength());
        }
    }

    private void updateBar(JProgressBar bar, JLabel textLabel, String prefix, int current, int max) {
        int safeMax = Math.max(1, max);
        int safeCurrent = Math.max(0, Math.min(current, safeMax));
        bar.setMaximum(safeMax);
        bar.setValue(safeCurrent);
        textLabel.setText(prefix + ": " + safeCurrent + "/" + safeMax);
    }

    private String formatEffects(List<EffectView> effects) {
        if (effects == null || effects.isEmpty()) {
            return " ";
        }
        StringBuilder sb = new StringBuilder("Effects: ");
        for (int i = 0; i < effects.size(); i++) {
            EffectView ev = effects.get(i);
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(ev.getName()).append(" (").append(ev.getDuration()).append(")");
        }
        return sb.toString();
    }

    private static String resolveHeroPortraitPath(CombatantView hero) {
        if (hero == null) {
            return "assets/heroes/warrior_portrait.png";
        }
        String cls = hero.getClassName();
        if (cls == null || cls.trim().isEmpty()) {
            cls = "warrior";
        }
        return "assets/heroes/" + cls.trim().toLowerCase() + "_portrait.png";
    }

    private JProgressBar createProgressBar(Color fg, Color bg) {
        JProgressBar bar = new JProgressBar();
        bar.setForeground(fg);
        bar.setBackground(bg);
        bar.setBorderPainted(false);
        bar.setPreferredSize(new Dimension(280, 12));
        bar.setMaximumSize(new Dimension(320, 12));
        bar.setAlignmentX(Component.LEFT_ALIGNMENT);
        return bar;
    }
}
