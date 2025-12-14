package eco.nariai;

import eco.aplinka.Aplinka;
import eco.interfaces.Maistas;
import eco.isimtys.EkoIsimtis;

import java.awt.*;
import java.util.Random;

public class Saulegraza extends Augalas implements Maistas {
    private int sekluSk = 0;
    private boolean jauDauginosi = false;

    public Saulegraza(Aplinka aplinka) {
        super(aplinka);
    }
    public Saulegraza(double x, double y, Aplinka aplinka) {
        super(x, y, aplinka);
    }

    public int getSekluSk() {
        return sekluSk;
    }
    public void setSekluSk(int sekluSk) {
        this.sekluSk = sekluSk;
    }

    @Override
    public void sunaudotiResursa(int kiekis) {
        this.sekluSk -= kiekis;
        if (this.sekluSk <= 0) {
            this.bad = true;
            this.ripe = false;
        }
    }


    @Override
    public boolean arPasiekiamas() {
        // Pelė gali valgyti, jei sėklų yra bent 100 ir augalas nesupuvęs
        return !this.isBad() && this.getSekluSk() >= 100;
    }

    @Override
    public MaistoTipas getTipas() {
        return MaistoTipas.AUGALINIS;
    }

    @Override
    public int getResursuKiekis() {
        return this.getSekluSk();
    }

    @Override
    public void suvalgyta(int kiekis) {
        // Tiesiog kviečiame jau turimą metodą
        this.sunaudotiResursa(kiekis);
    }

    @Override
    public void atnaujintiBusena(double laikas) throws EkoIsimtis {
        super.atnaujintiBusena(laikas);

        if(getAmzius() < 0){throw new EkoIsimtis();}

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
    public Saulegraza clone() throws CloneNotSupportedException{
        return (Saulegraza) super.clone();
    }

    @Override
    public boolean galimaDaugintis() {
        return ripe && !bad && sekluSk >= 50 && !jauDauginosi;
    }


    @Override
    public Saulegraza daugintis() {
        if (!galimaDaugintis()) return null;

        // Create a new object instead of cloning
        Saulegraza naujaSaulegraza = new Saulegraza(this.aplinka);

        sekluSk -= 50; // Consume seeds for reproduction

        System.out.printf(
                "[%.1f] Saulegraza #%d pasidaugino! Nauja saulėgraža #%d.%n",
                aplinka.getLaikas(), this.id, naujaSaulegraza.getId()
        );
        return naujaSaulegraza;
    }

    @Override
    public String toString() {
        return ("╔═══════════════════════════════\n" +
                "║ Saulėgraža: #" + id + "\n" +
                "╠═══════════════════════════════\n" +
                "║ eco.aplinka.Pozicija: " + pozicija.toString() + "\n" +
                "║ Amžius: " + String.format("%.1f", amzius) + " val.\n" +
                "║ Sėklų: " + sekluSk + "\n" +
                "║ Laikas: " + aplinka.getLaikas() + " val. (" + (aplinka.arDiena() ? "Diena" : "Naktis") + ")\n" +
                "║ Būsena: " + getBusena() + "\n" +
                "║ Gali daugintis: " + (galimaDaugintis() ? "Taip" : "Ne") + "\n" +
                "╚═══════════════════════════════");
    }

    @Override
    public void paint(Graphics g, int width, int height) {
        final int MIN_SIZE = 4;
        final double GROWTH_SCALE = 0.8;

        int size = MIN_SIZE + (int)(getAmzius() * GROWTH_SCALE);

        // Make ripe plants stand out
        if (isRipe()) {
            g.setColor(Color.ORANGE);
            size += 4; // Add a few pixels to ripe plants
        } else if (isBad()) {
            g.setColor(new Color(139, 69, 19)); // Brown
        } else {
            g.setColor(Color.YELLOW);
        }
        g.fillOval((int) pozicija.x, (int) pozicija.y, size, size);
    }
}