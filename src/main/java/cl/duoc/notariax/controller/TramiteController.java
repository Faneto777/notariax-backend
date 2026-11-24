package cl.duoc.notariax.controller;

import cl.duoc.notariax.model.Tramite;
import cl.duoc.notariax.repository.TramiteRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tramites")
public class TramiteController {

    private final TramiteRepository tramiteRepository;

    public TramiteController(TramiteRepository tramiteRepository) {
        this.tramiteRepository = tramiteRepository;
    }

    @GetMapping
    public List<Tramite> listar() {
        return tramiteRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Tramite> obtener(@PathVariable Long id) {
        return tramiteRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Tramite> crear(@RequestBody Tramite tramite) {
        tramite.setId(null);
        if (tramite.getFechaCreacion() == null) {
            tramite.setFechaCreacion(LocalDateTime.now());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(tramiteRepository.save(tramite));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Tramite> actualizar(@PathVariable Long id, @RequestBody Tramite datos) {
        return tramiteRepository.findById(id)
                .map(existente -> {
                    existente.setTipoTramite(datos.getTipoTramite());
                    existente.setAntecedentes(datos.getAntecedentes());
                    existente.setDocumentoAdjunto(datos.getDocumentoAdjunto());
                    existente.setEstado(datos.getEstado());
                    return ResponseEntity.ok(tramiteRepository.save(existente));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!tramiteRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        tramiteRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
