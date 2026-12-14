package weapons;

import entities.enemies.Enemy;
import entities.player.Player;
import game.Game;

import java.util.Optional;

/**
 * Predstavuje automaticku zbran s cooldownom a levelmi vylepsenia.
 */
public abstract class Weapon {
    private static final float SHIFTED_SPEED_MULTIPLIER = 1.35f;
    private static final float SHIFTED_DAMAGE_MULTIPLIER = 1.25f;

    private final String name;
    private final int maxLevel;
    private int cooldownFrames;
    private int level;

    /**
     * Vytvori novu zbran s menom a maximalnym levelom.
     *
     * @param name zobrazovane meno zbrane
     * @param maxLevel maximalny level zbrane
     * @param cooldownFrames pociatocny cooldown po vytvoreni
     */
    protected Weapon(String name, int maxLevel, int cooldownFrames) {
        this.name = name;
        this.maxLevel = maxLevel;
        this.cooldownFrames = cooldownFrames;
        this.level = 0;
    }

    /**
     * Aktualizuje zbran
     *
     * @param game hra s pristupom k svetu
     */
    public void update(Game game) {
        this.onUpdate(game);

        if (this.cooldownFrames > 0) {
            this.cooldownFrames--;
        }

        if (!this.canShoot()) {
            return;
        }

        this.shoot(game);
    }

    /**
     * Vrati aktualny level zbrane.
     *
     * @return aktualny level
     */
    public int getLevel() {
        return this.level;
    }

    /**
     * Zisti, ci zbran este moze ziskat dalsi level.
     *
     * @return true ak je mozne zbran vylepsit
     */
    public boolean canLevelUp() {
        return this.level < this.maxLevel;
    }

    /**
     * Zvysi level zbrane o jeden, ak je to povolene.
     */
    public void levelUp() {
        if (!this.canLevelUp()) {
            return;
        }

        this.level++;
    }

    /**
     * Vrati text titulku pre level-up danej zbrane.
     *
     * @return nazov level-up moznosti
     */
    public String getLevelUpTitle() {
        return this.name + " Lv." + (this.level + 1);
    }

    /**
     * Zisti, ci je cooldown zbrane uz dobity.
     *
     * @return true ak moze nasledovat vystrel
     */
    protected boolean canShoot() {
        return this.cooldownFrames <= 0;
    }

    /**
     * Nastavi novy cooldown po vystrele.
     *
     * @param cooldownFrames pocet framov do dalsieho vystrelu
     */
    protected void resetCooldown(int cooldownFrames) {
        this.cooldownFrames = cooldownFrames;
    }

    /**
     * Umoznuje potomkom vykonat doplnkovu logiku pri update bez vystrelu.
     *
     * @param game hra s pristupom k svetu
     */
    protected void onUpdate(Game game) {
    }

    /**
     * Najde uhol z hraca na najblizsieho nepriatela.
     * Vypocet uhla pomocou Math.atan2 inspirovany tutorialom - www.youtube.com/watch?v=86MsWRvPjMw&t=2546s
     *
     * @param game hra s pristupom k svetu
     * @return uhol v radianoch, ak existuje ciel
     */
    protected Optional<Float> findNearestTargetAngle(Game game) {
        Player player = game.getPlayer();
        Optional<Enemy> targetOption = game.getEnemyManager().findNearestEnemy(player.getCenterX(), player.getCenterY());

        return targetOption.map(target -> (float)Math.atan2(
                target.getCenterY() - player.getCenterY(),
                target.getCenterX() - player.getCenterX()
        ));
    }

    /**
     * Upravi rychlost zbrane podla aktualnej dimenzie.
     *
     * @param game hra s pristupom k svetu
     * @param speed zakladna rychlost
     * @return rychlost po pripadnom shift bonuse
     */
    protected float getShiftedSpeed(Game game, float speed) {
        if (game.isShifted()) {
            return speed * SHIFTED_SPEED_MULTIPLIER;
        }

        return speed;
    }

    /**
     * Upravi zranenie zbrane podla aktualnej dimenzie.
     *
     * @param game hra s pristupom k svetu
     * @param damage zakladne zranenie
     * @return zranenie po pripadnom shift bonuse
     */
    protected int getShiftedDamage(Game game, int damage) {
        if (game.isShifted()) {
            return Math.round(damage * SHIFTED_DAMAGE_MULTIPLIER);
        }

        return damage;
    }

    /**
     * Vykona samotny vystrel alebo iny utok zbrane.
     *
     * @param game hra s pristupom k svetu
     */
    protected abstract void shoot(Game game);

}
