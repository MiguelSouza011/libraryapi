package com.miguelsouza.libraryapi.controller;

import com.miguelsouza.libraryapi.model.Client;
import com.miguelsouza.libraryapi.service.ClientService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ContextConfiguration(classes = ClientControllerMockMvcTest.TestConfig.class)
@WebAppConfiguration
@ExtendWith(SpringExtension.class)
class ClientControllerMockMvcTest {

    @Autowired
    private WebApplicationContext context;

    @MockitoBean
    private ClientService service;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    void deveExigirAutenticacaoParaCriarClient() throws Exception {
        mockMvc.perform(post("/clients")
                        .contentType(APPLICATION_JSON)
                        .content(clientRequest()))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(service);
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void deveNegarOperadorAoCriarClient() throws Exception {
        mockMvc.perform(post("/clients")
                        .contentType(APPLICATION_JSON)
                        .content(clientRequest()))
                .andExpect(status().isForbidden());

        verifyNoInteractions(service);
    }

    @Test
    @WithMockUser(roles = "GERENTE")
    void devePermitirGerenteCriarClientEInformarLocation() throws Exception {
        UUID id = UUID.randomUUID();
        Client client = new Client();
        client.setId(id);
        client.setClientId("library-client");
        when(service.salvar(any(Client.class))).thenReturn(client);

        mockMvc.perform(post("/clients")
                        .contentType(APPLICATION_JSON)
                        .content(clientRequest()))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/clients/" + id));

        verify(service).salvar(any(Client.class));
    }

    private String clientRequest() {
        return """
                {"clientId":"library-client","clientSecret":"secret","redirectUri":"http://localhost/callback","scope":"GERENTE"}
                """;
    }

    @Configuration
    @EnableWebSecurity
    @EnableWebMvc
    @EnableMethodSecurity(proxyTargetClass = true)
    static class TestConfig {
        @Bean
        ClientController clientController(ClientService service) {
            return new ClientController(service);
        }

        @Bean
        SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
            return http
                    .csrf(csrf -> csrf.disable())
                    .authorizeHttpRequests(auth -> auth
                            .requestMatchers(HttpMethod.POST, "/clients").authenticated()
                            .anyRequest().permitAll())
                    .httpBasic(httpBasic -> {})
                    .build();
        }
    }
}
