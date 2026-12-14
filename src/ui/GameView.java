package ui;

import java.awt.Graphics2D;

import core.Config;
import core.Drawable;
import game.Game;
import ui.hud.GameHud;
import ui.hud.LevelUpMenu;

/**
 * Kresli hernu scenu a vsetky herne GUI prvky.
 */
public class GameView {
    private final GameHud hud;
    private final LevelUpMenu levelUpMenu;

    /**
     * Vytvori kreslic hry.
     */
    public GameView() {
        this.hud = new GameHud();
        this.levelUpMenu = new LevelUpMenu();
    }

    /**
     * Vykresli mapu, entity, HUD a pripadne level-up menu.
     *
     * @param g2 graficky kontext
     * @param game aktualna hra
     */
    public void draw(Graphics2D g2, Game game) {
        int camX = (Config.getScreenWidth() / 2) - (int)game.getPlayer().getPositionX();
        int camY = (Config.getScreenHeight() / 2) - (int)game.getPlayer().getPositionY();

        // Centrovanie kamery na hraca konzultovane pomocou AI - Gemini model Fast.
        g2.translate(camX, camY);
        game.getMap().draw(g2, game.getPanel());
        for (Drawable drawable : game.getDrawables()) {
            drawable.draw(g2);
        }
        game.getEnemyManager().drawEnemyHp(g2, game.getPlayer());
        g2.translate(-camX, -camY);

        this.hud.draw(
                g2,
                game.getPanel(),
                game.getPlayer(),
                game.getPlayerLevel(),
                game.getXp(),
                game.getXpNeeded(),
                game.getKillCount(),
                game.getKillsTowardsShift(),
                game.getShiftedFramesLeft()
        );
        if (!game.getLevelUpOptions().isEmpty()) {
            this.levelUpMenu.draw(g2, game.getLevelUpOptions());
        }
    }

    /**
     * Vrati kliknutu level-up moznost.
     *
     * @param mouseX pozicia mysi na osi X
     * @param mouseY pozicia mysi na osi Y
     * @param optionCount pocet moznosti
     * @return index moznosti alebo -1
     */
    public int getClickedLevelUp(int mouseX, int mouseY, int optionCount) {
        return this.levelUpMenu.getClickedOption(mouseX, mouseY, optionCount);
    }
}
