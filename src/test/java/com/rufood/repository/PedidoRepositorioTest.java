package com.rufood.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.rufood.model.Cliente;
import com.rufood.model.EntradaCardapio;
import com.rufood.model.Endereco;
import com.rufood.model.Item;
import com.rufood.model.Pedido;
import com.rufood.model.Produto;
import com.rufood.model.Restaurante;
import com.rufood.model.StatusPedido;
import com.rufood.service.CupomService;

class PedidoRepositorioTest {

    @TempDir
    Path pastaTemp;

    private Cliente cliente;
    private Restaurante restaurante;
    private List<EntradaCardapio> cardapio;
    private Pedido pedido;

    @BeforeEach
    void setUp() throws Exception {
        cliente = new Cliente(70, "Ana", "ana@rufood.com", "123", new Endereco(0, 0), "52998224725", 100.0);
        restaurante = new Restaurante(71, "Cantina", "cantina@rufood.com", "123", new Endereco(3, 4),
                "11222333000181", "Caseira", 0, 24, true, 5);
        restaurante.adicionarSecao("Pratos");
        Produto produto = new Produto("PF", "Arroz e feijão", 25.0, true, false);
        restaurante.adicionarProduto("Pratos", produto);
        cardapio = List.of(new EntradaCardapio(restaurante.getId(), "Pratos", produto));

        pedido = new Pedido(cliente, new Endereco(0, 0), restaurante);
        pedido.addItem(new Item(produto, 2));
        pedido.confirmar(cliente, LocalDate.now());
    }

    private PedidoRepositorio novoRepositorio() {
        return new PedidoRepositorio(pastaTemp.resolve("pedidos.csv"),
                new PedidoItemRepositorio(pastaTemp.resolve("pedido_itens.csv")),
                List.of(cliente, restaurante), cardapio, new CupomService());
    }

    @Test
    void deveManterAsMesmasInstanciasEntreGravacaoEListagem() throws Exception {
        PedidoRepositorio repositorio = novoRepositorio();

        repositorio.salvar(pedido);

        assertSame(pedido, repositorio.listar().get(0));
        assertSame(pedido, repositorio.buscar(pedido.getId()));
    }

    @Test
    void alteracaoSalvaDeveAparecerParaQuemListaDepois() throws Exception {
        PedidoRepositorio repositorio = novoRepositorio();
        repositorio.salvar(pedido);

        pedido.avancarPedido(restaurante);
        repositorio.salvar(pedido);

        assertEquals(StatusPedido.EM_PREPARO, repositorio.listar().get(0).getStatus());
        assertEquals(1, repositorio.listar().size());
    }

    @Test
    void pedidoLidoDoArquivoDeveVoltarACountarParaORestaurante() throws Exception {
        pedido.avancarPedido(restaurante); // EM_PREPARO
        novoRepositorio().salvar(pedido);

        // "reinício": usuários novos, sem nenhum pedido em memória
        Cliente clienteNovo = new Cliente(70, "Ana", "ana@rufood.com", "123", new Endereco(0, 0), "52998224725", 100.0);
        Restaurante restauranteNovo = new Restaurante(71, "Cantina", "cantina@rufood.com", "123",
                new Endereco(3, 4), "11222333000181", "Caseira", 0, 24, true, 5);
        PedidoRepositorio reiniciado = new PedidoRepositorio(pastaTemp.resolve("pedidos.csv"),
                new PedidoItemRepositorio(pastaTemp.resolve("pedido_itens.csv")),
                List.of(clienteNovo, restauranteNovo), cardapio, new CupomService());

        reiniciado.listar();

        assertEquals(1, restauranteNovo.getPedidos().size());
        assertEquals(1, restauranteNovo.getPedidosEmPreparo());
    }

    @Test
    void novoRepositorioDeveLerOQueFoiGravadoEmDisco() throws Exception {
        novoRepositorio().salvar(pedido);

        List<Pedido> lidos = novoRepositorio().listar();

        assertEquals(1, lidos.size());
        assertNotSame(pedido, lidos.get(0));
        assertEquals(pedido.getId(), lidos.get(0).getId());
        assertEquals(StatusPedido.AGUARDANDO_ACEITE, lidos.get(0).getStatus());
    }
}
