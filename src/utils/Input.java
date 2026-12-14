package utils;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

/**
 * Eviduje stav stlacenych klaves pre herny loop.
 */
public class Input implements KeyListener {
    private final boolean[] keys;

    /**
     * Vytvori novy vstup z klavesnice.
     */
    public Input() {
        this.keys = new boolean[512];
    }

    /**
     * Zisti, ci je klaves prave drzana.
     *
     * @param keyCode kod klavesu z KeyEvent
     * @return true ak je klaves aktivna
     */
    public boolean isKeyDown(int keyCode) {
        if (keyCode >= 0 && keyCode < this.keys.length) {
            return this.keys[keyCode];
        }
        return false;
    }

    /**
     * Zaznamena stlacenie klavesu.
     *
     * @param e udalost klavesnice
     */
    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        if (code >= 0 && code < this.keys.length) {
            this.keys[code] = true;
        }
    }

    /**
     * Zaznamena uvolnenie klavesu.
     *
     * @param e udalost klavesnice
     */
    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();
        if (code >= 0 && code < this.keys.length) {
            this.keys[code] = false;
        }
    }

    /**
     * Ignoruje textovy vstup, hra pouziva iba key pressed a released.
     *
     * @param e udalost klavesnice
     */
    @Override
    public void keyTyped(KeyEvent e) {
    }
}
