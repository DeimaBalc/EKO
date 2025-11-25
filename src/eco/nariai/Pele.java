package eco.nariai;

import eco.aplinka.Aplinka;
import eco.aplinka.EkoObjektas;
import eco.interfaces.Maistas;

import java.util.List;

public class Pele extends Gyvunas {
    private double alkioLygis = 0.0;
    private static final double MAX_ALKIS = 48.0;
    private static final double ALKIO_DIDEJIMAS = 1.0;

    public Pele(Aplinka aplinka) {
        super(aplinka);
    }

    public Pele(int x, int y, Aplinka aplinka) {
        super(x, y, aplinka);
    }

    @Override
    public void atnaujintiBusena(double laikas) {
        super.atnaujintiBusena(laikas);

        alkioLygis += laikas * ALKIO_DIDEJIMAS;

        if (alkioLygis >= MAX_ALKIS) {
            dead = true;
            System.out.println("[" + String.format("%.1f", aplinka.getLaikas()) + " val.] → Pelė #" + id + " mirė iš bado!");
            return;
        }

        if (alkioLygis >= 6) {
            iesko(visiObjektai, laikas);
        }
    }

    public void iesko(List<EkoObjektas> objektai, double laikas) {
        Maistas artimiausiasMaistas = null;
        EkoObjektas artimiausiasObjektas = null; // Reikalingas pozicijai gauti
        double minAtstumas = Double.MAX_VALUE;

        for (EkoObjektas obj : objektai) {
            // Ieškome bet ko, kas yra "Valgomas"
            if (obj instanceof Maistas maistas) {
                // Naudojame interfeiso metodą patikrinti
                if (maistas.arYraPasiekiamas()) {
                    double atstumas = pozicija.atstumas(obj.getPozicija()); // Poziciją gauname iš eco.aplinka.EkoObjektas
                    if (atstumas < minAtstumas) {
                        minAtstumas = atstumas;
                        artimiausiasMaistas = maistas;
                        artimiausiasObjektas = obj;
                    }
                }
            }
        }

        if (artimiausiasMaistas != null) {
            System.out.println("[" + String.format("%.1f", aplinka.getLaikas()) +
                    " val.] → Pelė #" + id + " juda link Saulėgražos #" + artimiausiasObjektas.getId() +
                    " (atstumas: " + String.format("%.1f", minAtstumas) + ")");

            juda(artimiausiasObjektas.getPozicija(), laikas);
            System.out.println("       Po judesio: Pelė #" + id + " pozicija: " + pozicija.print() +
                    ", atstumas iki Saulėgražos: " + String.format("%.1f", pozicija.atstumas(artimiausiasObjektas.getPozicija())));

            if (pozicija.atstumas(artimiausiasObjektas.getPozicija()) <= 10) {
                valgo(artimiausiasMaistas, artimiausiasObjektas);
            }
        }
    }

    public void valgo(Maistas maistas, EkoObjektas objektas) {
        int priesSeklu = maistas.getResursuKiekis(); // Naudojame interfeiso metodą
        maistas.suvalgyta(100); // Naudojame interfeiso metodą
        int poSeklu = maistas.getResursuKiekis();

        alkioLygis = Math.max(0, alkioLygis - 12.0);

        System.out.println("[" + String.format("%.1f", aplinka.getLaikas()) + " val.] → Pelė #" + id + " suvalgo 100 sėklų iš Saulegrąžos #" + objektas.getId());
        System.out.println("    Sėklų liko: " + poSeklu + " (buvo: " + priesSeklu + ")");
        System.out.println("    Alkio lygis: " + String.format("%.1f", alkioLygis));

        maistas.print(objektas);

        if (objektas instanceof Augalas augalas) {
            if (augalas.isBad()) {
                System.out.println("[" + String.format("%.1f", aplinka.getLaikas()) + " val.] → Objektas #" + objektas.getId() + " supuvo po valgymo!");
            }
        }
    }

    @Override
    public Pele clone() throws CloneNotSupportedException {
        Pele klonas = (Pele) super.clone();
        // double tipas kopijuojamas automatiškai
        return klonas;
    }

    @Override
    public Pele daugintis() {
        Pele nauja = new Pele(aplinka);
        jauDauginosi = true;
        System.out.println("[" + String.format("%.1f", aplinka.getLaikas()) + " val.] → Pelė #" + id + " padaugino!");
        return nauja;
    }

    @Override
    public String toString() {
        return ("╔═══════════════════════════════\n" +
                "║ Pelė: #" + id + "\n" +
                "╠═══════════════════════════════\n" +
                "║ eco.aplinka.Pozicija: " + pozicija.print() + "\n" +
                "║ Amžius: " + String.format("%.1f", amzius) + " val.\n" +
                "║ Alkio lygis: " + String.format("%.1f", alkioLygis) + "\n" +
                "║ Greitis: " + greitis + " px/val.\n" +
                "║ Laikas: " + aplinka.getLaikas() + " val. (" + (aplinka.arDiena() ? "Diena" : "Naktis") + ")\n" +
                "║ Būsena: " + getBusena() + "\n" +
                "║ Gali daugintis: " + (galimaDaugintis() ? "Taip" : "Ne") + "\n" +
                "╚═══════════════════════════════");
    }
}