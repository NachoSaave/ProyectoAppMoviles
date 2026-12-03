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

/** Tabla "lecturas": historial de cada medición recibida (alimenta los gráficos de tendencia). */
@Entity
@Table(name = "lecturas", indexes = {
        @Index(name = "idx_lecturas_sensor_fecha", columnList = "sensor_id, registrada_en"),
        @Index(name = "idx_lecturas_fecha", columnList = "registrada_en")
})
public class Lectura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sensor_id", nullable = false)
    private Sensor sensor;

    @Column(nullable = false)
    private double valor;

    @Column(name = "estado_medicion", nullable = false, length = 20)
    private String estadoMedicion;

    @Column(name = "registrada_en", nullable = false)
    private Instant registradaEn;

    protected Lectura() {}

    public Lectura(Sensor sensor, double valor, String estadoMedicion, Instant registradaEn) {
        this.sensor = sensor;
        this.valor = valor;
        this.estadoMedicion = estadoMedicion;
        this.registradaEn = registradaEn;
    }

    public Long getId() { return id; }
    public Sensor getSensor() { return sensor; }
    public double getValor() { return valor; }
    public String getEstadoMedicion() { return estadoMedicion; }
    public Instant getRegistradaEn() { return registradaEn; }
}
