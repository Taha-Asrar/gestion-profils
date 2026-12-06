package ma.fstt.gestionprofils.repositories;

import ma.fstt.gestionprofils.entities.Droit;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface DroitRepository extends JpaRepository<Droit, Long> {
    Optional<Droit> findByCode(String code);
    boolean existsByCode(String code);
}
