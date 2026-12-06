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

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

import com.rufood.exception.PersistenciaException;
import com.rufood.util.LinhaArquivo;

public abstract class RepositorioArquivo<T> {

    private final Path arquivo;

    protected RepositorioArquivo(Path arquivo) {
        this.arquivo = Objects.requireNonNull(arquivo, "arquivo");
    }

    protected abstract String serializar(T item) throws PersistenciaException;

    protected abstract T desserializar(String[] campos) throws PersistenciaException;

    // Lê o arquivo inteiro. Arquivo inexistente devolve lista vazia
    public List<T> carregar() throws PersistenciaException {
        List<String> linhas = ArmazenamentoArquivo.lerLinhas(arquivo);
        List<T> itens = new ArrayList<>();
        for (int i = 0; i < linhas.size(); i++) {
            String linha = linhas.get(i);
            if (linha.isBlank()) {
                continue;
            }
            try {
                itens.add(desserializar(LinhaArquivo.dividir(linha)));
            } catch (PersistenciaException e) {
                throw erroNaLinha(i + 1, e.getMessage(), e);
            } catch (RuntimeException e) {
                // número, data ou campo ausente em formato errado, vindos de um arquivo editado à mão
                throw erroNaLinha(i + 1, "dados inválidos (verifique datas e números)", e);
            }
        }
        return itens;
    }

    // Grava todos os itens, substituindo o conteúdo anterior do arquivo
    public void salvarTodos(Collection<? extends T> itens) throws PersistenciaException {
        List<String> linhas = new ArrayList<>();
        for (T item : itens) {
            linhas.add(serializar(item));
        }
        ArmazenamentoArquivo.escreverLinhas(arquivo, linhas);
    }

    public Path getArquivo() {
        return arquivo;
    }

    private PersistenciaException erroNaLinha(int numero, String detalhe, Throwable causa) {
        return new PersistenciaException(
                "Arquivo " + arquivo + ", linha " + numero + ": " + detalhe, causa);
    }
}
