package cl.frutis.agroalerta.config;

import cl.frutis.agroalerta.service.SesionService;
import cl.frutis.agroalerta.usuario.Usuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Exige "Authorization: Bearer <token>" en las rutas protegidas y deja el usuario autenticado
 * en el atributo {@link #USUARIO} de la petición (los controladores lo leen con @RequestAttribute).
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String USUARIO = "usuarioAutenticado";
    public static final String TOKEN = "tokenSesion";

    private final SesionService sesiones;

    public AuthInterceptor(SesionService sesiones) {
        this.sesiones = sesiones;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) return true;
        String token = extraerToken(request.getHeader("Authorization"));
        Usuario usuario = sesiones.validar(token); // lanza 401 si no es válido
        request.setAttribute(USUARIO, usuario);
        request.setAttribute(TOKEN, token);
        return true;
    }

    static String extraerToken(String header) {
        if (header == null || !header.regionMatches(true, 0, "Bearer ", 0, 7)) return null;
        return header.substring(7).trim();
    }
}
