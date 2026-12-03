package cl.frutis.agroalerta.predio;

/**
 * Umbrales que convierten una lectura en Operativo / Advertencia / Crítico.
 * Antes vivían en la app (PredioInicializador); ahora los aplica el servidor al guardar cada lectura,
 * así todos los dispositivos ven el mismo estado.
 */
public final class UmbralesSensor {

    public static final String OPERATIVO = "Operativo";
    public static final String ADVERTENCIA = "Advertencia";
    public static final String CRITICO = "Crítico";

    private UmbralesSensor() {}

    public static String evaluar(String tipoClave, double valor) {
        return switch (tipoClave) {
            case "temperatura" -> valor <= 2.0 ? CRITICO : valor <= 4.0 ? ADVERTENCIA : OPERATIVO;
            case "humedad" -> valor < 20.0 ? CRITICO : valor < 25.0 ? ADVERTENCIA : OPERATIVO;
            case "estanque" -> valor <= 35.0 ? CRITICO : valor <= 50.0 ? ADVERTENCIA : OPERATIVO;
            default -> OPERATIVO;
        };
    }

    /** Rango físico aceptado por tipo de sensor; lecturas fuera de él se rechazan. */
    public static boolean enRangoFisico(String tipoClave, double valor) {
        if (Double.isNaN(valor) || Double.isInfinite(valor)) return false;
        return switch (tipoClave) {
            case "temperatura" -> valor >= -30 && valor <= 60;
            case "humedad", "estanque" -> valor >= 0 && valor <= 100;
            case "radiacion" -> valor >= 0 && valor <= 2000;
            case "caudal" -> valor >= 0 && valor <= 1000;
            default -> true;
        };
    }
}
