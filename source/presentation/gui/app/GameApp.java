package source.presentation.gui.app;
import source.application.flow.GameFlow;
import source.presentation.gui.screen.ScreenManager;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.Dimension;

public class GameApp {

    private static final String APP_TITLE = "Epic Turn-Based RPG";

    private static final int DEFAULT_WIDTH = 960;

    private static final int DEFAULT_HEIGHT = 640;

    private void start() {
        JFrame frame = new JFrame(APP_TITLE);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(800, 560));
        frame.setSize(DEFAULT_WIDTH, DEFAULT_HEIGHT);
        frame.setLocationRelativeTo(null);

        GameFlow gameFlow = new GameFlow();
        ScreenManager screenManager = new ScreenManager(frame, gameFlow);
        screenManager.showMainMenu();

        frame.setVisible(true);
    }

    public static void launch() {
        SwingUtilities.invokeLater(() -> new GameApp().start());
    }
}
