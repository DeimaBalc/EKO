package eco.aplinka;

import java.util.Random;

public class Pozicija {
    public int x;
    public int y;

    public Pozicija(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public Pozicija() {
        Random rand = new Random();
        x = rand.nextInt(1001);
        y = rand.nextInt(801);
    }

    public void pakeisti(int naujasX, int naujasY) {
        this.x = naujasX;
        this.y = naujasY;
    }

    public double atstumas(Pozicija kita) {
        double dx = this.x - kita.x;
        double dy = this.y - kita.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    public String print() {
        return this.x + ", " + this.y;
    }
}