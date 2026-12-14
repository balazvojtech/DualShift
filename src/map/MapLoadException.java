package map;

/**
 * Vynimka pre chyby pri nacitani mapy.
 */
public class MapLoadException extends RuntimeException {
    /**
     * Vytvori vynimku so spravou.
     *
     * @param message popis chyby
     */
    public MapLoadException(String message) {
        super(message);
    }

    /**
     * Vytvori vynimku so spravou a povodnou chybou.
     *
     * @param message popis chyby
     * @param cause povodna chyba
     */
    public MapLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}
