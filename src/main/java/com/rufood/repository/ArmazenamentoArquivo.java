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

import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

import com.rufood.exception.PersistenciaException;

public final class ArmazenamentoArquivo {

    private ArmazenamentoArquivo() {
    }

    /**
     * Resolve um arquivo padrão na pasta {@code data}, funcionando tanto quando a JVM inicia em
     * {@code rufood/} quanto quando inicia na pasta pai do workspace.
     */
    public static Path caminhoPadrao(String nomeArquivo) {
        return caminhoPadrao(Path.of(""), nomeArquivo);
    }

    static Path caminhoPadrao(Path diretorioBase, String nomeArquivo) {
        if (Files.isRegularFile(diretorioBase.resolve("pom.xml"))
                || Files.notExists(diretorioBase.resolve("rufood").resolve("pom.xml"))) {
            return diretorioBase.resolve("data").resolve(nomeArquivo);
        }
        return diretorioBase.resolve("rufood").resolve("data").resolve(nomeArquivo);
    }

    // Lê todas as linhas, inclusive as vazias
    public static List<String> lerLinhas(Path arquivo) throws PersistenciaException {
        if (Files.notExists(arquivo)) {
            return new ArrayList<>();
        }
        try {
            return Files.readAllLines(arquivo, StandardCharsets.UTF_8);
        } catch (MalformedInputException e) {
            throw new PersistenciaException(
                    "O arquivo " + arquivo + " não está em UTF-8 válido.", e);
        } catch (IOException e) {
            throw new PersistenciaException(
                    "Não foi possível ler o arquivo " + arquivo + ": " + e.getMessage(), e);
        }
    }

    // Substitui o conteúdo do arquivo pelas linhas informadas, criando a pasta se preciso
    public static void escreverLinhas(Path arquivo, List<String> linhas)
            throws PersistenciaException {
        Path temporario = null;
        try {
            Path pasta = arquivo.toAbsolutePath().getParent();
            Files.createDirectories(pasta);
            temporario = Files.createTempFile(pasta, arquivo.getFileName() + ".", ".tmp");
            Files.write(temporario, linhas, StandardCharsets.UTF_8);
            substituir(temporario, arquivo);
        } catch (IOException e) {
            apagarSemFalhar(temporario);
            throw new PersistenciaException(
                    "Não foi possível gravar o arquivo " + arquivo + ": " + e.getMessage(), e);
        }
    }

    private static void substituir(Path temporario, Path destino) throws IOException {
        try {
            Files.move(temporario, destino,
                    StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temporario, destino, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static void apagarSemFalhar(Path arquivo) {
        if (arquivo == null) {
            return;
        }
        try {
            Files.deleteIfExists(arquivo);
        } catch (IOException ignorado) {
            // limpeza de melhor esforço: o erro que importa já está sendo lançado
        }
    }
}
