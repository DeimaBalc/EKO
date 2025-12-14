package eco.interfaces;

import eco.aplinka.Pozicija;

public interface Judeti {

    void juda(Pozicija tikslas, double greitis);
    double getAtstumas(Pozicija tikslas);
}