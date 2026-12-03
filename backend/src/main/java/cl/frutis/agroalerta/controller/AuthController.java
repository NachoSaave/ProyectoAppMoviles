package cl.frutis.agroalerta.controller;

import cl.frutis.agroalerta.config.AuthInterceptor;
import cl.frutis.agroalerta.service.SesionService;
import cl.frutis.agroalerta.service.UsuarioService;
import cl.frutis.agroalerta.usuario.UsuarioDtos;
import cl.frutis.agroalerta.usuario.UsuarioDtos.LoginRequest;
import cl.frutis.agroalerta.usuario.UsuarioDtos.RegistroRequest;
import cl.frutis.agroalerta.usuario.UsuarioDtos.SesionResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final UsuarioService usuarioService;
    private final SesionService sesionService;

    public AuthController(UsuarioService usuarioService, SesionService sesionService) {
        this.usuarioService = usuarioService;
        this.sesionService = sesionService;
    }

    /** Para comprobar desde el navegador o la app que el servidor está encendido */
    @GetMapping("/estado")
    public Map<String, Object> estado() {
        return Map.of("ok", true, "servicio", "agroalerta-backend");
    }

    @PostMapping("/auth/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public SesionResponse registrar(@Valid @RequestBody RegistroRequest req) {
        return usuarioService.registrar(req);
    }

    @PostMapping("/auth/login")
    public SesionResponse login(@Valid @RequestBody LoginRequest req) {
        return usuarioService.login(req);
    }

    @PostMapping("/auth/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@RequestAttribute(AuthInterceptor.TOKEN) String token) {
        sesionService.cerrar(token);
    }
}
