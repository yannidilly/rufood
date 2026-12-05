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
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.rufood.exception.PersistenciaException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.EntradaCardapio;
import com.rufood.model.Produto;
import com.rufood.model.Restaurante;
import com.rufood.model.Secao;
import com.rufood.util.LinhaArquivo;
import com.rufood.util.Validador;

public class CardapioRepositorio extends RepositorioArquivoPorId<EntradaCardapio> {

    private static final int CAMPOS = 8;

    public CardapioRepositorio() {
        this(ArmazenamentoArquivo.caminhoPadrao("cardapio.csv"));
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

    // Cardápio de um restaurante, na ordem do arquivo.
    public List<EntradaCardapio> carregarDoRestaurante(int restauranteId) throws PersistenciaException {
        List<EntradaCardapio> doRestaurante = new ArrayList<>();
        for (EntradaCardapio entrada : carregar()) {
            if (entrada.getRestauranteId() == restauranteId) {
                doRestaurante.add(entrada);
            }
        }
        return doRestaurante;
    }

    /**
     * Reconstrói as seções ({@link Secao}) de um restaurante com seus respectivos produtos,
     * preservando a ordem de aparição no arquivo.
     */
    public List<Secao> carregarSecoesDoRestaurante(int restauranteId) throws PersistenciaException {
        Map<String, Secao> secoesPorChave = new LinkedHashMap<>();
        for (EntradaCardapio entrada : carregarDoRestaurante(restauranteId)) {
            String chave = entrada.getSecao().getNome().toLowerCase();
            Secao secao = secoesPorChave.get(chave);
            if (secao == null) {
                secao = entrada.getSecao();
                secoesPorChave.put(chave, secao);
            }
            try {
                EntradaCardapio vinculada = new EntradaCardapio(restauranteId, secao, entrada.getProduto());
                vinculada.registrarProdutoNaSecao();
            } catch (ValidacaoException e) {
                throw new PersistenciaException("Não foi possível reconstruir seção do cardápio: " + e.getMessage(), e);
            }
        }
        return new ArrayList<>(secoesPorChave.values());
    }

    /**
     * Persiste todas as seções e produtos atuais de um {@link Restaurante}, substituindo
     * suas entradas anteriores no arquivo sem afetar os demais restaurantes.
     */
    public void salvarCardapioDoRestaurante(Restaurante restaurante) throws PersistenciaException {
        if (restaurante == null) {
            throw new PersistenciaException("Restaurante inválido para persistência de cardápio.");
        }
        List<EntradaCardapio> restantes = new ArrayList<>();
        for (EntradaCardapio entrada : carregar()) {
            if (entrada.getRestauranteId() != restaurante.getId()) {
                restantes.add(entrada);
            }
        }
        try {
            for (Secao secao : restaurante.getCardapio()) {
                for (Produto produto : secao.getProdutos()) {
                    restantes.add(new EntradaCardapio(restaurante.getId(), secao, produto));
                }
            }
        } catch (ValidacaoException e) {
            throw new PersistenciaException("Cardápio inválido ao salvar: " + e.getMessage(), e);
        }
        salvarTodos(restantes);
    }

    @Override
    protected String serializar(EntradaCardapio e) {
        Produto p = e.getProduto();
        return LinhaArquivo.montar(p.getId(), e.getRestauranteId(), p.getNome(), p.getDescricao(),
                p.getPreco(), p.isDisponivel(), p.isPratoDoDia(), e.getSecao().getNome());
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
            Validador.validarPositivo(id, "ID do produto");
            Validador.validarPositivo(restauranteId, "ID do restaurante");
            Secao secao = new Secao(campos[7]);
            Produto produto = new Produto(id, campos[2], campos[3], Double.parseDouble(campos[4]),
                    lerBoolean(campos[5]), lerBoolean(campos[6]));
            return new EntradaCardapio(restauranteId, secao, produto);
        } catch (ValidacaoException e) {
            throw new PersistenciaException("entrada de cardápio inválida: " + e.getMessage(), e);
        }
    }

    // Rígido de propósito: Boolean.parseBoolean aceitaria qualquer texto como "false".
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
