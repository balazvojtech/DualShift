package entities.enemies;

import entities.MovingEntity;
import entities.player.Player;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;

import game.Dimension;
import ui.GamePanel;
import game.Game;
import map.GridMap;
import utils.Pathfinder;
import utils.Vector2D;

/**
 * Predstavuje zakladneho protivnika, ktory si hlada cestu za hracom.
 */
public class Enemy extends MovingEntity {
    private static final int PATH_DELAY = 28;
    private static final float POINT_DISTANCE = 6.0f;
    private static final float LINE_STEP = 16.0f;

    private final Pathfinder finder;
    private final Color color;
    private ArrayList<Vector2D> path;
    private int pathIndex;
    private int pathTimer;
    private Dimension lastWorld;

    /**
     * Vytvori noveho nepriatela s vybranou farbou a statistikami.
     *
     * @param x pociatocna svetova suradnica X
     * @param y pociatocna svetova suradnica Y
     * @param speed rychlost pohybu
     * @param startPathTimer pociatocny cooldown prepocitania cesty
     * @param maxHealth maximalne zdravie nepriatela
     * @param color farba vykreslenia nepriatela
     */
    Enemy(float x, float y, float speed, int startPathTimer, int maxHealth, Color color) {
        super(x, y, 32, 32, speed, maxHealth);
        this.finder = new Pathfinder();
        this.color = color;
        this.path = new ArrayList<>();
        this.pathIndex = 0;
        this.pathTimer = startPathTimer;
        this.lastWorld = null;
    }

    /**
     * Posunie nepriatela smerom k hracovi.
     *
     * @param game hra s pristupom k svetu
     */
    @Override
    public void update(Game game) {
        Player player = game.getPlayer();
        GridMap map = game.getMap();
        GamePanel panel = game.getPanel();
        this.moveToPlayer(player, map, panel);
    }

    /**
     * Presuva nepriatela po vypocitanej ceste alebo priamo za hracom.
     *
     * @param player instancia hraca
     * @param map herna mapa
     * @param panel panel s aktualnou dimenziou
     */
    protected void moveToPlayer(Player player, GridMap map, GamePanel panel) {
        Dimension dimension = panel.getCurrentDimension();

        this.pathTimer--;
        if (this.pathTimer <= 0
                || dimension != this.lastWorld
                || this.pathIndex >= this.path.size()) {
            this.makePath(player, map, panel, dimension);
        }

        if (this.path.isEmpty() || this.pathIndex >= this.path.size()) {
            this.goStraightToPlayer(player, map, panel);
            return;
        }

        this.skipVisiblePoints(map, panel);

        Vector2D waypoint = this.path.get(this.pathIndex);
        float enemyCenterX = this.getCenterX();
        float enemyCenterY = this.getCenterY();
        float targetX = waypoint.getX() - enemyCenterX;
        float targetY = waypoint.getY() - enemyCenterY;
        float distance = (float)Math.sqrt(targetX * targetX + targetY * targetY);

        if (distance <= POINT_DISTANCE) {
            this.pathIndex++;
            if (this.pathIndex >= this.path.size()) {
                this.goStraightToPlayer(player, map, panel);
                return;
            }

            waypoint = this.path.get(this.pathIndex);
        }

        this.moveTo(waypoint.getX(), waypoint.getY(), map, panel);
    }

    /**
     * Prepocita BFS cestu k hracovi a ulozi si pomocne hodnoty.
     *
     * @param player instancia hraca
     * @param map herna mapa
     * @param panel panel s aktualnou dimenziou
     * @param dimension aktivna dimenzia sveta
     */
    void makePath(Player player, GridMap map, GamePanel panel, Dimension dimension) {
        float enemyCenterX = this.getCenterX();
        float enemyCenterY = this.getCenterY();
        float playerCenterX = player.getCenterX();
        float playerCenterY = player.getCenterY();

        this.path = this.finder.findPath(enemyCenterX, enemyCenterY, playerCenterX, playerCenterY, map, panel);
        if (this.path.size() > 1) {
            this.pathIndex = 1;
        } else {
            this.pathIndex = 0;
        }

        this.skipVisiblePoints(map, panel);

        this.pathTimer = PATH_DELAY;
        this.lastWorld = dimension;
    }

    /**
     * Skusi ist za hracom priamo, ak je medzi nimi viditelnost.
     *
     * @param player instancia hraca
     * @param map herna mapa
     * @param panel panel s aktualnou dimenziou
     */
    void goStraightToPlayer(Player player, GridMap map, GamePanel panel) {
        float playerCenterX = player.getCenterX();
        float playerCenterY = player.getCenterY();

        if (this.canSee(playerCenterX, playerCenterY, map, panel)) {
            this.moveTo(playerCenterX, playerCenterY, map, panel);
        }
    }

    /**
     * Preskoci na najvzdialenejsi viditelny waypoint v aktualnej ceste.
     *
     * @param map herna mapa
     * @param panel panel s aktualnou dimenziou
     */
    void skipVisiblePoints(GridMap map, GamePanel panel) {
        int bestVisibleIndex = this.pathIndex;

        for (int i = this.pathIndex + 1; i < this.path.size(); i++) {
            Vector2D waypoint = this.path.get(i);
            if (this.canSee(waypoint.getX(), waypoint.getY(), map, panel)) {
                bestVisibleIndex = i;
            } else {
                break;
            }
        }

        this.pathIndex = bestVisibleIndex;
    }

    /**
     * Zisti, ci medzi nepriatelom a cielom neprekaza stena.
     * Kontrola priamej viditelnosti inspirovana tutorialom - www.youtube.com/watch?v=eo_hrg6kVA8
     * Technicky postup konzultovany pomocou AI - Gemini model Fast
     *
     * @param targetX cielova suradnica X
     * @param targetY cielova suradnica Y
     * @param map herna mapa
     * @param panel panel s aktualnou dimenziou
     * @return true ak je ciel priamo viditelny
     */
    protected boolean canSee(float targetX, float targetY, GridMap map, GamePanel panel) {
        float startX = this.getCenterX();
        float startY = this.getCenterY();
        float deltaX = targetX - startX;
        float deltaY = targetY - startY;
        float distance = (float)Math.sqrt(deltaX * deltaX + deltaY * deltaY);
        int steps = Math.max(1, (int)(distance / LINE_STEP));

        for (int i = 1; i <= steps; i++) {
            float progress = (float)i / steps;
            float sampleCenterX = startX + (deltaX * progress);
            float sampleCenterY = startY + (deltaY * progress);
            float sampleX = sampleCenterX - (this.getWidth() / 2.0f);
            float sampleY = sampleCenterY - (this.getHeight() / 2.0f);

            if (this.collidesAt(sampleX, sampleY, map, panel)) {
                return false;
            }
        }

        return true;
    }

    /**
     * Vypocita vzdialenost nepriatela od hraca bez odmocniny.
     *
     * @param player instancia hraca
     * @return vzdialenost na druhu
     */
    public float getDistanceToPlayer(Player player) {
        float deltaX = this.getCenterX() - player.getCenterX();
        float deltaY = this.getCenterY() - player.getCenterY();
        return (deltaX * deltaX) + (deltaY * deltaY);
    }

    /**
     * Udeli nepriatelovi priame zranenie.
     *
     * @param damage sila zasahu
     */
    public void takeDamage(int damage) {
        this.applyDamage(damage);
    }

    /**
     * Vykresli nepriatela ako svetliaci blok s vnutornym jadrom.
     *
     * @param g2 graficky kontext pre kreslenie
     */
    @Override
    public void draw(Graphics2D g2) {
        int x = (int)this.getPositionX();
        int y = (int)this.getPositionY();

        g2.setColor(new Color(this.color.getRed(), this.color.getGreen(), this.color.getBlue(), 72));
        g2.fillOval(x - 6, y - 6, this.getWidth() + 12, this.getHeight() + 12);

        g2.setColor(this.color.darker());
        g2.fillRoundRect(x, y, this.getWidth(), this.getHeight(), 10, 10);

        g2.setColor(this.color);
        g2.fillRoundRect(x + 4, y + 4, this.getWidth() - 8, this.getHeight() - 8, 8, 8);

        g2.setColor(new Color(255, 255, 255, 90));
        g2.drawRoundRect(x, y, this.getWidth(), this.getHeight(), 10, 10);
    }
}
