package com.servicehub.api.integration;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Ciclo do servico (o mesmo da bancada) e as regras de negocio que o protegem. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ServiceCycleIntegrationTest {

    private static final String SERVICE = """
            {"title":"Instalacao eletrica","price":150.00,"category":"ELETRICA"}
            """;

    @Autowired
    private MockMvc mockMvc;

    private String tokenFor(String email, String role) throws Exception {
        send(post("/api/v1/auth/register"), null, """
                {"fullName":"Usuario","email":"%s","password":"Senha123","role":"%s"}
                """.formatted(email, role)).andExpect(status().isCreated());
        return "Bearer " + read(send(post("/api/v1/auth/login"), null, """
                {"email":"%s","password":"Senha123"}
                """.formatted(email)), "$.accessToken");
    }

    private ResultActions send(MockHttpServletRequestBuilder request, String token, String body) throws Exception {
        if (token != null) {
            request.header(HttpHeaders.AUTHORIZATION, token);
        }
        if (body != null) {
            request.contentType(MediaType.APPLICATION_JSON).content(body);
        }
        return mockMvc.perform(request);
    }

    private <T> T read(ResultActions result, String path) throws Exception {
        return JsonPath.read(result.andReturn().getResponse().getContentAsString(), path);
    }

    private ResultActions changeStatus(Integer id, String token, String status) throws Exception {
        return send(patch("/api/v1/service-requests/" + id + "/status"), token, "{\"status\":\"" + status + "\"}");
    }

    @Test
    @DisplayName("RN07, RN08, RN09 e RN13: ciclo completo, preco, transicoes, avaliacao unica e acesso a ordem")
    void deveCumprirOCicloCompleto() throws Exception {
        String provider = tokenFor("prestador@example.com", "PROVIDER");
        String client = tokenFor("cliente@example.com", "CLIENT");
        String stranger = tokenFor("outro@example.com", "CLIENT");

        Integer serviceId = read(send(post("/api/v1/services"), provider, SERVICE)
                .andExpect(status().isCreated()).andExpect(header().exists("Location")), "$.id");
        Integer id = read(send(post("/api/v1/service-requests"), client, "{\"serviceId\":" + serviceId + "}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.totalPrice").value(150.0)), "$.id");
        String review = "{\"rating\":5}";
        String reviews = "/api/v1/service-requests/" + id + "/reviews";

        send(post(reviews), client, review).andExpect(status().isConflict());
        changeStatus(id, stranger, "ACCEPTED").andExpect(status().isForbidden());
        changeStatus(id, client, "ACCEPTED").andExpect(status().isForbidden());
        changeStatus(id, provider, "ACCEPTED").andExpect(status().isOk());
        changeStatus(id, provider, "IN_PROGRESS").andExpect(status().isOk());
        changeStatus(id, provider, "COMPLETED").andExpect(status().isOk());
        send(post(reviews), provider, review).andExpect(status().isForbidden());
        send(post(reviews), client, review).andExpect(status().isCreated());
        send(post(reviews), client, review).andExpect(status().isConflict());
        send(get("/api/v1/services/" + serviceId + "/reviews"), null, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.page.totalElements").value(1));
        changeStatus(id, provider, "PENDING")
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("urn:servicehub:problem:invalid-transition"));
        send(get("/api/v1/service-requests/" + id), stranger, null).andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("RN06: ninguem contrata o proprio servico")
    void deveRetornar409AoContratarOProprioServico() throws Exception {
        String provider = tokenFor("prestador@example.com", "PROVIDER");
        Integer serviceId = read(send(post("/api/v1/services"), provider, SERVICE), "$.id");

        send(post("/api/v1/service-requests"), provider, "{\"serviceId\":" + serviceId + "}")
                .andExpect(status().isConflict());
    }

    @Test
    void deveResponderProblemDetailEm401E403() throws Exception {
        send(post("/api/v1/services"), null, SERVICE)
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("urn:servicehub:problem:unauthorized"));
        send(post("/api/v1/services"), tokenFor("cliente@example.com", "CLIENT"), SERVICE)
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("urn:servicehub:problem:forbidden"));
    }

    @Test
    void deveLiberarCorsParaABancada() throws Exception {
        mockMvc.perform(options("/api/v1/services")
                        .header(HttpHeaders.ORIGIN, "http://localhost:5173")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "authorization,content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:5173"));
    }
}
