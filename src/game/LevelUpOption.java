package game;

/**
 * Uchovava jednu moznost odmeny po zvyseni levelu hraca.
 */
public class LevelUpOption {
    private final String title;
    private final Runnable action;

    /**
     * Vytvori novu moznost vylepsenia.
     *
     * @param title nadpis moznosti
     * @param action akcia, ktora sa vykona po vybrani moznosti
     */
    public LevelUpOption(String title, Runnable action) {
        this.title = title;
        this.action = action;
    }

    /**
     * Vrati nadpis moznosti vylepsenia.
     *
     * @return text nadpisu
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * Aplikuje zvolene vylepsenie.
     */
    public void apply() {
        this.action.run();
    }
}
