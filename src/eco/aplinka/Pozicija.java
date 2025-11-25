package eco.aplinka;

import java.util.Random;

public class Pozicija {
    public int x;
    public int y;

    private static final Random RAND = new Random();

    public Pozicija(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Default constructor: random position.
     * Matches original ranges: x in [0..1000], y in [0..800].
     */
    public Pozicija() {
        this.x = RAND.nextInt(1001); // 0..1000
        this.y = RAND.nextInt(801);  // 0..800
    }

    public void pakeisti(int naujasX, int naujasY) {
        this.x = naujasX;
        this.y = naujasY;
    }

    public double atstumas(Pozicija kita) {
        double dx = this.x - kita.x;
        double dy = this.y - kita.y;
        return Math.hypot(dx, dy); // clearer and numerically stable
    }

    public String print() {
        return this.x + ", " + this.y;
    }
}