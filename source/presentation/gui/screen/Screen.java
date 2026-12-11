package source.presentation.gui.screen;

import javax.swing.JPanel;

abstract class Screen extends JPanel {
    private static final long serialVersionUID = 1L;

    Screen() {
        super();
        setDoubleBuffered(true);
        setOpaque(true);
    }

    void onEnter() {

    }

    void onExit() {

    }
}
