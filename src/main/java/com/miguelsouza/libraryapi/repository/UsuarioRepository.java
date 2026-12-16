package com.miguelsouza.libraryapi.repository;

import com.miguelsouza.libraryapi.model.Usuario;
import com.miguelsouza.libraryapi.model.enums.AuthProvider;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {
    Usuario findByLogin(String login);

    Usuario findByEmail(String email);

    Usuario findByProviderAndProviderSubject(
            AuthProvider provider,
            String providerSubject
    );
}
