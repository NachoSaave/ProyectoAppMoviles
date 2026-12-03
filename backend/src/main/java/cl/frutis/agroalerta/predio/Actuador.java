package cl.frutis.agroalerta.predio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.DynamicUpdate;

import java.time.Instant;
import java.util.List;

/** Tabla "actuadores": válvulas, bombas y torres anti-heladas con su estado actual. */
@Entity
@DynamicUpdate
@Table(name = "actuadores", indexes = @Index(name = "idx_actuadores_cuartel", columnList = "cuartel_id"))
public class Actuador {

    public static final String VALVULA = "valvula";
    public static final String BOMBA = "bomba";
    public static final String ANTIHELADA = "antihelada";

    @Id
    @Column(length = 60)
    private String id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "cuartel_id", nullable = false)
    private Cuartel cuartel;

    /** valvula | bomba | antihelada */
    @Column(nullable = false, length = 20)
    private String tipo;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 150)
    private String detalle;

    /** Activa | Apagada (válvulas y bombas) · Encendida | En espera (anti-heladas) */
    @Column(nullable = false, length = 20)
    private String estado;

    /** Color con que la app muestra el estado: Verde | Aviso | Azul | Rojo */
    @Column(nullable = false, length = 10)
    private String tono;

    @Column(name = "actualizado_en", nullable = false)
    private Instant actualizadoEn;

    @Column(name = "actualizado_por", length = 100)
    private String actualizadoPor;

    protected Actuador() {}

    public Actuador(String id, Cuartel cuartel, String tipo, String nombre, String detalle, String estado) {
        this.id = id;
        this.cuartel = cuartel;
        this.tipo = tipo;
        this.nombre = nombre;
        this.detalle = detalle;
        this.estado = estado;
        this.tono = tonoDe(estado);
        this.actualizadoEn = Instant.now();
    }

    /** Estados que admite cada tipo de equipo. */
    public static List<String> estadosValidos(String tipo) {
        return ANTIHELADA.equals(tipo) ? List.of("Encendida", "En espera") : List.of("Activa", "Apagada");
    }

    public static String tonoDe(String estado) {
        return switch (estado) {
            case "Activa" -> "Verde";
            case "Encendida", "Apagada" -> "Aviso";
            case "En espera" -> "Azul";
            default -> "Rojo";
        };
    }

    public void cambiarEstado(String nuevoEstado, String nuevoDetalle, String responsable, Instant momento) {
        this.estado = nuevoEstado;
        this.tono = tonoDe(nuevoEstado);
        this.detalle = nuevoDetalle;
        this.actualizadoPor = responsable;
        this.actualizadoEn = momento;
    }

    public String getId() { return id; }
    public Cuartel getCuartel() { return cuartel; }
    public String getTipo() { return tipo; }
    public String getNombre() { return nombre; }
    public String getDetalle() { return detalle; }
    public String getEstado() { return estado; }
    public String getTono() { return tono; }
    public Instant getActualizadoEn() { return actualizadoEn; }
    public String getActualizadoPor() { return actualizadoPor; }
}
