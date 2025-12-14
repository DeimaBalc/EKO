package eco.nariai;

import eco.aplinka.Aplinka;
import eco.aplinka.EkoObjektas;
import eco.isimtys.EkoIsimtis;

import java.awt.*;

public abstract class Augalas extends EkoObjektas {
    protected double amzius;
    protected boolean ripe, bad;

    public static final double SUNOKIMO_TRUKME = 24.0;
    public static final double GEDIMO_TRUKME = SUNOKIMO_TRUKME + 24.0;

    // Konstruktorai
    public Augalas(Aplinka aplinka) {
        super(aplinka);
        this.amzius = 0.0;
    }

    public Augalas(double x, double y, Aplinka aplinka) {
        super(x, y, aplinka);
        this.amzius = 0.0;
    }

    // Getter'iai ir Setter'iai
    public double getAmzius() {
        return amzius;
    }

    public boolean isRipe() {
        return ripe;
    }

    public boolean isBad() {
        return bad;
    }


    public void auga(double laikas) {
        if (bad) return; // Jei augalas supuvęs, jis nebeauga

        double augimoFaktorius = aplinka.arDiena() ? 1.0 : 0.5; // Diena augalas auga dvigubai greičiau
        this.amzius += laikas * augimoFaktorius;
    }

    public void auga() {
        auga(1.0); // Numatytasis augimo laikas
    }

    @Override
    public void atnaujintiBusena(double laikas) throws EkoIsimtis {
        auga(laikas);

        // Tikrina, ar augalas sunoksta ar supūva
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

    public boolean galimaDaugintis() {
        return ripe && !bad;
    }

    @Override
    public Augalas clone() throws CloneNotSupportedException {
        // Primityvūs tipai (double, boolean) kopijuojami automatiškai
        return (Augalas) super.clone();
    }

    public abstract Augalas daugintis();

    public String getBusena() {
        if (bad) return "Supuvusi";
        if (ripe) return "Sunokusi";
        return "Auga";
    }

    @Override
    public String toString() {
        return String.format(
                """
                ╔═══════════════════════════════
                ║ Augalas: #%d
                ╠═══════════════════════════════
                ║ Pozicija: %s
                ║ Amžius: %.1f val.
                ║ Būsena: %s
                ╚═══════════════════════════════
                """,
                id,
                pozicija,
                amzius,
                getBusena()
        );
    }

    public void paint(Graphics g, int width, int height){}
}