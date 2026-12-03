package cl.frutis.agroalerta.controller;

import cl.frutis.agroalerta.config.AuthInterceptor;
import cl.frutis.agroalerta.service.UsuarioService;
import cl.frutis.agroalerta.usuario.Usuario;
import cl.frutis.agroalerta.usuario.UsuarioDtos;
import cl.frutis.agroalerta.usuario.UsuarioDtos.CambioEstadoRequest;
import cl.frutis.agroalerta.usuario.UsuarioDtos.CambioPasswordRequest;
import cl.frutis.agroalerta.usuario.UsuarioDtos.CambioRolRequest;
import cl.frutis.agroalerta.usuario.UsuarioDtos.PerfilRequest;
import cl.frutis.agroalerta.usuario.UsuarioDtos.UsuarioResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Todas estas rutas requieren "Authorization: Bearer <token>" (ver AuthInterceptor). */
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @GetMapping("/me")
    public UsuarioResponse yo(@RequestAttribute(AuthInterceptor.USUARIO) Usuario actual) {
        return UsuarioResponse.de(actual);
    }

    @PutMapping("/me")
    public UsuarioResponse actualizarPerfil(@RequestAttribute(AuthInterceptor.USUARIO) Usuario actual,
                                            @Valid @RequestBody PerfilRequest req) {
        return service.actualizarPerfil(actual, req);
    }

    @PutMapping("/me/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cambiarPassword(@RequestAttribute(AuthInterceptor.USUARIO) Usuario actual,
                                @RequestAttribute(AuthInterceptor.TOKEN) String token,
                                @Valid @RequestBody CambioPasswordRequest req) {
        service.cambiarPassword(actual, token, req);
    }

    /** Lista de usuarios registrados (Supervisor y Gerente). */
    @GetMapping
    public List<UsuarioResponse> listar(@RequestAttribute(AuthInterceptor.USUARIO) Usuario actual) {
        return service.listar(actual);
    }

    @GetMapping("/{id}")
    public UsuarioResponse obtener(@RequestAttribute(AuthInterceptor.USUARIO) Usuario actual, @PathVariable Long id) {
        return service.obtener(actual, id);
    }

    @PutMapping("/{id}/rol")
    public UsuarioResponse cambiarRol(@RequestAttribute(AuthInterceptor.USUARIO) Usuario actual,
                                      @PathVariable Long id, @Valid @RequestBody CambioRolRequest req) {
        return service.cambiarRol(actual, id, req.rol());
    }

    @PutMapping("/{id}/activo")
    public UsuarioResponse cambiarEstado(@RequestAttribute(AuthInterceptor.USUARIO) Usuario actual,
                                         @PathVariable Long id, @Valid @RequestBody CambioEstadoRequest req) {
        return service.cambiarEstado(actual, id, req.activo());
    }
}
