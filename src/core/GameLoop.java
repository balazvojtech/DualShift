package core;

import ui.GamePanel;

/**
 * Jednoducha herna slucka, ktora cieli na 60 obnoveni za sekundu.
 */
public class GameLoop implements Runnable {
    private static final int FPS = 60;
    private static final long FRAME_TIME = 1000L / FPS;

    private final GamePanel gamePanel;
    private boolean running;

    /**
     * Vytvori novu hernu slucku pre zadany panel.
     *
     * @param gamePanel panel, ktory sa ma aktualizovat a prekreslovat
     */
    public GameLoop(GamePanel gamePanel) {
        this.gamePanel = gamePanel;
        this.running = false;
    }

    /**
     * Spusti hernu slucku v samostatnom vlakne.
     */
    public void start() {
        this.running = true;
        Thread gameThread = new Thread(this, "dualshift-game-loop");
        gameThread.setDaemon(true);
        gameThread.start();
    }

    /**
     * Opakovane updatuje a prekresluje hru.
     */
    @Override
    public void run() {
        while (this.running) {
            this.gamePanel.update();
            this.gamePanel.repaint();
            this.waitForNextFrame();
        }
    }

    /**
     * Kratko uspi vlakno pred dalsim framom.
     */
    private void waitForNextFrame() {
        try {
            Thread.sleep(FRAME_TIME);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            this.running = false;
        }
    }
}
