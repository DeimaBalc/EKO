package eco.nariai;

import eco.aplinka.Aplinka;
import eco.aplinka.EkoObjektas;
import eco.aplinka.Pozicija;
import eco.interfaces.Judeti;
import eco.isimtys.EkoIsimtis;

import java.awt.*;
import java.util.Random;

public abstract class Gyvunas extends EkoObjektas implements Judeti {
    protected double amzius;
    protected boolean adult; // Ar gyvūnas pilnai subrendęs
    protected boolean dead;  // Ar gyvūnas mirė
    protected double greitis;
    protected boolean jauDauginosi = false;

    public double BRENDIMO_TRUKME = 12.0;
    public double MIRTIES_TRUKME = 120.0;

    public Gyvunas(Aplinka aplinka) {
        super(aplinka);
        this.amzius = 0.0;
        this.greitis = 30.0;
    }

    public Gyvunas(double x, double y, Aplinka aplinka) {
        super(x, y, aplinka);
        this.amzius = 0.0;
        this.greitis = 100.0;
    }

    public double getAmzius() {
        return amzius;
    }

    public void setGreitis(double greitis) { this.greitis = greitis; }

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


        double judesioDydis = greitis * laikas; // Kiek galima pajudėti šiuo metu
        double atstumas = getAtstumas(tikslas);

        if (atstumas <= judesioDydis) {
            pozicija.pakeisti(tikslas.x, tikslas.y);
        } else {
            // Dalinis judėjimas, jei nepasiekiama tikslinė pozicija
            double santykis = judesioDydis / atstumas;
            double naujaX = pozicija.x + (tikslas.x - pozicija.x) * santykis;
            double naujaY = pozicija.y + (tikslas.y - pozicija.y) * santykis;
            pozicija.pakeisti(naujaX, naujaY);
        }
    }

    public double getAtstumas(Pozicija tikslas) {
        return pozicija.atstumas(tikslas);
    }

    @Override
    public void atnaujintiBusena(double laikas) throws EkoIsimtis {
        sensta(laikas);

        if (!aplinka.arDiena()) {
            return; // Gyvūnas miega naktį
        }

        // Patikrina ir vykdo dauginimosi logiką
        if (galimaDaugintis() && new Random().nextDouble() < 0.9) {
            daugintis();
            jauDauginosi = true;
        }
    }

    public boolean galimaDaugintis() {
        return adult && !dead && !jauDauginosi;
    }

    public abstract Gyvunas daugintis();

    @Override
    public Gyvunas clone() throws CloneNotSupportedException {
        Gyvunas klonas = (Gyvunas) super.clone();
        klonas.pozicija = new Pozicija(this.pozicija.x, this.pozicija.y); // Nauja pozicija klonui
        klonas.jauDauginosi = false; // Klonuotas gyvūnas nebandė daugintis
        return klonas;
    }

    public String getBusena() {
        if (dead) return "Miręs";
        if (adult) return "Suaugęs";
        return "Jauniklis";
    }

    @Override
    public String toString() {
        return String.format(
                """
                ╔═══════════════════════════════
                ║ Gyvūnas: #%d
                ╠═══════════════════════════════
                ║ Pozicija: %s
                ║ Amžius: %.1f val.
                ║ Greitis: %.1f px/val.
                ║ Laikas: %.1f val. (%s)
                ║ Būsena: %s
                ║ Gali daugintis: %s
                ╚═══════════════════════════════
                """,
                id,
                pozicija,
                amzius,
                greitis,
                aplinka.getLaikas(),
                aplinka.arDiena() ? "Diena" : "Naktis",
                getBusena(),
                galimaDaugintis() ? "Taip" : "Ne"
        );
    }

    public void paint(Graphics g, int width, int height){}
}