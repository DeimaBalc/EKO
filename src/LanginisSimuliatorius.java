public class LanginisSimuliatorius {
    public static void main(String[] args) {
        // 1. Create the simulation engine
        EKO sim = new EKO();

        // 2. Create the main window
        MainWindow frame = new MainWindow();

        // 3. Link them together
        frame.setSimuliatorius(sim);
        sim.setComponent(frame.getRootPane()); // Pass a component for repaint
    }
}