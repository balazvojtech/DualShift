package ui.hud;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.List;

import core.Config;
import game.LevelUpOption;

/**
 * Kresli level-up menu a zistuje, na ktoru moznost hrac klikol.
 */
public class LevelUpMenu {
    /**
     * Vykresli level-up menu s ponuknutymi moznostami.
     *
     * @param g2 graficky kontext
     * @param options level-up moznosti
     */
    public void draw(Graphics2D g2, List<LevelUpOption> options) {
        int menuWidth = 980;
        int menuHeight = 220;
        int menuX = (Config.getScreenWidth() - menuWidth) / 2;
        int menuY = (Config.getScreenHeight() - menuHeight) / 2;

        g2.setColor(new Color(5, 8, 16, 210));
        g2.fillRect(0, 0, Config.getScreenWidth(), Config.getScreenHeight());

        g2.setColor(new Color(18, 24, 40));
        g2.fillRoundRect(menuX, menuY, menuWidth, menuHeight, 28, 28);
        g2.setColor(new Color(0, 255, 255, 90));
        g2.drawRoundRect(menuX, menuY, menuWidth, menuHeight, 28, 28);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Monospaced", Font.BOLD, 28));
        g2.drawString("Level Up", menuX + 36, menuY + 42);

        for (int i = 0; i < options.size(); i++) {
            LevelUpOption option = options.get(i);
            Rectangle box = this.getBox(i, options.size());

            g2.setColor(new Color(28, 36, 56));
            g2.fillRoundRect(box.x, box.y, box.width, box.height, 16, 16);

            g2.setColor(new Color(90, 200, 255));
            g2.drawRoundRect(box.x, box.y, box.width, box.height, 16, 16);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 20));
            g2.drawString(option.getTitle(), box.x + 20, box.y + 58);
        }
    }

    /**
     * Vrati index moznosti, na ktoru hrac klikol.
     *
     * @param mouseX pozicia mysi na osi X
     * @param mouseY pozicia mysi na osi Y
     * @param optionCount pocet moznosti
     * @return index moznosti alebo -1
     */
    public int getClickedOption(int mouseX, int mouseY, int optionCount) {
        for (int i = 0; i < optionCount; i++) {
            if (this.getBox(i, optionCount).contains(mouseX, mouseY)) {
                return i;
            }
        }

        return -1;
    }

    private Rectangle getBox(int boxIndex, int boxCount) {
        int boxWidth = 280;
        int boxHeight = 100;
        int gap = 40;
        int totalWidth = (boxCount * boxWidth) + ((boxCount - 1) * gap);
        int startX = (Config.getScreenWidth() - totalWidth) / 2;
        int startY = (Config.getScreenHeight() / 2) - 34;

        return new Rectangle(
                startX + (boxIndex * (boxWidth + gap)),
                startY,
                boxWidth,
                boxHeight
        );
    }
}
