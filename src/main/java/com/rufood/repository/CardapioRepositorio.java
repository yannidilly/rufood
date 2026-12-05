
package com.rufood.repository;

import com.rufood.exception.PersistenciaException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.EntradaCardapio;
import com.rufood.model.Produto;
import com.rufood.util.LinhaArquivo;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


public class CardapioRepositorio extends RepositorioArquivoPorId<EntradaCardapio> {

    private static final int CAMPOS = 8;

    public CardapioRepositorio() {
        this(Path.of("data", "cardapio.csv"));
    }

    public CardapioRepositorio(Path arquivo) {
        super(arquivo);
    }

    @Override
    protected int idDe(EntradaCardapio entrada) {
        return entrada.getId();
    }

    @Override
    public List<EntradaCardapio> carregar() throws PersistenciaException {
        List<EntradaCardapio> entradas = super.carregar();
        Set<Integer> ids = new HashSet<>();
        for (EntradaCardapio entrada : entradas) {
            if (!ids.add(entrada.getId())) {
                throw new PersistenciaException(
                        "Arquivo " + getArquivo() + ": id de produto repetido (" + entrada.getId() + ").");
            }
        }
        return entradas;
    }

    // Cardápio de um restaurante, na ordem do arquivo; use com {@code CardapioService.organizar}. 
    public List<EntradaCardapio> carregarDoRestaurante(int restauranteId) throws PersistenciaException {
        List<EntradaCardapio> doRestaurante = new ArrayList<>();
        for (EntradaCardapio entrada : carregar()) {
            if (entrada.getRestauranteId() == restauranteId) {
                doRestaurante.add(entrada);
            }
        }
        return doRestaurante;
    }

    @Override
    protected String serializar(EntradaCardapio e) {
        Produto p = e.getProduto();
        return LinhaArquivo.montar(p.getId(), e.getRestauranteId(), p.getNome(), p.getDescricao(),
                p.getPreco(), p.isDisponivel(), p.isPratoDoDia(), e.getSecao());
    }

    @Override
    protected EntradaCardapio desserializar(String[] campos) throws PersistenciaException {
        if (campos.length != CAMPOS) {
            throw new PersistenciaException(
                    "esperados " + CAMPOS + " campos, encontrados " + campos.length);
        }
        int id = Integer.parseInt(campos[0]);
        int restauranteId = Integer.parseInt(campos[1]);
        try {
            Produto produto = new Produto(id, campos[2], campos[3], Double.parseDouble(campos[4]),
                    lerBoolean(campos[5]), lerBoolean(campos[6]));
            return new EntradaCardapio(restauranteId, campos[7], produto);
        } catch (ValidacaoException e) {
            throw new PersistenciaException("produto inválido: " + e.getMessage(), e);
        }
    }

    //Rígido de propósito: Boolean.parseBoolean aceitaria qualquer texto como "false". 
    private boolean lerBoolean(String texto) throws PersistenciaException {
        if (texto.equals("true")) {
            return true;
        }
        if (texto.equals("false")) {
            return false;
        }
        throw new PersistenciaException("valor lógico inválido: \"" + texto + "\" (use true ou false)");
    }
}