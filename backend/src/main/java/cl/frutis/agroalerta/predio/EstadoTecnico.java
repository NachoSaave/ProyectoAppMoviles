package cl.frutis.agroalerta.predio;

/** Estado del hardware de un sensor (mismos valores que EstadoTecnicoSensor en la app). */
public enum EstadoTecnico {
    OK("OK"),
    EN_MANTENCION("En mantención"),
    ERROR("Error");

    private final String etiqueta;

    EstadoTecnico(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
