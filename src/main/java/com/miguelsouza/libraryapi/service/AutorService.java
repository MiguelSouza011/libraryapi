package com.miguelsouza.libraryapi.service;

import com.miguelsouza.libraryapi.dto.AtualizacaoAutorDTO;
import com.miguelsouza.libraryapi.dto.AutorDTO;
import com.miguelsouza.libraryapi.dto.CatalogPages;
import com.miguelsouza.libraryapi.exceptions.OperacaoNaoPermitidaException;
import com.miguelsouza.libraryapi.exceptions.ResourceNotFoundException;
import com.miguelsouza.libraryapi.mappers.AutorMapper;
import com.miguelsouza.libraryapi.model.Autor;
import com.miguelsouza.libraryapi.model.Usuario;
import com.miguelsouza.libraryapi.repository.AutorRepository;
import com.miguelsouza.libraryapi.repository.LivroRepository;
import com.miguelsouza.libraryapi.security.SecurityService;
import com.miguelsouza.libraryapi.validator.AutorValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

import static com.miguelsouza.libraryapi.config.CatalogCacheConfig.*;

@Service
@RequiredArgsConstructor
public class AutorService {

    private final AutorRepository repository;
    private final AutorValidator validator;
    private final LivroRepository livroRepository;
    private final SecurityService securityService;
    private final AutorMapper mapper;

    @Transactional
    @CacheEvict(cacheNames = AUTORES, allEntries = true)
    public Autor salvar(Autor autor) {
        validator.validar(autor);
        Usuario usuario = securityService.obterUsuarioLogado();
        autor.setUsuario(usuario);
        return repository.save(autor);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = AUTOR, key = "#p0.toString()"),
            @CacheEvict(cacheNames = AUTORES, allEntries = true),
            @CacheEvict(cacheNames = LIVRO, allEntries = true),
            @CacheEvict(cacheNames = LIVROS, allEntries = true)
    })
    public void update(UUID id, AtualizacaoAutorDTO dto) {

        Autor autor = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Autor não encontrado com o ID: " + id
                        ));

        mapper.updateEntityFromDTO(dto, autor);

        validator.validar(autor);

        repository.save(autor);
    }

    public Optional<Autor> obterPorId(UUID id) {
        return repository.findById(id);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = AUTOR, key = "#p0.id.toString()"),
            @CacheEvict(cacheNames = AUTORES, allEntries = true),
            @CacheEvict(cacheNames = LIVRO, allEntries = true),
            @CacheEvict(cacheNames = LIVROS, allEntries = true)
    })
    public void deletar(Autor autor) {
        if (possuiLivro(autor)) {
            throw new OperacaoNaoPermitidaException("Não é permitido, Autor possui livros cadastrados!");
        }
        repository.delete(autor);
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = AUTOR, key = "#p0.toString()", unless = "#result == null")
    public AutorDTO obterDetalhes(UUID id) {
        return obterPorId(id).map(mapper::toDTO).orElse(null);
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = AUTORES, keyGenerator = "catalogSearchKey",
            condition = "#p2.paged && #p2.pageNumber < 5 && #p2.pageSize <= 100")
    public CatalogPages.Autores pesquisarDTO(String nome, String nacionalidade, Pageable pageable) {
        return CatalogPages.Autores.from(pesquisaByExample(nome, nacionalidade, pageable).map(mapper::toDTO));
    }

    public Page<Autor> pesquisaByExample(String nome, String nacionalidade, Pageable pageable) {
        var autor = new Autor();
        autor.setNome(nome);
        autor.setNacionalidade(nacionalidade);

        ExampleMatcher matcher = ExampleMatcher
                .matching()
                .withIgnoreNullValues()
                .withIgnoreCase()
                .withStringMatcher(ExampleMatcher.StringMatcher.CONTAINING);
        Example<Autor> autorExample = Example.of(autor, matcher);
        return repository.findAll(autorExample, pageable);
    }

    public boolean possuiLivro(Autor autor) {
        return livroRepository.existsByAutor(autor);
    }
}