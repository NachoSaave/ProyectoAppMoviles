package cl.frutis.agroalerta.controller;

import cl.frutis.agroalerta.comun.ApiException;
import cl.frutis.agroalerta.predio.PredioDtos.LoteLecturas;
import cl.frutis.agroalerta.service.PredioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;

/**
 * Entrada de datos de las estaciones de campo (o del gateway que las agrupa).
 * No usa sesión de usuario: se autentica con la cabecera "X-Clave-Estacion".
 * Si no hay clave configurada (agroalerta.estaciones.clave vacía) la ruta queda deshabilitada.
 */
@RestController
@RequestMapping("/api/estaciones")
public class EstacionController {

    private final PredioService service;
    private final byte[] clave;

    public EstacionController(PredioService service, @Value("${agroalerta.estaciones.clave:}") String clave) {
        this.service = service;
        this.clave = clave.getBytes(StandardCharsets.UTF_8);
    }

    @PostMapping("/lecturas")
    public Map<String, Object> recibir(@RequestHeader("X-Clave-Estacion") String claveRecibida,
                                       @Valid @RequestBody LoteLecturas lote) {
        if (clave.length == 0) {
            throw new ApiException(HttpStatus.FORBIDDEN, "La recepción de lecturas no está habilitada en el servidor.");
        }
        if (!MessageDigest.isEqual(clave, claveRecibida.getBytes(StandardCharsets.UTF_8))) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Clave de estación inválida.");
        }
        return Map.of("guardadas", service.registrarLecturas(lote.lecturas()));
    }
}
