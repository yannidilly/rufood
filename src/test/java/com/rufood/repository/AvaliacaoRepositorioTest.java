package com.rufood.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.rufood.model.Avaliacao;
import com.rufood.model.Endereco;
import com.rufood.model.Motoboy;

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
    void vincularDeveDevolverAsAvaliacoesAoMotoboyAvaliado() throws Exception {
        Path arquivo = pastaTemp.resolve("avaliacoes.csv");
        AvaliacaoRepositorio repositorio = new AvaliacaoRepositorio(arquivo);
        repositorio.salvarTodos(List.of(
                new Avaliacao(5, "Ótimo", LocalDateTime.of(2026, 12, 1, 10, 0), 3, 1, 8, 2.0),
                new Avaliacao(4, "Bom", LocalDateTime.of(2026, 12, 1, 11, 0), 4, 1, 9, 0)));
        Motoboy motoboy = new Motoboy(8, "Beto", "beto@rufood.com", "123", new Endereco(1, 1), "11144477735",
                5.0, 10, true);
        Motoboy outro = new Motoboy(9, "Caio", "caio@rufood.com", "123", new Endereco(1, 1), "39053344705",
                5.0, 10, true);

        AvaliacaoRepositorio.vincular(new AvaliacaoRepositorio(arquivo).carregar(), List.of(motoboy, outro));

        assertEquals(1, motoboy.getAvaliacoes().size());
        assertEquals(2.0, motoboy.getAvaliacoes().get(0).getGorjeta());
        assertEquals(1, outro.getAvaliacoes().size());
        assertEquals(4, outro.getAvaliacoes().get(0).getNota());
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
