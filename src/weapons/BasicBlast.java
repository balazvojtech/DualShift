package weapons;

import game.Game;
import entities.player.Player;
import weapons.projectiles.Projectile;

import java.awt.Color;
import java.util.Optional;

/**
 * Predstavuje rychlu automaticku zakladnu zbran s jednou alebo viacerymi strelami.
 */
public class BasicBlast extends Weapon {
    private static final float[] DOUBLE_SHOT_ANGLES = {-0.12f, 0.12f};
    private static final float[] TRIPLE_SHOT_ANGLES = {-0.18f, 0.0f, 0.18f};

    /**
     * Vytvori zakladnu startovaciu zbran hraca.
     */
    public BasicBlast() {
        super("BasicBlast", 7, 0);
    }

    /**
     * Vystreli jednu alebo viac striel smerom k najblizsiemu nepriatelovi.
     *
     * @param game hra s pristupom k svetu
     */
    @Override
    protected void shoot(Game game) {
        Player player = game.getPlayer();
        Weapons weapons = game.getWeapons();
        Optional<Float> angleOption = this.findNearestTargetAngle(game);

        if (angleOption.isEmpty()) {
            return;
        }

        float baseAngle = angleOption.get();
        for (float angleOffset : this.getShotAngles()) {
            weapons.spawnEntity(new Projectile(
                    player,
                    baseAngle + angleOffset,
                    this.getShiftedSpeed(game, this.getProjectileSpeed()),
                    this.getProjectileSize(),
                    this.getShiftedDamage(game, this.getDamage()),
                    new Color(120, 220, 255),
                    1,
                    120,
                    3.0f,
                    false
            ));
        }

        this.resetCooldown(this.getFireInterval());
    }

    /**
     * Vrati uhly jednotlivych striel podla levelu zbrane.
     *
     * @return pole uhlov pre salvu
     */
    private float[] getShotAngles() {
        if (this.getLevel() >= 5) {
            return TRIPLE_SHOT_ANGLES;
        }

        if (this.getLevel() >= 2) {
            return DOUBLE_SHOT_ANGLES;
        }

        return new float[]{0.0f};
    }

    /**
     * Vrati interval medzi vystrelmi.
     *
     * @return pocet framov cooldownu
     */
    private int getFireInterval() {
        return Math.max(7, 24 - (this.getLevel() * 2));
    }

    /**
     * Vrati silu jednej strely.
     *
     * @return hodnota zranenia
     */
    private int getDamage() {
        return 24 + (this.getLevel() * 8);
    }

    /**
     * Vrati velkost projektilu.
     *
     * @return priemer projektilu v pixeloch
     */
    private int getProjectileSize() {
        return this.getLevel() >= 4 ? 12 : 10;
    }

    /**
     * Vrati rychlost projektilu.
     *
     * @return rychlost letu strely
     */
    private float getProjectileSpeed() {
        return 8.6f + (this.getLevel() * 0.6f);
    }

}
