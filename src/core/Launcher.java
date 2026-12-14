package core;

import javax.swing.JFrame;

import ui.GamePanel;

/**
 * Spusta desktopovu verziu hry a inicializuje Swing okno.
 */
public class Launcher {
    /**
     * Spusti aplikaciu.
     */
    void main() {
        Launcher.createAndShowGame();
    }

    /**
     * Vytvori okno hry a spusti hernu slucku.
     */
    private static void createAndShowGame() {
        JFrame window = new JFrame("DualShift");
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setResizable(false);

        GamePanel gamePanel = new GamePanel();
        window.add(gamePanel);
        window.pack();

        window.setLocationRelativeTo(null);
        window.setVisible(true);

        GameLoop gameLoop = new GameLoop(gamePanel);
        gameLoop.start();
    }
}
