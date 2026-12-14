package ui;

import core.Config;
import game.Dimension;
import game.Game;
import game.GameState;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.plaf.basic.BasicButtonUI;

import ui.screens.GameOverScreen;
import ui.screens.MainMenuScreen;
import ui.action.MenuAction;
import ui.components.MenuButton;
import ui.screens.MenuScreen;
import utils.Input;

/**
 * Predstavuje hlavny vykreslovaci panel a prepina medzi menu a hrou.
 */
public class GamePanel extends JPanel {
    private final Input input;
    private GameState gameState;
    private Game game;
    private MenuScreen currentMenuScreen;
    private Dimension dimension;
    private final ArrayList<JButton> menuButtons;

    /**
     * Vytvori panel hry, pripravi vstup a zobrazi hlavne menu.
     */
    public GamePanel() {
        this.setPreferredSize(new java.awt.Dimension(Config.getScreenWidth(), Config.getScreenHeight()));
        this.setBackground(Color.BLACK);
        this.setDoubleBuffered(true);
        this.setLayout(null);

        this.input = new Input();
        this.menuButtons = new ArrayList<>();
        this.addKeyListener(this.input);
        this.addMouseListener(new MouseAdapter() {
            /**
     * Posle kliknutie do level-up menu pocas hry.
             *
             * @param e mysia udalost s poziciou kliknutia
             */
            @Override
            public void mousePressed(MouseEvent e) {
                GamePanel.this.handleGameClick(e.getX(), e.getY());
                GamePanel.this.requestFocusInWindow();
            }
        });
        this.setFocusable(true);

        this.gameState = GameState.MAIN_MENU;
        this.game = null;
        this.currentMenuScreen = new MainMenuScreen();
        this.dimension = Dimension.NORMAL;
        this.showMenuButtons();
    }

    /**
     * Vrati aktivnu dimenziu sveta.
     *
     * @return aktualna dimenzia
     */
    public Dimension getCurrentDimension() {
        return this.dimension;
    }

    /**
     * Spracuje jeden update panelu alebo aktivnej hry.
     */
    public void update() {
        if (this.gameState != GameState.PLAYING || this.game == null) {
            return;
        }

        this.game.update(this.input, this);
        if (this.game.isGameOver()) {
            this.gameState = GameState.GAME_OVER;
            this.currentMenuScreen = new GameOverScreen();
            this.showMenuButtons();
        }
    }

    /**
     * Prepne dimenziu iba vtedy, ak po prepnuti hrac neostane zaseknuty v stene.
     */
    public void switchDimension() {
        if (this.game == null) {
            return;
        }

        Dimension original = this.dimension;

        this.dimension = original == Dimension.NORMAL ? Dimension.SHIFTED : Dimension.NORMAL;

        if (this.game.getPlayer().checkCurrentCollision(this.game.getMap(), this)) {
            this.dimension = original;
        }
    }

    /**
     * Vykresli menu alebo aktivnu hru spolu s pozadim panelu.
     *
     * @param g graficky kontext panelu
     */
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D)g.create();
        this.drawBackground(g2);

        if (this.gameState == GameState.PLAYING && this.game != null) {
            this.game.draw(g2, this);
        } else if (this.currentMenuScreen != null) {
            this.currentMenuScreen.draw(g2, Config.getScreenWidth(), Config.getScreenHeight());
        }

        g2.dispose();
    }

    /**
     * Spracuje kliknutie do hry. Menu tlacidla riesia vlastne listenery.
     *
     * @param mouseX horizontalna pozicia kurzora
     * @param mouseY vertikalna pozicia kurzora
     */
    private void handleGameClick(int mouseX, int mouseY) {
        if (this.gameState == GameState.PLAYING && this.game != null) {
            this.game.clickLevelMenu(mouseX, mouseY);
        }
    }

    /**
     * Vykona logiku zvolenej menu akcie.
     *
     * @param action zvolena akcia menu
     */
    private void handleMenuAction(MenuAction action) {
        switch (action.getType()) {
            case START_GAME, RESTART_GAME:
                this.startGame();
                break;
            case BACK_TO_MAIN_MENU:
                this.showMainMenu();
                break;
            case QUIT:
                System.exit(0);
                break;
            default:
                break;
        }
    }

    /**
     * Vytvori novu hru na jedinej mape projektu.
     */
    private void startGame() {
        this.game = new Game();
        this.dimension = Dimension.NORMAL;
        this.gameState = GameState.PLAYING;
        this.currentMenuScreen = null;
        this.clearMenuButtons();
        this.requestFocusInWindow();
    }

    /**
     * Vrati aplikaciu do hlavneho menu.
     */
    private void showMainMenu() {
        this.game = null;
        this.dimension = Dimension.NORMAL;
        this.gameState = GameState.MAIN_MENU;
        this.currentMenuScreen = new MainMenuScreen();
        this.showMenuButtons();
    }

    /**
     * Odstrani aktualne menu tlacidla z panelu.
     */
    private void clearMenuButtons() {
        for (JButton button : this.menuButtons) {
            this.remove(button);
        }

        this.menuButtons.clear();
        this.revalidate();
        this.repaint();
    }

    /**
     * Vytvori jednoduche Swing JButtony pre aktualnu menu obrazovku.
     */
    private void showMenuButtons() {
        this.clearMenuButtons();
        if (this.currentMenuScreen == null) {
            return;
        }

        for (MenuButton menuButton : this.currentMenuScreen.getButtons()) {
            JButton button = new JButton(menuButton.getLabel());
            button.setBounds(menuButton.getBounds());
            this.styleMenuButton(button);
            button.addActionListener(_ -> this.handleMenuAction(menuButton.getAction()));
            this.menuButtons.add(button);
            this.add(button);
        }

        this.repaint();
    }

    /**
     * Nastavi vzhlad pre Swing tlacidlo.
     *
     * @param button tlacidlo, ktore sa ma upravit
     */
    private void styleMenuButton(JButton button) {
        Color normalColor = new Color(18, 26, 42);
        Color hoverColor = new Color(28, 46, 70);

        button.setFocusPainted(false);
        button.setUI(new BasicButtonUI());
        button.setBackground(normalColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Monospaced", Font.BOLD, 16));
        button.setBorder(BorderFactory.createLineBorder(new Color(80, 220, 240), 2));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setContentAreaFilled(true);
        button.setOpaque(true);

        button.addMouseListener(new MouseAdapter() {
            /**
             * Zvyrazni tlacidlo pri nabehnuti kurzora.
             *
             * @param e mysia udalost
             */
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hoverColor);
            }

            /**
             * Vrati povodnu farbu po odchode kurzora.
             *
             * @param e mysia udalost
             */
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(normalColor);
            }
        });
    }

    /**
     * Vykresli spolocne pozadie za menu aj hru.
     *
     * @param g2 graficky kontext panelu
     */
    private void drawBackground(Graphics2D g2) {
        int width = Config.getScreenWidth();
        int height = Config.getScreenHeight();

        g2.setColor(new Color(8, 10, 18));
        g2.fillRect(0, 0, width, height);

        g2.setColor(new Color(0, 255, 255, 18));
        for (int x = 0; x < width; x += 48) {
            g2.drawLine(x, 0, x, height);
        }

        for (int y = 0; y < height; y += 48) {
            g2.drawLine(0, y, width, y);
        }
    }
}
