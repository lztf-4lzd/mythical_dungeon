package source.presentation.gui.screen;

import source.presentation.gui.audio.AudioService;
import source.application.flow.BattleFlow;
import source.application.flow.DungeonFlow;
import source.application.flow.GameFlow;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;

public class ScreenManager {

    private GameFlow gameFlow;

    private JPanel container;

    private CardLayout cardLayout;

    private MenuScreen mainMenuScreen;
    private NameScreen nameEntryScreen;
    private ClassScreen classSelectionScreen;
    private DungeonScreen dungeonSelectScreen;
    private SkillScreen skillSelectScreen;
    private BattleScreen battleScreen;
    private RewardScreen rewardScreen;
    private ResultScreen resultScreen;
    private SettingsScreen settingsScreen;

    private Screen currentScreen;

    private boolean lastResultIsVictory;

    private DungeonFlow activeDungeonFlow;

    @SuppressWarnings("this-escape")
    public ScreenManager(JFrame frame, GameFlow gameFlow) {
        java.awt.Container contentPane = frame != null ? frame.getContentPane() : new JPanel();
        if (gameFlow == null) {
            throw new IllegalArgumentException("GameFlow cannot be null.");
        }
        this.gameFlow = gameFlow;
        this.cardLayout = new CardLayout();
        this.container = new JPanel(cardLayout);

        contentPane.setLayout(new BorderLayout());
        contentPane.add(container, BorderLayout.CENTER);

        initScreens();
    }

    private void initScreens() {
        mainMenuScreen = new MenuScreen(this, gameFlow);
        nameEntryScreen = new NameScreen(this, gameFlow);
        classSelectionScreen = new ClassScreen(this, gameFlow);
        dungeonSelectScreen = new DungeonScreen(this, gameFlow);
        skillSelectScreen = new SkillScreen(this, gameFlow);
        battleScreen = new BattleScreen(this);
        rewardScreen = new RewardScreen(this);
        resultScreen = new ResultScreen(this,gameFlow);
        settingsScreen = new SettingsScreen(this);

        container.add(mainMenuScreen, "MAIN_MENU");
        container.add(nameEntryScreen, "NAME_ENTRY");
        container.add(classSelectionScreen, "CLASS_SELECTION");
        container.add(dungeonSelectScreen, "DUNGEON_SELECT");
        container.add(skillSelectScreen, "SKILL_SELECT");
        container.add(battleScreen, "BATTLE");
        container.add(rewardScreen, "REWARD");
        container.add(resultScreen, "RESULT");
        container.add(settingsScreen, "SETTINGS");
    }

    private void transitionTo(Screen nextScreen, String cardName) {
        if (nextScreen == null) {
            return;
        }
        if (currentScreen != null) {
            currentScreen.onExit();
        }
        currentScreen = nextScreen;
        nextScreen.onEnter();
        cardLayout.show(container, cardName);
        container.revalidate();
        container.repaint();

    }

    public void showMainMenu() {
        this.activeDungeonFlow = null;
        transitionTo(mainMenuScreen, "MAIN_MENU");
    }

    void showNameEntry() {
        this.activeDungeonFlow = null;
        transitionTo(nameEntryScreen, "NAME_ENTRY");
    }

    void showClassSelection() {
        this.activeDungeonFlow = null;
        transitionTo(classSelectionScreen, "CLASS_SELECTION");
    }

    void showDungeonSelect() {
        this.activeDungeonFlow = null;
        transitionTo(dungeonSelectScreen, "DUNGEON_SELECT");
    }

    void showSkillSelect(DungeonFlow dungeonFlow, boolean isCampfire) {
        this.activeDungeonFlow = dungeonFlow;
        skillSelectScreen.setup(dungeonFlow, isCampfire);
        transitionTo(skillSelectScreen, "SKILL_SELECT");
    }

    void showBattle(DungeonFlow dungeonFlow, BattleFlow battleFlow) {
        this.activeDungeonFlow = dungeonFlow;
        battleScreen.setup(dungeonFlow, battleFlow);
        transitionTo(battleScreen, "BATTLE");
    }

    void showReward(DungeonFlow dungeonFlow) {
        this.activeDungeonFlow = dungeonFlow;
        rewardScreen.setup(dungeonFlow);
        transitionTo(rewardScreen, "REWARD");
    }

    void showResult(DungeonFlow dungeonFlow, boolean isVictory) {
        this.activeDungeonFlow = dungeonFlow;
        this.lastResultIsVictory = isVictory;
        resultScreen.setup(dungeonFlow, isVictory);
        transitionTo(resultScreen, "RESULT");
    }

    void showSettings() {
        transitionTo(settingsScreen, "SETTINGS");
    }
}
