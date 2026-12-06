package com.rufood.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.rufood.exception.SaldoInsuficienteException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Cliente;
import com.rufood.model.Endereco;
import com.rufood.model.Motoboy;
import com.rufood.model.Pedido;
import com.rufood.model.Produto;
import com.rufood.model.Restaurante;
import com.rufood.model.ResumoPedido;
import com.rufood.model.StatusPedido;

class ConfirmarPedidoServiceTest {
    private static final double TOLERANCIA = 0.0001;
    private static final LocalDate HOJE = LocalDate.of(2026, 12, 5);

    private Restaurante restaurante;
    private Cliente cliente;
    private Cliente outroCliente;
    private Motoboy motoboy;

    private final Clock relogio = Clock.fixed(HOJE.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
    private final MontarPedidoService montar = new MontarPedidoService(List::of, relogio);
    private final ConfirmarPedidoService service = new ConfirmarPedidoService(relogio);
    private Pedido pedido;

    @BeforeEach
    void setUp() throws Exception {
        restaurante = new Restaurante("Restaurante", "restaurante@email.com", "senha",
            new Endereco(0, 0), "11222333000181", "Caseira", 8, 22, true, 10);
        cliente = new Cliente("Ana", "ana@email.com", "senha", new Endereco(2, 1),
            "52998224725", 100.0);
        outroCliente = new Cliente("Bia", "bia@email.com", "senha", new Endereco(2, 1),
            "11144477735", 100.0);
        motoboy = new Motoboy("Motoboy", "motoboy@email.com", "senha", new Endereco(1, 1),
            "71428793860", 5.0, 10, true);
        restaurante.adicionarSecao("Pratos");
        Produto prato = new Produto("Prato feito", "Arroz, feijão e bife", 20.0, true, false);
        restaurante.adicionarProduto("Pratos", prato);
        pedido = montar.iniciarPedido(cliente, restaurante, null);
        montar.adicionarItem(cliente, pedido, prato, 2);
    }

    @Test
    void deveConfirmarEDevolverOResumoDoQueFoiCobrado() throws Exception {
        ResumoPedido resumo = service.confirmar(cliente, pedido);

        // 2 x 20,00 + frete de 3 km (9,50)
        assertEquals(49.5, resumo.getTotal(), TOLERANCIA);
        assertEquals(100.0 - 49.5, cliente.getSaldo(), TOLERANCIA);
        assertEquals(StatusPedido.AGUARDANDO_ACEITE, pedido.getStatus());
    }

    @Test
    void deveGravarOPedidoConfirmadoNoRepositorio() throws Exception {
        RepositorioPedidosEmMemoria repositorio = new RepositorioPedidosEmMemoria();
        ConfirmarPedidoService comRepositorio = new ConfirmarPedidoService(relogio, repositorio);

        comRepositorio.confirmar(cliente, pedido);

        assertEquals(1, repositorio.pedidos.size());
        assertSame(pedido, repositorio.pedidos.get(0));
        assertEquals(StatusPedido.AGUARDANDO_ACEITE, repositorio.pedidos.get(0).getStatus());
    }

    @Test
    void deveGravarOSaldoDebitadoDoCliente() throws Exception {
        RepositorioUsuariosEmMemoria usuarios = new RepositorioUsuariosEmMemoria();
        ConfirmarPedidoService comUsuarios = new ConfirmarPedidoService(relogio, null, usuarios);

        comUsuarios.confirmar(cliente, pedido);

        assertEquals(1, usuarios.salvos.size());
        assertSame(cliente, usuarios.salvos.get(0));
        // 2 x 20,00 + frete de 3 km (9,50) já debitados no momento da gravação
        assertEquals(100.0 - 49.5, usuarios.saldosGravados.get(0), TOLERANCIA);
    }

    @Test
    void pedidoRecusadoPorSaldoInsuficienteNaoDeveSerGravado() throws Exception {
        RepositorioPedidosEmMemoria repositorio = new RepositorioPedidosEmMemoria();
        ConfirmarPedidoService comRepositorio = new ConfirmarPedidoService(relogio, repositorio);
        Cliente semSaldo = new Cliente("Caio", "caio2@email.com", "senha", new Endereco(2, 1),
                "98765432100", 5.0);
        Pedido pedidoSemSaldo = montar.iniciarPedido(semSaldo, restaurante, null);
        montar.adicionarItem(semSaldo, pedidoSemSaldo, restaurante.getCardapio().get(0).getProdutos().get(0), 1);

        assertThrows(SaldoInsuficienteException.class, () -> comRepositorio.confirmar(semSaldo, pedidoSemSaldo));

        assertEquals(0, repositorio.gravacoes);
    }

    @Test
    void saldoInsuficienteDeveImpedirOPedido() throws Exception {
        Cliente semSaldo = new Cliente("Caio", "caio@email.com", "senha", new Endereco(2, 1),
                "98765432100", 5.0);
        Pedido pedidoSemSaldo = montar.iniciarPedido(semSaldo, restaurante, null);
        montar.adicionarItem(semSaldo, pedidoSemSaldo, restaurante.getCardapio().get(0).getProdutos().get(0), 1);

        assertThrows(SaldoInsuficienteException.class, () -> service.confirmar(semSaldo, pedidoSemSaldo));
        assertEquals(5.0, semSaldo.getSaldo(), TOLERANCIA);
        assertEquals(StatusPedido.PREENCHENDO_PEDIDO, pedidoSemSaldo.getStatus());
    }

    @Test
    void apenasClientePodeConfirmar() {
        ValidacaoException erro = assertThrows(ValidacaoException.class, () -> service.confirmar(motoboy, pedido));
        assertEquals("Apenas usuários com perfil Cliente podem confirmar pedidos.", erro.getMessage());
        assertThrows(ValidacaoException.class, () -> service.confirmar(restaurante, pedido));
        assertThrows(ValidacaoException.class, () -> service.confirmar(null, pedido));
    }

    @Test
    void outroClienteNaoDeveConfirmarOPedido() {
        ValidacaoException erro = assertThrows(ValidacaoException.class,
                () -> service.confirmar(outroCliente, pedido));
        assertEquals("Esse pedido pertence a outro cliente.", erro.getMessage());
        assertEquals(100.0, outroCliente.getSaldo(), TOLERANCIA);
        assertEquals(100.0, cliente.getSaldo(), TOLERANCIA);
    }

    @Test
    void naoDeveConfirmarSemPedido() {
        assertThrows(ValidacaoException.class, () -> service.confirmar(cliente, null));
    }
}
