package ma.fstt.gestionprofils.services.impl;

import jakarta.persistence.EntityNotFoundException;
import ma.fstt.gestionprofils.entities.Profil;
import ma.fstt.gestionprofils.entities.Utilisateur;
import ma.fstt.gestionprofils.repositories.ProfilRepository;
import ma.fstt.gestionprofils.repositories.UtilisateurRepository;
import ma.fstt.gestionprofils.services.UtilisateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.LinkedHashSet;
import java.util.List;

@Service
public class UtilisateurServiceImpl implements UtilisateurService {
    @Autowired private UtilisateurRepository repository;
    @Autowired private ProfilRepository profilRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    public List<Utilisateur> getAllUtilisateurs() { return repository.findAll(); }
    public Utilisateur getUtilisateurById(Long id) { return repository.findById(id).orElseThrow(() -> new EntityNotFoundException("Utilisateur " + id + " introuvable")); }
    private List<Profil> resolveProfils(List<Long> ids) {
        List<Long> safeIds = ids == null ? List.of() : ids;
        List<Profil> profils = profilRepository.findAllById(safeIds);
        if (profils.size() != new LinkedHashSet<>(safeIds).size()) throw new EntityNotFoundException("Un ou plusieurs profils sont introuvables");
        return profils;
    }
    @Transactional
    public Utilisateur createUtilisateur(Utilisateur utilisateur, List<Long> profilIds) {
        if (utilisateur.getPassword() == null || utilisateur.getPassword().isBlank()) throw new IllegalArgumentException("Le mot de passe est obligatoire");
        utilisateur.setPassword(passwordEncoder.encode(utilisateur.getPassword()));
        utilisateur.setProfils(new LinkedHashSet<>(resolveProfils(profilIds)));
        if (utilisateur.getActif() == null) utilisateur.setActif(true);
        return repository.save(utilisateur);
    }
    @Transactional
    public Utilisateur updateUtilisateur(Long id, Utilisateur input, List<Long> profilIds) {
        Utilisateur current = getUtilisateurById(id);
        current.setUsername(input.getUsername()); current.setEmail(input.getEmail());
        if (input.getActif() != null) current.setActif(input.getActif());
        if (input.getPassword() != null && !input.getPassword().isBlank()) current.setPassword(passwordEncoder.encode(input.getPassword()));
        current.setProfils(new LinkedHashSet<>(resolveProfils(profilIds)));
        return repository.save(current);
    }
    public void deleteUtilisateur(Long id) { repository.delete(getUtilisateurById(id)); }
    @Transactional
    public Utilisateur assignProfilsToUtilisateur(Long id, List<Long> profilIds) {
        Utilisateur utilisateur = getUtilisateurById(id);
        utilisateur.setProfils(new LinkedHashSet<>(resolveProfils(profilIds)));
        return repository.save(utilisateur);
    }
}
