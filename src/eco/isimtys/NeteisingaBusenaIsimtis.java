package eco.isimtys;

public class NeteisingaBusenaIsimtis extends EkoIsimtis {

    private final int objektoId;

    public NeteisingaBusenaIsimtis(String message, int objektoId) {
        super(message); // Perduoda žinutę bazinės klasės konstruktoriui
        this.objektoId = objektoId;
    }

    public int getObjektoId() {
        return objektoId;
    }

    // Perrašome metodą, kad grąžintų pilnesnę klaidos informaciją
    @Override
    public String getMessage() {
        return super.getMessage() + " (Objekto ID: " + objektoId + ")";
    }
}

