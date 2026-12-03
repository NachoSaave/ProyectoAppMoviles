package cl.frutis.agroalerta.config;

import cl.frutis.agroalerta.predio.Actuador;
import cl.frutis.agroalerta.predio.Cuartel;
import cl.frutis.agroalerta.predio.EstadoTecnico;
import cl.frutis.agroalerta.predio.EventoTecnico;
import cl.frutis.agroalerta.predio.Lectura;
import cl.frutis.agroalerta.predio.Sensor;
import cl.frutis.agroalerta.repository.ActuadorRepository;
import cl.frutis.agroalerta.repository.CuartelRepository;
import cl.frutis.agroalerta.repository.EventoTecnicoRepository;
import cl.frutis.agroalerta.repository.LecturaRepository;
import cl.frutis.agroalerta.repository.SensorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Carga en la base de datos los cuarteles, sensores y actuadores iniciales del predio,
 * solo si la tabla "cuarteles" está vacía. Son los mismos datos que antes venían fijos en la app.
 */
@Component
@Order(2)
@ConditionalOnProperty(name = "agroalerta.demo.crear-predio", havingValue = "true", matchIfMissing = true)
public class PredioDemo implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(PredioDemo.class);

    private final CuartelRepository cuarteles;
    private final SensorRepository sensores;
    private final LecturaRepository lecturas;
    private final ActuadorRepository actuadores;
    private final EventoTecnicoRepository eventos;

    public PredioDemo(CuartelRepository cuarteles, SensorRepository sensores, LecturaRepository lecturas,
                      ActuadorRepository actuadores, EventoTecnicoRepository eventos) {
        this.cuarteles = cuarteles;
        this.sensores = sensores;
        this.lecturas = lecturas;
        this.actuadores = actuadores;
        this.eventos = eventos;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (cuarteles.count() > 0) return;

        Cuartel norte = cuarteles.save(new Cuartel("norte", "Cuartel Norte", "Cerezos", "Sector A", "12,4 ha", "NOR-01", 18));
        Cuartel centro = cuarteles.save(new Cuartel("centro", "Cuartel Centro", "Manzanos", "Sector B", "9,8 ha", "CEN-02", 14));
        Cuartel sur = cuarteles.save(new Cuartel("sur", "Cuartel Sur", "Arándanos", "Sector C", "7,6 ha", "SUR-03", 10));

        // humedad, temperatura, radiación, estanque, caudal
        Map<Cuartel, double[]> valores = Map.of(
                norte, new double[]{22, 1.2, 218, 34, 18},
                centro, new double[]{31, 14.8, 410, 34, 14},
                sur, new double[]{29, 13.9, 395, 34, 10});

        List<Sensor> creados = new ArrayList<>();
        for (Cuartel c : List.of(norte, centro, sur)) {
            double[] v = valores.get(c);
            creados.add(new Sensor(c.getId() + "_humedad", c, "humedad", "Humedad de suelo", "%", v[0]));
            creados.add(new Sensor(c.getId() + "_temperatura", c, "temperatura", "Temperatura", "°C", v[1]));
            creados.add(new Sensor(c.getId() + "_radiacion", c, "radiacion", "Radiación solar", "W/m²", v[2]));
            creados.add(new Sensor(c.getId() + "_estanque", c, "estanque", "Nivel del estanque", "%", v[3]));
            creados.add(new Sensor(c.getId() + "_caudal", c, "caudal", "Caudal", "L/min", v[4]));
        }
        sensores.saveAll(creados);
        creados.forEach(s -> lecturas.save(new Lectura(s, s.getValor(), s.getEstadoMedicion(), s.getLecturaEn())));

        actuadores.saveAll(List.of(
                new Actuador("act_norte_1", norte, Actuador.VALVULA, "Válvula riego Sector A", "Línea principal · 18 L/min", "Activa"),
                new Actuador("act_norte_2", norte, Actuador.BOMBA, "Bomba impulsora Norte", "Presión nominal 2,4 bar", "Activa"),
                new Actuador("act_norte_3", norte, Actuador.ANTIHELADA, "Torre anti-heladas NOR-01", "Activación automática < 2,0 °C", "Encendida"),
                new Actuador("act_centro_1", centro, Actuador.VALVULA, "Válvula riego Sector B", "Riego programado · 14 L/min", "Activa"),
                new Actuador("act_centro_2", centro, Actuador.BOMBA, "Bomba sectorial Centro", "Presión estable 2,1 bar", "Activa"),
                new Actuador("act_centro_3", centro, Actuador.ANTIHELADA, "Torre anti-heladas CEN-02", "Temperatura fuera de riesgo", "En espera"),
                new Actuador("act_sur_1", sur, Actuador.VALVULA, "Válvula riego Sector C", "Goteo arándanos · 10 L/min", "Activa"),
                new Actuador("act_sur_2", sur, Actuador.BOMBA, "Bomba sectorial Sur", "Presión estable 2,0 bar", "Activa"),
                new Actuador("act_sur_3", sur, Actuador.ANTIHELADA, "Torre anti-heladas SUR-03", "Temperatura fuera de riesgo", "En espera")));

        Sensor tempNorte = creados.get(1);
        eventos.save(new EventoTecnico(tempNorte, EstadoTecnico.EN_MANTENCION, EstadoTecnico.OK,
                "Calibración de sonda térmica y verificación de señal completada.", "Diego Soto",
                Instant.now().minus(Duration.ofHours(1))));

        log.info("Predio de demostración creado: {} cuarteles, {} sensores, 9 actuadores", 3, creados.size());
    }
}
