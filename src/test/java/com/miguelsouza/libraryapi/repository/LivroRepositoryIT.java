package com.miguelsouza.libraryapi.repository;

import com.miguelsouza.libraryapi.model.Autor;
import com.miguelsouza.libraryapi.model.Livro;
import com.miguelsouza.libraryapi.model.enums.GeneroLivro;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static com.miguelsouza.libraryapi.repository.specs.LivroSpecs.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("integration")
@Transactional
class LivroRepositoryIT {

    @Autowired
    private LivroRepository livroRepository;

    @Autowired
    private AutorRepository autorRepository;

    @Test
    void deveSalvarELocalizarLivroPorFiltrosDerivados() {
        Livro livro = novoLivro(GeneroLivro.FICCAO);
        livroRepository.saveAndFlush(livro);

        assertThat(livroRepository.findByIsbn(livro.getIsbn()))
                .contains(livro);
        assertThat(livroRepository.findByTitulo(livro.getTitulo()))
                .containsExactly(livro);
        assertThat(livroRepository.findByTituloAndPreco(livro.getTitulo(), livro.getPreco()))
                .containsExactly(livro);
        assertThat(livroRepository.findByAutor(livro.getAutor()))
                .containsExactly(livro);
        assertThat(livroRepository.existsByAutor(livro.getAutor())).isTrue();
        assertThat(livroRepository.findByDataPublicacaoBetween(
                livro.getDataPublicacao(), livro.getDataPublicacao()))
                .containsExactly(livro);
    }

    @Test
    void devePesquisarPorSpecificationEAtualizarDataDePublicacao() {
        Livro livro = novoLivro(GeneroLivro.MISTERIO);
        livroRepository.saveAndFlush(livro);

        Specification<Livro> filtros = isbnEqual(livro.getIsbn())
                .and(tituloLike(livro.getTitulo().toLowerCase()))
                .and(generoEqual(livro.getGenero()))
                .and(anoPublicacao(livro.getDataPublicacao().getYear()))
                .and(nomeAutorLike(livro.getAutor().getNome().toLowerCase()));

        assertThat(livroRepository.findAll(filtros, PageRequest.of(0, 10)).getContent())
                .extracting(Livro::getId)
                .containsExactly(livro.getId());

        LocalDate novaDataPublicacao = LocalDate.of(2021, 6, 15);
        livroRepository.updateDataPublicacao(novaDataPublicacao, livro.getId());
        livroRepository.flush();

        assertThat(livroRepository.findById(livro.getId()))
                .get()
                .extracting(Livro::getDataPublicacao)
                .isEqualTo(novaDataPublicacao);
    }

    @Test
    void deveExecutarConsultasJpqlSobreLivroEAutorCriadosPeloTeste() {
        Livro livro = novoLivro(GeneroLivro.ROMANCE);
        livro.getAutor().setNacionalidade("Brasileira");
        livroRepository.saveAndFlush(livro);

        assertThat(livroRepository.listarTodosOrdenadoPorTituloAndPreco())
                .extracting(Livro::getId)
                .contains(livro.getId());
        assertThat(livroRepository.listarAutoresDosLivros())
                .extracting(Autor::getId)
                .contains(livro.getAutor().getId());
        assertThat(livroRepository.listarNomesLivros())
                .contains(livro.getTitulo());
        assertThat(livroRepository.ListarGenerosAutoresBrasileiros())
                .contains(livro.getGenero().name());
    }

    @Test
    void deveExcluirLivroCriadoPeloTeste() {
        Livro livro = livroRepository.saveAndFlush(novoLivro(GeneroLivro.CIENCIA));

        livroRepository.deleteById(livro.getId());
        livroRepository.flush();

        assertThat(livroRepository.findById(livro.getId())).isEmpty();
    }

    private Livro novoLivro(GeneroLivro genero) {
        String sufixo = UUID.randomUUID().toString();
        Autor autor = new Autor();
        autor.setNome("Autor de teste " + sufixo);
        autor.setDataNascimento(LocalDate.of(1970, 3, 4));
        autor.setNacionalidade("Brasileira");
        autorRepository.saveAndFlush(autor);

        Livro livro = new Livro();
        livro.setIsbn("i" + sufixo.replace("-", "").substring(0, 19));
        livro.setTitulo("Livro de teste " + sufixo);
        livro.setDataPublicacao(LocalDate.of(2018, 5, 20));
        livro.setGenero(genero);
        livro.setPreco(new BigDecimal("42.50"));
        livro.setAutor(autor);
        return livro;
    }
}
