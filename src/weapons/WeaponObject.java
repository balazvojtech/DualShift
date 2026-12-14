package weapons;

import core.Drawable;
import core.Updatable;

/**
 * Predstavuje herny objekt vytvoreny zbranou, ktory sa updatuje aj kresli.
 */
public interface WeaponObject extends Drawable, Updatable {
    /**
     * Zisti, ci ma entita zbrane ostat vo svete.
     *
     * @return true ak je entita stale aktivna
     */
    boolean isActive();
}
