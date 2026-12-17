package com.miguelsouza.libraryapi.controller;

import com.miguelsouza.libraryapi.documentation.api.UsuarioAPI;
import com.miguelsouza.libraryapi.dto.UsuarioDTO;
import com.miguelsouza.libraryapi.mappers.UsuarioMapper;
import com.miguelsouza.libraryapi.model.Usuario;
import com.miguelsouza.libraryapi.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/usuarios")
@RequiredArgsConstructor
public class UsuarioController implements GenericController, UsuarioAPI {

    private final UsuarioService usuarioService;
    private final UsuarioMapper mapper;

    @PostMapping
    @Override
    public ResponseEntity<Void> salvar(@RequestBody @Valid UsuarioDTO dto) {
        Usuario usuario = mapper.toEntity(dto);
        usuarioService.save(usuario);
        URI location = gerarHeaderLocation(usuario.getId());
        return ResponseEntity.created(location).build();
    }

    @PostMapping("/gerentes")
    @PreAuthorize("hasRole('GERENTE')")
    @Override
    public ResponseEntity<Void> cadastrarGerente(
            @RequestBody @Valid UsuarioDTO dto) {

        Usuario usuario = mapper.toEntity(dto);

        usuarioService.saveGerente(usuario);

        URI location = gerarHeaderLocation(usuario.getId());

        return ResponseEntity.created(location).build();
    }
}
