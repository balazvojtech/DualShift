package ui.screens;

import ui.components.MenuButton;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.util.ArrayList;

/**
 * Predstavuje zakladnu obrazovku menu s titulkom, podtitulkom a zoznamom tlacidiel.
 */
public abstract class MenuScreen {
    private final String title;
    private final String subtitle;
    private final ArrayList<MenuButton> buttons;

    /**
     * Vytvori novu menu obrazovku.
     *
     * @param title hlavny titulok obrazovky
     * @param subtitle doplnujuci text pod titulkom
     */
    protected MenuScreen(String title, String subtitle) {
        this.title = title;
        this.subtitle = subtitle;
        this.buttons = new ArrayList<>();
    }

    /**
     * Prida nove tlacidlo do obrazovky.
     *
     * @param button instancia tlacidla
     */
    protected void addButton(MenuButton button) {
        this.buttons.add(button);
    }

    /**
     * Vykresli menu pozadie a titulky.
     *
     * @param g2 graficky kontext pre kreslenie
     * @param screenWidth sirka okna
     * @param screenHeight vyska okna
     */
    public void draw(Graphics2D g2, int screenWidth, int screenHeight) {
        g2.setColor(new Color(10, 10, 14));
        g2.fillRect(0, 0, screenWidth, screenHeight);

        g2.setColor(new Color(0, 255, 255, 18));
        for (int x = 0; x < screenWidth; x += 48) {
            g2.drawLine(x, 0, x, screenHeight);
        }

        for (int y = 0; y < screenHeight; y += 48) {
            g2.drawLine(0, y, screenWidth, y);
        }

        g2.setColor(new Color(18, 22, 34, 235));
        g2.fillRect(220, 120, screenWidth - 440, screenHeight - 240);

        g2.setColor(new Color(65, 235, 255));
        g2.drawRect(220, 120, screenWidth - 440, screenHeight - 240);

        g2.setColor(new Color(65, 235, 255));
        g2.setFont(new Font("Monospaced", Font.BOLD, 44));
        g2.drawString(this.title, 260, 200);

        g2.setColor(new Color(210, 210, 220));
        g2.setFont(new Font("Monospaced", Font.PLAIN, 18));
        g2.drawString(this.subtitle, 260, 232);

    }

    /**
     * Vrati tlacidla, ktore sa maju pridat do panelu
     *
     * @return zoznam tlacidiel aktualnej obrazovky
     */
    public ArrayList<MenuButton> getButtons() {
        return this.buttons;
    }

}
