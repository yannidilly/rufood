package com.rufood.model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.rufood.exception.AdicaoItemNegadaException;
import com.rufood.exception.AvancoStatusNegadoException;
import com.rufood.exception.CupomInvalidoException;
import com.rufood.exception.LimitePedidosException;
import com.rufood.exception.RestauranteFechadoException;
import com.rufood.exception.SaldoInsuficienteException;
import com.rufood.exception.ValidacaoException;

// CLI-04: confirmar o pedido valida restaurante aberto, limite e saldo, envia para AGUARDANDO_ACEITE e debita.
class ConfirmarPedidoTest {
    private static final double TOLERANCIA = 0.0001;
    private static final LocalDate HOJE = LocalDate.of(2026, 12, 5);
    private static final int LIMITE = 2;

    // restaurante em (0, 0) e entrega em (2, 1): 3 km, frete = 5,00 + 1,50 * 3 = 9,50
    private static final Endereco ENTREGA = new Endereco(2, 1);
    private static final double FRETE = 9.50;
    private static final double PRATO = 20.0;

    private Restaurante restaurante;
    private Produto prato;

    @BeforeEach
    void setUp() throws ValidacaoException {
        restaurante = new Restaurante("Restaurante", "restaurante@email.com", "senha",
            new Endereco(0, 0), "11222333000181", "Caseira", 8, 22, true, LIMITE);
        restaurante.adicionarSecao("Pratos");
        prato = new Produto("Prato feito", "Arroz, feijão e bife", PRATO, true, false);
        restaurante.adicionarProduto("Pratos", prato);
    }

    private static Cliente clienteCom(double saldo) throws ValidacaoException {
        return new Cliente("Cliente", "cliente@email.com", "senha", ENTREGA, "52998224725", saldo);
    }

    private Pedido pedidoDe(Cliente cliente, int pratos) throws Exception {
        Pedido pedido = new Pedido(cliente, ENTREGA, restaurante);
        pedido.addItem(new Item(prato, pratos));
        return pedido;
    }

    // coloca LIMITE pedidos de outros clientes em preparo
    private void lotar() throws Exception {
        for (int i = 0; i < LIMITE; i++) {
            Cliente outro = clienteCom(100.0);
            Pedido pedido = pedidoDe(outro, 1);
            pedido.confirmar(outro, HOJE);
            pedido.avancarPedido(restaurante);
        }
    }

    // ---------- confirmação ----------

    @Test
    void deveEnviarOPedidoParaAguardandoAceite() throws Exception {
        Cliente cliente = clienteCom(100.0);
        Pedido pedido = pedidoDe(cliente, 1);

        pedido.confirmar(cliente, HOJE);

        assertEquals(StatusPedido.AGUARDANDO_ACEITE, pedido.getStatus());
        assertTrue(restaurante.getPedidos().contains(pedido));
    }

    @Test
    void deveDebitarOTotalComFrete() throws Exception {
        Cliente cliente = clienteCom(100.0);
        Pedido pedido = pedidoDe(cliente, 2);

        pedido.confirmar(cliente, HOJE);

        assertEquals(100.0 - (2 * PRATO + FRETE), cliente.getSaldo(), TOLERANCIA);
    }

    @Test
    void deveDebitarOTotalComODescontoDoCupom() throws Exception {
        Cliente cliente = clienteCom(100.0);
        Pedido pedido = pedidoDe(cliente, 2);
        pedido.aplicarCupom(new CupomFixo("RU10", String.valueOf(restaurante.getId()), HOJE,
                new BigDecimal("10.00")), HOJE);

        pedido.confirmar(cliente, HOJE);

        assertEquals(100.0 - (2 * PRATO - 10.0 + FRETE), cliente.getSaldo(), TOLERANCIA);
    }

    @Test
    void saldoExatoDeveSerSuficiente() throws Exception {
        Cliente cliente = clienteCom(PRATO + FRETE);
        Pedido pedido = pedidoDe(cliente, 1);

        assertDoesNotThrow(() -> pedido.confirmar(cliente, HOJE));
        assertEquals(0.0, cliente.getSaldo(), TOLERANCIA);
    }

    @Test
    void naoDevePermitirAlterarOPedidoDepoisDeConfirmado() throws Exception {
        Cliente cliente = clienteCom(100.0);
        Pedido pedido = pedidoDe(cliente, 1);
        pedido.confirmar(cliente, HOJE);

        assertThrows(AdicaoItemNegadaException.class, () -> pedido.addItem(new Item(prato, 1)));
    }

    @Test
    void naoDeveConfirmarDuasVezesNemDebitarDeNovo() throws Exception {
        Cliente cliente = clienteCom(100.0);
        Pedido pedido = pedidoDe(cliente, 1);
        pedido.confirmar(cliente, HOJE);
        double saldoDepois = cliente.getSaldo();

        AvancoStatusNegadoException erro = assertThrows(AvancoStatusNegadoException.class,
                () -> pedido.confirmar(cliente, HOJE));
        assertEquals("Esse pedido já foi confirmado", erro.getMessage());
        assertEquals(saldoDepois, cliente.getSaldo(), TOLERANCIA);
    }

    @Test
    void naoDeveEnviarPedidoSemPagarPeloAvancarPedido() throws Exception {
        Cliente cliente = clienteCom(100.0);
        Pedido pedido = pedidoDe(cliente, 1);

        AvancoStatusNegadoException erro = assertThrows(AvancoStatusNegadoException.class,
                () -> pedido.avancarPedido(cliente));
        assertEquals("Não é permitido enviar o pedido sem pagar, utilize confirmar()", erro.getMessage());
        assertEquals(StatusPedido.PREENCHENDO_PEDIDO, pedido.getStatus());
        assertEquals(100.0, cliente.getSaldo(), TOLERANCIA);
        assertFalse(restaurante.getPedidos().contains(pedido));
    }

    // ---------- saldo ----------

    @Test
    void saldoInsuficienteDeveImpedirOPedido() throws Exception {
        Cliente cliente = clienteCom(PRATO + FRETE - 0.01);
        Pedido pedido = pedidoDe(cliente, 1);

        SaldoInsuficienteException erro = assertThrows(SaldoInsuficienteException.class,
                () -> pedido.confirmar(cliente, HOJE));
        assertEquals("Saldo insuficiente para concluir o pedido. Adicione crédito e tente novamente.",
                erro.getMessage());
        assertEquals(StatusPedido.PREENCHENDO_PEDIDO, pedido.getStatus());
        assertEquals(PRATO + FRETE - 0.01, cliente.getSaldo(), TOLERANCIA);
        assertFalse(restaurante.getPedidos().contains(pedido));
    }

    @Test
    void deveConfirmarDepoisDeAdicionarCredito() throws Exception {
        Cliente cliente = clienteCom(10.0);
        Pedido pedido = pedidoDe(cliente, 1);
        assertThrows(SaldoInsuficienteException.class, () -> pedido.confirmar(cliente, HOJE));

        cliente.adicionarCredito(50.0);

        assertDoesNotThrow(() -> pedido.confirmar(cliente, HOJE));
        assertEquals(60.0 - (PRATO + FRETE), cliente.getSaldo(), TOLERANCIA);
    }

    // ---------- restaurante aberto e limite ----------

    @Test
    void restauranteFechadoDeveImpedirOPedidoSemDebitar() throws Exception {
        Cliente cliente = clienteCom(100.0);
        Pedido pedido = pedidoDe(cliente, 1);
        restaurante.setAberto(false);

        assertThrows(RestauranteFechadoException.class, () -> pedido.confirmar(cliente, HOJE));
        assertEquals(StatusPedido.PREENCHENDO_PEDIDO, pedido.getStatus());
        assertEquals(100.0, cliente.getSaldo(), TOLERANCIA);
    }

    @Test
    void limiteAtingidoDeveImpedirOPedidoSemDebitar() throws Exception {
        lotar();
        Cliente cliente = clienteCom(100.0);
        Pedido pedido = pedidoDe(cliente, 1);

        assertThrows(LimitePedidosException.class, () -> pedido.confirmar(cliente, HOJE));
        assertEquals(StatusPedido.PREENCHENDO_PEDIDO, pedido.getStatus());
        assertEquals(100.0, cliente.getSaldo(), TOLERANCIA);
        assertFalse(restaurante.getPedidos().contains(pedido));
    }

    @Test
    void restauranteFechadoDeveSerAvisadoAntesDoSaldo() throws Exception {
        Cliente cliente = clienteCom(0.0);
        Pedido pedido = pedidoDe(cliente, 1);
        restaurante.setAberto(false);

        assertThrows(RestauranteFechadoException.class, () -> pedido.confirmar(cliente, HOJE));
    }

    // ---------- cupom, itens e dono ----------

    @Test
    void cupomQueVenceuDepoisDeAplicadoDeveImpedirAConfirmacao() throws Exception {
        Cliente cliente = clienteCom(100.0);
        Pedido pedido = pedidoDe(cliente, 1);
        pedido.aplicarCupom(new CupomFixo("RU10", String.valueOf(restaurante.getId()), HOJE,
                new BigDecimal("5.00")), HOJE);

        assertThrows(CupomInvalidoException.class, () -> pedido.confirmar(cliente, HOJE.plusDays(1)));
        assertEquals(StatusPedido.PREENCHENDO_PEDIDO, pedido.getStatus());
        assertEquals(100.0, cliente.getSaldo(), TOLERANCIA);
    }

    @Test
    void naoDeveConfirmarPedidoVazio() throws ValidacaoException {
        Cliente cliente = clienteCom(100.0);
        Pedido pedido = new Pedido(cliente, ENTREGA, restaurante);

        AvancoStatusNegadoException erro = assertThrows(AvancoStatusNegadoException.class,
                () -> pedido.confirmar(cliente, HOJE));
        assertEquals("Adicione ao menos um item antes de confirmar o pedido", erro.getMessage());
        assertEquals(100.0, cliente.getSaldo(), TOLERANCIA);
    }

    @Test
    void outroClienteNaoDeveConfirmarNemPagarOPedido() throws Exception {
        Cliente dono = clienteCom(100.0);
        Cliente outro = clienteCom(100.0);
        Pedido pedido = pedidoDe(dono, 1);

        assertThrows(AvancoStatusNegadoException.class, () -> pedido.confirmar(outro, HOJE));
        assertThrows(AvancoStatusNegadoException.class, () -> pedido.confirmar(null, HOJE));
        assertEquals(100.0, outro.getSaldo(), TOLERANCIA);
        assertEquals(StatusPedido.PREENCHENDO_PEDIDO, pedido.getStatus());
    }

    // ---------- Cliente.debitar ----------

    @Test
    void debitarDeveDescontarDoSaldo() throws Exception {
        Cliente cliente = clienteCom(50.0);

        cliente.debitar(12.5);

        assertEquals(37.5, cliente.getSaldo(), TOLERANCIA);
    }

    @Test
    void debitarSemSaldoDeveLancarExcecaoSemAlterarOSaldo() throws ValidacaoException {
        Cliente cliente = clienteCom(10.0);

        assertThrows(SaldoInsuficienteException.class, () -> cliente.debitar(10.01));
        assertEquals(10.0, cliente.getSaldo(), TOLERANCIA);
    }

    @Test
    void debitarDeveRecusarValorZeroNegativoOuInvalido() throws ValidacaoException {
        Cliente cliente = clienteCom(10.0);

        assertThrows(IllegalArgumentException.class, () -> cliente.debitar(0));
        assertThrows(IllegalArgumentException.class, () -> cliente.debitar(-1));
        assertThrows(IllegalArgumentException.class, () -> cliente.debitar(Double.NaN));
        assertEquals(10.0, cliente.getSaldo(), TOLERANCIA);
    }

    @Test
    void saldoNaoDeveFalharPorArredondamentoDeCentavos() throws Exception {
        Cliente cliente = clienteCom(0.1);
        cliente.adicionarCredito(0.2);

        assertTrue(cliente.temSaldoPara(0.3));
        cliente.debitar(0.3);
        assertEquals(0.0, cliente.getSaldo(), TOLERANCIA);
    }
}
