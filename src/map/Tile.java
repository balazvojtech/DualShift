package map;

import java.awt.Graphics2D;
import ui.GamePanel;

/**
 * Predstavuje jeden vykreslitelny a kolizny tile na mape.
 */
public abstract class Tile {
    /**
     * Vykresli tile na zadanej pozicii mapy.
     *
     * @param g2 graficky kontext pre kreslenie
     * @param x pozicia tile-u na osi X
     * @param y pozicia tile-u na osi Y
     * @param panel panel s informaciou o aktivnej dimenzii
     */
    public abstract void draw(Graphics2D g2, int x, int y, GamePanel panel);

    /**
     * Zisti, ci je tile v aktualnej dimenzii pevny.
     *
     * @param panel panel s informaciou o aktivnej dimenzii
     * @return true ak tile blokuje pohyb
     */
    public abstract boolean isSolid(GamePanel panel);
}
