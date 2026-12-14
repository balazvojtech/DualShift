package utils;

/**
 * Predstavuje jednoduchy dvojrozmerny vektor pre pozicie a pohyb.
 */
public class Vector2D {
    private float x;
    private float y;

    /**
     * Vytvori novy vektor.
     *
     * @param x hodnota na osi X
     * @param y hodnota na osi Y
     */
    public Vector2D(float x, float y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Vrati zlozku X.
     *
     * @return hodnota osi X
     */
    public float getX() {
        return this.x;
    }

    /**
     * Vrati zlozku Y.
     *
     * @return hodnota osi Y
     */
    public float getY() {
        return this.y;
    }

    /**
     * Nastavi zlozku X.
     *
     * @param x nova hodnota osi X
     */
    public void setX(float x) {
        this.x = x;
    }

    /**
     * Nastavi zlozku Y.
     *
     * @param y nova hodnota osi Y
     */
    public void setY(float y) {
        this.y = y;
    }

    /**
     * Pripocita posun k obom zlozkam vektora.
     *
     * @param dx prirastok na osi X
     * @param dy prirastok na osi Y
     */
    public void add(float dx, float dy) {
        this.x += dx;
        this.y += dy;
    }

    /**
     * Vynasobi obe zlozky zvolenym faktorom.
     *
     * @param factor nasobok pre obe zlozky
     */
    public void scale(float factor) {
        this.x *= factor;
        this.y *= factor;
    }

    /**
     * Vypocita dlzku vektora.
     *
     * @return euklidovska dlzka
     */
    public float length() {
        return (float)Math.sqrt((this.x * this.x) + (this.y * this.y));
    }

    /**
     * Normalizuje vektor na jednotkovu dlzku.
     *
     * @return true ak sa normalizacia podarila
     */
    public boolean normalize() {
        float length = this.length();
        if (length <= 0.0f) {
            return false;
        }

        this.x /= length;
        this.y /= length;
        return true;
    }
}
