package cl.frutis.agroalerta.service;

import cl.frutis.agroalerta.comun.ApiException;
import cl.frutis.agroalerta.comun.Permisos;
import cl.frutis.agroalerta.predio.Actuador;
import cl.frutis.agroalerta.predio.EstadoTecnico;
import cl.frutis.agroalerta.predio.EventoActuador;
import cl.frutis.agroalerta.predio.EventoTecnico;
import cl.frutis.agroalerta.predio.Lectura;
import cl.frutis.agroalerta.predio.PredioDtos.ActuadorResponse;
import cl.frutis.agroalerta.predio.PredioDtos.CambioEstadoActuadorRequest;
import cl.frutis.agroalerta.predio.PredioDtos.CambioEstadoTecnicoRequest;
import cl.frutis.agroalerta.predio.PredioDtos.CuartelResponse;
import cl.frutis.agroalerta.predio.PredioDtos.EventoActuadorResponse;
import cl.frutis.agroalerta.predio.PredioDtos.EventoTecnicoResponse;
import cl.frutis.agroalerta.predio.PredioDtos.LecturaEntrante;
import cl.frutis.agroalerta.predio.PredioDtos.LecturaResponse;
import cl.frutis.agroalerta.predio.PredioDtos.NotaTecnicaRequest;
import cl.frutis.agroalerta.predio.PredioDtos.PredioResponse;
import cl.frutis.agroalerta.predio.PredioDtos.SensorResponse;
import cl.frutis.agroalerta.predio.Sensor;
import cl.frutis.agroalerta.predio.UmbralesSensor;
import cl.frutis.agroalerta.repository.ActuadorRepository;
import cl.frutis.agroalerta.repository.CuartelRepository;
import cl.frutis.agroalerta.repository.EventoActuadorRepository;
import cl.frutis.agroalerta.repository.EventoTecnicoRepository;
import cl.frutis.agroalerta.repository.LecturaRepository;
import cl.frutis.agroalerta.repository.SensorRepository;
import cl.frutis.agroalerta.usuario.Rol;
import cl.frutis.agroalerta.usuario.Usuario;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Toda la información del predio (sensores, lecturas, actuadores y bitácora) se lee y se escribe
 * aquí, contra la base de datos. La app no guarda ni inventa datos propios: solo muestra lo que devuelve esta API.
 */
@Service
public class PredioService {

    private static final Logger log = LoggerFactory.getLogger(PredioService.class);

    private final CuartelRepository cuarteles;
    private final SensorRepository sensores;
    private final LecturaRepository lecturas;
    private final ActuadorRepository actuadores;
    private final EventoTecnicoRepository eventosTecnicos;
    private final EventoActuadorRepository eventosActuadores;
    private final int largoSerie;
    private final Duration retencionLecturas;

    public PredioService(CuartelRepository cuarteles, SensorRepository sensores, LecturaRepository lecturas,
                         ActuadorRepository actuadores, EventoTecnicoRepository eventosTecnicos,
                         EventoActuadorRepository eventosActuadores,
                         @Value("${agroalerta.lecturas.largo-serie:12}") int largoSerie,
                         @Value("${agroalerta.lecturas.dias-retencion:30}") long diasRetencion) {
        this.cuarteles = cuarteles;
        this.sensores = sensores;
        this.lecturas = lecturas;
        this.actuadores = actuadores;
        this.eventosTecnicos = eventosTecnicos;
        this.eventosActuadores = eventosActuadores;
        this.largoSerie = Math.max(1, largoSerie);
        this.retencionLecturas = Duration.ofDays(Math.max(1, diasRetencion));
    }

    // ---------- Lectura ----------

    @Transactional(readOnly = true)
    public PredioResponse predio() {
        return new PredioResponse(
                cuarteles(),
                sensores.findAllByOrderByCuartelEstacionAscIdAsc().stream().map(this::sensorConSerie).toList(),
                actuadores.findAllByOrderByCuartelEstacionAscIdAsc().stream().map(ActuadorResponse::de).toList(),
                Instant.now());
    }

    @Transactional(readOnly = true)
    public List<CuartelResponse> cuarteles() {
        return cuarteles.findAllByOrderByEstacionAsc().stream().map(CuartelResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public List<SensorResponse> sensores(String cuartelId) {
        List<Sensor> lista = cuartelId == null || cuartelId.isBlank()
                ? sensores.findAllByOrderByCuartelEstacionAscIdAsc()
                : sensores.findByCuartelIdOrderByIdAsc(cuartelId);
        return lista.stream().map(this::sensorConSerie).toList();
    }

    @Transactional(readOnly = true)
    public SensorResponse sensor(String id) {
        return sensorConSerie(cargarSensor(id));
    }

    /** Historial de un sensor, de la lectura más nueva a la más antigua. */
    @Transactional(readOnly = true)
    public List<LecturaResponse> lecturas(String sensorId, int limite) {
        cargarSensor(sensorId);
        return lecturas.ultimas(sensorId, PageRequest.of(0, acotar(limite, 1, 500)))
                .stream().map(LecturaResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public List<ActuadorResponse> actuadores(String cuartelId) {
        List<Actuador> lista = cuartelId == null || cuartelId.isBlank()
                ? actuadores.findAllByOrderByCuartelEstacionAscIdAsc()
                : actuadores.findByCuartelIdOrderByIdAsc(cuartelId);
        return lista.stream().map(ActuadorResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public ActuadorResponse actuador(String id) {
        return ActuadorResponse.de(cargarActuador(id));
    }

    @Transactional(readOnly = true)
    public List<EventoTecnicoResponse> eventosTecnicos(int limite) {
        return eventosTecnicos.findAllByOrderByCreadoEnDescIdDesc(PageRequest.of(0, acotar(limite, 1, 500)))
                .stream().map(EventoTecnicoResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public List<EventoActuadorResponse> eventosActuador(String actuadorId, int limite) {
        cargarActuador(actuadorId);
        return eventosActuadores.findByActuadorIdOrderByCreadoEnDescIdDesc(actuadorId, PageRequest.of(0, acotar(limite, 1, 500)))
                .stream().map(EventoActuadorResponse::de).toList();
    }

    // ---------- Cambios hechos desde la app ----------

    /** Técnico o supervisor marca un sensor como OK / En mantención / Error; queda en la bitácora. */
    @Transactional
    public SensorResponse cambiarEstadoTecnico(Usuario usuario, String sensorId, CambioEstadoTecnicoRequest req) {
        Permisos.exigirRol(usuario, Rol.TECNICO, Rol.SUPERVISOR);
        Sensor s = cargarSensor(sensorId);
        EstadoTecnico anterior = s.getEstadoTecnico();
        Instant ahora = Instant.now();
        s.cambiarEstadoTecnico(req.estado(), usuario.getNombre(), ahora);

        String observacion = req.observacion() == null || req.observacion().isBlank()
                ? "Cambio operativo: " + anterior.getEtiqueta() + " → " + req.estado().getEtiqueta()
                : req.observacion().trim();
        eventosTecnicos.save(new EventoTecnico(s, anterior, req.estado(), observacion, usuario.getNombre(), ahora));
        return sensorConSerie(sensores.save(s));
    }

    /** Nota de revisión en la bitácora sin cambiar el estado del sensor. */
    @Transactional
    public EventoTecnicoResponse registrarNota(Usuario usuario, NotaTecnicaRequest req) {
        Permisos.exigirRol(usuario, Rol.TECNICO, Rol.SUPERVISOR);
        Sensor s = cargarSensor(req.sensorId());
        EventoTecnico e = eventosTecnicos.save(new EventoTecnico(s, s.getEstadoTecnico(), s.getEstadoTecnico(),
                req.observacion().trim(), usuario.getNombre(), Instant.now()));
        return EventoTecnicoResponse.de(e);
    }

    /** Enciende / apaga una válvula, bomba o torre anti-heladas y deja registro de quién lo hizo. */
    @Transactional
    public ActuadorResponse cambiarEstadoActuador(Usuario usuario, String actuadorId, CambioEstadoActuadorRequest req) {
        Permisos.exigirRol(usuario, Rol.TECNICO, Rol.SUPERVISOR);
        Actuador a = cargarActuador(actuadorId);
        List<String> validos = Actuador.estadosValidos(a.getTipo());
        String nuevo = validos.stream()
                .filter(v -> v.equalsIgnoreCase(req.estado().trim()))
                .findFirst()
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST,
                        "Estado no válido para este equipo. Usa: " + String.join(" o ", validos) + "."));
        if (nuevo.equals(a.getEstado())) return ActuadorResponse.de(a);

        boolean operando = nuevo.equals(validos.get(0)); // "Activa" o "Encendida"
        String detalle = operando ? "Operando manualmente desde panel" : "Detenido por operador";
        String anterior = a.getEstado();
        Instant ahora = Instant.now();
        a.cambiarEstado(nuevo, detalle, usuario.getNombre(), ahora);
        eventosActuadores.save(new EventoActuador(a, anterior, nuevo, usuario.getNombre(), ahora));
        return ActuadorResponse.de(actuadores.save(a));
    }

    // ---------- Lecturas que llegan de las estaciones (o del simulador) ----------

    /** Guarda un lote de lecturas en el historial y actualiza el valor actual de cada sensor. */
    @Transactional
    public int registrarLecturas(List<LecturaEntrante> entrantes) {
        Instant ahora = Instant.now();
        for (LecturaEntrante l : entrantes) {
            Sensor s = cargarSensor(l.sensorId());
            double valor = l.valor();
            if (!UmbralesSensor.enRangoFisico(s.getTipoClave(), valor)) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        String.format(Locale.ROOT, "Lectura fuera de rango para %s: %s", s.getId(), valor));
            }
            Instant momento = l.registradaEn() == null || l.registradaEn().isAfter(ahora) ? ahora : l.registradaEn();
            String estado = UmbralesSensor.evaluar(s.getTipoClave(), valor);
            lecturas.save(new Lectura(s, valor, estado, momento));
            // Una lectura atrasada solo va al historial; el valor actual es siempre el más reciente.
            if (!momento.isBefore(s.getLecturaEn())) s.registrarLectura(valor, momento);
        }
        return entrantes.size();
    }

    /** Borra lecturas más antiguas que la retención configurada (todas las noches). */
    @Scheduled(cron = "0 30 3 * * *")
    @Transactional
    public void limpiarLecturasAntiguas() {
        int borradas = lecturas.borrarAnterioresA(Instant.now().minus(retencionLecturas));
        if (borradas > 0) log.info("Lecturas antiguas eliminadas: {}", borradas);
    }

    // ---------- Apoyo ----------

    private SensorResponse sensorConSerie(Sensor s) {
        List<Double> serie = new ArrayList<>(lecturas.ultimas(s.getId(), PageRequest.of(0, largoSerie))
                .stream().map(Lectura::getValor).toList());
        Collections.reverse(serie); // de la más antigua a la más nueva
        return SensorResponse.de(s, serie);
    }

    private Sensor cargarSensor(String id) {
        return sensores.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Sensor no encontrado."));
    }

    private Actuador cargarActuador(String id) {
        return actuadores.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Equipo no encontrado."));
    }

    private static int acotar(int valor, int min, int max) {
        return Math.max(min, Math.min(max, valor));
    }
}
