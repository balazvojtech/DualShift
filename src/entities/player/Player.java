package entities.player;

import entities.MovingEntity;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import ui.GamePanel;
import game.Game;
import map.GridMap;
import utils.Input;
import utils.Vector2D;

/**
 * Predstavuje hraca ovladaneho klavesnicou.
 */
public class Player extends MovingEntity {
    private static final int MAX_HEALTH = 200;
    private static final int CONTACT_INVULNERABILITY_FRAMES = 22;

    private int hurtTimer;

    /**
     * Vytvori novu hracsku entitu.
     *
     * @param x pociatocna svetova suradnica X
     * @param y pociatocna svetova suradnica Y
     */
    public Player(float x, float y) {
        super(x, y, 32, 32, 5.7f, MAX_HEALTH);
        this.hurtTimer = 0;
    }

    /**
     * Spracuje pohyb hraca a odpocitava kratku nesmrtelnost po zasahu.
     *
     * @param game hra s pristupom k svetu
     */
    @Override
    public void update(Game game) {
        Input input = game.getInput();
        GridMap map = game.getMap();
        GamePanel panel = game.getPanel();
        float speed = game.isShifted() ? this.getSpeed() * 1.35f : this.getSpeed();

        if (this.hurtTimer > 0) {
            this.hurtTimer--;
        }

        Vector2D movement = new Vector2D(0.0f, 0.0f);

        if (input.isKeyDown(KeyEvent.VK_W)) {
            movement.add(0.0f, -1.0f);
        }

        if (input.isKeyDown(KeyEvent.VK_S)) {
            movement.add(0.0f, 1.0f);
        }

        if (input.isKeyDown(KeyEvent.VK_A)) {
            movement.add(-1.0f, 0.0f);
        }

        if (input.isKeyDown(KeyEvent.VK_D)) {
            movement.add(1.0f, 0.0f);
        }

        if (movement.normalize()) {
            movement.scale(speed);
        }

        this.move(movement.getX(), movement.getY(), map, panel);
    }

    /**
     * Zisti, ci hrac na aktualnej pozicii koliduje s mapou.
     *
     * @param map herna mapa
     * @param panel panel s aktualnou dimenziou
     * @return true ak hrac stoji v kolizii
     */
    public boolean checkCurrentCollision(GridMap map, GamePanel panel) {
        return this.collidesAt(this.getPositionX(), this.getPositionY(), map, panel);
    }

    /**
     * Aplikuje hracovi zranenie, ak momentalne nie je nesmrtelny.
     *
     * @param damage sila prijateho zasahu
     */
    public void takeDamage(int damage) {
        if (damage <= 0 || this.hurtTimer > 0 || this.isDead()) {
            return;
        }

        this.applyDamage(damage);
        this.hurtTimer = CONTACT_INVULNERABILITY_FRAMES;
    }

    /**
     * Vykresli hraca ako svetliacu neonovu kocku.
     *
     * @param g2 graficky kontext pre kreslenie
     */
    @Override
    public void draw(Graphics2D g2) {
        int x = (int)this.getPositionX();
        int y = (int)this.getPositionY();
        Color coreColor = this.hurtTimer > 0 ? new Color(255, 220, 220) : Color.WHITE;
        Color glowColor = this.hurtTimer > 0 ? new Color(255, 90, 110, 65) : new Color(0, 255, 255, 55);

        g2.setColor(glowColor);
        g2.fillRect(x - 4, y - 4, this.getWidth() + 8, this.getHeight() + 8);

        g2.setColor(coreColor);
        g2.fillRect(x, y, this.getWidth(), this.getHeight());
    }
}
