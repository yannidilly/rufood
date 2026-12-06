package com.rufood.repository;

import com.rufood.exception.PersistenciaException;
import com.rufood.model.EntradaCardapio;
import com.rufood.model.Item;
import com.rufood.model.Pedido;
import com.rufood.model.Produto;
import com.rufood.util.LinhaArquivo;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;


public class PedidoItemRepositorio extends RepositorioArquivo<PedidoItemRepositorio.ItemDoPedido> {

    public static final class ItemDoPedido {
        private final int pedidoId;
        private final Item item;

        public ItemDoPedido(int pedidoId, Item item) {
            this.pedidoId = pedidoId;
            this.item = item;
        }

        public int getPedidoId() {
            return pedidoId;
        }

        public Item getItem() {
            return item;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof ItemDoPedido that)) {
                return false;
            }
            return pedidoId == that.pedidoId && Objects.equals(item, that.item);
        }

        @Override
        public int hashCode() {
            return Objects.hash(pedidoId, item);
        }
    }

    private static final int CAMPOS = 3;

    private Map<Integer, Produto> produtos = Map.of();

    public PedidoItemRepositorio() {
        this(Path.of("data", "pedido_itens.csv"));
    }

    public PedidoItemRepositorio(Path arquivo) {
        super(arquivo);
    }

    //lê os itens e os agrupa pelo id do pedido, ligando cada um ao seu produto
    public Map<Integer, List<Item>> carregarPorPedido(Collection<? extends EntradaCardapio> cardapio)
            throws PersistenciaException {
        produtos = new HashMap<>();
        for (EntradaCardapio entrada : cardapio) {
            produtos.put(entrada.getId(), entrada.getProduto());
        }
        Map<Integer, List<Item>> porPedido = new HashMap<>();
        for (ItemDoPedido lido : carregar()) {
            porPedido.computeIfAbsent(lido.getPedidoId(), id -> new ArrayList<>()).add(lido.getItem());
        }
        return porPedido;
    }

    //Grava os itens de todos os pedidos informados
    public void salvarItensDe(Collection<? extends Pedido> pedidos) throws PersistenciaException {
        List<ItemDoPedido> todos = new ArrayList<>();
        for (Pedido pedido : pedidos) {
            for (Item item : pedido.getItens()) {
                todos.add(new ItemDoPedido(pedido.getId(), item));
            }
        }
        salvarTodos(todos);
    }

    @Override
    protected String serializar(ItemDoPedido linha) {
        return LinhaArquivo.montar(linha.getPedidoId(), linha.getItem().getProduto().getId(),
                linha.getItem().getQuantidade());
    }

    @Override
    protected ItemDoPedido desserializar(String[] campos) throws PersistenciaException {
        if (campos.length != CAMPOS) {
            throw new PersistenciaException(
                    "esperados " + CAMPOS + " campos, encontrados " + campos.length);
        }
        int pedidoId = Integer.parseInt(campos[0]);
        int produtoId = Integer.parseInt(campos[1]);
        int quantidade = Integer.parseInt(campos[2]);

        Produto produto = produtos.get(produtoId);
        if (produto == null) {
            throw new PersistenciaException("produto " + produtoId + " não encontrado no cardápio");
        }
        if (quantidade <= 0) {
            throw new PersistenciaException("quantidade inválida: " + quantidade + " (deve ser positiva)");
        }
        return new ItemDoPedido(pedidoId, new Item(produto, quantidade));
    }
}