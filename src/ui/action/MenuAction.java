package ui.action;

/**
 * Zapuzdruje jednu akciu vyvolanu z menu.
 */
public class MenuAction {
    private final MenuActionType type;

    /**
     * Vytvori novu akciu menu.
     *
     * @param type typ pozadovanej akcie
     */
    private MenuAction(MenuActionType type) {
        this.type = type;
    }

    /**
     * Vytvori akciu pre spustenie novej hry.
     *
     * @return instancia akcie pre start hry
     */
    public static MenuAction startGame() {
        return new MenuAction(MenuActionType.START_GAME);
    }

    /**
     * Vytvori akciu pre restart aktualnej hry.
     *
     * @return instancia akcie pre restart hry
     */
    public static MenuAction restartGame() {
        return new MenuAction(MenuActionType.RESTART_GAME);
    }

    /**
     * Vytvori akciu pre navrat do hlavneho menu.
     *
     * @return instancia akcie pre menu
     */
    public static MenuAction backToMainMenu() {
        return new MenuAction(MenuActionType.BACK_TO_MAIN_MENU);
    }

    /**
     * Vytvori akciu pre ukoncenie aplikacie.
     *
     * @return instancia akcie pre ukoncenie
     */
    public static MenuAction quit() {
        return new MenuAction(MenuActionType.QUIT);
    }

    /**
     * Vrati typ akcie, ktory sa ma vykonat.
     *
     * @return typ akcie menu
     */
    public MenuActionType getType() {
        return this.type;
    }
}
