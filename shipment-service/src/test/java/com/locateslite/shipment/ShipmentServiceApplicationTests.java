package com.locateslite.shipment;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.ObjectMapper;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
class ShipmentServiceApplicationTests {
    @Autowired WebApplicationContext context;
    @Autowired FilterChainProxy securityFilters;
    @Autowired ObjectMapper mapper;

    @Test
    void contextLoads() {}

    @Test
    void loginAndAuthorizationOverHttp() throws Exception {
        var mvc = MockMvcBuilders.webAppContextSetup(context).addFilters(securityFilters).build();
        mvc.perform(get("/api/v1/shipments")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/auth/login").contentType("application/json")
                .content("{\"username\":\"admin\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized());
        var login = mvc.perform(post("/api/v1/auth/login").contentType("application/json")
                .content("{\"username\":\"viewer\",\"password\":\"test-viewer-pass-123\"}"))
                .andExpect(status().isOk()).andReturn();
        String token = mapper.readTree(login.getResponse().getContentAsString()).get("accessToken").asString();
        mvc.perform(get("/api/v1/shipments").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
        mvc.perform(post("/api/v1/shipments").header("Authorization", "Bearer " + token)
                .contentType("application/json").content("{}")).andExpect(status().isForbidden());
        var adminLogin = mvc.perform(post("/api/v1/auth/login").contentType("application/json")
                .content("{\"username\":\"admin\",\"password\":\"test-admin-pass-123\"}"))
                .andExpect(status().isOk()).andReturn();
        String admin = mapper.readTree(adminLogin.getResponse().getContentAsString()).get("accessToken").asString();
        mvc.perform(post("/api/v1/shipments").header("Authorization", "Bearer " + admin)
                .contentType("application/json").content("{}")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/shipments/does-not-exist").header("Authorization", "Bearer " + admin))
                .andExpect(status().isNotFound());
    }
}
