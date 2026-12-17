package com.miguelsouza.libraryapi.service;

import com.miguelsouza.libraryapi.model.Usuario;
import com.miguelsouza.libraryapi.model.enums.AuthProvider;
import com.miguelsouza.libraryapi.repository.UsuarioRepository;
import com.miguelsouza.libraryapi.validator.UsuarioValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder encoder;
    private final UsuarioValidator validator;

    @Transactional
    public void save(Usuario usuario) {
        validator.validar(usuario);

        if (usuario.getSenha() == null ||
                usuario.getSenha().isBlank()) {
            throw new IllegalArgumentException(
                    "Senha obrigatória para cadastro local"
            );
        }

        usuario.setProvider(AuthProvider.LOCAL);
        usuario.setProviderSubject(null);
        usuario.setRoles(List.of("OPERADOR"));
        usuario.setSenha(encoder.encode(usuario.getSenha()));

        repository.save(usuario);
    }

    public Optional<Usuario> obterPorId(UUID id) {
        return repository.findById(id);
    }

    @Transactional
    public Usuario salvarUsuarioGoogle(
            String email,
            String googleSubject,
            String login) {

        if (repository.findByProviderAndProviderSubject(AuthProvider.GOOGLE, googleSubject) != null) {
            throw new IllegalStateException("Usuário Google já cadastrado para o subject informado.");
        }

        Usuario usuario = new Usuario();

        usuario.setEmail(email);
        usuario.setLogin(login);
        usuario.setProvider(AuthProvider.GOOGLE);
        usuario.setProviderSubject(googleSubject);
        usuario.setSenha(null);

        usuario.setRoles(List.of("OPERADOR"));

        validator.validar(usuario);

        return repository.save(usuario);
    }

    @Transactional
    public void saveGerente(Usuario usuario) {
        validator.validar(usuario);

        if (usuario.getSenha() == null || usuario.getSenha().isBlank()) {
            throw new IllegalArgumentException("Senha obrigatória");
            }

            usuario.setProvider(AuthProvider.LOCAL);
            usuario.setProviderSubject(null);
            usuario.setRoles(List.of("GERENTE"));
            usuario.setSenha(encoder.encode(usuario.getSenha()));

            repository.save(usuario);

    }

    public Usuario obterPorLogin(String login) {
        return repository.findByLogin(login);
    }

    public Usuario obterPorEmail(String email) {
        return repository.findByEmail(email);
    }
}
