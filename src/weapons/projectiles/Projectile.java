package weapons.projectiles;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;

import core.Config;
import ui.GamePanel;
import game.Game;
import entities.enemies.Enemy;
import entities.enemies.EnemyManager;
import entities.player.Player;
import map.GridMap;
import utils.Vector2D;
import weapons.WeaponObject;

/**
 * Predstavuje projektil vystreleny hracom alebo ranged nepriatelom.
 */
public class Projectile implements WeaponObject {
    private final Vector2D position;
    private final Vector2D direction;
    private final float speed;
    private final int size;
    private final int damage;
    private final Color color;
    private final boolean enemyShot;
    private final boolean goesThroughWalls;
    private final float hitRadius;
    private final int laserLength;
    private final ArrayList<Enemy> hitEnemies;
    private int hitsLeft;
    private int lifeTime;
    private boolean active;

    /**
     * Vytvori hracsky projektil odpaleny zo stredu hraca.
     *
     * @param player instancia hraca
     * @param angle smer strely v radianoch
     * @param speed rychlost letu
     * @param size velkost projektilu
     * @param damage zranenie pri zasahu
     * @param color farba vykreslenia
     * @param hitsLeft pocet povolenych zasahov
     * @param lifeTime zivotnost v frame-och
     * @param hitRadius extra polomer zasahu
     * @param goesThroughWalls true ak projektil ignoruje steny
     */
    public Projectile(
            Player player,
            float angle,
            float speed,
            int size,
            int damage,
            Color color,
            int hitsLeft,
            int lifeTime,
            float hitRadius,
            boolean goesThroughWalls
    ) {
        this(
                player.getCenterX() - (size / 2.0f),
                player.getCenterY() - (size / 2.0f),
                angle,
                speed,
                size,
                damage,
                color,
                false,
                hitsLeft,
                lifeTime,
                hitRadius,
                goesThroughWalls,
                0
        );
    }

    /**
     * Vytvori hracsky laser vystreleny zo stredu hraca.
     *
     * @param player instancia hraca
     * @param angle smer laseru v radianoch
     * @param speed rychlost posunu laseru
     * @param damage zranenie pri zasahu
     * @param color farba vykreslenia
     * @param hitsLeft pocet povolenych zasahov
     * @param lifeTime zivotnost v frame-och
     * @param laserLength dlzka vykresleneho luca
     */
    public Projectile(
            Player player,
            float angle,
            float speed,
            int damage,
            Color color,
            int hitsLeft,
            int lifeTime,
            int laserLength
    ) {
        this(
                player.getCenterX(),
                player.getCenterY(),
                angle,
                speed,
                6,
                damage,
                color,
                false,
                hitsLeft,
                lifeTime,
                5.0f,
                true,
                laserLength
        );
    }

    /**
     * Vytvori nepriatelsky projektil smerujuci na hraca.
     *
     * @param enemy nepriatel, ktory strelu vystrelil
     * @param player cielovy hrac
     * @param speed rychlost letu
     * @param size velkost projektilu
     * @param damage zranenie pri zasahu
     * @param color farba vykreslenia
     * @param hitRadius extra polomer zasahu
     */
    public Projectile(Enemy enemy, Player player, float speed, int size, int damage, Color color, float hitRadius) {
        this(
                enemy.getCenterX() - (size / 2.0f),
                enemy.getCenterY() - (size / 2.0f),
                (float)Math.atan2(player.getCenterY() - enemy.getCenterY(), player.getCenterX() - enemy.getCenterX()),
                speed,
                size,
                damage,
                color,
                true,
                1,
                120,
                hitRadius,
                false,
                0
        );
    }

    /**
     * Vytvori internu instanciu projektilu s plnou konfiguraciou.
     *
     * @param x pociatocna svetova suradnica X
     * @param y pociatocna svetova suradnica Y
     * @param angle smer strely v radianoch
     * @param speed rychlost letu
     * @param size velkost projektilu
     * @param damage zranenie pri zasahu
     * @param color farba vykreslenia
     * @param enemyShot true ak projektil patri nepriatelovi
     * @param hitsLeft pocet povolenych zasahov
     * @param lifeTime zivotnost v frame-och
     * @param hitRadius extra polomer zasahu
     * @param goesThroughWalls true ak projektil ignoruje steny
     * @param laserLength dlzka luca alebo 0 pri gulovom projektile
     */
    private Projectile(
            float x,
            float y,
            float angle,
            float speed,
            int size,
            int damage,
            Color color,
            boolean enemyShot,
            int hitsLeft,
            int lifeTime,
            float hitRadius,
            boolean goesThroughWalls,
            int laserLength
    ) {
        this.position = new Vector2D(x, y);
        this.direction = new Vector2D((float)Math.cos(angle), (float)Math.sin(angle));
        this.speed = speed;
        this.size = size;
        this.damage = damage;
        this.color = color;
        this.enemyShot = enemyShot;
        this.hitsLeft = hitsLeft;
        this.lifeTime = lifeTime;
        this.hitRadius = hitRadius;
        this.goesThroughWalls = goesThroughWalls;
        this.laserLength = laserLength;
        this.hitEnemies = new ArrayList<>();
        this.active = true;
    }

    /**
     * Posunie projektil dopredu a vyhodnoti jeho kolizie.
     *
     * @param game hra s pristupom k svetu
     */
    @Override
    public void update(Game game) {
        if (!this.active) {
            return;
        }

        GridMap map = game.getMap();
        GamePanel panel = game.getPanel();
        this.moveForward();
        this.lifeTime--;

        if (this.lifeTime <= 0 || this.isOutside()) {
            this.active = false;
            return;
        }

        if (!this.goesThroughWalls && this.hitsWall(map, panel)) {
            this.active = false;
            return;
        }

        if (this.enemyShot) {
            this.hitPlayer(game.getPlayer());
        } else {
            this.hitEnemy(game.getEnemyManager());
        }
    }

    /**
     * Vykresli projektil ako svetliaci kruh.
     *
     * @param g2 graficky kontext pre kreslenie
     */
    @Override
    public void draw(Graphics2D g2) {
        if (!this.active) {
            return;
        }

        int drawX = Math.round(this.position.getX());
        int drawY = Math.round(this.position.getY());

        g2.setColor(this.color);
        if (this.laserLength > 0) {
            int endX = Math.round(this.position.getX() + (this.direction.getX() * this.laserLength));
            int endY = Math.round(this.position.getY() + (this.direction.getY() * this.laserLength));
            g2.drawLine(drawX, drawY, endX, endY);
            g2.drawLine(drawX, drawY + 1, endX, endY + 1);
            g2.drawLine(drawX, drawY - 1, endX, endY - 1);
        } else {
            g2.fillOval(drawX, drawY, this.size, this.size);
        }
    }

    /**
     * Zisti, ci ma projektil ostat v zozname aktivnych entit.
     *
     * @return true ak je projektil aktivny
     */
    @Override
    public boolean isActive() {
        return this.active;
    }

    /**
     * Posunie projektil po smere letu.
     */
    private void moveForward() {
        this.position.add(this.direction.getX() * this.speed, this.direction.getY() * this.speed);
    }

    /**
     * Otestuje zasah hracskeho projektilu do nepriatelov.
     *
     * @param enemyManager spravca nepriatelov
     */
    private void hitEnemy(EnemyManager enemyManager) {
        ArrayList<Enemy> enemyList = enemyManager.getEnemiesList();

        for (Enemy enemy : enemyList) {
            if (this.hitEnemies.contains(enemy)) {
                continue;
            }

            if (!this.hitsEnemy(enemy)) {
                continue;
            }

            this.hitEnemies.add(enemy);
            enemy.takeDamage(this.damage);
            if (enemy.isDead()) {
                enemyManager.removeEnemy(enemy);
            }

            this.hitsLeft--;
            if (this.hitsLeft <= 0) {
                this.active = false;
                return;
            }
        }
    }

    /**
     * Otestuje zasah nepriatelskeho projektilu do hraca.
     *
     * @param player instancia hraca
     */
    private void hitPlayer(Player player) {
        if (!player.intersectsCircle(this.getCenterX(), this.getCenterY(), this.getHitRadius())) {
            return;
        }

        player.takeDamage(this.damage);
        this.active = false;
    }

    /**
     * Zisti, ci projektil alebo laser zasiahol nepriatela.
     *
     * @param enemy testovany nepriatel
     * @return true ak doslo k zasahu
     */
    private boolean hitsEnemy(Enemy enemy) {
        if (this.laserLength <= 0) {
            return enemy.intersectsCircle(this.getCenterX(), this.getCenterY(), this.getHitRadius());
        }

        for (int distance = 0; distance <= this.laserLength; distance += 12) {
            float sampleX = this.position.getX() + (this.direction.getX() * distance);
            float sampleY = this.position.getY() + (this.direction.getY() * distance);
            if (enemy.intersectsCircle(sampleX, sampleY, this.getHitRadius())) {
                return true;
            }
        }

        return false;
    }

    /**
     * Zisti koliziu projektilu so stenami mapy.
     *
     * @param map herna mapa
     * @param panel panel s aktualnou dimenziou
     * @return true ak projektil narazil do steny
     */
    private boolean hitsWall(GridMap map, GamePanel panel) {
        float x = this.position.getX();
        float y = this.position.getY();

        return map.isWallAt(x, y, panel)
                || map.isWallAt(x + this.size - 1, y, panel)
                || map.isWallAt(x, y + this.size - 1, panel)
                || map.isWallAt(x + this.size - 1, y + this.size - 1, panel);
    }

    /**
     * Zisti, ci projektil opustil hranice mapy.
     *
     * @return true ak je projektil mimo mapy
     */
    private boolean isOutside() {
        int mapPixelSize = GridMap.getMapSize() * Config.getTileSize();

        return this.position.getX() + this.size < 0
                || this.position.getY() + this.size < 0
                || this.position.getX() > mapPixelSize
                || this.position.getY() > mapPixelSize;
    }

    /**
     * Vrati stred projektilu na osi X.
     *
     * @return suradnica stredu X
     */
    private float getCenterX() {
        return this.position.getX() + (this.size / 2.0f);
    }

    /**
     * Vrati stred projektilu na osi Y.
     *
     * @return suradnica stredu Y
     */
    private float getCenterY() {
        return this.position.getY() + (this.size / 2.0f);
    }

    /**
     * Vrati efektivny radius zasahu projektilu.
     *
     * @return polomer kolizie
     */
    private float getHitRadius() {
        return (this.size / 2.0f) + this.hitRadius;
    }
}
