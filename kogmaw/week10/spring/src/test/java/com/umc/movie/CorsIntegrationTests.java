package com.umc.movie;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "app.cors.allowed-origins=https://umcine.example.com,http://localhost:5173")
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CorsIntegrationTests {
    @Autowired MockMvc mvc;

    @Test
    void deployedFrontendCanPreflightAuthenticatedRequests() throws Exception {
        mvc.perform(options("/favorites").header("Origin", "https://umcine.example.com")
                .header("Access-Control-Request-Method", "POST")
                .header("Access-Control-Request-Headers", "Authorization,Content-Type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "https://umcine.example.com"));
    }

    @Test
    void unlistedFrontendIsRejected() throws Exception {
        mvc.perform(options("/favorites").header("Origin", "https://unlisted.example.com")
                .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden());
    }
}
