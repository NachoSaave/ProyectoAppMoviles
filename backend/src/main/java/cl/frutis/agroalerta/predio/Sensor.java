package cl.frutis.agroalerta.predio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.DynamicUpdate;

import java.time.Instant;

/**
 * Tabla "sensores": estado actual de cada sensor (última lectura + estado técnico).
 * El historial de lecturas está en la tabla "lecturas".
 * {@code @DynamicUpdate}: cada UPDATE toca solo las columnas que cambiaron, así una lectura nueva
 * no pisa un cambio de estado técnico hecho al mismo tiempo (y viceversa).
 */
@Entity
@DynamicUpdate
@Table(name = "sensores", indexes = @Index(name = "idx_sensores_cuartel", columnList = "cuartel_id"))
public class Sensor {

    @Id
    @Column(length = 60)
    private String id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "cuartel_id", nullable = false)
    private Cuartel cuartel;

    /** humedad | temperatura | radiacion | estanque | caudal */
    @Column(name = "tipo_clave", nullable = false, length = 20)
    private String tipoClave;

    @Column(nullable = false, length = 60)
    private String nombre;

    @Column(nullable = false, length = 10)
    private String unidad;

    /** Última lectura recibida. */
    @Column(nullable = false)
    private double valor;

    /** Operativo | Advertencia | Crítico (se calcula con {@link UmbralesSensor} al llegar cada lectura). */
    @Column(name = "estado_medicion", nullable = false, length = 20)
    private String estadoMedicion;

    @Column(name = "lectura_en", nullable = false)
    private Instant lecturaEn;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_tecnico", nullable = false, length = 20)
    private EstadoTecnico estadoTecnico = EstadoTecnico.OK;

    @Column(name = "estado_tecnico_en")
    private Instant estadoTecnicoEn;

    @Column(name = "estado_tecnico_por", length = 100)
    private String estadoTecnicoPor;

    protected Sensor() {}

    public Sensor(String id, Cuartel cuartel, String tipoClave, String nombre, String unidad, double valor) {
        this.id = id;
        this.cuartel = cuartel;
        this.tipoClave = tipoClave;
        this.nombre = nombre;
        this.unidad = unidad;
        registrarLectura(valor, Instant.now());
    }

    /** Guarda la lectura como valor actual y recalcula el estado de la medición. */
    public void registrarLectura(double nuevoValor, Instant momento) {
        this.valor = nuevoValor;
        this.estadoMedicion = UmbralesSensor.evaluar(tipoClave, nuevoValor);
        this.lecturaEn = momento;
    }

    public void cambiarEstadoTecnico(EstadoTecnico nuevo, String responsable, Instant momento) {
        this.estadoTecnico = nuevo;
        this.estadoTecnicoPor = responsable;
        this.estadoTecnicoEn = momento;
    }

    public String getId() { return id; }
    public Cuartel getCuartel() { return cuartel; }
    public String getTipoClave() { return tipoClave; }
    public String getNombre() { return nombre; }
    public String getUnidad() { return unidad; }
    public double getValor() { return valor; }
    public String getEstadoMedicion() { return estadoMedicion; }
    public Instant getLecturaEn() { return lecturaEn; }
    public EstadoTecnico getEstadoTecnico() { return estadoTecnico; }
    public Instant getEstadoTecnicoEn() { return estadoTecnicoEn; }
    public String getEstadoTecnicoPor() { return estadoTecnicoPor; }
}
