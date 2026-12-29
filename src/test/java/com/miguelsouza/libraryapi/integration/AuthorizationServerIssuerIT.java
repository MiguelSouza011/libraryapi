package com.miguelsouza.libraryapi.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.miguelsouza.libraryapi.model.Client;
import com.miguelsouza.libraryapi.repository.ClientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "app.security.issuer=https://oauth.library.example")
@ActiveProfiles("integration")
@Transactional
class AuthorizationServerIssuerIT {

    private static final String ISSUER = "https://oauth.library.example";
    private static final String CLIENT_ID = "issuer-it-client";
    private static final String CLIENT_SECRET = "issuer-it-secret";

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthorizationServerSettings authorizationServerSettings;

    @Autowired
    @Qualifier("apiJwtDecoder")
    private JwtDecoder apiJwtDecoder;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    void deveEmitirTokenComIssuerConfiguradoEValidadoPelaApi() throws Exception {
        Client client = new Client();
        client.setClientId(CLIENT_ID);
        client.setClientSecret(passwordEncoder.encode(CLIENT_SECRET));
        client.setRedirectUri("https://client.example/callback");
        client.setScope("GERENTE");
        clientRepository.saveAndFlush(client);

        String response = mockMvc.perform(post("/oauth2/token")
                        .with(httpBasic(CLIENT_ID, CLIENT_SECRET))
                        .param("grant_type", "client_credentials")
                        .param("scope", "GERENTE"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String accessToken = objectMapper.readTree(response)
                .path("access_token")
                .asText();

        assertThat(accessToken).isNotBlank();
        assertThat(authorizationServerSettings.getIssuer()).isEqualTo(ISSUER);

        var decodedToken = apiJwtDecoder.decode(accessToken);
        assertThat(decodedToken.getIssuer()).hasToString(ISSUER);
        assertThat(decodedToken.getClaimAsString("token_type")).isEqualTo("client");
        assertThat(decodedToken.getAudience()).contains("libraryapi");
    }
}
