package cl.frutis.agroalerta.predio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;

/** Tabla "eventos_actuadores": quién encendió o apagó cada equipo y cuándo. */
@Entity
@Table(name = "eventos_actuadores",
        indexes = @Index(name = "idx_eventos_actuadores_actuador", columnList = "actuador_id, creado_en"))
public class EventoActuador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "actuador_id", nullable = false)
    private Actuador actuador;

    @Column(name = "estado_anterior", nullable = false, length = 20)
    private String estadoAnterior;

    @Column(name = "estado_nuevo", nullable = false, length = 20)
    private String estadoNuevo;

    @Column(nullable = false, length = 100)
    private String usuario;

    @Column(name = "creado_en", nullable = false)
    private Instant creadoEn;

    protected EventoActuador() {}

    public EventoActuador(Actuador actuador, String estadoAnterior, String estadoNuevo, String usuario, Instant creadoEn) {
        this.actuador = actuador;
        this.estadoAnterior = estadoAnterior;
        this.estadoNuevo = estadoNuevo;
        this.usuario = usuario;
        this.creadoEn = creadoEn;
    }

    public Long getId() { return id; }
    public String getEstadoAnterior() { return estadoAnterior; }
    public String getEstadoNuevo() { return estadoNuevo; }
    public String getUsuario() { return usuario; }
    public Instant getCreadoEn() { return creadoEn; }
}
