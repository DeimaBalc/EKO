package eco.aplinka;

import java.util.Random;

enum OroSalygos {
    SAULETA,
    LYJA,
    SNIEGAS
}

public class Klimatas {
    private double laikas = 0.0;
    private double temperatura;
    private OroSalygos oroSalygos;
    private Random rand = new Random();

    public Klimatas() {
        // Pradinės sąlygos
        this.temperatura = 15.0; // Pradžioje - vidutinė temperatūra
        this.oroSalygos = OroSalygos.SAULETA;
    }

    public double getTemperatura() { return temperatura; }
    public OroSalygos getOroSalygos() { return oroSalygos; }



    public void atnaujintiKlimatoSalygas(boolean arDiena) {
        // Supaprastinta temperatūros kaita:
        // Dieną šilčiau, naktį vėsiau.
        if (arDiena) {
            // Dienos temperatūra svyruoja apie 15-20 laipsnių
            temperatura = 15 + rand.nextDouble() * 5;
        } else {
            // Nakties temperatūra svyruoja apie 5-10 laipsnių
            temperatura = 5 + rand.nextDouble() * 5;
        }

        // Retkarčiais įvyksta šalna (demonstravimui)
        if (rand.nextDouble() < 0.05) { // 5% šansas šalnai
            temperatura = 3.0;
        }

        // Atnaujiname oro sąlygas pagal temperatūrą
        if (temperatura <= 4.0) {
            oroSalygos = OroSalygos.SNIEGAS; // Arba bent jau labai šalta
        } else if (rand.nextDouble() < 0.2) { // 20% šansas lietui (jei nėra per šalta)
            oroSalygos = OroSalygos.LYJA;
        } else {
            oroSalygos = OroSalygos.SAULETA;
        }
    }

}