package ui.hud;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

import core.Config;
import ui.GamePanel;
import entities.player.Player;
import game.Dimension;

/**
 * Kresli spodny herny panel s HP, XP, killmi a shift stavom.
 */
public class GameHud {
    private static final int SHIFT_DURATION_FRAMES = 300;
    private static final int KILLS_FOR_SHIFT = 20;
    private static final Color NORMAL_COLOR = new Color(0, 255, 255);
    private static final Color SHIFT_COLOR = new Color(255, 70, 170);

    /**
     * Vykresli cely HUD.
     *
     * @param g2 graficky kontext
     * @param panel panel hry
     * @param player hrac
     * @param playerLevel level hraca
     * @param xp aktualne XP
     * @param xpNeeded XP potrebne na dalsi level
     * @param kills pocet zabiti
     * @param shiftKills pocet killov do shiftu
     * @param shiftTime zostavajuci cas shiftu vo frame-och
     */
    public void draw(
            Graphics2D g2,
            GamePanel panel,
            Player player,
            int playerLevel,
            int xp,
            int xpNeeded,
            int kills,
            int shiftKills,
            int shiftTime
    ) {
        int panelY = Config.getScreenHeight() - 118;
        int panelHeight = 86;
        int leftX = 24;
        int leftWidth = 360;
        int rightWidth = 320;
        int rightX = Config.getScreenWidth() - rightWidth - 24;
        int barWidth = 180;
        int barHeight = 10;
        int chargeBarX = rightX + 20;
        int chargeBarWidth = rightWidth - 40;
        Color color = this.getColor(panel.getCurrentDimension());

        g2.setColor(new Color(5, 8, 18, 190));
        g2.fillRect(leftX, panelY, leftWidth, panelHeight);
        g2.fillRect(rightX, panelY, rightWidth, panelHeight);

        g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 110));
        g2.drawRect(leftX, panelY, leftWidth, panelHeight);
        g2.drawRect(rightX, panelY, rightWidth, panelHeight);

        g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 24));
        g2.fillRect(leftX + 12, panelY + 12, leftWidth - 24, 22);
        g2.fillRect(rightX + 12, panelY + 12, rightWidth - 24, 22);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
        g2.drawString("LVL " + playerLevel, leftX + 20, panelY + 29);
        g2.drawString("KO " + kills, rightX + 20, panelY + 29);
        g2.drawString(this.getShiftText(panel, shiftKills, shiftTime), rightX + 238, panelY + 29);

        this.drawBar(g2, leftX + 92, panelY + 42, barWidth, barHeight, new Color(28, 44, 70), color, this.getXpRatio(xp, xpNeeded));
        g2.setColor(Color.WHITE);
        g2.drawString("XP", leftX + 20, panelY + 51);
        g2.drawString(xp + "/" + xpNeeded, leftX + 280, panelY + 51);

        this.drawBar(g2, leftX + 92, panelY + 64, barWidth, barHeight, new Color(54, 28, 34), new Color(75, 255, 145), player.getHealthRatio());
        g2.setColor(Color.WHITE);
        g2.drawString("HP", leftX + 20, panelY + 73);
        g2.drawString(player.getHealth() + "/" + player.getMaxHealth(), leftX + 280, panelY + 73);

        g2.setColor(new Color(34, 36, 54));
        g2.fillRect(chargeBarX, panelY + 46, chargeBarWidth, 28);
        g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 40));
        g2.fillRect(chargeBarX + 8, panelY + 54, chargeBarWidth - 16, 5);
        g2.setColor(color);
        g2.fillRect(chargeBarX + 8, panelY + 63, Math.max(0, Math.round((chargeBarWidth - 16) * this.getShiftRatio(panel, shiftKills, shiftTime))), 5);
        g2.setColor(Color.WHITE);
        g2.drawString(panel.getCurrentDimension() == Dimension.SHIFTED ? "BOOST" : "CHARGE", chargeBarX + 12, panelY + 55);

        this.drawShiftNotice(g2, panel);
    }

    private void drawBar(Graphics2D g2, int x, int y, int width, int height, Color back, Color front, float ratio) {
        g2.setColor(back);
        g2.fillRect(x, y, width, height);
        g2.setColor(front);
        g2.fillRect(x, y, Math.max(0, Math.round(width * ratio)), height);
    }

    private void drawShiftNotice(Graphics2D g2, GamePanel panel) {
        if (panel.getCurrentDimension() != Dimension.SHIFTED) {
            return;
        }

        g2.setColor(new Color(255, 70, 90));
        g2.setFont(new Font("Monospaced", Font.BOLD, 15));
        g2.drawString("CHARGED UP", (Config.getScreenWidth() / 2) - 48, 32);
    }

    private Color getColor(Dimension dimension) {
        return dimension == Dimension.NORMAL ? NORMAL_COLOR : SHIFT_COLOR;
    }

    private float getXpRatio(int xp, int xpNeeded) {
        if (xpNeeded <= 0) {
            return 0.0f;
        }

        return (float)xp / xpNeeded;
    }

    private float getShiftRatio(GamePanel panel, int shiftKills, int shiftTime) {
        if (panel.getCurrentDimension() == Dimension.SHIFTED) {
            return (float)shiftTime / SHIFT_DURATION_FRAMES;
        }

        return (float)shiftKills / KILLS_FOR_SHIFT;
    }

    private String getShiftText(GamePanel panel, int shiftKills, int shiftTime) {
        if (panel.getCurrentDimension() == Dimension.SHIFTED) {
            float secondsLeft = Math.max(0, shiftTime) / 60.0f;
            return String.format("%.1fs", secondsLeft);
        }

        return shiftKills + "/" + KILLS_FOR_SHIFT;
    }
}
