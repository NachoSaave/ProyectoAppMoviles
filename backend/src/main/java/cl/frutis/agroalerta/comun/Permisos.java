package cl.frutis.agroalerta.comun;

import cl.frutis.agroalerta.usuario.Rol;
import cl.frutis.agroalerta.usuario.Usuario;

/** Comprobación de rol compartida por los servicios. */
public final class Permisos {

    private Permisos() {}

    public static void exigirRol(Usuario u, Rol... permitidos) {
        for (Rol r : permitidos) if (u.getRol() == r) return;
        throw ApiException.prohibido();
    }
}
