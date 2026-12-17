package com.miguelsouza.libraryapi.security;

import com.miguelsouza.libraryapi.model.Usuario;
import com.miguelsouza.libraryapi.model.enums.AuthProvider;
import com.miguelsouza.libraryapi.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CustomAuthenticationProvider implements AuthenticationProvider {

    private final UsuarioService usuarioService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public @Nullable Authentication authenticate(Authentication authentication) throws AuthenticationException {

       String login = authentication.getName();
       String senhaDigitada = authentication.getCredentials().toString();

        Usuario usuarioEncontrado = usuarioService.obterPorLogin(login);

        if (usuarioEncontrado == null) {
            throw new BadCredentialsException("Usuario e/ou senha incorretos!");
        }

        if (usuarioEncontrado.getProvider() != AuthProvider.LOCAL) {
            throw new BadCredentialsException(
                    "Usuário ou senha inválidos"
            );
        }

        String senhaCriptografada = usuarioEncontrado.getSenha();
        if (senhaCriptografada == null) {
            throw new BadCredentialsException("Usuario e/ou senha incorretos!");
        }

        boolean senhamBatem = passwordEncoder.matches(senhaDigitada, senhaCriptografada);

        if (senhamBatem) {
            return new CustomAuthentication(usuarioEncontrado);
        }

        throw new BadCredentialsException("Usuario e/ou senha incorretos!");
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return authentication.isAssignableFrom(UsernamePasswordAuthenticationToken.class);
    }
}
