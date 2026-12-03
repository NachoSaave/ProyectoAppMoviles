package cl.frutis.agroalerta.predio;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;

/** JSON que entra y sale de la API del predio. Las fechas viajan en ISO-8601 UTC. */
public final class PredioDtos {

    private PredioDtos() {}

    // ---------- Respuestas ----------

    public record CuartelResponse(String id, String nombre, String cultivo, String sector,
                                  String superficie, String estacion, int caudal) {
        public static CuartelResponse de(Cuartel c) {
            return new CuartelResponse(c.getId(), c.getNombre(), c.getCultivo(), c.getSector(),
                    c.getSuperficie(), c.getEstacion(), c.getCaudalNominal());
        }
    }

    /** {@code serie}: últimas lecturas guardadas (de la más antigua a la más nueva) para el gráfico. */
    public record SensorResponse(String id, String cuartelId, String tipoClave, String nombre,
                                 double valor, String unidad, String estadoMedicion, Instant lecturaEn,
                                 EstadoTecnico estadoTecnico, Instant estadoTecnicoEn, String estadoTecnicoPor,
                                 List<Double> serie) {
        public static SensorResponse de(Sensor s, List<Double> serie) {
            return new SensorResponse(s.getId(), s.getCuartel().getId(), s.getTipoClave(), s.getNombre(),
                    s.getValor(), s.getUnidad(), s.getEstadoMedicion(), s.getLecturaEn(),
                    s.getEstadoTecnico(), s.getEstadoTecnicoEn(), s.getEstadoTecnicoPor(), serie);
        }
    }

    public record ActuadorResponse(String id, String cuartelId, String tipo, String nombre, String detalle,
                                   String estado, String tono, List<String> estadosValidos,
                                   Instant actualizadoEn, String actualizadoPor) {
        public static ActuadorResponse de(Actuador a) {
            return new ActuadorResponse(a.getId(), a.getCuartel().getId(), a.getTipo(), a.getNombre(),
                    a.getDetalle(), a.getEstado(), a.getTono(), Actuador.estadosValidos(a.getTipo()),
                    a.getActualizadoEn(), a.getActualizadoPor());
        }
    }

    public record EventoTecnicoResponse(Long id, String cuartelId, String cuartelNombre, String sensorId,
                                        String sensorNombre, String tipoClave, EstadoTecnico estadoAnterior,
                                        EstadoTecnico estadoNuevo, String observacion, String tecnico,
                                        Instant creadoEn) {
        public static EventoTecnicoResponse de(EventoTecnico e) {
            Sensor s = e.getSensor();
            return new EventoTecnicoResponse(e.getId(), s.getCuartel().getId(), s.getCuartel().getNombre(),
                    s.getId(), s.getNombre(), s.getTipoClave(), e.getEstadoAnterior(), e.getEstadoNuevo(),
                    e.getObservacion(), e.getTecnico(), e.getCreadoEn());
        }
    }

    public record EventoActuadorResponse(Long id, String estadoAnterior, String estadoNuevo,
                                         String usuario, Instant creadoEn) {
        public static EventoActuadorResponse de(EventoActuador e) {
            return new EventoActuadorResponse(e.getId(), e.getEstadoAnterior(), e.getEstadoNuevo(),
                    e.getUsuario(), e.getCreadoEn());
        }
    }

    public record LecturaResponse(double valor, String estadoMedicion, Instant registradaEn) {
        public static LecturaResponse de(Lectura l) {
            return new LecturaResponse(l.getValor(), l.getEstadoMedicion(), l.getRegistradaEn());
        }
    }

    /** Foto completa del predio en una sola respuesta (la app la pide cada pocos segundos). */
    public record PredioResponse(List<CuartelResponse> cuarteles, List<SensorResponse> sensores,
                                 List<ActuadorResponse> actuadores, Instant generadoEn) {}

    // ---------- Peticiones ----------

    public record CambioEstadoTecnicoRequest(
            @NotNull(message = "Indica el estado técnico (OK, EN_MANTENCION o ERROR).") EstadoTecnico estado,
            @Size(max = 500, message = "La observación admite hasta 500 caracteres.") String observacion) {}

    public record NotaTecnicaRequest(
            @NotBlank(message = "Indica el sensor.") String sensorId,
            @NotBlank(message = "Escribe la observación.")
            @Size(max = 500, message = "La observación admite hasta 500 caracteres.") String observacion) {}

    public record CambioEstadoActuadorRequest(
            @NotBlank(message = "Indica el nuevo estado del equipo.") String estado) {}

    /** Lectura enviada por una estación de campo. {@code registradaEn} es opcional (por defecto, ahora). */
    public record LecturaEntrante(
            @NotBlank(message = "Indica el sensor.") String sensorId,
            @NotNull(message = "Indica el valor medido.") Double valor,
            Instant registradaEn) {}

    public record LoteLecturas(
            @NotEmpty(message = "Envía al menos una lectura.")
            @Size(max = 500, message = "Máximo 500 lecturas por envío.") List<@Valid LecturaEntrante> lecturas) {}
}
