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

import com.rufood.exception.PersistenciaException;
import com.rufood.exception.AcessoNegadoException;
import com.rufood.model.Cliente;
import com.rufood.model.Cupom;
import com.rufood.model.EntradaCardapio;
import com.rufood.model.Endereco;
import com.rufood.model.Item;
import com.rufood.model.Motoboy;
import com.rufood.model.Pedido;
import com.rufood.model.Restaurante;
import com.rufood.model.SituacaoPedido;
import com.rufood.model.StatusPedido;
import com.rufood.model.Usuario;
import com.rufood.service.CupomService;
import com.rufood.util.LinhaArquivo;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;


public class PedidoRepositorio extends RepositorioArquivoPorId<Pedido> {

    private static final int CAMPOS_LEGADO = 10;
    private static final int CAMPOS = 12;

    private final Collection<? extends Usuario> usuarios;
    private final Collection<? extends EntradaCardapio> cardapio;
    private final CupomService cupons;
    private final PedidoItemRepositorio itensRepositorio;

    private final Map<Integer, Usuario> usuariosPorId = new HashMap<>();
    private Map<Integer, List<Item>> itensPorPedido = Map.of();

    public PedidoRepositorio(Collection<? extends Usuario> usuarios,
                             Collection<? extends EntradaCardapio> cardapio, CupomService cupons) {
        this(Path.of("data", "pedidos.csv"), new PedidoItemRepositorio(), usuarios, cardapio, cupons);
    }

    public PedidoRepositorio(Path arquivo, PedidoItemRepositorio itensRepositorio,
                             Collection<? extends Usuario> usuarios,
                             Collection<? extends EntradaCardapio> cardapio, CupomService cupons) {
        super(arquivo);
        this.itensRepositorio = itensRepositorio;
        this.usuarios = usuarios;
        this.cardapio = cardapio;
        this.cupons = cupons;
    }

    @Override
    protected int idDe(Pedido pedido) {
        return pedido.getId();
    }

    @Override
    public List<Pedido> carregar() throws PersistenciaException {
        usuariosPorId.clear();
        for (Usuario usuario : usuarios) {
            usuariosPorId.put(usuario.getId(), usuario);
        }
        itensPorPedido = itensRepositorio.carregarPorPedido(cardapio);

        List<Pedido> pedidos = super.carregar();
        Set<Integer> ids = new HashSet<>();
        for (Pedido pedido : pedidos) {
            if (!ids.add(pedido.getId())) {
                throw new PersistenciaException(
                        "Arquivo " + getArquivo() + ": id de pedido repetido (" + pedido.getId() + ").");
            }
        }
        return pedidos;
    }

    //grava os pedidos e, em seguida, os itens de cada um
    @Override
    public void salvarTodos(Collection<? extends Pedido> pedidos) throws PersistenciaException {
        super.salvarTodos(pedidos);
        itensRepositorio.salvarItensDe(pedidos);
    }

    @Override
    protected String serializar(Pedido p) throws PersistenciaException {
        return LinhaArquivo.montar(p.getId(), p.getCliente().getId(), p.getRestaurante().getId(),
                p.getMotoboy() == null ? 0 : p.getMotoboy().getId(),
                p.getSituacao().getStatus().name(),
                p.getCupom() == null ? "" : p.getCupom().getCodigo(),
                p.getEndereco().getX(), p.getEndereco().getY(), codigoEntregaParaSalvar(p),
                p.getValorCobrado(), p.getGorjeta(),
                p.getDataEntrega() == null ? "" : p.getDataEntrega().toString());
    }

    private String codigoEntregaParaSalvar(Pedido pedido) throws PersistenciaException {
        try {
            return pedido.getCodigoEntrega(pedido.getCliente());
        } catch (AcessoNegadoException e) {
            throw new PersistenciaException("Não foi possível acessar o código do pedido para persistência.", e);
        }
    }

    @Override
    protected Pedido desserializar(String[] campos) throws PersistenciaException {
        if (campos.length != CAMPOS && campos.length != CAMPOS_LEGADO) {
            throw new PersistenciaException(
                    "esperados " + CAMPOS + " campos, encontrados " + campos.length);
        }
        int id = Integer.parseInt(campos[0]);
        Cliente cliente = buscarUsuario(Cliente.class, Integer.parseInt(campos[1]), "cliente");
        Restaurante restaurante = buscarUsuario(Restaurante.class, Integer.parseInt(campos[2]), "restaurante");
        int motoboyId = Integer.parseInt(campos[3]);
        Motoboy motoboy = motoboyId == 0 ? null : buscarUsuario(Motoboy.class, motoboyId, "motoboy");

        StatusPedido status;
        try {
            status = StatusPedido.valueOf(campos[4]);
        } catch (IllegalArgumentException e) {
            throw new PersistenciaException("situação de pedido desconhecida: " + campos[4], e);
        }

        Cupom cupom = campos[5].isEmpty() ? null : buscarCupom(restaurante, campos[5]);
        Endereco entrega = new Endereco(
                (int) Math.round(Double.parseDouble(campos[6])),
                (int) Math.round(Double.parseDouble(campos[7])));
        List<Item> itens = itensPorPedido.getOrDefault(id, List.of());

        double valorCobrado = Double.parseDouble(campos[9]);
        double gorjeta = campos.length == CAMPOS && !campos[10].isEmpty() ? Double.parseDouble(campos[10]) : 0.0;
        LocalDate dataEntrega = campos.length == CAMPOS && !campos[11].isEmpty() ? LocalDate.parse(campos[11]) : null;

        return new Pedido(id, entrega, motoboy, cliente, cupom, restaurante, itens,
                new SituacaoPedido(status), campos[8], valorCobrado, gorjeta, dataEntrega);
    }

    private <U extends Usuario> U buscarUsuario(Class<U> tipo, int id, String papel)
            throws PersistenciaException {
        Usuario usuario = usuariosPorId.get(id);
        if (!tipo.isInstance(usuario)) {
            throw new PersistenciaException(papel + " " + id + " não encontrado entre os usuários");
        }
        return tipo.cast(usuario);
    }

    // procura o cupom sem checar a validade um pedido antigo pode ter usado um cupom já vencido
    private Cupom buscarCupom(Restaurante restaurante, String codigo) throws PersistenciaException {
        String procurado = Cupom.normalizarCodigo(codigo);
        for (Cupom cupom : cupons.listarPorRestaurante(String.valueOf(restaurante.getId()))) {
            if (cupom.getCodigo().equals(procurado)) {
                return cupom;
            }
        }
        throw new PersistenciaException(
                "cupom " + codigo + " não encontrado para o restaurante " + restaurante.getId());
    }
}
