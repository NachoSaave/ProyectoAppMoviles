package cl.frutis.agroalerta.sesion;

import cl.frutis.agroalerta.usuario.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * Tabla "sesiones": un token por dispositivo con la sesión iniciada.
 * Se guarda el SHA-256 del token, no el token, para que una copia de la base no permita suplantar a nadie.
 */
@Entity
@Table(name = "sesiones")
public class Sesion {

    @Id
    @Column(name = "token_hash", length = 64)
    private String tokenHash;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "creada_en", nullable = false)
    private Instant creadaEn;

    @Column(name = "expira_en", nullable = false)
    private Instant expiraEn;

    protected Sesion() {}

    public Sesion(String tokenHash, Usuario usuario, Instant creadaEn, Instant expiraEn) {
        this.tokenHash = tokenHash;
        this.usuario = usuario;
        this.creadaEn = creadaEn;
        this.expiraEn = expiraEn;
    }

    public String getTokenHash() { return tokenHash; }
    public Usuario getUsuario() { return usuario; }
    public Instant getCreadaEn() { return creadaEn; }
    public Instant getExpiraEn() { return expiraEn; }
}
