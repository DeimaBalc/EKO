package eco.aplinka;
import java.util.Iterator;
import java.util.List;
import java.io.Serializable;

public class Aplinka implements Iterable<EkoObjektas>, Serializable{

    private double laikas = 0.0; // Time in hours (can be fractional)
    private final Klimatas klimatas;
    public List<EkoObjektas> objektai;

    public Aplinka(List<EkoObjektas> objektai) {
        this.klimatas = new Klimatas();
        this.objektai = objektai;
    }

    public List<EkoObjektas> getObjektai(){
        return objektai;
    }

    public void addObjektas(EkoObjektas o) { objektai.add(o); }
    public void removeObjektas(EkoObjektas o) { objektai.remove(o); }

    public Klimatas getKlimatas() { return klimatas; }
    public double getLaikas() { return laikas; }
    public void setLaikas(double laikas) { this.laikas = laikas; }

    @Override
    public Iterator<EkoObjektas> iterator() {
        return objektai.iterator();
    }

    public void incLaikas(double laikoPokytis) {
        this.laikas += laikoPokytis;
        klimatas.atnaujintiKlimatoSalygas(arDiena());
    }

    public void resetLaikas() {
        this.laikas = 0.0;
    }

    public boolean arDiena() {
        return getNormalizedValanda() >= 6 && getNormalizedValanda() < 18;
    }

    private int getNormalizedValanda() {
        return (int) Math.floor(laikas) % 24; // Normalize time to 0..23 for day cycle
    }
}