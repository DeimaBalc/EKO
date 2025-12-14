package eco.nariai;

import eco.aplinka.Aplinka;
import eco.aplinka.EkoObjektas;
import eco.aplinka.Pozicija;
import eco.interfaces.Maistas;
import eco.isimtys.EkoIsimtis;
import eco.isimtys.NeteisingaBusenaIsimtis; // Importuojame naują išimtį
import java.awt.*;
import java.util.Random;

public class Pele extends Gyvunas implements Maistas {

    private double alkioLygis;
    private static final double MAX_ALKIS = 48.0;
    private static final double ALKIO_AUGIMAS = 1.0;
    private Pozicija klajojimoTikslas;
    private double greitis;

    public double BRENDIMO_TRUKME = 20.0;
    public double MIRTIES_TRUKME = 120.0;

    public Pele(Aplinka aplinka) {
        super(aplinka);
        this.alkioLygis = 0.0;
        this.greitis = 15.0;
    }

    public Pele(double x, double y, Aplinka aplinka) {
        super(x, y, aplinka);
        this.alkioLygis = 0.0;
        this.greitis = 15.0;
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
        if (dead) { return; }

        alkioLygis += laikas * ALKIO_AUGIMAS;

        if (!aplinka.arDiena()) {
            return; // Miega naktį
        }

        if (alkioLygis >= MAX_ALKIS) {
            dead = true;
            return;
        }

        if (alkioLygis > 20.0) {
            iesko(laikas);
        } else {
            klajoja(laikas);
        }
    }


    public void iesko(double laikas) throws NeteisingaBusenaIsimtis {
        Maistas artimiausiasMaistas = suraskArtimiausiaMaista();

        if (artimiausiasMaistas != null) {
            EkoObjektas maistoObjektas = (EkoObjektas) artimiausiasMaistas;


            if (!artimiausiasMaistas.arPasiekiamas()) {
                throw new NeteisingaBusenaIsimtis(
                        "Pelė #" + this.id + " bando valgyti maistą, kuris nebepasiekiamas.",
                        maistoObjektas.getId()
                );
            }

            Pozicija tikslas = maistoObjektas.getPozicija();
            juda(tikslas, laikas);

            if (getAtstumas(tikslas) <= 10.0) {
                valgo(artimiausiasMaistas);
            }
        } else {
            klajoja(laikas);
        }
    }

    // `valgo` no longer throws an exception because the check is done before it's called.
    private void valgo(Maistas maistas) {
        int valgomasKiekis = Math.min(100, maistas.getResursuKiekis());
        maistas.suvalgyta(valgomasKiekis);
        alkioLygis = Math.max(0, alkioLygis - valgomasKiekis * 0.2);
    }



    private Maistas suraskArtimiausiaMaista() {
        Maistas artimiausiasMaistas = null;
        double minAtstumas = Double.MAX_VALUE;
        for (EkoObjektas objektas : aplinka.objektai) {
            if (objektas instanceof Maistas maistas && maistas.arPasiekiamas() && maistas.getTipas() != MaistoTipas.GYVUNINIS) {
                double atstumas = getAtstumas(objektas.getPozicija());
                if (atstumas < minAtstumas) { minAtstumas = atstumas; artimiausiasMaistas = maistas; }
            }
        }
        return artimiausiasMaistas;
    }

    private void klajoja(double laikas) {
        if (klajojimoTikslas == null || getAtstumas(klajojimoTikslas) < 10) { klajojimoTikslas = new Pozicija(); }
        juda(klajojimoTikslas, laikas);
    }

    public double getAlkioLygis() { return alkioLygis; }
    public double getGreitis() { return greitis; }

    @Override
    public void suvalgyta(int kiekis) { this.dead = true; }

    @Override
    public MaistoTipas getTipas() { return MaistoTipas.GYVUNINIS; }

    @Override
    public boolean arPasiekiamas() { return !this.dead; }

    @Override
    public int getResursuKiekis() { return 50; }

    @Override
    public void sunaudotiResursa(int a){ dead = true; }

    @Override
    public Pele clone() throws CloneNotSupportedException { return (Pele) super.clone(); }

    @Override
    public boolean galimaDaugintis() { return adult && !dead && !jauDauginosi
            && alkioLygis < 20.0 && new Random().nextDouble() < 0.8; }

    @Override
    public Pele daugintis() {
        if (!galimaDaugintis()) { return null; }
        Pele naujaPele = new Pele(this.pozicija.x, this.pozicija.y, this.aplinka);
        jauDauginosi = true;
        return naujaPele;
    }

    @Override
    public void paint(Graphics g, int width, int height) {
        final int MIN_SIZE = 4;
        final double GROWTH_SCALE = 0.5;
        int size = MIN_SIZE + (int)(getAmzius() * GROWTH_SCALE);
        g.setColor(Color.GRAY);
        g.fillOval((int) pozicija.x, (int) pozicija.y, size, size);
    }
}