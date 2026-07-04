package org.ups.rpescado.functional.steps;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.Before;
import io.cucumber.java.ParameterType;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import io.cucumber.java.es.Y;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.node.ObjectNode;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class RegistroPesoCajaStepDefinitions {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private UUID descargaId;
    private MvcResult lastResult;
    private JsonNode lastBody;

    @ParameterType("[-]?\\d+(?:[.,]\\d+)?")
    public double pesoKg(String valor) {
        return Double.parseDouble(valor.replace(',', '.'));
    }

    @Before
    public void reset() {
        descargaId = null;
        lastResult = null;
        lastBody = null;
    }

    @Dado("que existe una descarga activa iniciada")
    public void queExisteUnaDescargaActivaIniciada() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/descargas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"identificadorCamion":"CAM-BDD-001","operadorId":"op.bdd.01"}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        lastBody = objectMapper.readTree(result.getResponse().getContentAsString());
        descargaId = UUID.fromString(lastBody.get("id").asText());
    }

    @Cuando("registro el peso {pesoKg} kg de la caja {int}")
    public void registroElPesoDeLaCaja(double peso, int caja) throws Exception {
        registrarPeso(caja, peso, false);
    }

    @Cuando("intento registrar peso {pesoKg} kg en la caja {int}")
    public void intentoRegistrarPesoEnLaCaja(double peso, int caja) throws Exception {
        registrarPeso(caja, peso, false);
    }

    @Cuando("intento registrar peso {pesoKg} kg en la caja {int} sin confirmar")
    public void intentoRegistrarPesoAtipicoSinConfirmar(double peso, int caja) throws Exception {
        registrarPeso(caja, peso, false);
    }

    @Cuando("registro peso atípico {pesoKg} kg en la caja {int} confirmado")
    public void registroPesoAtipicoConfirmado(double peso, int caja) throws Exception {
        registrarPeso(caja, peso, true);
    }

    @Cuando("consulto los registros de la descarga")
    public void consultoLosRegistrosDeLaDescarga() throws Exception {
        lastResult = mockMvc.perform(get("/api/v1/descargas/{id}/registros-peso", descargaId))
                .andReturn();
        lastBody = objectMapper.readTree(lastResult.getResponse().getContentAsString());
    }

    @Cuando("finalizo la descarga")
    public void finalizoLaDescarga() throws Exception {
        lastResult = mockMvc.perform(patch("/api/v1/descargas/{id}/finalizar", descargaId))
                .andReturn();
    }

    @Cuando("intento registrar el peso {pesoKg} kg de la caja {int} otra vez")
    public void intentoRegistrarOtraVez(double peso, int caja) throws Exception {
        registrarPeso(caja, peso, false);
    }

    @Cuando("intento registrar el peso {pesoKg} kg de la caja {int}")
    public void intentoRegistrarPesoDeLaCaja(double peso, int caja) throws Exception {
        registrarPeso(caja, peso, false);
    }

    @Entonces("la respuesta es {int}")
    public void laRespuestaEs(int status) {
        int actual = lastResult.getResponse().getStatus();
        if (actual != status) {
            String body = new String(lastResult.getResponse().getContentAsByteArray(), StandardCharsets.UTF_8);
            assertEquals(status, actual, body);
        }
    }

    @Y("el registro contiene numeroCaja {int} y pesoKg {pesoKg}")
    public void elRegistroContieneNumeroCajaYPeso(int caja, double peso) {
        assertEquals(caja, lastBody.get("numeroCaja").asInt());
        assertEquals(peso, lastBody.get("pesoKg").asDouble(), 0.001);
    }

    @Y("el registro incluye fechaRegistro y turno")
    public void elRegistroIncluyeFechaRegistroYTurno() {
        assertNotNull(lastBody.get("fechaRegistro"));
        assertNotNull(lastBody.get("turno"));
    }

    @Y("el total de registros es {int}")
    public void elTotalDeRegistrosEs(int total) {
        assertEquals(total, lastBody.get("total").asInt());
    }

    @Y("el error tiene codigo {string}")
    public void elErrorTieneCodigo(String codigo) throws Exception {
        if (lastBody == null) {
            lastBody = objectMapper.readTree(lastResult.getResponse().getContentAsString());
        }
        assertEquals(codigo, lastBody.get("codigo").asText());
    }

    @Y("el cuerpo de error es JSON con codigo y mensaje")
    public void elCuerpoDeErrorEsJsonConCodigoYMensaje() throws Exception {
        JsonNode error = objectMapper.readTree(lastResult.getResponse().getContentAsString());
        assertTrue(error.has("codigo"));
        assertTrue(error.has("mensaje"));
    }

    @Y("el registro contiene pesoKg {pesoKg}")
    public void elRegistroContienePesoKg(double peso) {
        assertEquals(peso, lastBody.get("pesoKg").asDouble(), 0.001);
    }

    private void registrarPeso(int caja, double peso, boolean confirmarAtipico) throws Exception {
        ObjectNode body = objectMapper.createObjectNode()
                .put("numeroCaja", caja)
                .put("pesoKg", peso)
                .put("operadorId", "op.bdd.01");
        if (confirmarAtipico) {
            body.put("confirmarAtipico", true);
        }
        lastResult = mockMvc.perform(post("/api/v1/descargas/{id}/registros-peso", descargaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andReturn();
        if (!lastResult.getResponse().getContentAsString().isBlank()) {
            lastBody = objectMapper.readTree(lastResult.getResponse().getContentAsString());
        }
    }
}
