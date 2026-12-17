package com.miguelsouza.libraryapi.controller;

import com.miguelsouza.libraryapi.documentation.api.AutorAPI;
import com.miguelsouza.libraryapi.dto.AtualizacaoAutorDTO;
import com.miguelsouza.libraryapi.dto.AutorDTO;
import com.miguelsouza.libraryapi.dto.CadastroAutorDTO;
import com.miguelsouza.libraryapi.mappers.AutorMapper;
import com.miguelsouza.libraryapi.model.Autor;
import com.miguelsouza.libraryapi.service.AutorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/autores")
@RequiredArgsConstructor
public class AutorController implements GenericController, AutorAPI {

    private final AutorService service;
    private final AutorMapper mapper;

    @PostMapping
    @PreAuthorize("hasRole('GERENTE')")
    @Override
    public ResponseEntity<Void> salvar(@RequestBody @Valid CadastroAutorDTO dto) {
        Autor autor = mapper.toEntity(dto);
        service.salvar(autor);
        URI location = gerarHeaderLocation(autor.getId());
        return ResponseEntity.created(location).build();
    }

    @GetMapping("{id}")
    @PreAuthorize("""
            hasAnyRole('OPERADOR', 'GERENTE') or
            hasAuthority('SCOPE_catalogo.read')
            """)
    @Override
    public ResponseEntity<AutorDTO> obterDetalhes(@PathVariable UUID id) {
        return ResponseEntity.ofNullable(service.obterDetalhes(id));
    }

    @DeleteMapping("{id}")
    @PreAuthorize("hasRole('GERENTE')")
    @Override
    public ResponseEntity<Void> deletar(@PathVariable("id") UUID id) {

        Optional<Autor> autorOptional = service.obterPorId(id);

        if (autorOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        service.deletar(autorOptional.get());

        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @PreAuthorize("""
            hasAnyRole('OPERADOR', 'GERENTE') or
            hasAuthority('SCOPE_catalogo.read')
            """)
    @Override
    public ResponseEntity<Page<AutorDTO>> pesquisar(
            @RequestParam(value = "nome", required = false) String nome,
            @RequestParam(value = "nacionalidade", required = false) String nacionalidade,
            @ParameterObject
            @PageableDefault(size = 1, sort = "nome", direction = Sort.Direction.ASC)
            Pageable pageable) {

        return ResponseEntity.ok(service.pesquisarDTO(nome, nacionalidade, pageable).toPage(pageable));
    }


    @PutMapping("{id}")
    @PreAuthorize("hasRole('GERENTE')")
    @Override
    public ResponseEntity<Void> update(@PathVariable UUID id, @RequestBody @Valid AtualizacaoAutorDTO dto) {
        service.update(id, dto);
        return ResponseEntity.noContent().build();
    }
}
