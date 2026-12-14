package core;

/**
 * Uchovava spolocne konstanty pouzivane napriec hrou.
 */
public final class Config {
    private static final int TILE_SIZE = 48;
    private static final int SCREEN_WIDTH = 1400;
    private static final int SCREEN_HEIGHT = 800;

    /**
     * Vrati velkost jedneho dielika mapy v pixeloch.
     *
     * @return velkost jedneho tile-u
     */
    public static int getTileSize() {
        return TILE_SIZE;
    }

    /**
     * Vrati sirku herneho okna.
     *
     * @return sirka okna v pixeloch
     */
    public static int getScreenWidth() {
        return SCREEN_WIDTH;
    }

    /**
     * Vrati vysku herneho okna.
     *
     * @return vyska okna v pixeloch
     */
    public static int getScreenHeight() {
        return SCREEN_HEIGHT;
    }
}
