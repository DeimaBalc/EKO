import eco.aplinka.Aplinka;
import eco.aplinka.EkoObjektas;
import eco.nariai.Augalas;
import eco.nariai.Gyvunas;
import eco.nariai.Pele;
import eco.nariai.Saulegraza;

import java.util.*;

public class EKO {
    private static void atnaujintiVisus(double laikas, Aplinka aplinka) {
        if (EkoObjektas.getVisiObjektai() == null) return;

        aplinka.incLaikas(laikas);
        int dydis = EkoObjektas.getVisiObjektai().size();

        for (int i = 0; i < dydis; i++) {
            EkoObjektas ekoObjektas = EkoObjektas.getVisiObjektai().get(i);
            ekoObjektas.atnaujintiBusena(laikas);
        }

        EkoObjektas.getVisiObjektai().removeIf(obj -> {
            if (obj instanceof Augalas a) {
                if (a.isBad()) {
                    System.out.println("[" + String.format("%.1f", aplinka.getLaikas()) + " val.] → eco.nariai.Augalas #" + a.getId() + " mirė!");
                    return true;
                }
            } else if (obj instanceof Gyvunas g) {
                if (g.isdead()) {
                    System.out.println("[" + String.format("%.1f", aplinka.getLaikas()) + " val.] → Gyvūnas #" + g.getId() + " mirė!");
                    return true;
                }
            }
            return false;
        });
    }

    public static void main(String[] args) {

        Aplinka aplinka1 = new Aplinka();
        List<EkoObjektas> objektai = new ArrayList<>();
        EkoObjektas.setVisiObjektai(objektai);

        System.out.println("═══════════════════════════════════════════");
        System.out.println("    EKOSISTEMOS SIMULIACIJA 1");
        System.out.println("═══════════════════════════════════════════\n");

        Saulegraza s1 = new Saulegraza(100, 150, aplinka1);
        Saulegraza s2 = new Saulegraza(200, 200, aplinka1);
        Pele p1 = new Pele(200, 400, aplinka1);

        runSimulation(aplinka1, objektai);


        Aplinka aplinka2 = new Aplinka();
        objektai.clear();

        System.out.println("\n═══════════════════════════════════════════");
        System.out.println("    EKOSISTEMOS SIMULIACIJA 2");
        System.out.println("═══════════════════════════════════════════\n");


        Saulegraza s3 = new Saulegraza(100, 100, aplinka2);
        Saulegraza s4 = new Saulegraza(300, 300, aplinka2);
        Pele p2 = new Pele(200, 200, aplinka2);

        runSimulation(aplinka2, objektai);
    }

    private static void runSimulation(Aplinka aplinka, List<EkoObjektas> objektai) {
        System.out.println("Pradinė būsena:");
        System.out.println("  Saulėgražų: 2");
        System.out.println("  Pelių: 1");
        System.out.println("  Iš viso objektų: " + objektai.size());

        System.out.println("\n--- Simuliacija prasideda ---\n");

        double zingsnis = 0.5;

        for (double i = 0.5; i <= 50; i+=zingsnis) {
            atnaujintiVisus(zingsnis, aplinka);

            if (i % 5 == 0) {
                spausdintiStatistika(i, aplinka, objektai);
            }
        }

        spausdintiGalutineStatistika(aplinka, objektai);
    }

    private static void spausdintiStatistika(double valandos, Aplinka aplinka, List<EkoObjektas> objektai) {
        int saulegrazu = 0;
        int peliu = 0;

        for (EkoObjektas obj : objektai) {
            if (obj instanceof Saulegraza) saulegrazu++;
            else if (obj instanceof Pele) peliu++;
        }

        System.out.println("Po " + valandos + " val:");
        System.out.println("  Laikas: " + String.format("%.1f", aplinka.getLaikas()) + " val. (" +
                (aplinka.arDiena() ? "Diena" : "Naktis") + ")");
        System.out.println("  Saulėgražų: " + saulegrazu);
        System.out.println("  Pelių: " + peliu);
        System.out.println("  Iš viso: " + objektai.size());
        System.out.println();
    }

    private static void spausdintiGalutineStatistika(Aplinka aplinka, List<EkoObjektas> objektai) {
        System.out.println("═══════════════════════════════════════════");
        System.out.println("    SIMULIACIJA BAIGTA");
        System.out.println("═══════════════════════════════════════════");

        int saulegrazu = 0, peliu = 0, augalu = 0, gyvunu = 0;

        for (EkoObjektas obj : objektai) {
            if (obj instanceof Saulegraza) saulegrazu++;
            else if (obj instanceof Pele) peliu++;
            else if (obj instanceof Augalas) augalu++;
            else if (obj instanceof Gyvunas) gyvunu++;
        }

        System.out.println("\nGalutinė statistika:");
        System.out.println("  Saulėgražų: " + saulegrazu);
        System.out.println("  Pelių: " + peliu);
        System.out.println("  Augalų: " + augalu);
        System.out.println("  Gyvūnų: " + gyvunu);
        System.out.println("  Bendras objektų skaičius: " + objektai.size());
        System.out.println("  Simuliacijos trukmė: " + String.format("%.1f", aplinka.getLaikas()) + " val.");
    }
}