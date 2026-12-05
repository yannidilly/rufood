package com.rufood.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.rufood.exception.AvancoStatusNegadoException;
import com.rufood.exception.PedidoFinalizadoException;
import com.rufood.exception.RecusaDoPedidoNegadaException;
import com.rufood.exception.ValidacaoException;

class SituacaoPedidoTest {
    private static final Endereco ENDERECO = new Endereco(0, 0);

    private final Restaurante restaurante = criarRestaurante();
    private final Motoboy motoboy = criarMotoboy();
    private final Cliente cliente = criarCliente();

    private static Restaurante criarRestaurante() {
        try {
            return new Restaurante("Restaurante", "restaurante@email.com", "senha", ENDERECO,
                    "11222333000181", "Caseira", 8, 22, true, 10);
        } catch (ValidacaoException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Motoboy criarMotoboy() {
        try {
            return new Motoboy("Motoboy", "motoboy@email.com", "senha", ENDERECO, "11144477735",
                    5.0, 10, true);
        } catch (ValidacaoException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Cliente criarCliente() {
        try {
            return new Cliente("Cliente", "cliente@email.com", "senha", ENDERECO, "52998224725",
                    100.0);
        } catch (ValidacaoException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String mensagemNaoAutorizado(String tipo) {
        return "O usuário do tipo: " + tipo + " não está autorizado avançar o status desse pedido";
    }

    private SituacaoPedido aguardandoAceite() {
        SituacaoPedido situacao = new SituacaoPedido();
        situacao.avancarStatus(cliente);
        return situacao;
    }

    private SituacaoPedido emPreparo() {
        SituacaoPedido situacao = aguardandoAceite();
        situacao.avancarStatus(restaurante);
        return situacao;
    }

    private SituacaoPedido aguardandoRetirada() {
        SituacaoPedido situacao = emPreparo();
        situacao.avancarStatus(restaurante);
        return situacao;
    }

    private SituacaoPedido emEntrega() {
        SituacaoPedido situacao = aguardandoRetirada();
        situacao.avancarStatus(motoboy);
        return situacao;
    }

    private SituacaoPedido entregue() {
        SituacaoPedido situacao = emEntrega();
        situacao.avancarStatus(cliente);
        return situacao;
    }

    private SituacaoPedido cancelado() {
        SituacaoPedido situacao = aguardandoAceite();
        situacao.recusarPedido();
        return situacao;
    }

    private static void assertNaoAutorizado(SituacaoPedido situacao, Usuario usuario, String tipo) {
        StatusPedido antes = situacao.getStatus();

        AvancoStatusNegadoException erro = assertThrows(AvancoStatusNegadoException.class,
                () -> situacao.avancarStatus(usuario));

        assertEquals(mensagemNaoAutorizado(tipo), erro.getMessage());
        assertEquals(antes, situacao.getStatus());
    }

    // ---------- fluxo completo ----------

    @Test
    void pedidoNovoDeveComecarPreenchendo() {
        assertEquals(StatusPedido.PREENCHENDO_PEDIDO, new SituacaoPedido().getStatus());
    }

    @Test
    void devePercorrerOFluxoCompletoAteEntregue() {
        SituacaoPedido situacao = new SituacaoPedido();

        situacao.avancarStatus(cliente);
        assertEquals(StatusPedido.AGUARDANDO_ACEITE, situacao.getStatus());

        situacao.avancarStatus(restaurante);
        assertEquals(StatusPedido.EM_PREPARO, situacao.getStatus());

        situacao.avancarStatus(restaurante);
        assertEquals(StatusPedido.AGUARDANDO_RETIRADA, situacao.getStatus());

        situacao.avancarStatus(motoboy);
        assertEquals(StatusPedido.EM_ENTREGA, situacao.getStatus());

        situacao.avancarStatus(cliente);
        assertEquals(StatusPedido.ENTREGUE, situacao.getStatus());
    }

    // ---------- PREENCHENDO_PEDIDO ----------

    @Test
    void restauranteNaoDeveEnviarPedidoDoCliente() {
        assertNaoAutorizado(new SituacaoPedido(), restaurante, "Restaurante");
    }

    @Test
    void motoboyNaoDeveEnviarPedidoDoCliente() {
        assertNaoAutorizado(new SituacaoPedido(), motoboy, "Motoboy");
    }

    @Test
    void naoDeveRecusarPedidoAindaSendoPreenchido() {
        SituacaoPedido situacao = new SituacaoPedido();

        assertThrows(RecusaDoPedidoNegadaException.class, situacao::recusarPedido);
        assertEquals(StatusPedido.PREENCHENDO_PEDIDO, situacao.getStatus());
    }

    // ---------- AGUARDANDO_ACEITE ----------

    @Test
    void clienteNaoDeveAceitarOProprioPedido() {
        assertNaoAutorizado(aguardandoAceite(), cliente, "Cliente");
    }

    @Test
    void motoboyNaoDeveAceitarPedido() {
        assertNaoAutorizado(aguardandoAceite(), motoboy, "Motoboy");
    }

    @Test
    void restauranteDeveRecusarPedidoAguardandoAceite() {
        SituacaoPedido situacao = aguardandoAceite();

        situacao.recusarPedido();

        assertEquals(StatusPedido.CANCELADO, situacao.getStatus());
    }

    // ---------- EM_PREPARO ----------

    @Test
    void motoboyNaoDeveRetirarPedidoAindaEmPreparo() {
        assertNaoAutorizado(emPreparo(), motoboy, "Motoboy");
    }

    @Test
    void clienteNaoDeveAvancarPedidoEmPreparo() {
        assertNaoAutorizado(emPreparo(), cliente, "Cliente");
    }

    @Test
    void naoDeveRecusarPedidoEmPreparo() {
        SituacaoPedido situacao = emPreparo();

        assertThrows(RecusaDoPedidoNegadaException.class, situacao::recusarPedido);
        assertEquals(StatusPedido.EM_PREPARO, situacao.getStatus());
    }

    // ---------- AGUARDANDO_RETIRADA ----------

    @Test
    void restauranteNaoDeveDespacharPedidoSemMotoboy() {
        assertNaoAutorizado(aguardandoRetirada(), restaurante, "Restaurante");
    }

    @Test
    void clienteNaoDeveRetirarPedido() {
        assertNaoAutorizado(aguardandoRetirada(), cliente, "Cliente");
    }

    @Test
    void naoDeveRecusarPedidoAguardandoRetirada() {
        assertThrows(RecusaDoPedidoNegadaException.class, aguardandoRetirada()::recusarPedido);
    }

    // ---------- EM_ENTREGA ----------

    @Test
    void motoboyNaoDeveConfirmarAEntrega() {
        assertNaoAutorizado(emEntrega(), motoboy, "Motoboy");
    }

    @Test
    void restauranteNaoDeveConfirmarAEntrega() {
        assertNaoAutorizado(emEntrega(), restaurante, "Restaurante");
    }

    @Test
    void naoDeveRecusarPedidoEmEntrega() {
        assertThrows(RecusaDoPedidoNegadaException.class, emEntrega()::recusarPedido);
    }

    // ---------- ENTREGUE ----------

    @Test
    void ninguemDeveAvancarPedidoEntregue() {
        SituacaoPedido situacao = entregue();

        for (Usuario usuario : new Usuario[] { cliente, restaurante, motoboy }) {
            PedidoFinalizadoException erro = assertThrows(PedidoFinalizadoException.class,
                    () -> situacao.avancarStatus(usuario));
            assertEquals("Não é permitido avançar um pedido já finalizado", erro.getMessage());
        }
        assertEquals(StatusPedido.ENTREGUE, situacao.getStatus());
    }

    @Test
    void naoDeveRecusarPedidoEntregue() {
        SituacaoPedido situacao = entregue();

        assertThrows(RecusaDoPedidoNegadaException.class, situacao::recusarPedido);
        assertEquals(StatusPedido.ENTREGUE, situacao.getStatus());
    }

    // ---------- CANCELADO ----------

    @Test
    void ninguemDeveAvancarPedidoCancelado() {
        SituacaoPedido situacao = cancelado();

        for (Usuario usuario : new Usuario[] { cliente, restaurante, motoboy }) {
            AvancoStatusNegadoException erro = assertThrows(AvancoStatusNegadoException.class,
                    () -> situacao.avancarStatus(usuario));
            assertEquals("Não é possível avançar o status de um pedido cancelado", erro.getMessage());
        }
        assertEquals(StatusPedido.CANCELADO, situacao.getStatus());
    }

    @Test
    void naoDeveRecusarPedidoJaCancelado() {
        SituacaoPedido situacao = cancelado();

        assertThrows(RecusaDoPedidoNegadaException.class, situacao::recusarPedido);
        assertEquals(StatusPedido.CANCELADO, situacao.getStatus());
    }

    // ---------- independência entre pedidos ----------

    @Test
    void situacoesDePedidosDiferentesDevemSerIndependentes() {
        SituacaoPedido primeiro = cancelado();
        SituacaoPedido segundo = new SituacaoPedido();

        assertEquals(StatusPedido.CANCELADO, primeiro.getStatus());
        assertEquals(StatusPedido.PREENCHENDO_PEDIDO, segundo.getStatus());
    }
}
