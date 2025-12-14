package eco.aplinka;

import java.util.Random;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serializable;

enum OroSalygos {
    SAULETA,
    LYJA,
    SNIEGAS
}

public class Klimatas implements Serializable{
    private static final int RAIN_CHANCE = 20; // 20%
    private static final double DAY_BASE_TEMP = 15.0;
    private static final double NIGHT_BASE_TEMP = 5.0;
    private static final double TEMP_VARIATION = 5.0;

    private static transient Random rand = new Random();

    private OroSalygos oroSalygos;
    private double temperatura;

    public Klimatas() {
        this.oroSalygos = OroSalygos.SAULETA; // Default weather condition
        this.temperatura = DAY_BASE_TEMP;     // Default mild day temperature
    }

    public double getTemperatura() {
        return temperatura;
    }

    public OroSalygos getOroSalygos() {
        return oroSalygos;
    }

    private void readObject(ObjectInputStream ois) throws IOException, ClassNotFoundException {
        ois.defaultReadObject(); // Read the non-transient fields
        this.rand = new Random(); // Re-initialize the 'rand' field
    }

    public void atnaujintiKlimatoSalygas(boolean diena) {
        atnaujintiTemperatura(diena);
        atnaujintiOroSalygas();
    }

    private void atnaujintiTemperatura(boolean diena) {
        double baseTemp = diena ? DAY_BASE_TEMP : NIGHT_BASE_TEMP;
        this.temperatura = baseTemp + rand.nextDouble() * TEMP_VARIATION;
    }

    private void atnaujintiOroSalygas() {
        if (temperatura <= 4.0) {
            oroSalygos = OroSalygos.SNIEGAS;
        } else if (rand.nextInt(100) < RAIN_CHANCE) {
            oroSalygos = OroSalygos.LYJA;
        } else {
            oroSalygos = OroSalygos.SAULETA;
        }
    }
}