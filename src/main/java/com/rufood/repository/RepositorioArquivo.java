package com.rufood.repository;

import com.rufood.exception.PersistenciaException;
import com.rufood.util.LinhaArquivo;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

public abstract class RepositorioArquivo<T> {

    private final Path arquivo;

    protected RepositorioArquivo(Path arquivo) {
        this.arquivo = Objects.requireNonNull(arquivo, "arquivo");
    }

    protected abstract String serializar(T item);

    protected abstract T desserializar(String[] campos) throws PersistenciaException;

    // lê o arquivo inteiro. Arquivo inexistente devolve lista vazia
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