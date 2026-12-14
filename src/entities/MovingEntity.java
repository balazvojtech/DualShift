package entities;

import ui.GamePanel;
import core.Updatable;
import game.Game;
import map.GridMap;

/**
 * Rozsiruje entitu o rychlost, kolizie a pohyb po mape.
 */
public abstract class MovingEntity extends Entity implements Updatable {
    private final float speed;

    /**
     * Vytvori novu pohybujucu sa entitu.
     *
     * @param x pociatocna svetova suradnica X
     * @param y pociatocna svetova suradnica Y
     * @param width sirka entity
     * @param height vyska entity
     * @param speed rychlost pohybu
     * @param maxHealth maximalne zdravie entity
     */
    public MovingEntity(float x, float y, int width, int height, float speed, int maxHealth) {
        super(x, y, width, height, maxHealth);
        this.speed = speed;
    }

    /**
     * Vrati zakladnu rychlost entity.
     *
     * @return rychlost pohybu
     */
    public float getSpeed() {
        return this.speed;
    }

    /**
     * Zisti, ci by bola entita na zadanej pozicii v kolizii.
     *
     * @param x testovana pozicia X
     * @param y testovana pozicia Y
     * @param map herna mapa
     * @param panel panel s aktualnou dimenziou
     * @return true ak by doslo ku kolizii
     */
    public boolean collidesAt(float x, float y, GridMap map, GamePanel panel) {
        return map.isWallAt(x, y, panel)
                || map.isWallAt(x + this.getWidth() - 1, y, panel)
                || map.isWallAt(x, y + this.getHeight() - 1, panel)
                || map.isWallAt(x + this.getWidth() - 1, y + this.getHeight() - 1, panel);
    }

    /**
     * Posunie entitu po osiach zvlast a zohladni kolizie so stenami.
     *
     * @param dx posun na osi X
     * @param dy posun na osi Y
     * @param map herna mapa
     * @param panel panel s aktualnou dimenziou
     */
    public void move(float dx, float dy, GridMap map, GamePanel panel) {
        if (!this.collidesAt(this.getPositionX() + dx, this.getPositionY(), map, panel)) {
            this.getPosition().add(dx, 0.0f);
        }

        if (!this.collidesAt(this.getPositionX(), this.getPositionY() + dy, map, panel)) {
            this.getPosition().add(0.0f, dy);
        }
    }

    /**
     * Posunie entitu smerom k bodu jej zakladnou rychlostou.
     *
     * @param pointX cielova suradnica X
     * @param pointY cielova suradnica Y
     * @param map herna mapa
     * @param panel panel s aktualnou dimenziou
     */
    public void moveTo(float pointX, float pointY, GridMap map, GamePanel panel) {
        float dx = pointX - this.getCenterX();
        float dy = pointY - this.getCenterY();
        float distance = (float)Math.sqrt((dx * dx) + (dy * dy));

        if (distance <= 0.0f) {
            return;
        }

        this.move((dx / distance) * this.speed, (dy / distance) * this.speed, map, panel);
    }

    /**
     * Aktualizuje konkretnu pohybujucu sa entitu.
     *
     * @param game hra s pristupom k svetu
     */
    @Override
    public abstract void update(Game game);
}
