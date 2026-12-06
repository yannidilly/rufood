package com.rufood.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.rufood.model.Avaliacao;

class AvaliacaoRepositorioTest {

    @TempDir
    Path pastaTemp;

    @Test
    void deveLerAvaliacaoGravadaAntesDaGorjetaComoGorjetaZero() throws Exception {
        Path arquivo = pastaTemp.resolve("avaliacoes.csv");
        Files.writeString(arquivo, "3;1;2;5;Ótimo;2026-12-01T10:00\n");

        List<Avaliacao> lidas = new AvaliacaoRepositorio(arquivo).carregar();

        assertEquals(1, lidas.size());
        assertEquals(0.0, lidas.get(0).getGorjeta());
        assertEquals(5, lidas.get(0).getNota());
    }

    @Test
    void deveGravarERelerGorjeta() throws Exception {
        Path arquivo = pastaTemp.resolve("avaliacoes.csv");
        AvaliacaoRepositorio repositorio = new AvaliacaoRepositorio(arquivo);
        Avaliacao comGorjeta = new Avaliacao(4, "Bom", LocalDateTime.of(2026, 12, 1, 10, 0), 3, 1, 2, 7.25);

        repositorio.salvarTodos(List.of(comGorjeta));
        List<Avaliacao> lidas = repositorio.carregar();

        assertEquals(1, lidas.size());
        assertEquals(7.25, lidas.get(0).getGorjeta());
    }
}
