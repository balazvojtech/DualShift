package game;

import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import core.Config;
import core.Drawable;
import ui.GamePanel;
import core.Updatable;
import entities.enemies.EnemyManager;
import entities.player.Player;
import map.GridMap;
import ui.GameView;
import utils.Input;
import weapons.BasicBlast;
import weapons.Weapons;

/**
 * Predstavuje jednu prebiehajucu hru vratane mapy, hraca a nepriatelov.
 */
public class Game {
    private static final int BASE_EXPERIENCE_TO_NEXT_LEVEL = 5;
    private static final int KILLS_FOR_SHIFT = 20;
    private static final int SHIFT_DURATION_FRAMES = 300;
    private final GridMap map;
    private final EnemyManager enemyManager;
    private final Player player;
    private final Weapons weapons;
    private final GameView view;
    private final List<Updatable> updatables;
    private final List<Drawable> drawables;
    private final Random random;
    private Input input;
    private GamePanel panel;
    private ArrayList<LevelUpOption> levelChoices;
    private int playerLevel;
    private int xp;
    private int xpNeeded;
    private int killCount;
    private int killsTowardsShift;
    private int shiftedFramesLeft;

    /**
     * Vytvori novu hru na jedinej mape projektu.
     */
    public Game() {
        this.map = new GridMap();
        this.enemyManager = new EnemyManager();
        this.player = new Player(
                (GridMap.getMapSize() * Config.getTileSize()) / 2.0f,
                (GridMap.getMapSize() * Config.getTileSize()) / 2.0f
        );
        this.weapons = new Weapons(new BasicBlast());
        this.view = new GameView();
        this.updatables = new ArrayList<>();
        this.updatables.add(this.player);
        this.updatables.add(this.enemyManager);
        this.updatables.add(this.weapons);
        this.drawables = new ArrayList<>();
        this.drawables.add(this.enemyManager);
        this.drawables.add(this.weapons);
        this.drawables.add(this.player);
        this.random = new Random();
        this.input = null;
        this.panel = null;
        this.levelChoices = new ArrayList<>();
        this.playerLevel = 0;
        this.xp = 0;
        this.xpNeeded = BASE_EXPERIENCE_TO_NEXT_LEVEL;
        this.killCount = 0;
        this.killsTowardsShift = 0;
        this.shiftedFramesLeft = 0;
    }

    /**
     * Aktualizuje logiku hry alebo caka na vyber level-up odmeny.
     *
     * @param input vstup z klavesnice
     * @param panel panel hry s aktualnou dimenziou
     */
    public void update(Input input, GamePanel panel) {
        if (this.isChoosingLevelUp()) {
            return;
        }

        this.input = input;
        this.panel = panel;
        this.updateShiftState(panel);

        for (Updatable updatable : this.updatables) {
            updatable.update(this);
        }

        int earnedExperience = this.enemyManager.takeXp();
        if (earnedExperience > 0) {
            this.addKills(earnedExperience, panel);
            this.addExperience(earnedExperience);
        }
    }

    /**
     * Spracuje kliknutie na level-up menu, ak je momentalne otvorene.
     *
     * @param mouseX horizontalna pozicia kliknutia
     * @param mouseY vertikalna pozicia kliknutia
     */
    public void clickLevelMenu(int mouseX, int mouseY) {
        if (!this.isChoosingLevelUp()) {
            return;
        }

        int optionIndex = this.view.getClickedLevelUp(mouseX, mouseY, this.levelChoices.size());
        if (optionIndex >= 0) {
            this.pickLevelUp(optionIndex);
        }
    }

    /**
     * Vykresli mapu, entity, HUD a pripadne level-up menu.
     *
     * @param g2 graficky kontext pre kreslenie
     * @param panel panel hry s aktualnou dimenziou
     */
    public void draw(Graphics2D g2, GamePanel panel) {
        this.panel = panel;
        this.view.draw(g2, this);
    }

    /**
     * Zisti, ci hra uz skoncila smrtou hraca.
     *
     * @return true ak je hrac mrtvy
     */
    public boolean isGameOver() {
        return this.player.getHealth() <= 0;
    }

    /**
     * Vrati instanciu hraca.
     *
     * @return hrac aktualnej hry
     */
    public Player getPlayer() {
        return this.player;
    }

    /**
     * Vrati hernu mapu.
     *
     * @return aktualna mapa
     */
    public GridMap getMap() {
        return this.map;
    }

    /**
     * Vrati vstup z klavesnice pre aktualny update.
     *
     * @return vstup klavesnice
     */
    public Input getInput() {
        return this.input;
    }

    /**
     * Vrati panel hry s aktivnou dimenziou.
     *
     * @return panel hry
     */
    public GamePanel getPanel() {
        return this.panel;
    }

    /**
     * Vrati aktualny level hraca.
     *
     * @return level hraca
     */
    public int getPlayerLevel() {
        return this.playerLevel;
    }

    /**
     * Vrati spravcu nepriatelov.
     *
     * @return spravca nepriatelov
     */
    public EnemyManager getEnemyManager() {
        return this.enemyManager;
    }

    /**
     * Vrati spravcu zbrani.
     *
     * @return zbrane hraca
     */
    public Weapons getWeapons() {
        return this.weapons;
    }

    /**
     * Vrati objekty kreslene vo svete.
     *
     * @return zoznam kreslenych objektov
     */
    public List<Drawable> getDrawables() {
        return this.drawables;
    }

    /**
     * Vrati level-up moznosti.
     *
     * @return level-up moznosti
     */
    public List<LevelUpOption> getLevelUpOptions() {
        return this.levelChoices;
    }

    /**
     * Vrati aktualne XP hraca.
     *
     * @return aktualne XP
     */
    public int getXp() {
        return this.xp;
    }

    /**
     * Vrati XP potrebne na dalsi level.
     *
     * @return potrebne XP
     */
    public int getXpNeeded() {
        return this.xpNeeded;
    }

    /**
     * Vrati celkovy pocet zabiti.
     *
     * @return pocet zabiti
     */
    public int getKillCount() {
        return this.killCount;
    }

    /**
     * Vrati pocet zabiti od posledneho zapnutia shiftu.
     *
     * @return pocet zabiti do shiftu
     */
    public int getKillsTowardsShift() {
        return this.killsTowardsShift;
    }

    /**
     * Vrati zostavajuci cas shifted dimenzie.
     *
     * @return pocet zostavajucich framov
     */
    public int getShiftedFramesLeft() {
        return this.shiftedFramesLeft;
    }

    /**
     * Zisti, ci je aktivna shifted dimenzia.
     *
     * @return true ak je aktivna shifted dimenzia
     */
    public boolean isShifted() {
        return this.panel != null && this.panel.getCurrentDimension() == Dimension.SHIFTED;
    }

    /**
     * Prida hracovi skusenosti a otvori level-up volby pri level-upe.
     *
     * @param experience pocet pridanych skusenosti
     */
    private void addExperience(int experience) {
        this.xp += experience;

        while (this.xp >= this.xpNeeded) {
            this.xp -= this.xpNeeded;
            this.playerLevel++;
            this.xpNeeded = BASE_EXPERIENCE_TO_NEXT_LEVEL + ((this.playerLevel + 1) * 3);
            this.levelChoices = this.weapons.createLevelUpChoices(this.random);
            if (!this.levelChoices.isEmpty()) {
                return;
            }
        }
    }

    /**
     * Zisti, ci hra caka na volbu vylepsenia.
     *
     * @return true ak je otvorene level-up menu
     */
    private boolean isChoosingLevelUp() {
        return !this.levelChoices.isEmpty();
    }

    /**
     * Aplikuje vybrany level-up a spracuje pripadny dalsi level-up.
     *
     * @param selectedIndex index zvolenej moznosti
     */
    private void pickLevelUp(int selectedIndex) {
        this.levelChoices.get(selectedIndex).apply();
        this.levelChoices.clear();

        if (this.xp >= this.xpNeeded) {
            this.addExperience(0);
        }
    }

    /**
     * Aktualizuje trvanie shifted dimenzie.
     *
     * @param panel panel hry s aktivnou dimenziou
     */
    private void updateShiftState(GamePanel panel) {
        if (panel.getCurrentDimension() != Dimension.SHIFTED) {
            return;
        }

        this.shiftedFramesLeft--;
        if (this.shiftedFramesLeft <= 0) {
            panel.switchDimension();
        }
    }

    /**
     * Prida pocet killov a pripadne zapne shifted boost.
     *
     * @param kills pocet novych killov
     * @param panel panel hry s aktivnou dimenziou
     */
    private void addKills(int kills, GamePanel panel) {
        this.killCount += kills;
        this.killsTowardsShift += kills;

        if (this.killsTowardsShift < KILLS_FOR_SHIFT || panel.getCurrentDimension() == Dimension.SHIFTED) {
            return;
        }

        this.killsTowardsShift = 0;
        this.shiftedFramesLeft = SHIFT_DURATION_FRAMES;
        panel.switchDimension();
    }

}
