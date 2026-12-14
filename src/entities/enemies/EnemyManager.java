package entities.enemies;

import entities.player.Player;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Optional;
import java.util.Random;

import core.Config;
import ui.GamePanel;
import core.Drawable;
import core.Updatable;
import game.Game;
import map.GridMap;
import weapons.projectiles.Projectile;

/**
 * Spravuje spawnovanie, update a kreslenie nepriatelov aj ich projektilov.
 */
public class EnemyManager implements Drawable, Updatable {
    private static final int MAX_ENEMIES = 80;
    private static final int SPAWN_INTERVAL_FRAMES = 28;
    private static final float ENEMY_SPEED = 2.9f;
    private static final int EXPERIENCE_PER_ENEMY = 1;

    private final ArrayList<Enemy> enemies;
    private final ArrayList<Projectile> projectiles;
    private final Random random;
    private int spawnTimer;
    private int xpToAdd;

    /**
     * Vytvori prazdneho spravcu nepriatelov.
     */
    public EnemyManager() {
        this.enemies = new ArrayList<>();
        this.projectiles = new ArrayList<>();
        this.random = new Random();
        this.spawnTimer = SPAWN_INTERVAL_FRAMES;
        this.xpToAdd = 0;
    }

    /**
     * Aktualizuje nepriatelov, ich projektily a pripadne vytvara novych.
     *
     * @param game hra s pristupom k svetu
     */
    @Override
    public void update(Game game) {
        Player player = game.getPlayer();
        GridMap map = game.getMap();
        GamePanel panel = game.getPanel();
        int playerLevel = game.getPlayerLevel();

        Iterator<Enemy> iterator = this.enemies.iterator();
        while (iterator.hasNext()) {
            Enemy enemy = iterator.next();

            if (enemy.isDead()) {
                iterator.remove();
                this.xpToAdd += EXPERIENCE_PER_ENEMY;
                continue;
            }

            enemy.update(game);

            if (this.overlapsPlayer(enemy, player)) {
                player.takeDamage(8);
            }
        }

        Iterator<Projectile> projectileIterator = this.projectiles.iterator();
        while (projectileIterator.hasNext()) {
            Projectile projectile = projectileIterator.next();
            projectile.update(game);
            if (!projectile.isActive()) {
                projectileIterator.remove();
            }
        }

        this.spawnTimer--;
        if (this.spawnTimer <= 0 && this.enemies.size() < this.getMaxEnemies(playerLevel)) {
            this.trySpawnEnemy(player, map, panel, playerLevel);
            this.spawnTimer = this.getSpawnDelay(playerLevel);
        }
    }

    /**
     * Vykresli vsetkych nepriatelov a nepriatelske projektily.
     *
     * @param g2 graficky kontext pre kreslenie
     */
    @Override
    public void draw(Graphics2D g2) {
        ArrayList<Enemy> enemiesToDraw = new ArrayList<>(this.enemies);
        ArrayList<Projectile> projectilesToDraw = new ArrayList<>(this.projectiles);

        for (Drawable enemy : enemiesToDraw) {
            enemy.draw(g2);
        }

        for (Projectile projectile : projectilesToDraw) {
            projectile.draw(g2);
        }
    }

    /**
     * Vykresli zivotny bar nepriatela, ktory je k hracovi najblizsie.
     *
     * @param g2 graficky kontext pre kreslenie
     * @param player instancia hraca
     */
    public void drawEnemyHp(Graphics2D g2, Player player) {
        Optional<Enemy> focusedEnemy = this.findHpEnemy(player);
        if (focusedEnemy.isEmpty()) {
            return;
        }

        Enemy enemy = focusedEnemy.get();
        int barWidth = 40;
        int barHeight = 6;
        int barX = (int)enemy.getPositionX() - ((barWidth - enemy.getWidth()) / 2);
        int barY = (int)enemy.getPositionY() - 12;

        g2.setColor(new Color(0, 0, 0, 170));
        g2.fillRoundRect(barX - 2, barY - 2, barWidth + 4, barHeight + 4, 8, 8);

        g2.setColor(new Color(70, 35, 35));
        g2.fillRoundRect(barX, barY, barWidth, barHeight, 6, 6);

        g2.setColor(new Color(230, 90, 90));
        g2.fillRoundRect(barX, barY, Math.max(0, Math.round(barWidth * enemy.getHealthRatio())), barHeight, 6, 6);
    }

    /**
     * Skusi vytvorit noveho nepriatela na bezpecnej pozicii.
     *
     * @param player instancia hraca
     * @param map herna mapa
     * @param panel panel s aktualnou dimenziou
     * @param playerLevel aktualny level hraca
     */
    private void trySpawnEnemy(Player player, GridMap map, GamePanel panel, int playerLevel) {
        if (this.enemies.size() >= Math.min(MAX_ENEMIES, this.getMaxEnemies(playerLevel))) {
            return;
        }

        for (int i = 0; i < 24; i++) {
            int mapPixelSize = GridMap.getMapSize() * Config.getTileSize();
            float x = this.random.nextInt(mapPixelSize - 32);
            float y = this.random.nextInt(mapPixelSize - 32);

            if (this.canSpawnHere(x, y, player, map, panel)) {
                this.enemies.add(this.createEnemy(x, y, playerLevel));
                return;
            }
        }
    }

    /**
     * Vytvori konkretneho melee alebo ranged nepriatela.
     *
     * @param x svetova pozicia X
     * @param y svetova pozicia Y
     * @param playerLevel aktualny level hraca
     * @return nova instancia nepriatela
     */
    private Enemy createEnemy(float x, float y, int playerLevel) {
        int healthBonus = playerLevel * 6;
        float speedBonus = Math.min(2.1f, playerLevel * 0.11f);
        boolean spawnRanged = playerLevel >= 2 && this.random.nextFloat() < this.getShooterChance(playerLevel);

        if (spawnRanged) {
            return new RangedEnemy(
                    x,
                    y,
                    ENEMY_SPEED + (speedBonus * 0.8f),
                    this.random.nextInt(20),
                    30 + healthBonus,
                    10 + (playerLevel * 2),
                    Math.max(20, 58 - (playerLevel * 4))
            );
        }

        return new Enemy(
                x,
                y,
                ENEMY_SPEED + speedBonus,
                this.random.nextInt(20),
                40 + healthBonus,
                new Color(200, 50, 50)
        );
    }

    /**
     * Vrati maximalny pocet nepriatelov pre dany level hraca.
     *
     * @param playerLevel aktualny level hraca
     * @return horny limit poctu nepriatelov
     */
    private int getMaxEnemies(int playerLevel) {
        return Math.min(MAX_ENEMIES, 10 + (playerLevel * 2));
    }

    /**
     * Vrati spawn interval nepriatelov pre dany level hraca.
     *
     * @param playerLevel aktualny level hraca
     * @return pocet framov medzi spawnmi
     */
    private int getSpawnDelay(int playerLevel) {
        return Math.max(10, SPAWN_INTERVAL_FRAMES - (playerLevel * 2));
    }

    /**
     * Vrati sancu, ze sa vytvori ranged nepriatel.
     *
     * @param playerLevel aktualny level hraca
     * @return pravdepodobnost v rozsahu 0 az 1
     */
    private float getShooterChance(int playerLevel) {
        return Math.min(0.45f, 0.10f + ((playerLevel - 2) * 0.04f));
    }

    /**
     * Overi, ci je spawn pozicia volna a dostatocne daleko od hraca.
     *
     * @param x svetova pozicia X
     * @param y svetova pozicia Y
     * @param player instancia hraca
     * @param map herna mapa
     * @param panel panel s aktualnou dimenziou
     * @return true ak je spawn povoleny
     */
    private boolean canSpawnHere(float x, float y, Player player, GridMap map, GamePanel panel) {
        if (this.collides(x, y, map, panel)) {
            return false;
        }

        float playerCenterX = player.getCenterX();
        float playerCenterY = player.getCenterY();
        float enemyCenterX = x + 16.0f;
        float enemyCenterY = y + 16.0f;
        float deltaX = playerCenterX - enemyCenterX;
        float deltaY = playerCenterY - enemyCenterY;
        float minDistance = Config.getTileSize() * 3.0f;

        if ((deltaX * deltaX) + (deltaY * deltaY) < minDistance * minDistance) {
            return false;
        }

        for (Enemy enemy : this.enemies) {
            if (this.overlaps(enemy, x, y)) {
                return false;
            }
        }

        return true;
    }

    /**
     * Otestuje koliziu nepriatela s mapou na zadanej pozicii.
     *
     * @param x svetova pozicia X
     * @param y svetova pozicia Y
     * @param map herna mapa
     * @param panel panel s aktualnou dimenziou
     * @return true ak pozicia koliduje so stenou
     */
    private boolean collides(float x, float y, GridMap map, GamePanel panel) {
        return map.isWallAt(x, y, panel)
                || map.isWallAt(x + 31, y, panel)
                || map.isWallAt(x, y + 31, panel)
                || map.isWallAt(x + 31, y + 31, panel);
    }

    /**
     * Zisti prekryv novej spawn pozicie s existujucim nepriatelom.
     *
     * @param enemy existujuci nepriatel
     * @param x testovana svetova pozicia X
     * @param y testovana svetova pozicia Y
     * @return true ak sa hitboxy prekryvaju
     */
    private boolean overlaps(Enemy enemy, float x, float y) {
        return x < enemy.getPositionX() + enemy.getWidth()
                && x + 32 > enemy.getPositionX()
                && y < enemy.getPositionY() + enemy.getHeight()
                && y + 32 > enemy.getPositionY();
    }

    /**
     * Zisti priamy kontakt nepriatela s hracom.
     *
     * @param enemy instancia nepriatela
     * @param player instancia hraca
     * @return true ak sa hitboxy prekryvaju
     */
    private boolean overlapsPlayer(Enemy enemy, Player player) {
        return enemy.getPositionX() < player.getPositionX() + player.getWidth()
                && enemy.getPositionX() + enemy.getWidth() > player.getPositionX()
                && enemy.getPositionY() < player.getPositionY() + player.getHeight()
                && enemy.getPositionY() + enemy.getHeight() > player.getPositionY();
    }

    /**
     * Najde najblizsieho nepriatela pre zobrazenie focus health baru.
     *
     * @param player instancia hraca
     * @return najblizsi nepriatel v dosahu
     */
    private Optional<Enemy> findHpEnemy(Player player) {
        Optional<Enemy> closestEnemy = Optional.empty();
        float maxDistance = Config.getTileSize() * 10.0f;
        float closestDistanceSquared = maxDistance * maxDistance;

        for (Enemy enemy : this.enemies) {
            float distanceSquared = enemy.getDistanceToPlayer(player);
            if (distanceSquared <= closestDistanceSquared) {
                closestDistanceSquared = distanceSquared;
                closestEnemy = Optional.of(enemy);
            }
        }

        return closestEnemy;
    }

    /**
     * Najde najblizsieho ziveho nepriatela k zadanemu bodu.
     *
     * @param sourceX zdrojova suradnica X
     * @param sourceY zdrojova suradnica Y
     * @return najblizsi zivy nepriatel
     */
    public Optional<Enemy> findNearestEnemy(float sourceX, float sourceY) {
        Optional<Enemy> closestEnemy = Optional.empty();
        float closestDistanceSquared = Float.MAX_VALUE;

        for (Enemy enemy : this.enemies) {
            if (enemy.isDead()) {
                continue;
            }

            float deltaX = enemy.getCenterX() - sourceX;
            float deltaY = enemy.getCenterY() - sourceY;
            float distanceSquared = (deltaX * deltaX) + (deltaY * deltaY);
            if (distanceSquared < closestDistanceSquared) {
                closestDistanceSquared = distanceSquared;
                closestEnemy = Optional.of(enemy);
            }
        }

        return closestEnemy;
    }

    /**
     * Odstrani nepriatela zo zoznamu a pripocita XP.
     *
     * @param enemy instancia nepriatela na odstranenie
     */
    public void removeEnemy(Enemy enemy) {
        if (!this.enemies.remove(enemy)) {
            return;
        }

        this.xpToAdd += EXPERIENCE_PER_ENEMY;
    }

    /**
     * Vrati nazbierane XP za padlych nepriatelov a resetuje pocitadlo.
     *
     * @return pocet cakajucich XP bodov
     */
    public int takeXp() {
        int experience = this.xpToAdd;
        this.xpToAdd = 0;
        return experience;
    }

    /**
     * Vrati novy zoznam aktualnych nepriatelov.
     *
     * @return zoznam nepriatelov
     */
    public ArrayList<Enemy> getEnemiesList() {
        return new ArrayList<>(this.enemies);
    }

    /**
     * Prida novy nepriatelsky projektil do sveta.
     *
     * @param projectile instancia projektilu
     */
    public void addProjectile(Projectile projectile) {
        this.projectiles.add(projectile);
    }
}
