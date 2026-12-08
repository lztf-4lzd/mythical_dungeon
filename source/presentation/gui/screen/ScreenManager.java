package source.presentation.gui.screen;

import source.presentation.gui.audio.AudioService;
import source.application.flow.BattleFlow;
import source.application.flow.DungeonFlow;
import source.application.flow.GameFlow;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;

/**
 * Điều phối điều hướng và chuyển tiếp giữa các màn hình trong cửa sổ ứng dụng Swing bằng {@link CardLayout}.
 * Người phụ trách: Thành viên 5 (Hệ thống Hoạt ảnh Animation & Màn hình Game)
 */
public class ScreenManager {
    /** Luồng điều phối trò chơi trung tâm. */
    private GameFlow gameFlow;
    /** Khung chứa các thẻ màn hình. */
    private JPanel container;
    /** Bộ bố cục thẻ quản lý việc lật màn hình. */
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
    /** Màn hình đang hiển thị hiện tại. */
    private Screen currentScreen;
    /** Cờ ghi nhớ kết quả thắng/thua gần nhất để phát nhạc nền kết quả phù hợp. */
    private boolean lastResultIsVictory;
    /** Luồng hầm ngục đang hoạt động (nếu người chơi đang trong chuyến thám hiểm). */
    private DungeonFlow activeDungeonFlow;

    /**
     * Khởi tạo bộ quản lý màn hình gắn vào cửa sổ {@link JFrame}.
     *
     * @param frame cửa sổ Swing chính
     * @param gameFlow luồng trò chơi
     */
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

    /** Khởi tạo toàn bộ các màn hình con và đăng ký vào {@link CardLayout}. */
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

    /** Thực hiện chuyển tiếp vòng đời giữa màn hình cũ và màn hình mới, đồng thời đồng bộ nhạc nền. */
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
        // Đồng bộ nhạc nền qua AudioService theo cardName và lastResultIsVictory nếu cần
    }

    /** Hiển thị màn hình menu chính. */
    public void showMainMenu() {
        this.activeDungeonFlow = null;
        transitionTo(mainMenuScreen, "MAIN_MENU");
    }

    /** Hiển thị màn hình nhập tên nhân vật. */
    void showNameEntry() {
        this.activeDungeonFlow = null;
        transitionTo(nameEntryScreen, "NAME_ENTRY");
    }

    /** Hiển thị màn hình chọn lớp nhân vật. */
    void showClassSelection() {
        this.activeDungeonFlow = null;
        transitionTo(classSelectionScreen, "CLASS_SELECTION");
    }

    /** Hiển thị màn hình chọn hầm ngục phe phái. */
    void showDungeonSelect() {
        this.activeDungeonFlow = null;
        transitionTo(dungeonSelectScreen, "DUNGEON_SELECT");
    }

    /** Hiển thị màn hình chọn bộ kỹ năng (đầu chuyến đi hoặc tại lửa trại). */
    void showSkillSelect(DungeonFlow dungeonFlow, boolean isCampfire) {
        this.activeDungeonFlow = dungeonFlow;
        skillSelectScreen.setup(dungeonFlow, isCampfire);
        transitionTo(skillSelectScreen, "SKILL_SELECT");
    }

    /** Hiển thị màn hình chiến đấu. */
    void showBattle(DungeonFlow dungeonFlow, BattleFlow battleFlow) {
        this.activeDungeonFlow = dungeonFlow;
        battleScreen.setup(dungeonFlow, battleFlow);
        transitionTo(battleScreen, "BATTLE");
    }

    /** Hiển thị màn hình phần thưởng giữa các trận chạm trán. */
    void showReward(DungeonFlow dungeonFlow) {
        this.activeDungeonFlow = dungeonFlow;
        rewardScreen.setup(dungeonFlow);
        transitionTo(rewardScreen, "REWARD");
    }

    /** Hiển thị màn hình kết quả cuối chuyến thám hiểm. */
    void showResult(DungeonFlow dungeonFlow, boolean isVictory) {
        this.activeDungeonFlow = dungeonFlow;
        this.lastResultIsVictory = isVictory;
        resultScreen.setup(dungeonFlow, isVictory);
        transitionTo(resultScreen, "RESULT");
    }

    /** Hiển thị màn hình cài đặt âm thanh. */
    void showSettings() {
        transitionTo(settingsScreen, "SETTINGS");
    }
}