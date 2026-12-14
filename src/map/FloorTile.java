package map;

import java.awt.Color;
import java.awt.Graphics2D;
import core.Config;
import ui.GamePanel;

/**
 * Reprezentuje priechodny podlahovy tile.
 */
public class FloorTile extends Tile {

    /**
     * Vykresli tmavu neonovu podlahu s jemnou mriezkou.
     *
     * @param g2 graficky kontext pre kreslenie
     * @param x pozicia tile-u na osi X
     * @param y pozicia tile-u na osi Y
     * @param panel panel s informaciou o aktivnej dimenzii
     */
    @Override
    public void draw(Graphics2D g2, int x, int y, GamePanel panel) {
        int tileSize = Config.getTileSize();

        g2.setColor(new Color(30, 30, 34));
        g2.fillRect(x, y, tileSize, tileSize);

        g2.setColor(new Color(45, 48, 54));
        g2.drawRect(x, y, tileSize - 1, tileSize - 1);
    }

    /**
     * Oznaci podlahu ako priechodny tile.
     *
     * @param panel panel s informaciou o aktivnej dimenzii
     * @return vzdy false
     */
    @Override
    public boolean isSolid(GamePanel panel) {
        return false;
    }
}
