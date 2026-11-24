package cl.duoc.notariax.controller;

import cl.duoc.notariax.model.Firma;
import cl.duoc.notariax.repository.FirmaRepository;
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
@RequestMapping("/firmas")
public class FirmaController {

    private final FirmaRepository firmaRepository;

    public FirmaController(FirmaRepository firmaRepository) {
        this.firmaRepository = firmaRepository;
    }

    @GetMapping
    public List<Firma> listar() {
        return firmaRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Firma> obtener(@PathVariable Long id) {
        return firmaRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/tramite/{tramiteId}")
    public ResponseEntity<Firma> obtenerPorTramite(@PathVariable Long tramiteId) {
        return firmaRepository.findByTramiteId(tramiteId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Firma> crear(@RequestBody Firma firma) {
        firma.setId(null);
        if (firma.getFechaFirma() == null && Boolean.TRUE.equals(firma.getFirmado())) {
            firma.setFechaFirma(LocalDateTime.now());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(firmaRepository.save(firma));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Firma> actualizar(@PathVariable Long id, @RequestBody Firma datos) {
        return firmaRepository.findById(id)
                .map(existente -> {
                    existente.setTramiteId(datos.getTramiteId());
                    existente.setFirmado(datos.getFirmado());
                    existente.setFechaFirma(datos.getFechaFirma());
                    return ResponseEntity.ok(firmaRepository.save(existente));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!firmaRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        firmaRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
