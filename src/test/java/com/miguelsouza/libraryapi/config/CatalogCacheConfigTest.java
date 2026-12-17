package com.miguelsouza.libraryapi.config;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import static org.assertj.core.api.Assertions.assertThat;

class CatalogCacheConfigTest {

    @Test
    void deveDistinguirFiltrosNulosEValoresComSeparadores() {
        assertThat(CatalogCacheConfig.searchKey("a,b", "c"))
                .isNotEqualTo(CatalogCacheConfig.searchKey("a", "b,c"));
        assertThat(CatalogCacheConfig.searchKey(null, "x"))
                .isNotEqualTo(CatalogCacheConfig.searchKey("", "x"));
    }

    @Test
    void deveIncluirPaginacaoEOrdenacaoNaChave() {
        String key = CatalogCacheConfig.searchKey("nome", PageRequest.of(0, 10, Sort.by("nome")));
        assertThat(key)
                .isEqualTo(CatalogCacheConfig.searchKey("nome", PageRequest.of(0, 10, Sort.by("nome"))))
                .isNotEqualTo(CatalogCacheConfig.searchKey("nome", PageRequest.of(1, 10, Sort.by("nome"))))
                .isNotEqualTo(CatalogCacheConfig.searchKey("nome", PageRequest.of(0, 20, Sort.by("nome"))))
                .isNotEqualTo(CatalogCacheConfig.searchKey("nome", PageRequest.of(0, 10, Sort.by("nome").descending())));
    }
}
