package ma.fstt.gestionprofils.config;

import ma.fstt.gestionprofils.entities.Droit;
import ma.fstt.gestionprofils.entities.Profil;
import ma.fstt.gestionprofils.entities.Utilisateur;
import ma.fstt.gestionprofils.repositories.DroitRepository;
import ma.fstt.gestionprofils.repositories.ProfilRepository;
import ma.fstt.gestionprofils.repositories.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.util.LinkedHashSet;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {
    @Autowired private DroitRepository droitRepository;
    @Autowired private ProfilRepository profilRepository;
    @Autowired private UtilisateurRepository utilisateurRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @Override @Transactional
    public void run(String... args) {
        List<Droit> defaults = List.of(
                new Droit("PROFIL_READ", "Consulter les profils"),
                new Droit("PROFIL_CREATE", "Créer un profil"),
                new Droit("PROFIL_UPDATE", "Modifier un profil"),
                new Droit("PROFIL_DELETE", "Supprimer un profil"),
                new Droit("USER_MANAGE", "Gérer les utilisateurs"));
        defaults.forEach(d -> { if (!droitRepository.existsByCode(d.getCode())) droitRepository.save(d); });
        List<Droit> allDroits = droitRepository.findAll();
        Profil admin = profilRepository.findByNom("ADMIN").orElseGet(() -> {
            Profil p = new Profil("ADMIN", "Administrateur avec tous les droits");
            p.setDroits(new LinkedHashSet<>(allDroits));
            return profilRepository.save(p);
        });
        if (admin.getDroits().isEmpty()) { admin.setDroits(new LinkedHashSet<>(allDroits)); profilRepository.save(admin); }
        Profil user = profilRepository.findByNom("UTILISATEUR").orElseGet(() -> {
            Profil p = new Profil("UTILISATEUR", "Utilisateur standard");
            droitRepository.findByCode("PROFIL_READ").ifPresent(d -> p.setDroits(new LinkedHashSet<>(List.of(d))));
            return profilRepository.save(p);
        });
        if (!utilisateurRepository.existsByUsername("admin")) utilisateurRepository.save(newUtilisateur("admin", "admin@fstt.ma", admin));
        if (!utilisateurRepository.existsByUsername("user")) utilisateurRepository.save(newUtilisateur("user", "user@fstt.ma", user));
    }
    private Utilisateur newUtilisateur(String username, String email, Profil profil) {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setUsername(username); utilisateur.setEmail(email);
        utilisateur.setPassword(passwordEncoder.encode("1234")); utilisateur.setActif(true);
        utilisateur.setProfils(new LinkedHashSet<>(List.of(profil)));
        return utilisateur;
    }
}
