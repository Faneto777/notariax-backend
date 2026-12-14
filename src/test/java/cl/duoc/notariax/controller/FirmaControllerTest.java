package cl.duoc.notariax.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.duoc.notariax.dto.FirmaRequest;
import cl.duoc.notariax.dto.FirmaResponse;
import cl.duoc.notariax.model.Firma;
import cl.duoc.notariax.model.Tramite;
import cl.duoc.notariax.repository.FirmaRepository;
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
class FirmaControllerTest {

    @Mock
    private FirmaRepository firmaRepository;

    @Mock
    private TramiteRepository tramiteRepository;

    private FirmaController controller;

    @BeforeEach
    void setUp() {
        controller = new FirmaController(firmaRepository, tramiteRepository);
    }

    @Test
    void crearFirmaMarcaElTramiteComoFirmado() {
        Tramite tramite = new Tramite();
        tramite.setId(1L);
        tramite.setEstado("PENDIENTE");
        when(tramiteRepository.findById(1L)).thenReturn(Optional.of(tramite));
        when(firmaRepository.findByTramiteId(1L)).thenReturn(Optional.empty());
        when(firmaRepository.save(any(Firma.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ResponseEntity<FirmaResponse> respuesta = controller.crear(new FirmaRequest(1L, "1234"));

        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
        assertEquals(true, respuesta.getBody().firmado());
        assertNotNull(respuesta.getBody().fechaFirma());
        assertEquals("FIRMADO", tramite.getEstado());
    }

    @Test
    void crearFirmaRechazaTramiteInexistente() {
        when(tramiteRepository.findById(7L)).thenReturn(Optional.empty());

        assertEquals(HttpStatus.NOT_FOUND, controller.crear(new FirmaRequest(7L, "1234")).getStatusCode());
        verify(firmaRepository, never()).save(any(Firma.class));
    }

    @Test
    void crearFirmaRechazaTramiteYaFirmado() {
        Tramite tramite = new Tramite();
        tramite.setId(1L);
        when(tramiteRepository.findById(1L)).thenReturn(Optional.of(tramite));
        when(firmaRepository.findByTramiteId(1L)).thenReturn(Optional.of(new Firma()));

        assertEquals(HttpStatus.CONFLICT, controller.crear(new FirmaRequest(1L, "1234")).getStatusCode());
        verify(firmaRepository, never()).save(any(Firma.class));
    }

    @Test
    void obtenerFirmaPorTramiteInexistenteDevuelveNotFound() {
        when(firmaRepository.findByTramiteId(3L)).thenReturn(Optional.empty());

        assertEquals(HttpStatus.NOT_FOUND, controller.obtenerPorTramite(3L).getStatusCode());
    }
}
