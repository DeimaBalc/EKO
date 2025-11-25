package eco.nariai;

import eco.aplinka.Aplinka;
import eco.aplinka.EkoObjektas;
import eco.aplinka.Pozicija;

import java.util.Random;

public class Gyvunas extends EkoObjektas {
    protected double amzius;
    protected boolean adult;
    protected boolean dead;
    protected double greitis;
    protected boolean jauDauginosi = false;

    public static final double BRENDIMO_TRUKME = 12.0;
    public static final double MIRTIES_TRUKME = 120.0;

    public Gyvunas(Aplinka aplinka) {
        super(aplinka);
        this.amzius = 0.0;
        this.greitis = 30.0;
    }

    public Gyvunas(int x, int y, Aplinka aplinka) {
        super(x, y, aplinka);
        this.amzius = 0.0;
        this.greitis = 100.0;
    }

    public double getAmzius() {
        return amzius;
    }

    public void setGreitis(double greitis) {
        this.greitis = greitis;
    }

    public boolean isAdult() {
        return adult;
    }

    public boolean isdead() {
        return dead;
    }

    public void sensta(double laikas) {
        this.amzius += laikas;
        if (amzius >= MIRTIES_TRUKME) {
            dead = true;
        } else if (amzius >= BRENDIMO_TRUKME) {
            adult = true;
        }
    }

    public void juda(Pozicija tikslas, double laikas) {
        if (!aplinka.arDiena()) {
            return; // Miega naktį
        }

        double judesioDydis = greitis * laikas;
        double atstumas = pozicija.atstumas(tikslas);

        if (atstumas <= judesioDydis) {
            pozicija.pakeisti(tikslas.x, tikslas.y);
        } else {
            double santykis = judesioDydis / atstumas;
            int naujaX = pozicija.x + (int)((tikslas.x - pozicija.x) * santykis);
            int naujaY = pozicija.y + (int)((tikslas.y - pozicija.y) * santykis);
            pozicija.pakeisti(naujaX, naujaY);
        }
    }

    public boolean galimaDaugintis() {
        return adult && !dead && !jauDauginosi;
    }

    @Override
    public void atnaujintiBusena(double laikas) {
        sensta(laikas);

        if (!aplinka.arDiena()) {
            return; // Miega naktį
        }

        if (galimaDaugintis() && new Random().nextDouble() < 0.9) {
            daugintis();
            jauDauginosi = true;
        }
    }

    public Gyvunas daugintis() {
        if (!galimaDaugintis()) {
            return null;
        }
        Gyvunas naujas = new Gyvunas(aplinka);
        jauDauginosi = true;
        System.out.println("[" + String.format("%.1f", aplinka.getLaikas()) + " val.] → Gyvūnas #" + id + " padaugino!");
        return naujas;
    }

    public String getBusena() {
        if (dead) return "Miręs";
        if (adult) return "Suaugęs";
        return "Jauniklis";
    }

    @Override
    public Gyvunas clone() throws CloneNotSupportedException {
        Gyvunas klonas = (Gyvunas) super.clone();
        // Primityvūs tipai kopijuojami automatiškai
        return klonas;
    }

    @Override
    public String toString() {
        return ("╔═══════════════════════════════\n" +
                "║ Gyvūnas: #" + id + "\n" +
                "╠═══════════════════════════════\n" +
                "║ eco.aplinka.Pozicija: " + pozicija.print() + "\n" +
                "║ Amžius: " + String.format("%.1f", amzius) + " val.\n" +
                "║ Greitis: " + greitis + " px/val.\n" +
                "║ Laikas: " + aplinka.getLaikas() + " val. (" + (aplinka.arDiena() ? "Diena" : "Naktis") + ")\n" +
                "║ Būsena: " + getBusena() + "\n" +
                "║ Gali daugintis: " + (galimaDaugintis() ? "Taip" : "Ne") + "\n" +
                "╚═══════════════════════════════");
    }
}