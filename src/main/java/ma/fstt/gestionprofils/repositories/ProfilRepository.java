package ma.fstt.gestionprofils.repositories;

import ma.fstt.gestionprofils.entities.Profil;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ProfilRepository extends JpaRepository<Profil, Long> {
    Optional<Profil> findByNom(String nom);
    boolean existsByNom(String nom);
}
