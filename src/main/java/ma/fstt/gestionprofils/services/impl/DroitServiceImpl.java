package ma.fstt.gestionprofils.services.impl;

import jakarta.persistence.EntityNotFoundException;
import ma.fstt.gestionprofils.entities.Droit;
import ma.fstt.gestionprofils.repositories.DroitRepository;
import ma.fstt.gestionprofils.repositories.ProfilRepository;
import ma.fstt.gestionprofils.services.DroitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class DroitServiceImpl implements DroitService {
    @Autowired private DroitRepository repository;
    @Autowired private ProfilRepository profilRepository;
    public List<Droit> getAllDroits() { return repository.findAll(); }
    public Droit getDroitById(Long id) { return repository.findById(id).orElseThrow(() -> new EntityNotFoundException("Droit " + id + " introuvable")); }
    public Droit createDroit(Droit droit) { return repository.save(droit); }
    public Droit updateDroit(Long id, Droit droit) {
        Droit current = getDroitById(id);
        current.setCode(droit.getCode()); current.setLibelle(droit.getLibelle());
        return repository.save(current);
    }
    @Transactional
    public void deleteDroit(Long id) {
        Droit droit = getDroitById(id);
        profilRepository.findAll().forEach(profil -> {
            if (profil.getDroits().removeIf(existing -> existing.getId().equals(id))) profilRepository.save(profil);
        });
        repository.delete(droit);
    }
}
