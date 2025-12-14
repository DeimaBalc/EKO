import eco.aplinka.Aplinka;
import eco.aplinka.EkoObjektas;
import eco.isimtys.NeteisingaBusenaIsimtis;
import eco.nariai.*;

import javax.swing.*;
import java.awt.*;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

class DrawingPanel extends JPanel {

    private EKO simuliatorius = null;
    public void setSimuliatorius(EKO simuliatorius){
        this.simuliatorius=simuliatorius;
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        int w = getWidth();
        int h = getHeight();

        // Nupiešti visus objektus

        List<EkoObjektas> list = simuliatorius.aplinka.getObjektai();
        for (EkoObjektas eo:list) {
            eo.paint(g, w, h);
        }
    }
}

class MainWindow extends JFrame
{
    private DrawingPanel drawingPanel = null;
    private EKO simuliatorius = null;
    private Thread simulationThread = null;

    public void setSimuliatorius(EKO simuliatorius){
        this.simuliatorius=simuliatorius;
        drawingPanel.setSimuliatorius(simuliatorius);
    }

    public MainWindow(){
        super();
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLayout(new BorderLayout());

        // Piešymo panelė
        drawingPanel = new DrawingPanel(); // Įsiminti lauke
        drawingPanel.setPreferredSize(new Dimension(1000, 800));
        this.add(drawingPanel, BorderLayout.CENTER);

        // Mygtukai
        JPanel buttonsPanel = new JPanel();
        final JButton startButton = new JButton("Start");
        final JButton saveButton = new JButton("Save State");
        final JButton loadButton = new JButton("Load and Continue State");

        // Mygtukų veiksmai
        startButton.addActionListener(e -> {
            // 1. Stop the previous simulation if it's running
            if (simulationThread != null && simulationThread.isAlive()) {
                simuliatorius.stop();
                try {
                    // Wait for the old thread to finish
                    simulationThread.join();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    System.err.println("Interrupted while waiting for simulation to stop.");
                }
            }

            // 2. Change button text to "Restart" after the first click
            if (startButton.getText().equals("Start")) {
                startButton.setText("Restart");
            }

            // 3. Reset the simulation state
            simuliatorius.reset();

            // 4. Start a new simulation in a new thread
            simulationThread = new Thread(simuliatorius);
            simulationThread.start();
        });

        saveButton.addActionListener(e -> {
            if (simuliatorius != null) {
                // Run save in a separate thread to not freeze the UI
                new Thread(() -> simuliatorius.saveState("eko_simulation.sav")).start();
            }
        });

        loadButton.addActionListener(e -> {
            // 1. Stop the previous simulation if it's running
            if (simulationThread != null && simulationThread.isAlive()) {
                simuliatorius.stop();
                try {
                    simulationThread.join(); // Wait for the old thread to finish
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    System.err.println("Interrupted while waiting for simulation to stop.");
                }
            }

            // 2. Load the state into a new EKO instance
            EKO loadedSim = EKO.loadState("eko_simulation.sav");
            if (loadedSim != null) {
                // Ensure the 'paintComponent' (which is transient) is restored
                loadedSim.setComponent(this.simuliatorius.paintComponent);

                // 3. Replace the current simulator with the loaded one
                this.setSimuliatorius(loadedSim);

                // Update button text if needed
                if (startButton.getText().equals("Start")) {
                    startButton.setText("Restart");
                }

                // 4. Start a new simulation thread with the loaded state
                simulationThread = new Thread(this.simuliatorius);
                simulationThread.start();
            }
        });

        buttonsPanel.add(startButton);
        buttonsPanel.add(saveButton);
        buttonsPanel.add(loadButton);

        this.add(buttonsPanel, BorderLayout.SOUTH);

        this.pack();
        this.setLocationRelativeTo(null); // centras ekrane
        this.setVisible(true);
    }
}

public class EKO implements Runnable, Serializable{

    List<EkoObjektas> objektai = new CopyOnWriteArrayList<>();
    Aplinka aplinka;

    private volatile boolean started = false;
    public void start(){started=true;}
    public boolean isStarted(){return started;}

    transient Component paintComponent = null;
    public void setComponent(Component paintComponent){
        this.paintComponent = paintComponent;
    }

    public EKO(){
        this.aplinka = new Aplinka(this.objektai);
        reset();
    }

    public void reset(){
        aplinka.objektai.clear();
        for (int i = 0; i < 10; i++){
            aplinka.objektai.add(new Saulegraza(aplinka));
            aplinka.objektai.add(new Saulegraza(aplinka));
            aplinka.objektai.add(new Pele(aplinka));
            aplinka.objektai.add(new Gyvate(aplinka));
        }
    }

    public void stop() {
        started = false;
    }

    @Override
    public void run() {
        started = true;

        long lastLogicUpdateTime = System.currentTimeMillis();
        long lastFrameTime = System.currentTimeMillis();

        final double logicTimeStep = 1;
        final int LOGIC_UPDATE_INTERVAL_MS = 50;
        final int FRAME_INTERVAL_MS = 16;

        while (started && !Thread.currentThread().isInterrupted()) {
            long now = System.currentTimeMillis();

            if (now - lastLogicUpdateTime > LOGIC_UPDATE_INTERVAL_MS) {
                atnaujintiVisus(logicTimeStep, aplinka);
                lastLogicUpdateTime = now;
            }

            if (now - lastFrameTime > FRAME_INTERVAL_MS && paintComponent != null) {
                SwingUtilities.invokeLater(() -> paintComponent.repaint());
                lastFrameTime = now;
            }

            try {
                Thread.sleep(1);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break; // išeiname iš ciklo
            }
        }
    }

    public void saveState(String filename) {
        // Pause simulation logic while saving
        boolean wasRunning = this.isStarted();
        this.stop();

        try (java.io.FileOutputStream fos = new java.io.FileOutputStream(filename);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {

            oos.writeObject(this); // Write the entire EKO object
            System.out.println("Simulation state saved successfully to " + filename);

        } catch (java.io.IOException e) {
            System.err.println("Error saving state: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Resume simulation if it was running before
            if (wasRunning) {
                new Thread(this).start();
            }
        }
    }

    public static EKO loadState(String filename) {
        try (java.io.FileInputStream fis = new java.io.FileInputStream(filename);
             ObjectInputStream ois = new ObjectInputStream(fis)) {

            EKO loadedEko = (EKO) ois.readObject();
            System.out.println("Simulation state loaded successfully from " + filename);
            // Re-initialize the transient list reference after loading
            loadedEko.objektai = loadedEko.aplinka.objektai;
            return loadedEko;

        } catch (java.io.IOException | ClassNotFoundException e) {
            System.err.println("Error loading state: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    private static void atnaujintiVisus(double laikas, Aplinka aplinka) {

        if (aplinka.getObjektai() == null) return;
        aplinka.incLaikas(laikas);
        List<EkoObjektas> naujiObjektai = new ArrayList<>();

        for (EkoObjektas ekoObjektas : aplinka) {
            if ((ekoObjektas instanceof Gyvunas && ((Gyvunas) ekoObjektas).isdead()) ||
                    (ekoObjektas instanceof Augalas && ((Augalas) ekoObjektas).isBad())) {
                continue;
            }

            try {
                ekoObjektas.atnaujintiBusena(laikas);
            } catch (NeteisingaBusenaIsimtis e) {
                // Pagavome klaidą! Išvedame diagnostinę informaciją į konsolę.
                System.err.println("!!! SIMULIACIJOS KLAIDA: Įvyko išimtis atnaujinant objektą ID: " + ekoObjektas.getId());
                System.err.println("    > Priežastis: " + e.getMessage());
                // Galėtume čia sustabdyti simuliaciją, bet dabar tiesiog pranešame ir tęsiame.
            } catch (Exception e) {
                // Gera praktika yra pagauti ir kitas, bendresnes išimtis.
                System.err.println("!!! Įvyko netikėta klaida objekte ID: " + ekoObjektas.getId() + ". " + e.getMessage());
            }

            // ... (reprodukcijos kodas lieka toks pat) ...
            if (ekoObjektas instanceof Augalas a) {
                if (a.galimaDaugintis()) {
                    Augalas palikuonis = a.daugintis();
                    if (palikuonis != null) { naujiObjektai.add(palikuonis); }
                }
            } else if (ekoObjektas instanceof Gyvunas g) {
                if (g.galimaDaugintis()) {
                    Gyvunas palikuonis = g.daugintis();
                    if (palikuonis != null) { naujiObjektai.add(palikuonis); }
                }
            }
        }

        if (!naujiObjektai.isEmpty()) {
            aplinka.getObjektai().addAll(naujiObjektai);
        }

        aplinka.getObjektai().removeIf(obj ->
            (obj instanceof Augalas a && a.isBad()) || (obj instanceof Gyvunas g && g.isdead()));
    }

    private static void runSimulation(Aplinka aplinka) {
        System.out.println("Pradinė būsena:");
        spausdintiStatistika(0, aplinka);

        System.out.println("\n--- Simuliacija prasideda ---\n");

        double zingsnis = 0.5;
        double trukme = 100; // Simulation duration

        for (double i = zingsnis; i <= trukme; i += zingsnis) {
            atnaujintiVisus(zingsnis, aplinka);

            if (i % 10 == 0) {
                spausdintiStatistika(i, aplinka);
            }
        }
        spausdintiGalutineStatistika(aplinka);
    }

    private static void spausdintiStatistika(double valandos, Aplinka aplinka) {
        // Create counters and set them to 0
        int saulegrazu = 0;
        int peliu = 0;
        int gyvaciu = 0;

        // Loop through every object in the environment's list
        for (EkoObjektas obj : aplinka) {
            // Check the type of each object and increase the correct counter
            if (obj instanceof Saulegraza) {
                saulegrazu++;
            } else if (obj instanceof Pele) {
                peliu++;
            } else if (obj instanceof Gyvate) {
                gyvaciu++;
            }
        }

        if (valandos == 0) {
            System.out.println("  Saulėgrąžų: " + saulegrazu);
            System.out.println("  Pelių: " + peliu);
            System.out.println("  Gyvačių: " + gyvaciu);
            System.out.println("  Iš viso objektų: " + aplinka.getObjektai().size());
        } else {
            System.out.printf("Po %.0f valandų:%n", valandos);
            System.out.println("  Laikas: " + String.format("%.1f", aplinka.getLaikas()) + " val. (" +
                    (aplinka.arDiena() ? "Diena" : "Naktis") + ")");
            System.out.println("  Saulėgrąžų: " + saulegrazu);
            System.out.println("  Pelių: " + peliu);
            System.out.println("  Gyvačių: " + gyvaciu);
            System.out.println("  Iš viso: " + aplinka.getObjektai().size());
        }
        System.out.println();
    }

    private static void spausdintiGalutineStatistika(Aplinka aplinka) {
        System.out.println("═══════════════════════════════════════════");
        System.out.println("    SIMULIACIJA BAIGTA");
        System.out.println("═══════════════════════════════════════════");

        // Create counters for all types we want to track
        int saulegrazu = 0;
        int peliu = 0;
        int gyvaciu = 0;
        int augalu = 0; // General plant count
        int gyvunu = 0; // General animal count

        // Loop through all objects
        for (EkoObjektas obj : aplinka) {
            // Check for specific types first
            if (obj instanceof Saulegraza) {
                saulegrazu++;
            } else if (obj instanceof Pele) {
                peliu++;
            } else if (obj instanceof Gyvate) {
                gyvaciu++;
            }

            // Also check for general categories
            if (obj instanceof Augalas) {
                augalu++;
            } else if (obj instanceof Gyvunas) {
                gyvunu++;
            }
        }

        System.out.println("\nGalutinė statistika:");
        System.out.println("  Saulėgrąžų: " + saulegrazu);
        System.out.println("  Pelių: " + peliu);
        System.out.println("  Gyvačių: " + gyvaciu);
        System.out.println("  Iš viso augalų: " + augalu);
        System.out.println("  Iš viso gyvūnų: " + gyvunu);
        System.out.println("  Bendras objektų skaičius: " + aplinka.getObjektai().size());
        System.out.println("  Simuliacijos trukmė: " + String.format("%.1f", aplinka.getLaikas()) + " val.");
    }
}

