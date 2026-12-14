package core;

import game.Game;

/**
 * Definuje objekt, ktory vie spracovat jeden herny update.
 */
public interface Updatable {
    /**
     * Aktualizuje stav objektu na zaklade aktualneho stavu sveta.
     *
     * @param game hra s pristupom k svetu a vstupu
     */
    void update(Game game);
}
