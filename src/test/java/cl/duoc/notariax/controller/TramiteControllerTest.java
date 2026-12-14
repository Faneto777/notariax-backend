package cl.duoc.notariax.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.duoc.notariax.dto.TramiteRequest;
import cl.duoc.notariax.dto.TramiteResponse;
import cl.duoc.notariax.model.Tramite;
import cl.duoc.notariax.repository.TramiteRepository;
import cl.duoc.notariax.repository.UsuarioRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class TramiteControllerTest {

    private static final String RUT = "12345678-9";

    @Mock
    private TramiteRepository tramiteRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    private TramiteController controller;

    @BeforeEach
    void setUp() {
        controller = new TramiteController(tramiteRepository, usuarioRepository);
    }

    @Test
    void crearAsignaRutEstadoPendienteYFecha() {
        when(usuarioRepository.existsById(RUT)).thenReturn(true);
        when(tramiteRepository.save(any(Tramite.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ResponseEntity<TramiteResponse> respuesta = controller.crear(new TramiteRequest(RUT, "Poder", "Sin antecedentes", true));

        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
        assertEquals(RUT, respuesta.getBody().rut());
        assertEquals("PENDIENTE", respuesta.getBody().estado());
        assertNotNull(respuesta.getBody().fechaCreacion());
    }

    @Test
    void crearRechazaUsuarioInexistente() {
        when(usuarioRepository.existsById(RUT)).thenReturn(false);

        ResponseEntity<TramiteResponse> respuesta = controller.crear(new TramiteRequest(RUT, "Poder", "Sin antecedentes", true));

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        verify(tramiteRepository, never()).save(any(Tramite.class));
    }

    @Test
    void listarFiltraPorRut() {
        Tramite tramite = new Tramite();
        tramite.setRut(RUT);
        when(tramiteRepository.findByRut(RUT)).thenReturn(List.of(tramite));

        List<TramiteResponse> respuesta = controller.listar(RUT);

        assertEquals(1, respuesta.size());
        assertEquals(RUT, respuesta.get(0).rut());
    }

    @Test
    void listarSinRutDevuelveTodos() {
        when(tramiteRepository.findAll()).thenReturn(List.of(new Tramite(), new Tramite()));

        assertEquals(2, controller.listar(null).size());
    }

    @Test
    void obtenerTramiteInexistenteDevuelveNotFound() {
        when(tramiteRepository.findById(5L)).thenReturn(Optional.empty());

        assertEquals(HttpStatus.NOT_FOUND, controller.obtener(5L).getStatusCode());
    }

    @Test
    void actualizarNoCambiaElEstado() {
        Tramite existente = new Tramite();
        existente.setRut(RUT);
        existente.setEstado("FIRMADO");
        when(tramiteRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(tramiteRepository.save(existente)).thenReturn(existente);

        ResponseEntity<TramiteResponse> respuesta = controller.actualizar(1L, new TramiteRequest(RUT, "Poder", "Actualizado", false));

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals("FIRMADO", respuesta.getBody().estado());
        assertEquals("Actualizado", respuesta.getBody().antecedentes());
    }

    @Test
    void eliminarTramiteInexistenteDevuelveNotFound() {
        when(tramiteRepository.existsById(9L)).thenReturn(false);

        assertEquals(HttpStatus.NOT_FOUND, controller.eliminar(9L).getStatusCode());
        verify(tramiteRepository, never()).deleteById(9L);
    }

    @Test
    void eliminarTramiteExistenteDevuelveNoContent() {
        when(tramiteRepository.existsById(1L)).thenReturn(true);

        assertEquals(HttpStatus.NO_CONTENT, controller.eliminar(1L).getStatusCode());
        verify(tramiteRepository).deleteById(1L);
    }
}
