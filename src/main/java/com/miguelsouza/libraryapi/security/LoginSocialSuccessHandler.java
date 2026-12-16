package com.miguelsouza.libraryapi.security;

import com.miguelsouza.libraryapi.model.Usuario;
import com.miguelsouza.libraryapi.model.enums.AuthProvider;
import com.miguelsouza.libraryapi.repository.UsuarioRepository;
import com.miguelsouza.libraryapi.service.UsuarioService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class LoginSocialSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

    private static final String SENHA_PADRAO = "321";

    private final UsuarioService usuarioService;
    private final UsuarioRepository usuarioRepository;

    @Override
    public void onAuthenticationSuccess(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull Authentication authentication) throws ServletException, IOException {

        OAuth2AuthenticationToken oauth = (OAuth2AuthenticationToken) authentication;
        OAuth2User googleUser = oauth.getPrincipal();

        String subject = googleUser.getAttribute("sub");
        String email = googleUser.getAttribute("email");
        Boolean emailVerified = googleUser.getAttribute("email_verified");

        if (subject == null || subject.isBlank()
                || email == null || email.isBlank()
                || !Boolean.TRUE.equals(emailVerified)) {
            throw new OAuth2AuthenticationException(
                    new OAuth2Error("invalid_google_identity")
            );
        }

        Usuario usuario = usuarioRepository
                .findByProviderAndProviderSubject(AuthProvider.GOOGLE, subject);

        if (usuario == null) {
            if (usuarioService.obterPorEmail(email) != null) {
                throw new OAuth2AuthenticationException(
                        new OAuth2Error("account_link_required")
                );
            }

            String login = "google_" + subject;
            usuario = usuarioService.salvarUsuarioGoogle(email, subject, login);
        }

        Authentication autenticacaoLocal = new CustomAuthentication(usuario);
        SecurityContextHolder.getContext().setAuthentication(autenticacaoLocal);

        super.onAuthenticationSuccess(request, response, autenticacaoLocal);
    }

    private String tratarEmail(String email) {
        return email.substring(0, email.indexOf("@"));
    }
}
