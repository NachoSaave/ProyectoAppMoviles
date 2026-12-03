package cl.frutis.agroalerta.service;

import cl.frutis.agroalerta.predio.EstadoTecnico;
import cl.frutis.agroalerta.predio.PredioDtos.LecturaEntrante;
import cl.frutis.agroalerta.predio.Sensor;
import cl.frutis.agroalerta.repository.SensorRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Hace de "estación de campo" mientras no haya hardware real: cada pocos segundos genera una lectura
 * por sensor y la GUARDA EN LA BASE DE DATOS por el mismo camino que usan las estaciones reales
 * ({@link PredioService#registrarLecturas}). La app solo lee lo que quedó guardado.
 *
 * Con estaciones reales enviando a POST /api/estaciones/lecturas, apagarlo con
 * {@code agroalerta.simulador.activo=false}.
 */
@Component
@ConditionalOnProperty(name = "agroalerta.simulador.activo", havingValue = "true")
public class SimuladorEstaciones {

    private final SensorRepository sensores;
    private final PredioService predio;
    /** Valor alrededor del cual oscila cada sensor (el primero que se vio), para que no derive sin fin. */
    private final Map<String, Double> base = new ConcurrentHashMap<>();

    public SimuladorEstaciones(SensorRepository sensores, PredioService predio) {
        this.sensores = sensores;
        this.predio = predio;
    }

    @Scheduled(initialDelayString = "${agroalerta.simulador.intervalo-ms:4000}",
               fixedDelayString = "${agroalerta.simulador.intervalo-ms:4000}")
    public void generarLecturas() {
        // Un sensor marcado en ERROR por el técnico no envía lecturas.
        List<LecturaEntrante> lote = sensores.findByEstadoTecnicoNot(EstadoTecnico.ERROR).stream()
                .map(s -> new LecturaEntrante(s.getId(), siguienteValor(s), null))
                .toList();
        if (!lote.isEmpty()) predio.registrarLecturas(lote);
    }

    private double siguienteValor(Sensor s) {
        ThreadLocalRandom r = ThreadLocalRandom.current();
        double actual = s.getValor();
        double centro = base.computeIfAbsent(s.getId(), k -> actual);
        double paso = switch (s.getTipoClave()) {
            case "temperatura" -> r.nextDouble(-0.2, 0.2);
            case "humedad", "caudal" -> r.nextDouble(-1.0, 1.0);
            case "radiacion" -> r.nextDouble(-6.0, 6.0);
            default -> 0.0; // el estanque solo cambia con lecturas reales
        };
        double nuevo = actual + paso + (centro - actual) * 0.05; // leve retorno al valor base
        double max = switch (s.getTipoClave()) {
            case "humedad", "estanque" -> 100.0;
            case "radiacion" -> 1200.0;
            case "temperatura" -> 40.0;
            default -> 200.0;
        };
        double min = "temperatura".equals(s.getTipoClave()) ? -10.0 : 0.0;
        return Math.round(Math.max(min, Math.min(max, nuevo)) * 100.0) / 100.0;
    }
}
