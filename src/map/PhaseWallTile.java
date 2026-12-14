package map;

import java.awt.Color;
import java.awt.Graphics2D;
import core.Config;
import ui.GamePanel;
import game.Dimension;

/**
 * Reprezentuje stenu, ktora je pevna iba v jednej dimenzii.
 */
public class PhaseWallTile extends Tile {
    private final Dimension solidDimension;
    private final Color color;

    /**
     * Vytvori novu dimenzionalnu stenu.
     *
     * @param solidDimension dimenzia, v ktorej je stena pevna
     * @param color zakladna farba steny
     */
    public PhaseWallTile(Dimension solidDimension, Color color) {
        this.solidDimension = solidDimension;
        this.color = color;
    }

    /**
     * Vykresli plnu alebo duchovitu verziu steny podla aktivnej dimenzie.
     *
     * @param g2 graficky kontext pre kreslenie
     * @param x pozicia tile-u na osi X
     * @param y pozicia tile-u na osi Y
     * @param panel panel s informaciou o aktivnej dimenzii
     */
    @Override
    public void draw(Graphics2D g2, int x, int y, GamePanel panel) {
        int tileSize = Config.getTileSize();

        if (panel.getCurrentDimension() == this.solidDimension) {
            g2.setColor(this.color);
            g2.fillRect(x, y, tileSize, tileSize);
        } else {
            g2.setColor(new Color(this.color.getRed(), this.color.getGreen(), this.color.getBlue(), 80));
            g2.drawRect(x, y, tileSize - 1, tileSize - 1);
        }
    }

    /**
     * Vrati, ci je stena pevna v aktualnej dimenzii.
     *
     * @param panel panel s informaciou o aktivnej dimenzii
     * @return true ak aktivna dimenzia zodpoveda pevnej stene
     */
    @Override
    public boolean isSolid(GamePanel panel) {
        return panel.getCurrentDimension() == this.solidDimension;
    }

}
