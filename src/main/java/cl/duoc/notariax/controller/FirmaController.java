package cl.duoc.notariax.controller;

import cl.duoc.notariax.dto.FirmaRequest;
import cl.duoc.notariax.dto.FirmaResponse;
import cl.duoc.notariax.model.Firma;
import cl.duoc.notariax.model.Tramite;
import cl.duoc.notariax.repository.FirmaRepository;
import cl.duoc.notariax.repository.TramiteRepository;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/firmas")
public class FirmaController {

    private static final String ESTADO_FIRMADO = "FIRMADO";

    private final FirmaRepository firmaRepository;
    private final TramiteRepository tramiteRepository;

    public FirmaController(FirmaRepository firmaRepository, TramiteRepository tramiteRepository) {
        this.firmaRepository = firmaRepository;
        this.tramiteRepository = tramiteRepository;
    }

    @PostMapping
    public ResponseEntity<FirmaResponse> crear(@Valid @RequestBody FirmaRequest request) {
        Tramite tramite = tramiteRepository.findById(request.tramiteId()).orElse(null);
        if (tramite == null) {
            return ResponseEntity.notFound().build();
        }
        if (firmaRepository.findByTramiteId(tramite.getId()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        Firma firma = new Firma();
        firma.setTramiteId(tramite.getId());
        firma.setFirmado(true);
        firma.setFechaFirma(LocalDateTime.now());
        Firma guardada = firmaRepository.save(firma);
        tramite.setEstado(ESTADO_FIRMADO);
        tramiteRepository.save(tramite);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(guardada));
    }

    @GetMapping("/tramite/{tramiteId}")
    public ResponseEntity<FirmaResponse> obtenerPorTramite(@PathVariable Long tramiteId) {
        return firmaRepository.findByTramiteId(tramiteId)
                .map(firma -> ResponseEntity.ok(toResponse(firma)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private static FirmaResponse toResponse(Firma firma) {
        String fecha = firma.getFechaFirma() == null ? null : firma.getFechaFirma().toString();
        return new FirmaResponse(firma.getId(), firma.getTramiteId(), firma.getFirmado(), fecha);
    }
}
