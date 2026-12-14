package cl.duoc.notariax.controller;

import cl.duoc.notariax.dto.LoginRequest;
import cl.duoc.notariax.dto.RecuperarClaveRequest;
import cl.duoc.notariax.dto.UsuarioRequest;
import cl.duoc.notariax.dto.UsuarioResponse;
import cl.duoc.notariax.model.Usuario;
import cl.duoc.notariax.repository.UsuarioRepository;
import jakarta.validation.Valid;
import java.util.Objects;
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
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioRepository usuarioRepository;

    public UsuarioController(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @PostMapping("/registro")
    public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody UsuarioRequest request) {
        if (usuarioRepository.existsById(request.rut())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        Usuario usuario = new Usuario(request.rut(), request.nombreCompleto(), request.email(), request.password());
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(usuarioRepository.save(usuario)));
    }

    @PostMapping("/login")
    public ResponseEntity<UsuarioResponse> login(@Valid @RequestBody LoginRequest request) {
        return usuarioRepository.findByEmail(request.email())
                .filter(usuario -> Objects.equals(usuario.getPassword(), request.password()))
                .map(usuario -> ResponseEntity.ok(toResponse(usuario)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }

    @PostMapping("/recuperar")
    public ResponseEntity<Void> recuperar(@Valid @RequestBody RecuperarClaveRequest request) {
        if (usuarioRepository.findByEmail(request.email()).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{rut}")
    public ResponseEntity<UsuarioResponse> obtener(@PathVariable String rut) {
        return usuarioRepository.findById(rut)
                .map(usuario -> ResponseEntity.ok(toResponse(usuario)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{rut}")
    public ResponseEntity<UsuarioResponse> actualizar(@PathVariable String rut, @Valid @RequestBody UsuarioRequest datos) {
        return usuarioRepository.findById(rut)
                .map(existente -> {
                    existente.setNombreCompleto(datos.nombreCompleto());
                    existente.setEmail(datos.email());
                    if (datos.password() != null) {
                        existente.setPassword(datos.password());
                    }
                    return ResponseEntity.ok(toResponse(usuarioRepository.save(existente)));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{rut}")
    public ResponseEntity<Void> eliminar(@PathVariable String rut) {
        if (!usuarioRepository.existsById(rut)) {
            return ResponseEntity.notFound().build();
        }
        usuarioRepository.deleteById(rut);
        return ResponseEntity.noContent().build();
    }

    private static UsuarioResponse toResponse(Usuario usuario) {
        return new UsuarioResponse(usuario.getRut(), usuario.getNombreCompleto(), usuario.getEmail());
    }
}
