package map;

import java.io.InputStream;
import java.util.Scanner;

/**
 * Nacita jedinu mapu projektu zo zdrojoveho suboru a overi jej rozmery.
 */
public class MapLoader {
    private static final String MAP_RESOURCE_PATH = "/map/levels/level1.txt";
    private static final int MAP_SIZE = 50;

    /**
     * Nacita pevne definovanu mapu 50x50 zo zdrojov aplikacie.
     *
     * @return dvojrozmerne pole s mapovymi datami
     */
    public int[][] loadMap() {
        InputStream is = this.getClass().getResourceAsStream(MAP_RESOURCE_PATH);

        if (is == null) {
            throw new MapLoadException("Subor s mapou nebol najdeny: " + MAP_RESOURCE_PATH);
        }

        try (Scanner sc = new Scanner(is)) {
            if (!sc.hasNextInt()) {
                throw new MapLoadException("Mapa nema validnu hlavicku.");
            }

            int width = sc.nextInt();
            int height = sc.nextInt();

            if (width != MAP_SIZE || height != MAP_SIZE) {
                throw new MapLoadException("Mapa musi mat presne rozmery 50x50.");
            }

            int[][] mapData = new int[height][width];

            for (int i = 0; i < height; i++) {
                for (int j = 0; j < width; j++) {
                    if (!sc.hasNextInt()) {
                        throw new MapLoadException("Mapa nema dost dat.");
                    }

                    mapData[i][j] = sc.nextInt();
                }
            }

            return mapData;
        } catch (MapLoadException exception) {
            throw exception;
        } catch (Exception e) {
            throw new MapLoadException("Chyba pri parsovani mapy level1.txt: " + e.getMessage(), e);
        }
    }

    /**
     * Vrati pevnu velkost strany mapy.
     *
     * @return pocet tile-ov na sirku aj vysku
     */
    public static int getMapSize() {
        return MAP_SIZE;
    }
}
