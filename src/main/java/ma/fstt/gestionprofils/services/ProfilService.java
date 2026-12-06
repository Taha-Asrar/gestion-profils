package ma.fstt.gestionprofils.services;

import ma.fstt.gestionprofils.entities.Profil;
import java.util.List;

public interface ProfilService {
    List<Profil> getAllProfils();
    Profil getProfilById(Long id);
    Profil createProfil(Profil profil);
    Profil updateProfil(Long id, Profil profil);
    void deleteProfil(Long id);
    Profil assignDroitsToProfil(Long profilId, List<Long> droitIds);
}
