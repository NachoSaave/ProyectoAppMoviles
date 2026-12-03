package cl.frutis.agroalerta.predio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Tabla "cuarteles": cada sector productivo del predio con su estación de monitoreo. */
@Entity
@Table(name = "cuarteles")
public class Cuartel {

    @Id
    @Column(length = 40)
    private String id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 60)
    private String cultivo;

    @Column(nullable = false, length = 60)
    private String sector;

    @Column(nullable = false, length = 30)
    private String superficie;

    @Column(nullable = false, length = 20)
    private String estacion;

    /** Caudal nominal de riego del cuartel (L/min). */
    @Column(name = "caudal_nominal", nullable = false)
    private int caudalNominal;

    protected Cuartel() {}

    public Cuartel(String id, String nombre, String cultivo, String sector, String superficie,
                   String estacion, int caudalNominal) {
        this.id = id;
        this.nombre = nombre;
        this.cultivo = cultivo;
        this.sector = sector;
        this.superficie = superficie;
        this.estacion = estacion;
        this.caudalNominal = caudalNominal;
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public String getCultivo() { return cultivo; }
    public String getSector() { return sector; }
    public String getSuperficie() { return superficie; }
    public String getEstacion() { return estacion; }
    public int getCaudalNominal() { return caudalNominal; }
}
