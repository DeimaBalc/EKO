package eco.nariai;

import eco.aplinka.Aplinka;
import eco.interfaces.Maistas;

public class Saulegraza extends Augalas implements Maistas {
    private int sekluSk = 0;
    private boolean jauDauginosi = false;

    public Saulegraza(Aplinka aplinka) {
        super(aplinka);
    }

    public Saulegraza(int x, int y, Aplinka aplinka) {
        super(x, y, aplinka);
    }

    public int getSekluSk() {
        return sekluSk;
    }

    public void setSekluSk(int sekluSk) {
        this.sekluSk = sekluSk;
    }

    public void sumazintiSeklas(int kiekis) {
        this.sekluSk -= kiekis;
        if (this.sekluSk <= 0) {
            this.bad = true;
            this.ripe = false;
        }
    }

    @Override
    public Saulegraza clone() throws CloneNotSupportedException{
        Saulegraza klonas = (Saulegraza) super.clone();
        return klonas;
    }


    @Override
    public boolean arYraPasiekiamas() {
        // Pelė gali valgyti, jei sėklų yra bent 100 ir augalas nesupuvęs
        return !this.isBad() && this.getSekluSk() >= 100;
    }

    @Override
    public int getResursuKiekis() {
        return this.getSekluSk();
    }

    @Override
    public void suvalgyta(int kiekis) {
        // Tiesiog kviečiame jau turimą metodą
        this.sumazintiSeklas(kiekis);
    }

    @Override
    public void atnaujintiBusena(double laikas) {
        super.atnaujintiBusena(laikas);

        if (bad) {
            sekluSk = 0;
        } else if (ripe) {
            int naujosSeklos = (int)(laikas * 30);
            sekluSk = Math.min(sekluSk + naujosSeklos, 2500);
        }

        if (galimaDaugintis()) {
            int kartai = Math.min(sekluSk / 50, 10);
            for (int i = 0; i < kartai && sekluSk >= 50; i++) {
                daugintis();
                sekluSk -= 50;
            }
            jauDauginosi = true;
        }
    }

    @Override
    public boolean galimaDaugintis() {
        return ripe && !bad && sekluSk >= 50 && !jauDauginosi;
    }

    @Override
    public Saulegraza daugintis() {
        if (!galimaDaugintis()) {
            return null;
        }
        Saulegraza nauja = new Saulegraza(aplinka);
        System.out.println("[" + String.format("%.1f", aplinka.getLaikas()) + " val.] → Saulėgraža #" + id + " padaugino!");
        return nauja;
    }

    @Override
    public String toString() {
        return ("╔═══════════════════════════════\n" +
                "║ Saulėgraža: #" + id + "\n" +
                "╠═══════════════════════════════\n" +
                "║ eco.aplinka.Pozicija: " + pozicija.print() + "\n" +
                "║ Amžius: " + String.format("%.1f", amzius) + " val.\n" +
                "║ Sėklų: " + sekluSk + "\n" +
                "║ Laikas: " + aplinka.getLaikas() + " val. (" + (aplinka.arDiena() ? "Diena" : "Naktis") + ")\n" +
                "║ Būsena: " + getBusena() + "\n" +
                "║ Gali daugintis: " + (galimaDaugintis() ? "Taip" : "Ne") + "\n" +
                "╚═══════════════════════════════");
    }
}