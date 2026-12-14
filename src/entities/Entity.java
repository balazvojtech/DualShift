package entities;

import core.Drawable;
import utils.Vector2D;
import java.awt.Graphics2D;

/**
 * Predstavuje zakladnu hernu entitu s poziciou, rozmermi a zdravim.
 */
public abstract class Entity implements Drawable {
    private final Vector2D position;
    private final int width;
    private final int height;
    private final int maxHealth;
    private int health;

    /**
     * Vytvori novu entitu na zadanej pozicii.
     *
     * @param x pociatocna svetova suradnica X
     * @param y pociatocna svetova suradnica Y
     * @param width sirka entity
     * @param height vyska entity
     * @param maxHealth maximalne zdravie entity
     */
    public Entity(float x, float y, int width, int height, int maxHealth) {
        this.position = new Vector2D(x, y);
        this.width = width;
        this.height = height;
        this.maxHealth = maxHealth;
        this.health = maxHealth;
    }

    /**
     * Vykresli konkretnu entitu do sceny.
     *
     * @param g2 graficky kontext pre kreslenie
     */
    @Override
    public abstract void draw(Graphics2D g2);

    /**
     * Vrati aktualnu suradnicu X.
     *
     * @return svetova pozicia X
     */
    public float getPositionX() {
        return this.position.getX();
    }

    /**
     * Vrati aktualnu suradnicu Y.
     *
     * @return svetova pozicia Y
     */
    public float getPositionY() {
        return this.position.getY();
    }

    /**
     * Vrati stred entity na osi X.
     *
     * @return X suradnica stredu entity
     */
    public float getCenterX() {
        return this.getPositionX() + (this.width / 2.0f);
    }

    /**
     * Vrati stred entity na osi Y.
     *
     * @return Y suradnica stredu entity
     */
    public float getCenterY() {
        return this.getPositionY() + (this.height / 2.0f);
    }

    /**
     * Vrati interny vektor pozicie pre potomkov.
     *
     * @return mutovatelny vektor pozicie
     */
    public Vector2D getPosition() {
        return this.position;
    }

    /**
     * Vrati sirku entity.
     *
     * @return sirka entity v pixeloch
     */
    public int getWidth() {
        return this.width;
    }

    /**
     * Vrati vysku entity.
     *
     * @return vyska entity v pixeloch
     */
    public int getHeight() {
        return this.height;
    }

    /**
     * Vrati aktualne zdravie entity.
     *
     * @return aktualna hodnota zdravia
     */
    public int getHealth() {
        return this.health;
    }

    /**
     * Vrati maximalne zdravie entity.
     *
     * @return maximalna hodnota zdravia
     */
    public int getMaxHealth() {
        return this.maxHealth;
    }

    /**
     * Vrati pomer aktualneho zdravia k maximu.
     *
     * @return hodnota od 0 do 1
     */
    public float getHealthRatio() {
        return (float)this.health / this.maxHealth;
    }

    /**
     * Zisti, ci uz entita nema ziadne zdravie.
     *
     * @return true ak je entita mrtva
     */
    public boolean isDead() {
        return this.health <= 0;
    }

    /**
     * Otestuje prienik obdlznika entity s kruhovym hitboxom.
     * Vypocet kolizie kruhu s obdlznikom konzultovany pomocou AI - Gemini model Fast
     *
     * @param centerX stred kruhu na osi X
     * @param centerY stred kruhu na osi Y
     * @param radius polomer kruhu
     * @return true ak sa hitboxy pretinaju
     */
    public boolean intersectsCircle(float centerX, float centerY, float radius) {
        float closestX = Math.clamp(centerX, this.getPositionX(), this.getPositionX() + this.width);
        float closestY = Math.clamp(centerY, this.getPositionY(), this.getPositionY() + this.height);
        float deltaX = centerX - closestX;
        float deltaY = centerY - closestY;

        return (deltaX * deltaX) + (deltaY * deltaY) <= radius * radius;
    }

    /**
     * Znici cast zdravia entity bez dalsich vedlajsich efektov.
     *
     * @param damage odcitavana hodnota zdravia
     */
    public void applyDamage(int damage) {
        if (damage <= 0 || this.isDead()) {
            return;
        }

        this.health = Math.max(0, this.health - damage);
    }
}
