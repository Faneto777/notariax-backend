package cl.duoc.notariax.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.duoc.notariax.model.Tramite;
import cl.duoc.notariax.repository.TramiteRepository;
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

    @Mock
    private TramiteRepository tramiteRepository;

    private TramiteController controller;

    @BeforeEach
    void setUp() {
        controller = new TramiteController(tramiteRepository);
    }

    @Test
    void crearAsignaFechaDeCreacionSiNoVieneYLimpiaId() {
        Tramite tramite = new Tramite();
        tramite.setId(99L);
        tramite.setTipoTramite("Poder");
        when(tramiteRepository.save(any(Tramite.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ResponseEntity<Tramite> respuesta = controller.crear(tramite);

        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
        assertEquals(null, respuesta.getBody().getId());
        assertNotNull(respuesta.getBody().getFechaCreacion());
    }

    @Test
    void obtenerTramiteInexistenteDevuelveNotFound() {
        when(tramiteRepository.findById(5L)).thenReturn(Optional.empty());

        assertEquals(HttpStatus.NOT_FOUND, controller.obtener(5L).getStatusCode());
    }

    @Test
    void actualizarCambiaEstadoDelTramite() {
        Tramite existente = new Tramite();
        existente.setEstado("PENDIENTE");
        Tramite datos = new Tramite();
        datos.setEstado("FIRMADO");
        when(tramiteRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(tramiteRepository.save(existente)).thenReturn(existente);

        ResponseEntity<Tramite> respuesta = controller.actualizar(1L, datos);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals("FIRMADO", respuesta.getBody().getEstado());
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
