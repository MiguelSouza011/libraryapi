package com.miguelsouza.libraryapi.config;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.io.InputStream;
import java.security.Key;
import java.security.KeyStore;
import java.security.cert.Certificate;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

@Configuration
public class JwtKeyConfig {

    @Bean
    public JWKSource<SecurityContext> jwkSource(
            @Value("${security.jwt.keystore.path}") Resource resource,
            @Value("${security.jwt.keystore.password}") String password,
            @Value("${security.jwt.keystore.alias}") String alias
    ) throws Exception {

        KeyStore keyStore = KeyStore.getInstance("PKCS12");

        try (InputStream input = resource.getInputStream()) {
            keyStore.load(input, password.toCharArray());
        }

        Key key = keyStore.getKey(alias, password.toCharArray());
        Certificate certificate = keyStore.getCertificate(alias);

        if (!(key instanceof RSAPrivateKey privateKey)
                || certificate == null
                || !(certificate.getPublicKey()
                instanceof RSAPublicKey publicKey)) {

            throw new IllegalStateException(
                    "Chave RSA inválida no keystore"
            );
        }

        RSAKey rsaKey = new RSAKey.Builder(publicKey)
                .privateKey(privateKey)
                .keyID(alias)
                .build();

        return new ImmutableJWKSet<>(new JWKSet(rsaKey));
    }
}
