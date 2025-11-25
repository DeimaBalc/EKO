package eco.interfaces;

import eco.aplinka.EkoObjektas;

public interface Maistas extends Resursas {

    void suvalgyta(int kiekis);

    default void print(EkoObjektas objektas) {
        System.out.println("Saulėgrąža #" + objektas.getId() + " atkąsta!");
    }

}
