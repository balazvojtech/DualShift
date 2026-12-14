package weapons.projectiles;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.HashMap;

import game.Game;
import entities.enemies.Enemy;
import entities.enemies.EnemyManager;
import entities.player.Player;
import weapons.WeaponObject;

/**
 * Predstavuje jedno orbitujuce teleso zbrane Orbiting Mace.
 */
public class OrbitingMaceEntity implements WeaponObject {
    private static final int SIZE = 18;
    private static final int HIT_COOLDOWN_FRAMES = 9;

    private final HashMap<Enemy, Integer> hitCooldowns;
    private int slotIndex;
    private int totalMaces;
    private float orbitRadius;
    private int damage;
    private float spinSpeed;
    private float baseAngle;
    private float x;
    private float y;

    /**
     * Vytvori novu orbitujucu palicu.
     */
    public OrbitingMaceEntity() {
        this.hitCooldowns = new HashMap<>();
        this.slotIndex = 0;
        this.totalMaces = 1;
        this.orbitRadius = 54.0f;
        this.damage = 14;
        this.spinSpeed = 0.06f;
        this.baseAngle = 0.0f;
        this.x = 0.0f;
        this.y = 0.0f;
    }

    /**
     * Nastavi parametre konkretnej orbitujucej palice.
     *
     * @param slotIndex index palice na orbite
     * @param totalMaces celkovy pocet palic
     * @param orbitRadius polomer orbity
     * @param damage zranenie pri zasahu
     * @param spinSpeed uhlova rychlost
     */
    public void configure(int slotIndex, int totalMaces, float orbitRadius, int damage, float spinSpeed) {
        this.slotIndex = slotIndex;
        this.totalMaces = Math.max(1, totalMaces);
        this.orbitRadius = orbitRadius;
        this.damage = damage;
        this.spinSpeed = spinSpeed;
    }

    /**
     * Posunie palicu po okruhu a kontroluje zasahy nepriatelov.
     *
     * @param game hra s pristupom k svetu
     */
    @Override
    public void update(Game game) {
        Player player = game.getPlayer();
        EnemyManager enemyManager = game.getEnemyManager();
        // Vypocet orbitujucej pozicie cez sin/cos konzultovany pomocou AI - Gemini model Fast.
        float angle = this.baseAngle + (((float)(Math.PI * 2.0)) * this.slotIndex / this.totalMaces);

        this.baseAngle += this.spinSpeed;
        this.x = player.getCenterX() + ((float)Math.cos(angle) * this.orbitRadius) - (SIZE / 2.0f);
        this.y = player.getCenterY() + ((float)Math.sin(angle) * this.orbitRadius) - (SIZE / 2.0f);

        this.tickCooldowns();

        for (Enemy enemy : enemyManager.getEnemiesList()) {
            if (this.hitCooldowns.containsKey(enemy)) {
                continue;
            }

            if (!enemy.intersectsCircle(this.getCenterX(), this.getCenterY(), (SIZE / 2.0f) + 6.0f)) {
                continue;
            }

            enemy.takeDamage(this.damage);
            if (enemy.isDead()) {
                enemyManager.removeEnemy(enemy);
            }

            this.hitCooldowns.put(enemy, HIT_COOLDOWN_FRAMES);
        }
    }

    /**
     * Vykresli orbitujucu palicu ako jednoduchy svetliaci disk.
     *
     * @param g2 graficky kontext pre kreslenie
     */
    @Override
    public void draw(Graphics2D g2) {
        int drawX = Math.round(this.x);
        int drawY = Math.round(this.y);

        g2.setColor(new Color(255, 220, 110, 70));
        g2.fillOval(drawX - 6, drawY - 6, SIZE + 12, SIZE + 12);
        g2.setColor(new Color(255, 210, 120));
        g2.fillOval(drawX, drawY, SIZE, SIZE);
        g2.setColor(new Color(255, 255, 255, 180));
        g2.drawOval(drawX, drawY, SIZE, SIZE);
    }

    /**
     * Oznaci orbitujucu palicu ako permanentne aktivnu.
     *
     * @return vzdy true
     */
    @Override
    public boolean isActive() {
        return true;
    }

    /**
     * Odpocita cooldowny medzi opakovanymi zasahmi rovnakych nepriatelov.
     */
    private void tickCooldowns() {
        this.hitCooldowns.replaceAll((_, remaining) -> remaining - 1);
        this.hitCooldowns.entrySet().removeIf(entry -> entry.getValue() <= 0 || entry.getKey().isDead());
    }

    /**
     * Vrati stred orbitujucej palice na osi X.
     *
     * @return suradnica stredu X
     */
    private float getCenterX() {
        return this.x + (SIZE / 2.0f);
    }

    /**
     * Vrati stred orbitujucej palice na osi Y.
     *
     * @return suradnica stredu Y
     */
    private float getCenterY() {
        return this.y + (SIZE / 2.0f);
    }
}
