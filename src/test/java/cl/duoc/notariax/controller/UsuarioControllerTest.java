package cl.duoc.notariax.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.duoc.notariax.dto.LoginRequest;
import cl.duoc.notariax.dto.RecuperarClaveRequest;
import cl.duoc.notariax.dto.UsuarioRequest;
import cl.duoc.notariax.dto.UsuarioResponse;
import cl.duoc.notariax.model.Usuario;
import cl.duoc.notariax.repository.UsuarioRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class UsuarioControllerTest {

    private static final String RUT = "12345678-9";
    private static final String EMAIL = "juan@correo.cl";

    @Mock
    private UsuarioRepository usuarioRepository;

    private UsuarioController controller;

    @BeforeEach
    void setUp() {
        controller = new UsuarioController(usuarioRepository);
    }

    @Test
    void registrarCreaUsuarioNuevo() {
        when(usuarioRepository.existsById(RUT)).thenReturn(false);
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ResponseEntity<UsuarioResponse> respuesta = controller.registrar(new UsuarioRequest(RUT, "Juan Pérez", EMAIL, "1234"));

        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
        assertEquals(new UsuarioResponse(RUT, "Juan Pérez", EMAIL), respuesta.getBody());
    }

    @Test
    void registrarRechazaRutExistente() {
        when(usuarioRepository.existsById(RUT)).thenReturn(true);

        ResponseEntity<UsuarioResponse> respuesta = controller.registrar(new UsuarioRequest(RUT, "Juan Pérez", EMAIL, "1234"));

        assertEquals(HttpStatus.CONFLICT, respuesta.getStatusCode());
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void loginConCredencialesCorrectasDevuelveUsuario() {
        when(usuarioRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(new Usuario(RUT, "Juan Pérez", EMAIL, "1234")));

        ResponseEntity<UsuarioResponse> respuesta = controller.login(new LoginRequest(EMAIL, "1234"));

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(new UsuarioResponse(RUT, "Juan Pérez", EMAIL), respuesta.getBody());
    }

    @Test
    void loginConClaveIncorrectaDevuelveNoAutorizado() {
        when(usuarioRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(new Usuario(RUT, "Juan Pérez", EMAIL, "1234")));

        ResponseEntity<UsuarioResponse> respuesta = controller.login(new LoginRequest(EMAIL, "otra"));

        assertEquals(HttpStatus.UNAUTHORIZED, respuesta.getStatusCode());
    }

    @Test
    void loginConEmailDesconocidoDevuelveNoAutorizado() {
        when(usuarioRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        ResponseEntity<UsuarioResponse> respuesta = controller.login(new LoginRequest(EMAIL, "1234"));

        assertEquals(HttpStatus.UNAUTHORIZED, respuesta.getStatusCode());
    }

    @Test
    void obtenerUsuarioInexistenteDevuelveNotFound() {
        when(usuarioRepository.findById(RUT)).thenReturn(Optional.empty());

        assertEquals(HttpStatus.NOT_FOUND, controller.obtener(RUT).getStatusCode());
    }

    @Test
    void actualizarConservaClaveSiNoSeEnvia() {
        Usuario existente = new Usuario(RUT, "Juan Pérez", EMAIL, "1234");
        when(usuarioRepository.findById(RUT)).thenReturn(Optional.of(existente));
        when(usuarioRepository.save(existente)).thenReturn(existente);

        ResponseEntity<UsuarioResponse> respuesta = controller.actualizar(RUT, new UsuarioRequest(RUT, "Juan Soto", "nuevo@correo.cl", null));

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals("Juan Soto", respuesta.getBody().nombreCompleto());
        assertEquals("1234", existente.getPassword());
    }

    @Test
    void eliminarUsuarioInexistenteDevuelveNotFound() {
        when(usuarioRepository.existsById(RUT)).thenReturn(false);

        assertEquals(HttpStatus.NOT_FOUND, controller.eliminar(RUT).getStatusCode());
        verify(usuarioRepository, never()).deleteById(RUT);
    }

    @Test
    void recuperarDevuelveOkSiElEmailExiste() {
        when(usuarioRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(new Usuario(RUT, "Juan Pérez", EMAIL, "1234")));

        assertEquals(HttpStatus.OK, controller.recuperar(new RecuperarClaveRequest(EMAIL)).getStatusCode());
    }

    @Test
    void recuperarDevuelveNotFoundSiElEmailNoExiste() {
        when(usuarioRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        assertEquals(HttpStatus.NOT_FOUND, controller.recuperar(new RecuperarClaveRequest(EMAIL)).getStatusCode());
    }
}
