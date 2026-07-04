package org.ups.rpescado.functional;

import com.atlassian.oai.validator.mockmvc.OpenApiValidationMatchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OpenApiContractConformanceTest {

    private static final String OPENAPI_SPEC = "openapi/recepcion-api.yaml";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void iniciarDescargaConformaOpenApi() throws Exception {
        mockMvc.perform(post("/api/v1/descargas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"identificadorCamion":"CAM-OAI-001","operadorId":"op.oai.01"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(OpenApiValidationMatchers.openApi().isValid(OPENAPI_SPEC))
                .andExpect(jsonPath("$.estado").value("ACTIVA"));
    }

    @Test
    void registrarPesoConformaOpenApi() throws Exception {
        String descargaJson = mockMvc.perform(post("/api/v1/descargas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"identificadorCamion":"CAM-OAI-002","operadorId":"op.oai.01"}
                                """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String descargaId = descargaJson.replaceAll(".*\"id\"\\s*:\\s*\"([^\"]+)\".*", "$1");

        mockMvc.perform(post("/api/v1/descargas/{id}/registros-peso", descargaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"numeroCaja":1,"pesoKg":22.0,"operadorId":"op.oai.01"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(OpenApiValidationMatchers.openApi().isValid(OPENAPI_SPEC));

        mockMvc.perform(get("/api/v1/descargas/{id}/registros-peso", descargaId))
                .andExpect(status().isOk())
                .andExpect(OpenApiValidationMatchers.openApi().isValid(OPENAPI_SPEC));
    }
}
