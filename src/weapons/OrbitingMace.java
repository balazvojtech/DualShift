package weapons;

import java.util.ArrayList;

import game.Game;
import weapons.projectiles.OrbitingMaceEntity;

/**
 * Predstavuje zbran, ktora drzi okolo hraca orbitujuce zbrane.
 */
public class OrbitingMace extends Weapon {
    private final ArrayList<OrbitingMaceEntity> maces;

    /**
     * Vytvori novu orbitujucu zbran.
     */
    public OrbitingMace() {
        super("OrbitingMace", 5, 0);
        this.maces = new ArrayList<>();
    }

    /**
     * Udrzi spravny pocet orbitujucich telies a ich konfiguraciu
     *
     * @param game hra s pristupom k svetu
     */
    @Override
    protected void onUpdate(Game game) {
        int maceCount = this.getMaceCount();
        while (this.maces.size() < maceCount) {
            OrbitingMaceEntity mace = new OrbitingMaceEntity();
            this.maces.add(mace);
            game.getWeapons().spawnEntity(mace);
        }

        for (int i = 0; i < this.maces.size(); i++) {
            this.maces.get(i).configure(i, maceCount, this.getOrbitRadius(), this.getDamage(), this.getSpinSpeed());
        }
    }

    /**
     * Orbiting mace nestriela projektily, preto tato metoda nic nevykonava.
     *
     * @param game hra s pristupom k svetu
     */
    @Override
    protected void shoot(Game game) {
    }

    /**
     * Vrati pocet aktivnych orbitujucich telies.
     *
     * @return pocet palic
     */
    private int getMaceCount() {
        return 1 + (this.getLevel() / 2);
    }

    /**
     * Vrati polomer orbity.
     *
     * @return vzdialenost od hraca
     */
    private float getOrbitRadius() {
        return 86.0f + (this.getLevel() * 12.0f);
    }

    /**
     * Vrati zranenie jednej palice.
     *
     * @return hodnota zranenia
     */
    private int getDamage() {
        return 14 + (this.getLevel() * 7);
    }

    /**
     * Vrati uhlovu rychlost otacania.
     *
     * @return rychlost otacania orbity
     */
    private float getSpinSpeed() {
        return 0.08f + (this.getLevel() * 0.016f);
    }

}
