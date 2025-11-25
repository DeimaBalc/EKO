package eco.aplinka;

public class Aplinka {
    private double laikas = 0.0;
    public Klimatas klimatas;

    public Aplinka() {this.klimatas = new Klimatas();}

    public Klimatas getKlimatas() {
        return this.klimatas;
    }

    public double getLaikas() {
        return laikas;
    }

    public void setLaikas(double laik) {
        laikas = laik;
    }
    public boolean arDiena() {
        int valandos = (int) laikas;
        return valandos % 24 >= 6 && valandos % 24 < 18;
    }

    public void incLaikas(double laik) {
        laikas += laik;

        klimatas.atnaujintiKlimatoSalygas(arDiena());
    }

    public void resetLaikas() {
        laikas = 0;
    }
}