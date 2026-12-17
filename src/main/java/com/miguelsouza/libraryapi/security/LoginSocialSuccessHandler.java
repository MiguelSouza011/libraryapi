package com.miguelsouza.libraryapi.security;

import com.miguelsouza.libraryapi.model.Usuario;
import com.miguelsouza.libraryapi.model.enums.AuthProvider;
import com.miguelsouza.libraryapi.repository.UsuarioRepository;
import com.miguelsouza.libraryapi.service.UsuarioService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Slf4j
public class LoginSocialSuccessHandler
        extends SavedRequestAwareAuthenticationSuccessHandler {

    private final UsuarioService usuarioService;
    private final UsuarioRepository usuarioRepository;

    private final SecurityContextRepository securityContextRepository =
            new HttpSessionSecurityContextRepository();

    private final SecurityContextLogoutHandler logoutHandler =
            new SecurityContextLogoutHandler();

    @Override
    public void onAuthenticationSuccess(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull Authentication authentication
    ) throws ServletException, IOException {

        if (!(authentication instanceof OAuth2AuthenticationToken oauth)) {
            rejeitarAutenticacao(request, response, authentication,
                    HttpServletResponse.SC_UNAUTHORIZED, "Autenticação inválida");
            return;
        }

        if (!"google".equals(oauth.getAuthorizedClientRegistrationId())) {
            rejeitarAutenticacao(request, response, authentication,
                    HttpServletResponse.SC_UNAUTHORIZED, "Provedor não autorizado");
            return;
        }

        OAuth2User googleUser = oauth.getPrincipal();

        String subject = googleUser.getAttribute("sub");
        String email = googleUser.getAttribute("email");

        Boolean emailVerified = googleUser.getAttribute("email_verified");

        if (subject == null || subject.isBlank()
                || email == null || email.isBlank()
                || !Boolean.TRUE.equals(emailVerified)) {

            rejeitarAutenticacao(request, response, authentication,
                    HttpServletResponse.SC_UNAUTHORIZED, "Identidade Google inválida");
            return;
        }

        Usuario usuario;

        try {
            usuario = usuarioRepository
                    .findByProviderAndProviderSubject(
                            AuthProvider.GOOGLE, subject);

            if (usuario == null) {
                if (usuarioService.obterPorEmail(email) != null) {
                    rejeitarAutenticacao(request, response, authentication,
                            HttpServletResponse.SC_CONFLICT,
                            "Conta existente requer vinculação"
                    );
                    return;
                }

                String login = "google_" + subject;

                usuario = usuarioService.salvarUsuarioGoogle(
                        email, subject, login);
            }

        } catch (RuntimeException exception) {
            log.error(
                    "Falha no processamento da autenticação social",
                    exception
            );
            rejeitarAutenticacao(request, response, authentication,
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Não foi possível concluir a autenticação"
            );
            return;
        }

        Authentication autenticacaoLocal =
                UsuarioAuthenticationFactory.criar(usuario);

        SecurityContext context =
                SecurityContextHolder.createEmptyContext();

        context.setAuthentication(autenticacaoLocal);

        SecurityContextHolder.setContext(context);

        securityContextRepository.saveContext(context, request, response);

        super.onAuthenticationSuccess(request, response, autenticacaoLocal);
    }

    private void rejeitarAutenticacao(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication,
            int status,
            String mensagem
    ) throws IOException {

        logoutHandler.logout(request, response, authentication);

        response.sendError(status, mensagem);
    }
}
