package com.miguelsouza.libraryapi.controller;

import com.miguelsouza.libraryapi.documentation.api.LivroApi;
import com.miguelsouza.libraryapi.dto.CadastroLivroDTO;
import com.miguelsouza.libraryapi.dto.PesquisaLivroDTO;
import com.miguelsouza.libraryapi.model.Livro;
import com.miguelsouza.libraryapi.model.enums.GeneroLivro;
import com.miguelsouza.libraryapi.service.LivroService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("livros")
@RequiredArgsConstructor
public class LivroController implements GenericController, LivroApi {

    private final LivroService service;

    @PostMapping
    @PreAuthorize("hasAnyRole('OPERADOR', 'GERENTE')")
    @Override
    public ResponseEntity<Void> salvar(@RequestBody @Valid CadastroLivroDTO dto) {
        Livro livro = service.salvar(dto);
        var url = gerarHeaderLocation(livro.getId());
        return ResponseEntity.created(url).build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("""
    hasAnyRole('OPERADOR', 'GERENTE') or
    hasAuthority('SCOPE_catalogo.read')
    """)
    @Override
    public ResponseEntity<PesquisaLivroDTO> obterDetalhes(@PathVariable("id") String id) {
        return ResponseEntity.ofNullable(service.obterDetalhes(UUID.fromString(id)));
    }

    @DeleteMapping("{id}")
    @PreAuthorize("hasRole('GERENTE')")
    @Override
    public ResponseEntity<Object> deletar(@PathVariable("id") String id) {
        return service.obterPorId(UUID.fromString(id))
                .map(livro -> {
                    service.deletar(livro);
                    return ResponseEntity.noContent().build();
                }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    @PreAuthorize("""
    hasAnyRole('OPERADOR', 'GERENTE') or
    hasAuthority('SCOPE_catalogo.read')
    """)
    @Override
    public ResponseEntity<Page<PesquisaLivroDTO>> pesquisa(
            @RequestParam(value = "isbn", required = false)
            String isbn,
            @RequestParam(value = "titulo", required = false)
            String titulo,
            @RequestParam(value = "nome-autor", required = false)
            String nomeAutor,
            @RequestParam(value = "genero", required = false)
            GeneroLivro genero,
            @RequestParam(value = "ano-publicacao", required = false)
            Integer anoPublicacao,
            @RequestParam(value = "pagina", defaultValue = "0")
            Integer pagina,
            @RequestParam(value = "tamanho-pagina", defaultValue = "10")
            Integer tamanhoPagina
    ) {
        var resultado = service.pesquisarDTO(
                isbn, titulo, nomeAutor, genero, anoPublicacao, pagina, tamanhoPagina);
        return ResponseEntity.ok(resultado.toPage(PageRequest.of(pagina, tamanhoPagina)));
    }

    @PutMapping("{id}")
    @PreAuthorize("hasAnyRole('OPERADOR', 'GERENTE')")
    @Override
    public ResponseEntity<Object> atualizar(@PathVariable("id") String id,
                                          @RequestBody @Valid CadastroLivroDTO dto) {

        service.atualizar(UUID.fromString(id), dto);
        return ResponseEntity.noContent().build();
    }
}
