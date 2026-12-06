package ma.fstt.gestionprofils.services;

import ma.fstt.gestionprofils.entities.Utilisateur;
import java.util.List;

public interface UtilisateurService {
    List<Utilisateur> getAllUtilisateurs();
    Utilisateur getUtilisateurById(Long id);
    Utilisateur createUtilisateur(Utilisateur utilisateur, List<Long> profilIds);
    Utilisateur updateUtilisateur(Long id, Utilisateur utilisateur, List<Long> profilIds);
    void deleteUtilisateur(Long id);
    Utilisateur assignProfilsToUtilisateur(Long utilisateurId, List<Long> profilIds);
}
