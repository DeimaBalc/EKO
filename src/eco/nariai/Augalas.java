package eco.nariai;

import eco.aplinka.Aplinka;
import eco.aplinka.EkoObjektas;

public class Augalas extends EkoObjektas {
    protected double amzius;
    protected boolean ripe, bad;

    public static final double SUNOKIMO_TRUKME = 24.0;
    public static final double GEDIMO_TRUKME = SUNOKIMO_TRUKME + 24.0;

    public Augalas(Aplinka aplinka) {
        super(aplinka);
        this.amzius = 0.0;
    }

    public Augalas(int x, int y, Aplinka aplinka) {
        super(x, y, aplinka);
        this.amzius = 0.0;
    }

    public double getAmzius() {
        return amzius;
    }

    public void setAmzius(double amzius) {
        this.amzius = amzius;
    }

    public boolean isRipe() {
        return ripe;
    }

    public boolean isBad() {
        return bad;
    }

    public void auga(double laikas) {
        if (bad) return;

        double augimoKoeficientas = aplinka.arDiena() ? 1.0 : 0.5;
        this.amzius += laikas * augimoKoeficientas;
    }

    public void auga() {
        auga(1);
    }

    public boolean galimaDaugintis() {
        return ripe && !bad;
    }

    @Override
    public Augalas clone() throws CloneNotSupportedException {
        Augalas klonas = (Augalas) super.clone();
        // Primityvūs tipai (double, boolean) kopijuojami automatiškai
        return klonas;
    }

    @Override
    public void atnaujintiBusena(double laikas) {
        auga(laikas);

        if (amzius >= GEDIMO_TRUKME) {
            bad = true;
            ripe = false;
        } else if (amzius >= SUNOKIMO_TRUKME) {
            ripe = true;
        }

        if (galimaDaugintis()) {
            daugintis();
        }
    }

    public Augalas daugintis() {
        Augalas naujas = new Augalas(aplinka);
        System.out.println("[" + String.format("%.1f", aplinka.getLaikas()) + " val.] → eco.nariai.Augalas #" + id + " pasidaugino!");
        return naujas;
    }

    public String getBusena() {
        if (bad) return "Supuvusi";
        if (ripe) return "Sunokusi";
        return "Auga";
    }

    @Override
    public String toString() {
        return ("╔═══════════════════════════════\n" +
                "║ eco.nariai.Augalas: #" + id + "\n" +
                "╠═══════════════════════════════\n" +
                "║ eco.aplinka.Pozicija: " + pozicija.print() + "\n" +
                "║ Amžius: " + String.format("%.1f", amzius) + " val.\n" +
                "║ Laikas: " + aplinka.getLaikas() + " val. (" + (aplinka.arDiena() ? "Diena" : "Naktis") + ")\n" +
                "║ Būsena: " + getBusena() + "\n" +
                "║ Gali daugintis: " + (galimaDaugintis() ? "Taip" : "Ne") + "\n" +
                "╚═══════════════════════════════");
    }
}