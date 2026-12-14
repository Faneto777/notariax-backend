package cl.duoc.notariax.controller;

import cl.duoc.notariax.dto.TramiteRequest;
import cl.duoc.notariax.dto.TramiteResponse;
import cl.duoc.notariax.model.Tramite;
import cl.duoc.notariax.repository.TramiteRepository;
import cl.duoc.notariax.repository.UsuarioRepository;
import jakarta.validation.Valid;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tramites")
public class TramiteController {

    private static final String ESTADO_PENDIENTE = "PENDIENTE";

    private final TramiteRepository tramiteRepository;
    private final UsuarioRepository usuarioRepository;

    public TramiteController(TramiteRepository tramiteRepository, UsuarioRepository usuarioRepository) {
        this.tramiteRepository = tramiteRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping
    public List<TramiteResponse> listar(@RequestParam(required = false) String rut) {
        List<Tramite> tramites = rut == null ? tramiteRepository.findAll() : tramiteRepository.findByRut(rut);
        return tramites.stream().map(TramiteController::toResponse).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<TramiteResponse> obtener(@PathVariable Long id) {
        return tramiteRepository.findById(id)
                .map(tramite -> ResponseEntity.ok(toResponse(tramite)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<TramiteResponse> crear(@Valid @RequestBody TramiteRequest request) {
        if (!usuarioRepository.existsById(request.rut())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        Tramite tramite = new Tramite();
        tramite.setRut(request.rut());
        tramite.setTipoTramite(request.tipoTramite());
        tramite.setAntecedentes(request.antecedentes());
        tramite.setDocumentoAdjunto(request.documentoAdjunto());
        tramite.setEstado(ESTADO_PENDIENTE);
        tramite.setFechaCreacion(LocalDateTime.now());
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(tramiteRepository.save(tramite)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TramiteResponse> actualizar(@PathVariable Long id, @Valid @RequestBody TramiteRequest request) {
        return tramiteRepository.findById(id)
                .map(existente -> {
                    existente.setTipoTramite(request.tipoTramite());
                    existente.setAntecedentes(request.antecedentes());
                    existente.setDocumentoAdjunto(request.documentoAdjunto());
                    return ResponseEntity.ok(toResponse(tramiteRepository.save(existente)));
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

    static TramiteResponse toResponse(Tramite tramite) {
        String fecha = tramite.getFechaCreacion() == null ? null : tramite.getFechaCreacion().toString();
        return new TramiteResponse(
                tramite.getId(),
                tramite.getRut(),
                tramite.getTipoTramite(),
                tramite.getAntecedentes(),
                tramite.getDocumentoAdjunto(),
                tramite.getEstado(),
                fecha
        );
    }
}
