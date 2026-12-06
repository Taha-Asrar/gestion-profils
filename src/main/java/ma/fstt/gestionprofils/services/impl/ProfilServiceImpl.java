package ma.fstt.gestionprofils.services.impl;

import jakarta.persistence.EntityNotFoundException;
import ma.fstt.gestionprofils.entities.Droit;
import ma.fstt.gestionprofils.entities.Profil;
import ma.fstt.gestionprofils.repositories.DroitRepository;
import ma.fstt.gestionprofils.repositories.ProfilRepository;
import ma.fstt.gestionprofils.repositories.UtilisateurRepository;
import ma.fstt.gestionprofils.services.ProfilService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.LinkedHashSet;
import java.util.List;

@Service
public class ProfilServiceImpl implements ProfilService {
    @Autowired private ProfilRepository repository;
    @Autowired private DroitRepository droitRepository;
    @Autowired private UtilisateurRepository utilisateurRepository;
    public List<Profil> getAllProfils() { return repository.findAll(); }
    public Profil getProfilById(Long id) { return repository.findById(id).orElseThrow(() -> new EntityNotFoundException("Profil " + id + " introuvable")); }
    public Profil createProfil(Profil profil) { return repository.save(profil); }
    public Profil updateProfil(Long id, Profil profil) {
        Profil current = getProfilById(id);
        current.setNom(profil.getNom()); current.setDescription(profil.getDescription());
        if (profil.getDroits() != null) current.setDroits(profil.getDroits());
        return repository.save(current);
    }
    @Transactional
    public void deleteProfil(Long id) {
        Profil profil = getProfilById(id);
        utilisateurRepository.findAll().forEach(utilisateur -> {
            if (utilisateur.getProfils().removeIf(existing -> existing.getId().equals(id))) utilisateurRepository.save(utilisateur);
        });
        repository.delete(profil);
    }
    @Transactional
    public Profil assignDroitsToProfil(Long profilId, List<Long> droitIds) {
        Profil profil = getProfilById(profilId);
        List<Long> ids = droitIds == null ? List.of() : droitIds;
        List<Droit> droits = droitRepository.findAllById(ids);
        if (droits.size() != new LinkedHashSet<>(ids).size()) throw new EntityNotFoundException("Un ou plusieurs droits sont introuvables");
        profil.setDroits(new LinkedHashSet<>(droits));
        return repository.save(profil);
    }
}
