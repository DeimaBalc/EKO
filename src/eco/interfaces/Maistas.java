package eco.interfaces;

import eco.aplinka.EkoObjektas;

public interface Maistas extends Resursas {
    void suvalgyta(int kiekis);


    MaistoTipas getTipas();

    default void printInfo(EkoObjektas objektas) {
        System.out.println(String.format("Objektas Id: %d yra %s.", objektas.getId(), getTipas()));
    }

    enum MaistoTipas {
        AUGALINIS,
        GYVUNINIS
    }
}