package ui.components;

import ui.action.MenuAction;

import java.awt.Rectangle;

/**
 * Uchovava text, poziciu a akciu jedneho Swing tlacidla v menu.
 */
public class MenuButton {
    private final Rectangle bounds;
    private final String label;
    private final MenuAction action;

    /**
     * Vytvori nove tlacidlo s textom a akciou.
     *
     * @param x horizontalna pozicia tlacidla
     * @param y vertikalna pozicia tlacidla
     * @param width sirka tlacidla
     * @param height vyska tlacidla
     * @param label text zobrazeny na tlacidle
     * @param action akcia vyvolana po kliknuti
     */
    public MenuButton(int x, int y, int width, int height, String label, MenuAction action) {
        this.bounds = new Rectangle(x, y, width, height);
        this.label = label;
        this.action = action;
    }

    /**
     * Vrati poziciu a velkost tlacidla.
     *
     * @return obdlznik s hranicami tlacidla
     */
    public Rectangle getBounds() {
        return this.bounds;
    }

    /**
     * Vrati text zobrazeny na tlacidle.
     *
     * @return text tlacidla
     */
    public String getLabel() {
        return this.label;
    }

    /**
     * Vrati akciu priradenu tomuto tlacidlu.
     *
     * @return akcia menu po kliknuti
     */
    public MenuAction getAction() {
        return this.action;
    }

}
