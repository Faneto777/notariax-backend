package cl.duoc.notariax.repository;

import cl.duoc.notariax.model.Tramite;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TramiteRepository extends JpaRepository<Tramite, Long> {

    List<Tramite> findByRut(String rut);
}
