package cl.frutis.agroalerta.controller;

import cl.frutis.agroalerta.config.AuthInterceptor;
import cl.frutis.agroalerta.predio.PredioDtos.ActuadorResponse;
import cl.frutis.agroalerta.predio.PredioDtos.CambioEstadoActuadorRequest;
import cl.frutis.agroalerta.predio.PredioDtos.CambioEstadoTecnicoRequest;
import cl.frutis.agroalerta.predio.PredioDtos.CuartelResponse;
import cl.frutis.agroalerta.predio.PredioDtos.EventoActuadorResponse;
import cl.frutis.agroalerta.predio.PredioDtos.EventoTecnicoResponse;
import cl.frutis.agroalerta.predio.PredioDtos.LecturaResponse;
import cl.frutis.agroalerta.predio.PredioDtos.NotaTecnicaRequest;
import cl.frutis.agroalerta.predio.PredioDtos.PredioResponse;
import cl.frutis.agroalerta.predio.PredioDtos.SensorResponse;
import cl.frutis.agroalerta.service.PredioService;
import cl.frutis.agroalerta.usuario.Usuario;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Sensores, lecturas, actuadores y bitácora técnica. Todas las rutas requieren sesión (ver WebConfig). */
@RestController
@RequestMapping("/api")
public class PredioController {

    private final PredioService service;

    public PredioController(PredioService service) {
        this.service = service;
    }

    /** Cuarteles + sensores (con su serie reciente) + actuadores en una sola llamada. */
    @GetMapping("/predio")
    public PredioResponse predio() {
        return service.predio();
    }

    @GetMapping("/cuarteles")
    public List<CuartelResponse> cuarteles() {
        return service.cuarteles();
    }

    // ---------- Sensores ----------

    @GetMapping("/sensores")
    public List<SensorResponse> sensores(@RequestParam(required = false) String cuartelId) {
        return service.sensores(cuartelId);
    }

    @GetMapping("/sensores/{id}")
    public SensorResponse sensor(@PathVariable String id) {
        return service.sensor(id);
    }

    @GetMapping("/sensores/{id}/lecturas")
    public List<LecturaResponse> lecturas(@PathVariable String id, @RequestParam(defaultValue = "50") int limite) {
        return service.lecturas(id, limite);
    }

    @PutMapping("/sensores/{id}/estado-tecnico")
    public SensorResponse cambiarEstadoTecnico(@RequestAttribute(AuthInterceptor.USUARIO) Usuario actual,
                                               @PathVariable String id,
                                               @Valid @RequestBody CambioEstadoTecnicoRequest req) {
        return service.cambiarEstadoTecnico(actual, id, req);
    }

    // ---------- Bitácora técnica ----------

    @GetMapping("/eventos-tecnicos")
    public List<EventoTecnicoResponse> eventosTecnicos(@RequestParam(defaultValue = "100") int limite) {
        return service.eventosTecnicos(limite);
    }

    @PostMapping("/eventos-tecnicos")
    @ResponseStatus(HttpStatus.CREATED)
    public EventoTecnicoResponse registrarNota(@RequestAttribute(AuthInterceptor.USUARIO) Usuario actual,
                                               @Valid @RequestBody NotaTecnicaRequest req) {
        return service.registrarNota(actual, req);
    }

    // ---------- Actuadores ----------

    @GetMapping("/actuadores")
    public List<ActuadorResponse> actuadores(@RequestParam(required = false) String cuartelId) {
        return service.actuadores(cuartelId);
    }

    @GetMapping("/actuadores/{id}")
    public ActuadorResponse actuador(@PathVariable String id) {
        return service.actuador(id);
    }

    @PutMapping("/actuadores/{id}/estado")
    public ActuadorResponse cambiarEstadoActuador(@RequestAttribute(AuthInterceptor.USUARIO) Usuario actual,
                                                  @PathVariable String id,
                                                  @Valid @RequestBody CambioEstadoActuadorRequest req) {
        return service.cambiarEstadoActuador(actual, id, req);
    }

    @GetMapping("/actuadores/{id}/eventos")
    public List<EventoActuadorResponse> eventosActuador(@PathVariable String id,
                                                        @RequestParam(defaultValue = "50") int limite) {
        return service.eventosActuador(id, limite);
    }
}
