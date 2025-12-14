package eco.aplinka;

import eco.isimtys.EkoIsimtis;
import java.awt.*;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public abstract class EkoObjektas implements Cloneable, Serializable {
    private static transient int ID_COUNTER = 0; // Static for globally unique IDs
    protected final int id;
    protected Pozicija pozicija;
    protected Aplinka aplinka;

    public abstract double getAmzius();

    public EkoObjektas(double x, double y, Aplinka aplinka) {
        this.id = ++ID_COUNTER;
        this.pozicija = new Pozicija(x, y);
        this.aplinka = aplinka;
        aplinka.objektai.add(this);

    }

    public EkoObjektas(Aplinka aplinka) {
        this(randomCoord(1000), randomCoord(800), aplinka);
    }

    public static void resetIdCounter() {
        ID_COUNTER = 0;
    }

    public int getId() {
        return id;
    }

    public Pozicija getPozicija() {
        return pozicija;
    }

    public abstract void atnaujintiBusena(double laikas) throws EkoIsimtis;

    @Override
    public EkoObjektas clone() throws CloneNotSupportedException {
        EkoObjektas klonas = (EkoObjektas) super.clone();
        return klonas;
    }

    @Override
    public String toString() {
        return String.format(
                """
                ╔═══════════════════════════════
                ║ Objektas: #%d
                ╠═══════════════════════════════
                ║ Pozicija: %s
                ║ Laikas: %.1f val. (%s)
                ╚═══════════════════════════════
                """,
                id,
                pozicija,
                aplinka.getLaikas(),
                aplinka.arDiena() ? "Diena" : "Naktis"
        );
    }


    private static int randomCoord(int range) {
        return (int) (Math.random() * (range + 1));
    }

    public abstract void paint(Graphics g, int width, int height);
}