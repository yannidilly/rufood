package com.rufood.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class StatusPedidoTest {

    // ---------- getProximo ----------

    @Test
    void preenchendoPedidoDeveIrParaAguardandoAceite() {
        assertEquals(StatusPedido.AGUARDANDO_ACEITE, StatusPedido.PREENCHENDO_PEDIDO.getProximo());
    }

    @Test
    void aguardandoAceiteDeveIrParaEmPreparo() {
        assertEquals(StatusPedido.EM_PREPARO, StatusPedido.AGUARDANDO_ACEITE.getProximo());
    }

    @Test
    void emPreparoDeveIrParaAguardandoRetirada() {
        assertEquals(StatusPedido.AGUARDANDO_RETIRADA, StatusPedido.EM_PREPARO.getProximo());
    }

    @Test
    void aguardandoRetiradaDeveIrParaEmEntrega() {
        assertEquals(StatusPedido.EM_ENTREGA, StatusPedido.AGUARDANDO_RETIRADA.getProximo());
    }

    @Test
    void emEntregaDeveIrParaEntregue() {
        assertEquals(StatusPedido.ENTREGUE, StatusPedido.EM_ENTREGA.getProximo());
    }

    @Test
    void entregueNaoDeveTerProximo() {
        assertNull(StatusPedido.ENTREGUE.getProximo());
    }

    @Test
    void canceladoNaoDeveTerProximo() {
        assertNull(StatusPedido.CANCELADO.getProximo());
    }

    @ParameterizedTest
    @EnumSource(StatusPedido.class)
    void nenhumStatusDeveVoltarAoInicioNemLevarAoCancelado(StatusPedido status) {
        assertNotEquals(StatusPedido.PREENCHENDO_PEDIDO, status.getProximo());
        assertNotEquals(StatusPedido.CANCELADO, status.getProximo());
    }

    // ---------- getTipoResponsavel ----------

    @Test
    void clienteDeveSerResponsavelPorPreenchendoPedido() {
        assertEquals(Cliente.class, StatusPedido.PREENCHENDO_PEDIDO.getTipoResponsavel());
    }

    @Test
    void restauranteDeveSerResponsavelPorAguardandoAceite() {
        assertEquals(Restaurante.class, StatusPedido.AGUARDANDO_ACEITE.getTipoResponsavel());
    }

    @Test
    void restauranteDeveSerResponsavelPorEmPreparo() {
        assertEquals(Restaurante.class, StatusPedido.EM_PREPARO.getTipoResponsavel());
    }

    @Test
    void motoboyDeveSerResponsavelPorAguardandoRetirada() {
        assertEquals(Motoboy.class, StatusPedido.AGUARDANDO_RETIRADA.getTipoResponsavel());
    }

    @Test
    void clienteDeveSerResponsavelPorEmEntrega() {
        assertEquals(Cliente.class, StatusPedido.EM_ENTREGA.getTipoResponsavel());
    }

    @Test
    void entregueNaoDeveTerResponsavel() {
        assertNull(StatusPedido.ENTREGUE.getTipoResponsavel());
    }

    @Test
    void canceladoNaoDeveTerResponsavel() {
        assertNull(StatusPedido.CANCELADO.getTipoResponsavel());
    }

    // ---------- pedidoFinalizado / pedidoCancelado ----------

    @Test
    void entregueDeveSerFinalizado() {
        assertTrue(StatusPedido.ENTREGUE.pedidoFinalizado());
    }

    @ParameterizedTest
    @EnumSource(value = StatusPedido.class, names = "ENTREGUE", mode = EnumSource.Mode.EXCLUDE)
    void demaisStatusNaoDevemSerFinalizados(StatusPedido status) {
        assertFalse(status.pedidoFinalizado());
    }

    @Test
    void canceladoDeveSerCancelado() {
        assertTrue(StatusPedido.CANCELADO.pedidoCancelado());
    }

    @ParameterizedTest
    @EnumSource(value = StatusPedido.class, names = "CANCELADO", mode = EnumSource.Mode.EXCLUDE)
    void demaisStatusNaoDevemSerCancelados(StatusPedido status) {
        assertFalse(status.pedidoCancelado());
    }
}
