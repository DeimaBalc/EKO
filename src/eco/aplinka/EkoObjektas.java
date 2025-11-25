package eco.aplinka;

import eco.interfaces.Resursas;

import java.util.List;
import java.util.Random;

public abstract class EkoObjektas implements Cloneable{
    private static int ID_COUNTER = 0;
    protected final int id;
    protected Pozicija pozicija;
    protected Aplinka aplinka;
    protected static List<EkoObjektas> visiObjektai;

    public EkoObjektas(int x, int y, Aplinka aplinka) {
        this.id = ++ID_COUNTER;
        this.pozicija = new Pozicija(x, y);
        this.aplinka = aplinka;
        if (visiObjektai != null) {
            visiObjektai.add(this);
        }
    }

    public static List<EkoObjektas> getVisiObjektai() {
        return visiObjektai;
    }

    public static void setVisiObjektai(List<EkoObjektas> visiObjektai) {
        EkoObjektas.visiObjektai = visiObjektai;
    }

    public EkoObjektas(Aplinka aplinka) {
        this(new Random().nextInt(1001), new Random().nextInt(801), aplinka);
    }



    public abstract void atnaujintiBusena(double laikas);

    public Pozicija getPozicija() {
        return pozicija;
    }

    public int getId() {
        return id;
    }

    @Override
    public EkoObjektas clone() throws CloneNotSupportedException {
        EkoObjektas klonas = (EkoObjektas) super.clone();
        // Nukopijuojame poziciją, kad būtų nepriklausoma
        klonas.pozicija = new Pozicija(this.pozicija.x, this.pozicija.y);
        // Aplinka lieka ta pati (shallow copy)
        return klonas;
    }

    @Override
    public String toString() {
        return ("╔═══════════════════════════════\n" +
                "║ Objektas: #" + id + "\n" +
                "╠═══════════════════════════════\n" +
                "║ Pozicija: " + pozicija.print() + "\n" +
                "║ Laikas: " + aplinka.getLaikas() + " val. (" + (aplinka.arDiena() ? "Diena" : "Naktis") + ")\n" +
                "╚═══════════════════════════════");
    }

    public void println() {
        System.out.println(this);
    }
}