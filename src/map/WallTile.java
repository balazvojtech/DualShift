package map;

import java.awt.Color;
import java.awt.Graphics2D;
import core.Config;
import ui.GamePanel;

/**
 * Reprezentuje klasicku pevnu stenu.
 */
public class WallTile extends Tile {

    /**
     * Vykresli pevnu stenu s jednoduchym svetelnym lemom.
     *
     * @param g2 graficky kontext pre kreslenie
     * @param x pozicia tile-u na osi X
     * @param y pozicia tile-u na osi Y
     * @param panel panel s informaciou o aktivnej dimenzii
     */
    @Override
    public void draw(Graphics2D g2, int x, int y, GamePanel panel) {
        int tileSize = Config.getTileSize();

        g2.setColor(new Color(62, 64, 72));
        g2.fillRect(x, y, tileSize, tileSize);

        g2.setColor(new Color(105, 108, 118));
        g2.drawRect(x, y, tileSize - 1, tileSize - 1);
    }

    /**
     * Oznaci stenu ako nepriechodnu.
     *
     * @param panel panel s informaciou o aktivnej dimenzii
     * @return vzdy true
     */
    @Override
    public boolean isSolid(GamePanel panel) {
        return true;
    }
}
