package eco.nariai;

import eco.aplinka.Aplinka;
import eco.aplinka.EkoObjektas;
import eco.aplinka.Pozicija;
import eco.interfaces.Maistas;
import eco.isimtys.EkoIsimtis;

import java.awt.*;

public class Gyvate extends Gyvunas {
    private double alkioLygis;
    private static final double MAX_ALKIS = 72.0; // Gali išgyventi ilgiau be maisto
    private static final double ALKIO_AUGIMAS = 1.0;
    private Pozicija klajojimoTikslas;

    public double BRENDIMO_TRUKME = 40.0;
    public double MIRTIES_TRUKME = 140.0;

    public Gyvate(Aplinka aplinka) {
        super(aplinka);
        this.alkioLygis = 0.0;
        this.greitis = 10.0; // Lėtesnė už pelę
    }

    public Gyvate(double x, double y, Aplinka aplinka) {
        super(x, y, aplinka);
        this.alkioLygis = 0.0;
        this.greitis = 10.0;
    }

    @Override
    public void sensta(double laikas) {
        this.amzius += laikas;
        if (amzius >= MIRTIES_TRUKME) {
            dead = true;
        } else if (amzius >= BRENDIMO_TRUKME) {
            adult = true;
        }
    }

    @Override
    public void atnaujintiBusena(double laikas) throws EkoIsimtis {
        super.atnaujintiBusena(laikas);

        if (dead) return;

        alkioLygis += laikas * ALKIO_AUGIMAS;

        if (alkioLygis >= MAX_ALKIS) {
            dead = true;
            System.out.printf("[%.1f val.] → Gyvatė #%d mirė iš bado!%n", aplinka.getLaikas(), id);
            return;
        }

        // PAGRINDINIS SKIRTUMAS: Miega dieną, aktyvi naktį.
        if (!aplinka.arDiena()) {
            if (alkioLygis > 30.0) { // Pradeda ieškoti maisto, kai labiau alkana
                ieskoMaisto(laikas);
            } else {
                klajoja(laikas);
            }
        }
    }

    private void ieskoMaisto(double laikas) {
        Maistas artimiausiasMaistas = suraskArtimiausiaMaista();

        if (artimiausiasMaistas != null) {
            EkoObjektas maistoObjektas = (EkoObjektas) artimiausiasMaistas;
            Pozicija tikslas = maistoObjektas.getPozicija();
            juda(tikslas, laikas);

            if (getAtstumas(tikslas) <= 5.0) {
                valgo(artimiausiasMaistas);
            }
        } else {
            klajoja(laikas);
        }
    }

    private void klajoja(double laikas) {
        if (klajojimoTikslas == null || getAtstumas(klajojimoTikslas) < 10) {
            klajojimoTikslas = new Pozicija();
        }
        juda(klajojimoTikslas, laikas);
    }

    private Maistas suraskArtimiausiaMaista() {
        Maistas artimiausiasMaistas = null;
        double minAtstumas = Double.MAX_VALUE;

        for (EkoObjektas objektas : aplinka.objektai) {
            // Gyvatė ieško tik pelių
            if (objektas instanceof Pele pele && pele.arPasiekiamas()) {
                double atstumas = getAtstumas(objektas.getPozicija());
                if (atstumas < minAtstumas) {
                    minAtstumas = atstumas;
                    artimiausiasMaistas = pele;
                }
            }
        }
        return artimiausiasMaistas;
    }

    private void valgo(Maistas maistas) {
        maistas.suvalgyta(1); // Kiekis nesvarbus, pelė tiesiog mirs
        alkioLygis = Math.max(0, alkioLygis - maistas.getResursuKiekis()); // Sumažina alkį

        System.out.printf("[%.1f val.] → Gyvatė #%d suvalgė pelę. Alkio lygis: %.1f%n", aplinka.getLaikas(), id, alkioLygis);
    }

    @Override
    public boolean galimaDaugintis() {
        return adult && !dead && !jauDauginosi && alkioLygis < 35.0;
    }

    @Override
    public Gyvate daugintis() {
        if (!galimaDaugintis()) {
            return null;
        }

        Gyvate naujaGyvate = new Gyvate(this.pozicija.x, this.pozicija.y, this.aplinka);
        jauDauginosi = true;

        System.out.printf(
                "[%.1f] Gyvatė #%d pasidaugino! Nauja gyvatė #%d.%n",
                aplinka.getLaikas(), this.id, naujaGyvate.getId()
        );
        return naujaGyvate;
    }

    @Override
    public String toString() {
        return String.format(
                """
                ╔═══════════════════════════════
                ║ Gyvatė: #%d
                ╠═══════════════════════════════
                ║ Pozicija: %s
                ║ Amžius: %.1f val.
                ║ Alkio lygis: %.1f
                ║ Greitis: %.1f px/val.
                ║ Laikas: %.1f val. (%s)
                ║ Būsena: %s
                ║ Gali daugintis: %s
                ╚═══════════════════════════════
                """,
                id, pozicija, amzius, alkioLygis, greitis, aplinka.getLaikas(), (aplinka.arDiena() ? "Diena" : "Naktis"), getBusena(), (galimaDaugintis() ? "Taip" : "Ne")
        );
    }

    @Override
    public void paint(Graphics g, int width, int height) {
        final int MIN_SIZE = 7;
        final double GROWTH_SCALE = 0.6;

        int size = MIN_SIZE + (int)(getAmzius() * GROWTH_SCALE);

        g.setColor(Color.GREEN);
        g.fillOval((int) pozicija.x, (int) pozicija.y, size, size);
    }
}