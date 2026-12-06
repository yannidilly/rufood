package com.rufood.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.rufood.exception.ValidacaoException;
import com.rufood.model.Cliente;
import com.rufood.model.Endereco;
import com.rufood.model.Item;
import com.rufood.model.Motoboy;
import com.rufood.model.Pedido;
import com.rufood.model.Produto;
import com.rufood.model.Restaurante;
import com.rufood.model.StatusPedido;

class PedidosRestauranteServiceTest {
    @Test
    void priorizaPedidosQueAguardamAcaoEIgnoraRascunhosEOutrosRestaurantes() throws Exception {
        Endereco endereco = new Endereco(2, 3);
        Restaurante restaurante = restaurante(21, endereco);
        Restaurante mesmoRestaurante = restaurante(21, endereco);
        Restaurante outro = restaurante(22, endereco);
        Cliente cliente = new Cliente("Cliente", "c@example.com", "", endereco, "52998224725", 200);
        Motoboy motoboy = new Motoboy("Motoboy", "m@example.com", "", endereco, "11144477735", 5, 10, true);

        Pedido entregue = novoPedido(restaurante, endereco, cliente);
        entregue.confirmar(cliente, LocalDate.now());
        entregue.avancarPedido(restaurante);
        entregue.avancarPedido(restaurante);
        entregue.retirarPedido(motoboy);
        entregue.avancarPedido(cliente);

        Pedido emRetirada = novoPedido(restaurante, endereco, cliente);
        emRetirada.confirmar(cliente, LocalDate.now());
        emRetirada.avancarPedido(restaurante);
        emRetirada.avancarPedido(restaurante);

        Pedido aguardando = novoPedido(restaurante, endereco, cliente);
        aguardando.confirmar(cliente, LocalDate.now());
        Pedido emPreparo = novoPedido(restaurante, endereco, cliente);
        emPreparo.confirmar(cliente, LocalDate.now());
        emPreparo.avancarPedido(restaurante);

        Pedido alheio = novoPedido(outro, endereco, cliente);
        alheio.confirmar(cliente, LocalDate.now());
        Pedido rascunho = novoPedido(restaurante, endereco, cliente);

        List<Pedido> pedidos = List.of(entregue, alheio, emRetirada, rascunho, aguardando, emPreparo);
        List<Pedido> listados = new PedidosRestauranteService().listar(mesmoRestaurante, pedidos);

        assertEquals(List.of(aguardando, emPreparo, entregue, emRetirada), listados);
        assertEquals(StatusPedido.ENTREGUE, listados.get(2).getStatus());
    }

    @Test
    void aceitarEhRecusarPassamPelasRegrasDoPedido() throws Exception {
        Endereco endereco = new Endereco(2, 3);
        Restaurante restaurante = restaurante(23, endereco);
        Cliente cliente = new Cliente("Cliente", "c@example.com", "", endereco, "52998224725", 200);
        PedidosRestauranteService servico = new PedidosRestauranteService();

        Pedido aceito = novoPedido(restaurante, endereco, cliente);
        aceito.confirmar(cliente, LocalDate.now());
        Pedido recusado = novoPedido(restaurante, endereco, cliente);
        recusado.confirmar(cliente, LocalDate.now());
        double saldoAposConfirmar = cliente.getSaldo();

        servico.aceitar(restaurante, aceito);
        servico.recusar(restaurante, recusado);

        assertEquals(StatusPedido.EM_PREPARO, aceito.getStatus());
        assertEquals(StatusPedido.CANCELADO, recusado.getStatus());
        // Só o pedido recusado devolve o valor: o aceito continua pago
        assertEquals(saldoAposConfirmar + recusado.getValorCobrado(), cliente.getSaldo(), 0.0001);
    }

    @Test
    void aceitarERecusarDevemGravarOPedidoNoRepositorio() throws Exception {
        Endereco endereco = new Endereco(2, 3);
        Restaurante restaurante = restaurante(25, endereco);
        Cliente cliente = new Cliente("Cliente", "c2@example.com", "", endereco, "52998224725", 200);
        RepositorioPedidosEmMemoria repositorio = new RepositorioPedidosEmMemoria();
        PedidosRestauranteService servico = new PedidosRestauranteService(repositorio);

        Pedido aceito = novoPedido(restaurante, endereco, cliente);
        aceito.confirmar(cliente, LocalDate.now());
        Pedido recusado = novoPedido(restaurante, endereco, cliente);
        recusado.confirmar(cliente, LocalDate.now());

        servico.aceitar(restaurante, aceito);
        servico.recusar(restaurante, recusado);

        assertEquals(List.of(aceito, recusado), repositorio.pedidos);
        assertEquals(StatusPedido.EM_PREPARO, repositorio.pedidos.get(0).getStatus());
        assertEquals(StatusPedido.CANCELADO, repositorio.pedidos.get(1).getStatus());
    }

    @Test
    void listarDeveLerOsPedidosDoRepositorioApenasDoRestaurante() throws Exception {
        Endereco endereco = new Endereco(2, 3);
        Restaurante restaurante = restaurante(28, endereco);
        Restaurante mesmoRestauranteRecarregado = restaurante(28, endereco);
        Restaurante outro = restaurante(29, endereco);
        Cliente cliente = new Cliente("Cliente", "c5@example.com", "", endereco, "52998224725", 500);
        RepositorioPedidosEmMemoria repositorio = new RepositorioPedidosEmMemoria();

        Pedido meu = novoPedido(restaurante, endereco, cliente);
        meu.confirmar(cliente, LocalDate.now());
        Pedido alheio = novoPedido(outro, endereco, cliente);
        alheio.confirmar(cliente, LocalDate.now());
        repositorio.salvar(meu);
        repositorio.salvar(alheio);

        List<Pedido> listados = new PedidosRestauranteService(repositorio).listar(mesmoRestauranteRecarregado);

        assertEquals(List.of(meu), listados);
    }

    @Test
    void recusarDeveGravarOSaldoEstornadoDoCliente() throws Exception {
        Endereco endereco = new Endereco(2, 3);
        Restaurante restaurante = restaurante(26, endereco);
        Cliente cliente = new Cliente("Cliente", "c3@example.com", "", endereco, "52998224725", 200);
        RepositorioUsuariosEmMemoria usuarios = new RepositorioUsuariosEmMemoria();
        PedidosRestauranteService servico = new PedidosRestauranteService(new RepositorioPedidosEmMemoria(), usuarios);

        Pedido recusado = novoPedido(restaurante, endereco, cliente);
        recusado.confirmar(cliente, LocalDate.now());
        double saldoAposConfirmar = cliente.getSaldo();

        servico.recusar(restaurante, recusado);

        assertEquals(1, usuarios.salvos.size());
        assertEquals(saldoAposConfirmar + recusado.getValorCobrado(), usuarios.saldosGravados.get(0), 0.0001);
    }

    @Test
    void aceitarNaoDeveGravarUsuario() throws Exception {
        Endereco endereco = new Endereco(2, 3);
        Restaurante restaurante = restaurante(27, endereco);
        Cliente cliente = new Cliente("Cliente", "c4@example.com", "", endereco, "52998224725", 200);
        RepositorioUsuariosEmMemoria usuarios = new RepositorioUsuariosEmMemoria();
        PedidosRestauranteService servico = new PedidosRestauranteService(new RepositorioPedidosEmMemoria(), usuarios);

        Pedido aceito = novoPedido(restaurante, endereco, cliente);
        aceito.confirmar(cliente, LocalDate.now());
        servico.aceitar(restaurante, aceito);

        assertEquals(0, usuarios.salvos.size());
    }

    @Test
    void marcarProntoDeveAvancarPedidoEmPreparoEGravar() throws Exception {
        Endereco endereco = new Endereco(2, 3);
        Restaurante restaurante = restaurante(30, endereco);
        Cliente cliente = new Cliente("Cliente", "c6@example.com", "", endereco, "52998224725", 200);
        RepositorioPedidosEmMemoria repositorio = new RepositorioPedidosEmMemoria();
        PedidosRestauranteService servico = new PedidosRestauranteService(repositorio);

        Pedido pedido = novoPedido(restaurante, endereco, cliente);
        pedido.confirmar(cliente, LocalDate.now());
        servico.aceitar(restaurante, pedido);
        servico.marcarPronto(restaurante, pedido);

        assertEquals(StatusPedido.AGUARDANDO_RETIRADA, pedido.getStatus());
        assertEquals(List.of(pedido), repositorio.pedidos);
        // aceitar e marcar pronto gravam o mesmo pedido duas vezes
        assertEquals(2, repositorio.gravacoes);
        // sai de EM_PREPARO: libera a vaga do limite do restaurante
        assertEquals(0, restaurante.getPedidosEmPreparo());
    }

    @Test
    void marcarProntoDeveExigirPedidoEmPreparoDoMesmoRestaurante() throws Exception {
        Endereco endereco = new Endereco(2, 3);
        Restaurante restaurante = restaurante(31, endereco);
        Restaurante outro = restaurante(32, endereco);
        Cliente cliente = new Cliente("Cliente", "c7@example.com", "", endereco, "52998224725", 200);
        RepositorioPedidosEmMemoria repositorio = new RepositorioPedidosEmMemoria();
        PedidosRestauranteService servico = new PedidosRestauranteService(repositorio);

        Pedido aguardandoAceite = novoPedido(restaurante, endereco, cliente);
        aguardandoAceite.confirmar(cliente, LocalDate.now());
        Pedido emPreparo = novoPedido(restaurante, endereco, cliente);
        emPreparo.confirmar(cliente, LocalDate.now());
        emPreparo.aceitarPedido(restaurante);

        assertThrows(ValidacaoException.class, () -> servico.marcarPronto(restaurante, aguardandoAceite));
        assertThrows(ValidacaoException.class, () -> servico.marcarPronto(outro, emPreparo));
        assertThrows(ValidacaoException.class, () -> servico.marcarPronto(restaurante, null));
        assertEquals(StatusPedido.EM_PREPARO, emPreparo.getStatus());
        assertEquals(0, repositorio.gravacoes);
    }

    @Test
    void acoesSemRestauranteOuPedidoDevemSerRecusadas() throws Exception {
        PedidosRestauranteService servico = new PedidosRestauranteService();
        Restaurante restaurante = restaurante(24, new Endereco(2, 3));

        assertThrows(ValidacaoException.class, () -> servico.aceitar(null, null));
        assertThrows(ValidacaoException.class, () -> servico.recusar(restaurante, null));
    }

    private Restaurante restaurante(int id, Endereco endereco) throws ValidacaoException {
        return new Restaurante(id, "Restaurante " + id, "r" + id + "@example.com", "", endereco,
                "11222333000181", "Variada", 8, 20, true, 10);
    }

    private Pedido novoPedido(Restaurante restaurante, Endereco endereco, Cliente cliente) throws Exception {
        if (restaurante.getCardapio().isEmpty()) {
            restaurante.adicionarSecao("Combos");
            restaurante.adicionarProduto("Combos", new Produto("Combo", "Descrição", 20, true, false));
        }
        Produto produto = restaurante.getCardapio().getFirst().getProdutos().getFirst();
        Pedido pedido = new Pedido(cliente, endereco, restaurante);
        pedido.addItem(new Item(produto, 1));
        return pedido;
    }
}
