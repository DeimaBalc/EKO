package eco.aplinka;

public class Aplinka {
    // time in hours (can be fractional). Keep public Klimatas field to preserve existing usage.
    private double laikas = 0.0;
    public Klimatas klimatas;

    public Aplinka() {
        this.klimatas = new Klimatas();
    }

    public Klimatas getKlimatas() {
        return this.klimatas;
    }

    public double getLaikas() {
        return this.laikas;
    }

    public void setLaikas(double laik) {
        this.laikas = laik;
    }

    /**
     * Returns true if current time is daytime (06:00 - 17:59).
     * Handles negative or large laikas values by normalizing into 0..23.
     */
    public boolean arDiena() {
        // floor the time to get the hour, then normalize to 0..23
        int valandos = (int) Math.floor(this.laikas);
        int hour = ((valandos % 24) + 24) % 24; // makes sure negative times wrap properly
        return hour >= 6 && hour < 18;
    }

    /**
     * Increase the time and notify Klimatas of the new day/night state.
     * Keeps the order: update time first, then inform klimatas.
     */
    public void incLaikas(double laik) {
        this.laikas += laik;
        if (this.klimatas != null) {
            this.klimatas.atnaujintiKlimatoSalygas(arDiena());
        }
    }

    public void resetLaikas() {
        this.laikas = 0.0;
    }
}