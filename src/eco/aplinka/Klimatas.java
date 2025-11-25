package eco.aplinka;

import java.util.Random;

enum OroSalygos {
    SAULETA,
    LYJA,
    SNIEGAS
}

public class Klimatas {
    // Current temperature in degrees Celsius
    private double temperatura;
    private OroSalygos oroSalygos;
    private final Random rand = new Random();

    public Klimatas() {
        // Initial conditions: mild and sunny
        this.temperatura = 15.0;
        this.oroSalygos = OroSalygos.SAULETA;
    }

    public double getTemperatura() {
        return temperatura;
    }

    public OroSalygos getOroSalygos() {
        return oroSalygos;
    }

    /**
     * Update climate conditions based on whether it's day or night.
     * - Daytime: warmer (around 15..20)
     * - Nighttime: cooler (around 5..10)
     * - 5% chance of a frost (temperature set to 3.0)
     * - If temperature <= 4 -> SNIEGAS
     * - Otherwise 20% chance -> LYJA, else SAULETA
     */
    public void atnaujintiKlimatoSalygas(boolean arDiena) {
        // Choose base range depending on day/night
        if (arDiena) {
            // Day: roughly 15..20
            temperatura = 15.0 + rand.nextDouble() * 5.0;
        } else {
            // Night: roughly 5..10
            temperatura = 5.0 + rand.nextDouble() * 5.0;
        }

        // Occasional frost event (rare)
        if (rand.nextDouble() < 0.05) { // 5% chance
            temperatura = 3.0;
        }

        // Decide weather type from temperature and a bit of randomness
        if (temperatura <= 4.0) {
            oroSalygos = OroSalygos.SNIEGAS;
        } else if (rand.nextDouble() < 0.2) { // 20% chance of rain if not too cold
            oroSalygos = OroSalygos.LYJA;
        } else {
            oroSalygos = OroSalygos.SAULETA;
        }
    }
}