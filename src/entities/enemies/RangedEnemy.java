package entities.enemies;

import entities.player.Player;

import java.awt.Color;

import ui.GamePanel;
import game.Game;
import map.GridMap;
import weapons.projectiles.Projectile;

/**
 * Predstavuje nepriatela, ktory si drzi odstup a striela projektily.
 */
public class RangedEnemy extends Enemy {
    private static final float GOOD_DIST = 220.0f;
    private static final float MAX_DIST = 420.0f;

    private final int shotDamage;
    private final int shootDelay;
    private int shootTimer;

    /**
     * Vytvori noveho ranged nepriatela.
     *
     * @param x pociatocna svetova suradnica X
     * @param y pociatocna svetova suradnica Y
     * @param speed rychlost pohybu
     * @param startPathTimer pociatocny cooldown prepocitania cesty
     * @param maxHealth maximalne zdravie nepriatela
     * @param shotDamage zranenie vystrelenych projektilov
     * @param shootDelay pocet framov medzi vystrelmi
     */
    public RangedEnemy(
            float x,
            float y,
            float speed,
            int startPathTimer,
            int maxHealth,
            int shotDamage,
            int shootDelay
    ) {
        super(x, y, speed, startPathTimer, maxHealth, new Color(245, 165, 70));
        this.shotDamage = shotDamage;
        this.shootDelay = shootDelay;
        this.shootTimer = shootDelay / 2;
    }

    /**
     * Riadi odstup od hraca a strelbu ranged nepriatela.
     *
     * @param game hra s pristupom k svetu
     */
    @Override
    public void update(Game game) {
        Player player = game.getPlayer();
        GridMap map = game.getMap();
        GamePanel panel = game.getPanel();
        float deltaX = player.getCenterX() - this.getCenterX();
        float deltaY = player.getCenterY() - this.getCenterY();
        float distance = (float)Math.sqrt((deltaX * deltaX) + (deltaY * deltaY));

        if (this.shootTimer > 0) {
            this.shootTimer--;
        }

        if (distance > GOOD_DIST) {
            this.moveToPlayer(player, map, panel);
        } else {
            this.moveSideways(player, map, panel);
        }

        if (distance <= MAX_DIST
                && this.shootTimer <= 0
                && this.canSee(player.getCenterX(), player.getCenterY(), map, panel)) {
            game.getEnemyManager().addProjectile(
                    new Projectile(this, player, 8.1f, 8, this.shotDamage, new Color(255, 140, 90), 3.0f)
            );
            this.shootTimer = this.shootDelay;
        }
    }

    /**
     * Udrzuje pohyb bokom okolo hraca pri strednej vzdialenosti.
     * Vypocet bocneho pohybu pomocou kolmeho vektora konzultovany pomocou AI - Gemini model Fast.
     *
     * @param player instancia hraca
     * @param map herna mapa
     * @param panel panel s aktualnou dimenziou
     */
    private void moveSideways(Player player, GridMap map, GamePanel panel) {
        float deltaX = player.getCenterX() - this.getCenterX();
        float deltaY = player.getCenterY() - this.getCenterY();
        float distance = (float)Math.sqrt((deltaX * deltaX) + (deltaY * deltaY));
        if (distance <= 0.0f) {
            return;
        }

        float dx = (-deltaY / distance) * this.getSpeed() * 1.05f;
        float dy = (deltaX / distance) * this.getSpeed() * 1.05f;
        this.move(dx, dy, map, panel);
    }
}
