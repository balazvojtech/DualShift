package weapons;

import game.Game;
import entities.player.Player;
import weapons.projectiles.Projectile;

import java.awt.Color;
import java.util.Optional;

/**
 * Predstavuje zbran, ktora vystreluje siroky rozptyl viacerych projektilov.
 */
public class SpreadGun extends Weapon {
    /**
     * Vytvori novu spread zbran.
     */
    public SpreadGun() {
        super("SpreadGun", 5, 0);
    }

    /**
     * Vystreli sirsi kuzel projektilov na najblizsieho nepriatela.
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
        int pelletCount = this.getPelletCount();
        float spread = this.getSpreadAngle();

        for (int i = 0; i < pelletCount; i++) {
            float ratio = pelletCount == 1 ? 0.0f : ((float)i / (pelletCount - 1)) - 0.5f;
            float angle = baseAngle + (ratio * spread);
            weapons.spawnEntity(new Projectile(
                    player,
                    angle,
                    this.getShiftedSpeed(game, this.getProjectileSpeed()),
                    8,
                    this.getShiftedDamage(game, this.getDamage()),
                    new Color(255, 210, 90),
                    1,
                    70,
                    2.0f,
                    false
            ));
        }

        this.resetCooldown(this.getFireInterval());
    }

    /**
     * Vrati pocet peliet v jednej salve.
     *
     * @return pocet projektilov
     */
    private int getPelletCount() {
        return 3 + (this.getLevel() / 2) * 2;
    }

    /**
     * Vrati celkovu sirku rozptylu.
     *
     * @return uhol rozptylu v radianoch
     */
    private float getSpreadAngle() {
        return 0.6f + (this.getLevel() * 0.08f);
    }

    /**
     * Vrati zranenie jednej pelety.
     *
     * @return hodnota zranenia
     */
    private int getDamage() {
        return 16 + (this.getLevel() * 5);
    }

    /**
     * Vrati rychlost peliet.
     *
     * @return rychlost projektilov
     */
    private float getProjectileSpeed() {
        return 11.2f + (this.getLevel() * 0.65f);
    }

    /**
     * Vrati cooldown medzi dalsimi salvami.
     *
     * @return pocet framov medzi salvami
     */
    private int getFireInterval() {
        return Math.max(9, 34 - (this.getLevel() * 3));
    }

}
