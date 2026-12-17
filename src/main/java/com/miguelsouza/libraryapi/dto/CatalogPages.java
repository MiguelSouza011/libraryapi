package com.miguelsouza.libraryapi.dto;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;

/** Formato estável de cache, independente da implementação interna de Page. */
public final class CatalogPages {
    private CatalogPages() {}

    public record Livros(List<PesquisaLivroDTO> content, long totalElements) {
        public static Livros from(Page<PesquisaLivroDTO> page) {
            return new Livros(page.getContent(), page.getTotalElements());
        }

        public Page<PesquisaLivroDTO> toPage(Pageable pageable) {
            return new PageImpl<>(content, pageable, totalElements);
        }
    }

    public record Autores(List<AutorDTO> content, long totalElements) {
        public static Autores from(Page<AutorDTO> page) {
            return new Autores(page.getContent(), page.getTotalElements());
        }

        public Page<AutorDTO> toPage(Pageable pageable) {
            return new PageImpl<>(content, pageable, totalElements);
        }
    }
}
