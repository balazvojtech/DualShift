package map;

import java.awt.Color;
import java.awt.Graphics2D;

import core.Config;
import game.Dimension;
import ui.GamePanel;

/**
 * Reprezentuje hernu mapu ako mriezku tile-ov.
 */
public class GridMap {
    private final Tile[][] tiles;
    private final int width;
    private final int height;

    /**
     * Vytvori mapu nacitanim jedineho mapoveho suboru projektu.
     */
    public GridMap() {
        MapLoader loader = new MapLoader();
        int[][] data = loader.loadMap();
        this.height = data.length;
        this.width = data[0].length;
        this.tiles = new Tile[this.height][this.width];
        this.initMap(data);
    }

    /**
     * Naplni mriezku konkretnymi tile objektmi podla ciselnej reprezentacie mapy.
     *
     * @param data dvojrozmerne pole nacitanych tile hodnot
     */
    private void initMap(int[][] data) {
        for (int i = 0; i < this.height; i++) {
            for (int j = 0; j < this.width; j++) {
                switch (data[i][j]) {
                    case 1:
                        this.tiles[i][j] = new WallTile();
                        break;
                    case 2:
                        this.tiles[i][j] = new PhaseWallTile(Dimension.NORMAL, new Color(150, 0, 255));
                        break;
                    case 3:
                        this.tiles[i][j] = new PhaseWallTile(Dimension.SHIFTED, Color.RED);
                        break;
                    default:
                        this.tiles[i][j] = new FloorTile();
                        break;
                }
            }
        }
    }

    /**
     * Zisti, ci sa na danej svetovej pozicii nachadza nepriechodny tile.
     *
     * @param worldX svetova pozicia X
     * @param worldY svetova pozicia Y
     * @param panel panel s informaciou o aktivnej dimenzii
     * @return true ak bod koliduje so stenou
     */
    public boolean isWallAt(float worldX, float worldY, GamePanel panel) {
        int col = (int)(worldX / Config.getTileSize());
        int row = (int)(worldY / Config.getTileSize());
        if (row < 0 || row >= this.height || col < 0 || col >= this.width) {
            return true;
        }
        return this.tiles[row][col].isSolid(panel);
    }

    /**
     * Vykresli celu mapu aj jemne neonove prekrytie aktivnej dimenzie.
     *
     * @param g2 graficky kontext pre kreslenie
     * @param panel panel s informaciou o aktivnej dimenzii
     */
    public void draw(Graphics2D g2, GamePanel panel) {
        for (int i = 0; i < this.height; i++) {
            for (int j = 0; j < this.width; j++) {
                this.tiles[i][j].draw(g2, j * Config.getTileSize(), i * Config.getTileSize(), panel);
            }
        }

        this.drawDimensionShade(g2, panel);
    }

    /**
     * Overi, ci je konkretny tile priechodny pre hladanie cesty.
     *
     * @param row riadok tile-u
     * @param col stlpec tile-u
     * @param panel panel s informaciou o aktivnej dimenzii
     * @return true ak je tile priechodny
     */
    public boolean isWalkableTile(int row, int col, GamePanel panel) {
        if (row < 0 || row >= this.height || col < 0 || col >= this.width) {
            return false;
        }
        return !this.tiles[row][col].isSolid(panel);
    }

    /**
     * Vrati sirku mapy v tile-och.
     *
     * @return pocet stlpcov mapy
     */
    public int getWidth() {
        return this.width;
    }

    /**
     * Vrati vysku mapy v tile-och.
     *
     * @return pocet riadkov mapy
     */
    public int getHeight() {
        return this.height;
    }

    /**
     * Vrati pevnu velkost mapy v tile-och.
     *
     * @return sirka aj vyska mapy
     */
    public static int getMapSize() {
        return MapLoader.getMapSize();
    }

    /**
     * Vykresli jemne farebne prekrytie podla aktivnej dimenzie.
     *
     * @param g2 graficky kontext pre kreslenie
     * @param panel panel s aktualnou dimenziou
     */
    private void drawDimensionShade(Graphics2D g2, GamePanel panel) {
        int mapPixelWidth = this.width * Config.getTileSize();
        int mapPixelHeight = this.height * Config.getTileSize();
        Color accent = panel.getCurrentDimension() == Dimension.NORMAL
                ? new Color(0, 255, 255, 18)
                : new Color(255, 80, 160, 20);

        g2.setColor(accent);
        g2.fillRect(0, 0, mapPixelWidth, mapPixelHeight);

        g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 60));
        g2.drawRect(0, 0, mapPixelWidth - 1, mapPixelHeight - 1);
    }
}
