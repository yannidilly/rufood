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
import java.util.List;

import com.rufood.exception.PersistenciaException;

public abstract class RepositorioArquivoPorId<T> extends RepositorioArquivo<T> implements Repositorio<T> {

    protected RepositorioArquivoPorId(Path arquivo) {
        super(arquivo);
    }

    // Identificador da entidade, usado para saber se ela já existe no arquivo
    protected abstract int idDe(T item);

    // Regras de integridade antes de gravar (ex.: e-mail único). Lance PersistenciaException para impedir.
    // "outros" são as demais entidades já gravadas, sem a que está sendo substituída
    protected void validarAntesDeSalvar(T objeto, List<T> outros) throws PersistenciaException {
        // por padrão não há regra extra
    }

    // Insere se o id é novo e substitui (mantendo a posição) se já existe
    @Override
    public void salvar(T objeto) throws PersistenciaException {
        if (objeto == null) {
            throw new PersistenciaException("Não é possível salvar um registro nulo.");
        }
        List<T> todos = new ArrayList<>(carregar());
        int posicao = posicaoDe(todos, idDe(objeto));

        List<T> outros = new ArrayList<>(todos);
        if (posicao >= 0) {
            outros.remove(posicao);
        }
        validarAntesDeSalvar(objeto, outros);

        if (posicao >= 0) {
            todos.set(posicao, objeto);
        } else {
            todos.add(objeto);
        }
        salvarTodos(todos);
    }

    // Devolve null se o id não existir
    @Override
    public T buscar(int id) throws PersistenciaException {
        List<T> todos = carregar();
        int posicao = posicaoDe(todos, id);
        return posicao >= 0 ? todos.get(posicao) : null;
    }

    @Override
    public List<T> listar() throws PersistenciaException {
        return carregar();
    }

    // Não faz nada se o id não existir
    @Override
    public void remover(int id) throws PersistenciaException {
        List<T> todos = new ArrayList<>(carregar());
        int posicao = posicaoDe(todos, id);
        if (posicao >= 0) {
            todos.remove(posicao);
            salvarTodos(todos);
        }
    }

    private int posicaoDe(List<T> itens, int id) {
        for (int i = 0; i < itens.size(); i++) {
            if (idDe(itens.get(i)) == id) {
                return i;
            }
        }
        return -1;
    }
}
