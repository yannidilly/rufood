/*
 * Autores
 * Bernardo Guimarães Paio Martins (202535042)
 * Davi Henrique Da Costa Santos (202565136AC)
 * Marcos César Castilhos Zamboni (202565192AB)
 * Diego Gilberto Marques (202565516B)
 * Mariana Silva Piffano (202565610C)
 * Yanni Abritta Brito Dilly (202565107AC)
 * Davi Reis Ciribelli (202465105A)
 */
package com.rufood.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.rufood.exception.PersistenciaException;
import com.rufood.util.LinhaArquivo;

class ArmazenamentoArquivoTest {

    @TempDir
    Path pastaTemp;

    @Test
    void deveRetornarListaVaziaQuandoArquivoNaoExistir() throws PersistenciaException {
        List<String> linhas = ArmazenamentoArquivo.lerLinhas(pastaTemp.resolve("inexistente.csv"));
        assertTrue(linhas.isEmpty());
    }

    @Test
    void deveEscreverELerLinhasEmUtf8() throws PersistenciaException {
        Path arquivo = pastaTemp.resolve("subpasta").resolve("dados.csv");
        String linha = LinhaArquivo.montar("Pizzaria;Centro", "Açaí\nGelado", 42);

        ArmazenamentoArquivo.escreverLinhas(arquivo, List.of(linha));
        List<String> lidas = ArmazenamentoArquivo.lerLinhas(arquivo);

        assertEquals(1, lidas.size());
        String[] campos = LinhaArquivo.dividir(lidas.get(0));
        assertEquals("Pizzaria;Centro", campos[0]);
        assertEquals("Açaí\nGelado", campos[1]);
        assertEquals("42", campos[2]);
    }

    @Test
    void deveLancarPersistenciaExceptionQuandoArquivoNaoEstiverEmUtf8() throws IOException {
        Path arquivo = pastaTemp.resolve("invalido.csv");
        Files.write(arquivo, new byte[] {(byte) 0xFF, (byte) 0xFE, (byte) 0xFD});

        PersistenciaException erro = assertThrows(PersistenciaException.class,
                () -> ArmazenamentoArquivo.lerLinhas(arquivo));
        assertTrue(erro.getMessage().contains("UTF-8"));
    }

    @Test
    void deveReportarNumeroDaLinhaAoDesserializarLinhaCorrompida() throws IOException {
        Path arquivo = pastaTemp.resolve("itens.csv");
        Files.write(arquivo, List.of("10", "nao-eh-numero"), StandardCharsets.UTF_8);

        RepositorioArquivo<Integer> repo = new RepositorioArquivo<>(arquivo) {
            @Override
            protected String serializar(Integer item) {
                return String.valueOf(item);
            }

            @Override
            protected Integer desserializar(String[] campos) {
                return Integer.parseInt(campos[0]);
            }
        };

        PersistenciaException erro = assertThrows(PersistenciaException.class, repo::carregar);
        assertTrue(erro.getMessage().contains("linha 2"));
    }

    @Test
    void deveResolverCaminhoPadraoParaModuloOuWorkspacePai() throws IOException {
        Path raizModulo = pastaTemp.resolve("modulo");
        Files.createDirectories(raizModulo);
        Files.writeString(raizModulo.resolve("pom.xml"), "<project/>");
        assertEquals(
                raizModulo.resolve("data").resolve("usuarios.csv"),
                ArmazenamentoArquivo.caminhoPadrao(raizModulo, "usuarios.csv"));

        Path workspacePai = pastaTemp.resolve("workspace");
        Files.createDirectories(workspacePai.resolve("rufood"));
        Files.createDirectories(workspacePai.resolve("data"));
        Files.writeString(workspacePai.resolve("rufood").resolve("pom.xml"), "<project/>");
        assertEquals(
                workspacePai.resolve("rufood").resolve("data").resolve("usuarios.csv"),
                ArmazenamentoArquivo.caminhoPadrao(workspacePai, "usuarios.csv"));
    }
}
