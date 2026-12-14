package ui.screens;

import core.Config;
import ui.action.MenuAction;
import ui.components.MenuButton;

/**
 * Predstavuje obrazovku po skonceni hry.
 */
public class GameOverScreen extends MenuScreen {

    /**
     * Vytvori game over menu s moznostou restartu alebo navratu do menu.
     */
    public GameOverScreen() {
        super("Game Over", "Wanna try again? ");

        int buttonWidth = 280;
        int buttonHeight = 60;
        int buttonX = (Config.getScreenWidth() - buttonWidth) / 2;

        this.addButton(new MenuButton(buttonX, 330, buttonWidth, buttonHeight, "Retry", MenuAction.restartGame()));
        this.addButton(new MenuButton(buttonX, 410, buttonWidth, buttonHeight, "Menu", MenuAction.backToMainMenu()));
        this.addButton(new MenuButton(buttonX, 490, buttonWidth, buttonHeight, "Quit", MenuAction.quit()));
    }
}
