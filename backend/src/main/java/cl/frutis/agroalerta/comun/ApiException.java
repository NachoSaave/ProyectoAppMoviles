package cl.frutis.agroalerta.comun;

import org.springframework.http.HttpStatus;

/** Error de negocio que se devuelve a la app como {"mensaje": "..."} con el código HTTP indicado. */
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String mensaje) {
        super(mensaje);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public static ApiException noAutorizado() {
        return new ApiException(HttpStatus.UNAUTHORIZED, "Tu sesión expiró. Vuelve a iniciar sesión.");
    }

    public static ApiException prohibido() {
        return new ApiException(HttpStatus.FORBIDDEN, "Tu rol no tiene permiso para esta acción.");
    }
}
