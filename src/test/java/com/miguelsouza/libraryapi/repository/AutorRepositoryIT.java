package com.miguelsouza.libraryapi.repository;

import com.miguelsouza.libraryapi.model.Autor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("integration")
@Transactional
class AutorRepositoryIT {

    @Autowired
    private AutorRepository repository;

    @Test
    void deveSalvarEBuscarAutorPorIdENomeENacionalidade() {
        Autor autor = novoAutor();
        Autor salvo = repository.saveAndFlush(autor);

        assertThat(repository.findById(salvo.getId()))
                .contains(salvo);
        assertThat(repository.findByNome(autor.getNome()))
                .extracting(Autor::getId)
                .containsExactly(salvo.getId());
        assertThat(repository.findByNacionalidade(autor.getNacionalidade()))
                .extracting(Autor::getId)
                .contains(salvo.getId());
        assertThat(repository.findByNomeAndNacionalidade(
                autor.getNome(), autor.getNacionalidade()))
                .extracting(Autor::getId)
                .containsExactly(salvo.getId());
        assertThat(repository.findByNomeAndDataNascimentoAndNacionalidade(
                autor.getNome(), autor.getDataNascimento(), autor.getNacionalidade()))
                .contains(salvo);
    }

    @Test
    void deveAtualizarEExcluirAutorCriadoPeloTeste() {
        Autor autor = repository.saveAndFlush(novoAutor());
        LocalDate novaDataNascimento = LocalDate.of(1975, 4, 12);

        autor.setDataNascimento(novaDataNascimento);
        repository.saveAndFlush(autor);
        assertThat(repository.findById(autor.getId()))
                .get()
                .extracting(Autor::getDataNascimento)
                .isEqualTo(novaDataNascimento);

        repository.deleteById(autor.getId());
        repository.flush();

        assertThat(repository.findById(autor.getId())).isEmpty();
    }

    private Autor novoAutor() {
        String sufixo = UUID.randomUUID().toString();
        Autor autor = new Autor();
        autor.setNome("Autor de teste " + sufixo);
        autor.setDataNascimento(LocalDate.of(1980, 1, 2));
        autor.setNacionalidade("Brasileira");
        return autor;
    }
}
