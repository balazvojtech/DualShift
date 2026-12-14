package weapons;

import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.Random;

import core.Drawable;
import game.LevelUpOption;
import core.Updatable;
import game.Game;

/**
 * Spravuje zbrane hraca, ich projektily a ponuky level-up vylepseni.
 */
public class Weapons implements Drawable, Updatable {
    private final ArrayList<Weapon> weapons;
    private final ArrayList<WeaponObject> weaponObjects;

    /**
     * Vytvori novy system zbrani so startovacou zbranou.
     *
     * @param startingWeapon zbran dostupna od zaciatku hry
     */
    public Weapons(Weapon startingWeapon) {
        this.weapons = new ArrayList<>();
        this.weaponObjects = new ArrayList<>();
        this.weapons.add(startingWeapon);
    }

    /**
     * Aktualizuje zbrane a aktivne weapon entity.
     *
     * @param game hra s pristupom k svetu
     */
    @Override
    public void update(Game game) {
        for (Weapon weapon : this.weapons) {
            weapon.update(game);
        }

        Iterator<WeaponObject> iterator = this.weaponObjects.iterator();
        while (iterator.hasNext()) {
            WeaponObject weaponObject = iterator.next();
            weaponObject.update(game);
            if (!weaponObject.isActive()) {
                iterator.remove();
            }
        }
    }

    /**
     * Vykresli vsetky aktivne entity zbrani.
     *
     * @param g2 graficky kontext pre kreslenie
     */
    @Override
    public void draw(Graphics2D g2) {
        ArrayList<WeaponObject> objectsToDraw = new ArrayList<>(this.weaponObjects);

        for (WeaponObject weaponObject : objectsToDraw) {
            weaponObject.draw(g2);
        }
    }

    /**
     * Prida novu aktivnu entitu zbrane do sveta.
     *
     * @param weaponObject instancia entity zbrane
     */
    public void spawnEntity(WeaponObject weaponObject) {
        this.weaponObjects.add(weaponObject);
    }

    /**
     * Vytvori nahodny vyber moznosti na level-up obrazovku.
     *
     * @param random generator nahodnych cisel
     * @return zoznam maximalne troch moznosti
     */
    public ArrayList<LevelUpOption> createLevelUpChoices(Random random) {
        ArrayList<LevelUpOption> choices = new ArrayList<>();

        for (Weapon weapon : this.weapons) {
            if (!weapon.canLevelUp()) {
                continue;
            }

            this.addWeaponLevelUpChoice(choices, weapon);
        }

        if (!this.hasWeapon(PhaseCannon.class)) {
            this.addNewWeaponChoice(choices, "Unlock PhaseCannon", new PhaseCannon());
        }

        if (!this.hasWeapon(SpreadGun.class)) {
            this.addNewWeaponChoice(choices, "Unlock SpreadGun", new SpreadGun());
        }

        if (!this.hasWeapon(OrbitingMace.class)) {
            this.addNewWeaponChoice(choices, "Unlock OrbitingMace", new OrbitingMace());
        }

        Collections.shuffle(choices, random);
        while (choices.size() > 3) {
            choices.removeLast();
        }

        return choices;
    }

    /**
     * Zisti, ci uz hrac vlastni konkretny typ zbrane.
     *
     * @param weaponType hladany typ zbrane
     * @return true ak je typ pritomny v zozname
     */
    private boolean hasWeapon(Class<? extends Weapon> weaponType) {
        for (Weapon weapon : this.weapons) {
            if (weaponType.isInstance(weapon)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Prida moznost zvysenia levelu existujucej zbrane.
     *
     * @param choices cielovy zoznam moznosti
     * @param weapon zbran urcena na level-up
     */
    private void addWeaponLevelUpChoice(ArrayList<LevelUpOption> choices, Weapon weapon) {
        choices.add(new LevelUpOption(
                weapon.getLevelUpTitle(),
                weapon::levelUp
        ));
    }

    /**
     * Prida moznost odomknutia novej zbrane.
     *
     * @param choices cielovy zoznam moznosti
     * @param title titulok moznosti
     * @param weapon nova zbran
     */
    private void addNewWeaponChoice(ArrayList<LevelUpOption> choices, String title, Weapon weapon) {
        choices.add(new LevelUpOption(
                title,
                () -> this.weapons.add(weapon)
        ));
    }
}
