package cl.frutis.agroalerta.predio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;

/** Tabla "eventos_tecnicos": bitácora de mantención de sensores (cambios de estado y notas). */
@Entity
@Table(name = "eventos_tecnicos", indexes = @Index(name = "idx_eventos_tecnicos_fecha", columnList = "creado_en"))
public class EventoTecnico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "sensor_id", nullable = false)
    private Sensor sensor;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_anterior", nullable = false, length = 20)
    private EstadoTecnico estadoAnterior;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_nuevo", nullable = false, length = 20)
    private EstadoTecnico estadoNuevo;

    @Column(nullable = false, length = 500)
    private String observacion;

    @Column(nullable = false, length = 100)
    private String tecnico;

    @Column(name = "creado_en", nullable = false)
    private Instant creadoEn;

    protected EventoTecnico() {}

    public EventoTecnico(Sensor sensor, EstadoTecnico estadoAnterior, EstadoTecnico estadoNuevo,
                         String observacion, String tecnico, Instant creadoEn) {
        this.sensor = sensor;
        this.estadoAnterior = estadoAnterior;
        this.estadoNuevo = estadoNuevo;
        this.observacion = observacion;
        this.tecnico = tecnico;
        this.creadoEn = creadoEn;
    }

    public Long getId() { return id; }
    public Sensor getSensor() { return sensor; }
    public EstadoTecnico getEstadoAnterior() { return estadoAnterior; }
    public EstadoTecnico getEstadoNuevo() { return estadoNuevo; }
    public String getObservacion() { return observacion; }
    public String getTecnico() { return tecnico; }
    public Instant getCreadoEn() { return creadoEn; }
}
