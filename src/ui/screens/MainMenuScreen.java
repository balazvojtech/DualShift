package ui.screens;

import core.Config;
import ui.action.MenuAction;
import ui.components.MenuButton;

/**
 * Predstavuje hlavne menu hry.
 */
public class MainMenuScreen extends MenuScreen {

    /**
     * Vytvori hlavne menu s tlacidlami pre start a ukoncenie hry.
     */
    public MainMenuScreen() {
        super("DualShift", "Vampire survivor from Temu. ");

        int buttonWidth = 260;
        int buttonHeight = 60;
        int buttonX = (Config.getScreenWidth() - buttonWidth) / 2;

        this.addButton(new MenuButton(buttonX, 320, buttonWidth, buttonHeight, "Play", MenuAction.startGame()));
        this.addButton(new MenuButton(buttonX, 400, buttonWidth, buttonHeight, "Quit", MenuAction.quit()));
    }
}
