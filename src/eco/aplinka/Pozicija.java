package eco.aplinka;

import java.util.Random;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serializable;

public class Pozicija implements Serializable {
    private static transient final Random RAND = new Random();

    public double x;
    public double y;

    public Pozicija(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public Pozicija() {
        this(RAND.nextDouble(1001), RAND.nextDouble(801)); // x: [0..1000], y: [0..800]
    }

    private void readObject(ObjectInputStream ois) throws IOException, ClassNotFoundException {
        ois.defaultReadObject();
        if (RAND == null) {
            new Random();
        }
    }

    public void pakeisti(double naujasX, double naujasY) {
        this.x = naujasX;
        this.y = naujasY;
    }

    public double atstumas(Pozicija kita) {
        return Math.hypot(this.x - kita.x, this.y - kita.y);
    }

    @Override
    public String toString() {
        return x + ", " + y;
    }
}