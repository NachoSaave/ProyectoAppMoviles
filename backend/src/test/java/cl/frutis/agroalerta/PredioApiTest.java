package cl.frutis.agroalerta;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Sensores, lecturas y actuadores salen de la base de datos y los cambios quedan guardados en ella. */
@SpringBootTest
@AutoConfigureMockMvc
class PredioApiTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    private String token(String email, String clave) throws Exception {
        String cuerpo = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + clave + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + json.readTree(cuerpo).get("token").asText();
    }

    private String supervisor() throws Exception { return token("operaciones@frutis.cl", "Frutis.2026!"); }
    private String tecnico() throws Exception { return token("tecnico@frutis.cl", "Tecnico.2026!"); }
    private String gerente() throws Exception { return token("gerente@frutis.cl", "Gerente.2026!"); }

    @Test
    void predioRequiereSesion() throws Exception {
        mvc.perform(get("/api/predio")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/sensores")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/actuadores")).andExpect(status().isUnauthorized());
    }

    @Test
    void predioSaleDeLaBaseDeDatos() throws Exception {
        mvc.perform(get("/api/predio").header("Authorization", gerente()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cuarteles", hasSize(3)))
                .andExpect(jsonPath("$.sensores", hasSize(15)))
                .andExpect(jsonPath("$.actuadores", hasSize(9)))
                .andExpect(jsonPath("$.sensores[0].serie.length()", greaterThanOrEqualTo(1)));
    }

    @Test
    void lecturaDeEstacionActualizaSensorEHistorial() throws Exception {
        // Sin clave o con clave incorrecta -> 401
        String lote = "{\"lecturas\":[{\"sensorId\":\"sur_temperatura\",\"valor\":1.0}]}";
        mvc.perform(post("/api/estaciones/lecturas").contentType(MediaType.APPLICATION_JSON).content(lote))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/estaciones/lecturas").header("X-Clave-Estacion", "otra")
                        .contentType(MediaType.APPLICATION_JSON).content(lote))
                .andExpect(status().isUnauthorized());

        mvc.perform(post("/api/estaciones/lecturas").header("X-Clave-Estacion", "clave-de-prueba")
                        .contentType(MediaType.APPLICATION_JSON).content(lote))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.guardadas").value(1));

        String auth = supervisor();
        mvc.perform(get("/api/sensores/sur_temperatura").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valor").value(1.0))
                .andExpect(jsonPath("$.estadoMedicion").value("Crítico"));
        mvc.perform(get("/api/sensores/sur_temperatura/lecturas?limite=1").header("Authorization", auth))
                .andExpect(jsonPath("$[0].valor").value(1.0));

        // Valor imposible -> 400 y no se guarda
        mvc.perform(post("/api/estaciones/lecturas").header("X-Clave-Estacion", "clave-de-prueba")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lecturas\":[{\"sensorId\":\"sur_humedad\",\"valor\":150}]}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void tecnicoCambiaEstadoTecnicoYQuedaEnBitacora() throws Exception {
        String auth = tecnico();
        mvc.perform(put("/api/sensores/centro_caudal/estado-tecnico").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"EN_MANTENCION\",\"observacion\":\"Limpieza de flujómetro\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estadoTecnico").value("EN_MANTENCION"))
                .andExpect(jsonPath("$.estadoTecnicoPor").value("Diego Soto"));

        mvc.perform(get("/api/eventos-tecnicos?limite=1").header("Authorization", auth))
                .andExpect(jsonPath("$[0].sensorId").value("centro_caudal"))
                .andExpect(jsonPath("$[0].estadoNuevo").value("EN_MANTENCION"))
                .andExpect(jsonPath("$[0].observacion").value("Limpieza de flujómetro"));

        mvc.perform(post("/api/eventos-tecnicos").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sensorId\":\"centro_caudal\",\"observacion\":\"Filtro reemplazado\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estadoAnterior").value("EN_MANTENCION"))
                .andExpect(jsonPath("$.estadoNuevo").value("EN_MANTENCION"));

        // El gerente solo consulta
        mvc.perform(put("/api/sensores/centro_caudal/estado-tecnico").header("Authorization", gerente())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"estado\":\"OK\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void supervisorCambiaEstadoDeActuador() throws Exception {
        String auth = supervisor();
        mvc.perform(put("/api/actuadores/act_sur_1/estado").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"estado\":\"apagada\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("Apagada"))
                .andExpect(jsonPath("$.tono").value("Aviso"))
                .andExpect(jsonPath("$.actualizadoPor").value("Camila Rojas"));

        // Persistido: lo lee otro usuario
        mvc.perform(get("/api/actuadores?cuartelId=sur").header("Authorization", gerente()))
                .andExpect(jsonPath("$[0].id").value("act_sur_1"))
                .andExpect(jsonPath("$[0].estado").value("Apagada"));

        mvc.perform(get("/api/actuadores/act_sur_1/eventos").header("Authorization", auth))
                .andExpect(jsonPath("$[0].estadoAnterior").value("Activa"))
                .andExpect(jsonPath("$[0].estadoNuevo").value("Apagada"));

        // Estado que no corresponde al tipo de equipo -> 400
        mvc.perform(put("/api/actuadores/act_sur_1/estado").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"estado\":\"Encendida\"}"))
                .andExpect(status().isBadRequest());

        mvc.perform(put("/api/actuadores/no-existe/estado").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"estado\":\"Activa\"}"))
                .andExpect(status().isNotFound());
    }
}
