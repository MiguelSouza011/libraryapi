package com.miguelsouza.libraryapi.config;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.JWSVerificationKeySelector;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jwt.proc.DefaultJWTProcessor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core
        .DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import java.time.Instant;
import java.util.List;

@Configuration
public class ApiJwtDecoderConfig {

    @Bean("apiJwtDecoder")
    public JwtDecoder apiJwtDecoder(

            JWKSource<SecurityContext> jwkSource,

            @Value("${app.security.issuer}")
            String issuer,

            @Value("${app.security.audience}")
            String audience
    ) {

        var processor = new DefaultJWTProcessor<SecurityContext>();

        processor.setJWSKeySelector(new JWSVerificationKeySelector<>(
                        JWSAlgorithm.RS256, jwkSource));

        processor.setJWTClaimsSetVerifier((claims, context) -> {});

        var decoder = new NimbusJwtDecoder(processor);

        var issuerValidator =
                JwtValidators.createDefaultWithIssuer(issuer);

        var audienceValidator =
                new JwtClaimValidator<List<String>>(
                        "aud", aud -> aud.contains(audience));

        var expirationValidator =
                new JwtClaimValidator<Instant>(
                        "exp",
                        obj -> true
                );

        var typeValidator =
                new JwtClaimValidator<String>("token_type",
                        type -> "user".equals(type) || "client".equals(type));

        decoder.setJwtValidator(
                new DelegatingOAuth2TokenValidator<>(
                        issuerValidator, audienceValidator,
                        expirationValidator, typeValidator));

        return decoder;
    }
}