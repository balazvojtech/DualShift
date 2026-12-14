package core;

import java.awt.Graphics2D;

/**
 * Definuje objekt, ktory vie vykreslit sam seba do sceny.
 */
public interface Drawable {
    /**
     * Vykresli objekt do zadaneho grafickeho kontextu.
     *
     * @param g2 graficky kontext pre kreslenie
     */
    void draw(Graphics2D g2);
}
