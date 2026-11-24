package cl.duoc.notariax.repository;

import cl.duoc.notariax.model.Firma;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface FirmaRepository extends JpaRepository<Firma, Long> {

    Optional<Firma> findByTramiteId(Long tramiteId);
}