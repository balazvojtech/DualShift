package weapons;

import game.Game;
import entities.player.Player;
import weapons.projectiles.Projectile;

import java.awt.Color;
import java.util.Optional;

/**
 * Predstavuje pomalsiu zbran s laserom.
 */
public class PhaseCannon extends Weapon {
    /**
     * Vytvori novu zbran Phase Cannon.
     */
    public PhaseCannon() {
        super("PhaseCannon", 5, 0);
    }

    /**
     * Vystreli kratky laser na najblizsi ciel.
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

        weapons.spawnEntity(new Projectile(
                player,
                angleOption.get(),
                this.getShiftedSpeed(game, this.getProjectileSpeed()),
                this.getShiftedDamage(game, this.getDamage()),
                new Color(180, 120, 255),
                this.getPierceCount(),
                10,
                this.getLaserLength()
        ));
        this.resetCooldown(this.getFireInterval());
    }

    /**
     * Vrati zranenie fazovej strely.
     *
     * @return hodnota zranenia
     */
    private int getDamage() {
        return 34 + (this.getLevel() * 12);
    }

    /**
     * Vrati rychlost posunu laseru.
     *
     * @return rychlost letu strely
     */
    private float getProjectileSpeed() {
        return 17.5f + (this.getLevel() * 0.8f);
    }

    /**
     * Vrati dlzku laseru.
     *
     * @return dlzka luca v pixeloch
     */
    private int getLaserLength() {
        return 210 + (this.getLevel() * 24);
    }

    /**
     * Vrati pocet nepriatelov, cez ktorych moze strela prejst.
     *
     * @return pocet povolenych zasahov
     */
    private int getPierceCount() {
        return 2 + (this.getLevel() / 2);
    }

    /**
     * Vrati cooldown phase cannonu.
     *
     * @return pocet framov medzi vystrelmi
     */
    private int getFireInterval() {
        return Math.max(18, 54 - (this.getLevel() * 5));
    }

}
