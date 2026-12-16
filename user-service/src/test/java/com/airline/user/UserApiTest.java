package com.airline.user;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** Prueba de integración: levanta la aplicación (no necesita base de datos ni Redis). */
@SpringBootTest
@AutoConfigureMockMvc
class UserApiTest {

    @Autowired
    private MockMvc mvc;

    private static final String VALID = """
            {"name":"Ana","lastName":"Diaz","address":"Lima1","phone":"999888777","email":"ana@example.com",
             "passport":"AB1234567","country":"Peru","password":"Secreta.123"}""";

    @Test
    void createsAUserWithoutReturningThePassword() throws Exception {
        mvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("INACTIVE"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andExpect(header().string("X-Content-Type-Options", "nosniff"));
    }

    @Test
    void reportsEveryInvalidFieldAtOnce() throws Exception {
        mvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON)
                        .content(VALID.replace("ana@example.com", "no-es-correo").replace("Secreta.123", "corta")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", hasSize(2)));
    }

    @Test
    void unknownUserIs404AndBadIdIs400() throws Exception {
        mvc.perform(get("/users/00000000-0000-0000-0000-000000000000")).andExpect(status().isNotFound());
        mvc.perform(get("/users/abc")).andExpect(status().isBadRequest());
    }
}
