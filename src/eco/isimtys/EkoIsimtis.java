package eco.isimtys;

public class EkoIsimtis extends Exception {

    // Standartinis konstruktorius
    public EkoIsimtis() {
        super();
    }

    // Konstruktorius su klaidos tekstu
    public EkoIsimtis(String message) {
        super(message);
    }
}
