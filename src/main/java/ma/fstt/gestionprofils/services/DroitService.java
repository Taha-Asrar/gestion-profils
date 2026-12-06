package ma.fstt.gestionprofils.services;

import ma.fstt.gestionprofils.entities.Droit;
import java.util.List;

public interface DroitService {
    List<Droit> getAllDroits();
    Droit getDroitById(Long id);
    Droit createDroit(Droit droit);
    Droit updateDroit(Long id, Droit droit);
    void deleteDroit(Long id);
}
