package com.rufood.repository;

import com.rufood.exception.PersistenciaException;

import java.nio.file.Path;
import java.util.List;

// ESQUELETO: apenas para compilar. A implementação real virá em outra branch.
public abstract class RepositorioArquivoPorId<T> {

    private final Path arquivo;

    protected RepositorioArquivoPorId(Path arquivo) {
        this.arquivo = arquivo;
    }

    protected Path getArquivo() {
        return arquivo;
    }

    protected abstract int idDe(T objeto);

    protected abstract String serializar(T objeto);

    protected abstract T desserializar(String[] campos) throws PersistenciaException;

    public List<T> carregar() throws PersistenciaException {
        throw new UnsupportedOperationException("RepositorioArquivoPorId.carregar ainda não implementado");
    }
}
