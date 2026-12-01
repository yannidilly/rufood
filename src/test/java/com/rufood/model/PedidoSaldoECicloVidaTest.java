/*
 * Autor: Davi Santos - Matrícula: 202565136AC
 * Projeto RUFood — DCC025 Orientação a Objetos (UFJF)
 */
package com.rufood.model;

import com.rufood.exception.CodigoEntregaInvalidoException;
import com.rufood.exception.DadosInvalidosException;
import com.rufood.exception.SaldoInsuficienteException;
import com.rufood.exception.TransicaoStatusInvalidaException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testes automatizados (QUA-01) para saldo, pagamento e estorno (Cenário 3)
 * e ciclo de vida completo do pedido, volume, código de entrega e avaliação (Cenário 5).
 */
class PedidoSaldoECicloVidaTest {

    private Cliente cliente;
    private Restaurante restaurante;
    private Motoboy motoboy;
    private Endereco enderecoEntrega;
    private ItemCardapio pratoExecutivo;
    private ItemCardapio refrigerante;

    @BeforeEach
    void prepararCenario() throws DadosInvalidosException {
        Endereco endRestaurante = new Endereco("Campus UFJF", "1", "Martelos", 2, 3);
        enderecoEntrega = new Endereco("Rua São Mateus", "200", "São Mateus", 5, 1);

        cliente = new Cliente(
                "CLI-1", "Fernanda Lima", "fernanda", "1234", "32999998888",
                enderecoEntrega, "52998224725", new BigDecimal("100.00"));

        restaurante = new Restaurante(
                "REST-1", "Sabor Mineiro", "sabor", "1234", "3232221111",
                endRestaurante, "11222333000181", 5, true);

        motoboy = new Motoboy(
                "MOT-1", "Diego Entregas", "diego", "1234", "32988887777",
                endRestaurante, "11144477735", "MGB-4050", true);

        pratoExecutivo = new ItemCardapio(
                "IT-1", "Tropeiro Completo", "Feijão tropeiro, arroz e couve", new BigDecimal("25.00"));
        refrigerante = new ItemCardapio(
                "IT-2", "Guaraná Lata", "350ml gelado", new BigDecimal("6.00"));
    }

    @Test
    @DisplayName("Deve recarregar crédito, debitar na confirmação do pedido e bloquear saldo insuficiente")
    void deveGerenciarSaldoRecargaDebitoEBloqueio() throws Exception {
        cliente.adicionarCredito(new BigDecimal("20.00"));
        assertEquals(0, cliente.getSaldo().compareTo(new BigDecimal("120.00")));

        // Subtotal = 2 * 25.00 + 1 * 6.00 = 56.00 | Frete (distância 5 km) = 12.50 | Total = 68.50
        List<ItemPedido> itens = List.of(
                new ItemPedido(pratoExecutivo, 2),
                new ItemPedido(refrigerante, 1));

        Pedido pedido = new Pedido("PED-1", cliente, restaurante, itens, enderecoEntrega, "9842");

        assertEquals(3, pedido.calcularVolume());
        assertEquals(0, pedido.calcularSubtotal().compareTo(new BigDecimal("56.00")));
        assertEquals(0, pedido.calcularFrete().compareTo(new BigDecimal("12.50")));
        assertEquals(0, pedido.calcularValorTotal().compareTo(new BigDecimal("68.50")));
        assertEquals(0, cliente.getSaldo().compareTo(new BigDecimal("51.50")));

        // Novo pedido de R$ 68,50 com saldo de R$ 51,50 deve ser bloqueado com SaldoInsuficienteException
        assertThrows(SaldoInsuficienteException.class,
                () -> new Pedido("PED-2", cliente, restaurante, itens, enderecoEntrega, "1122"));
        assertEquals(0, cliente.getSaldo().compareTo(new BigDecimal("51.50")));
    }

    @Test
    @DisplayName("Deve estornar integralmente o valor pago ao cliente quando o restaurante recusar o pedido")
    void deveEstornarSaldoAoRecusarPedido() throws Exception {
        LocalDate hoje = LocalDate.of(2026, 12, 1);
        Cupom cupom = new CupomFixo("DESC10", "REST-1", hoje.plusDays(3), new BigDecimal("10.00"));

        // Subtotal = 50.00 - Desconto 10.00 + Frete 12.50 = 52.50
        List<ItemPedido> itens = List.of(new ItemPedido(pratoExecutivo, 2));
        Pedido pedido = new Pedido(
                "PED-REC", cliente, restaurante, itens, enderecoEntrega, cupom, hoje, "7744");

        assertEquals(0, cliente.getSaldo().compareTo(new BigDecimal("47.50")));

        pedido.recusar();

        assertEquals(StatusPedido.RECUSADO, pedido.getStatus());
        assertEquals(0, cliente.getSaldo().compareTo(new BigDecimal("100.00")));
        assertThrows(TransicaoStatusInvalidaException.class, pedido::aceitar);
    }

    @Test
    @DisplayName("Deve seguir fluxo completo de status, validar código de entrega, bloquear saltos e registrar avaliação/gorjeta")
    void deveExecutarCicloCompletoValidarCodigoEBloquearTransicoesInvalidas() throws Exception {
        List<ItemPedido> itens = List.of(
                new ItemPedido(pratoExecutivo, 1),
                new ItemPedido(refrigerante, 3));

        Pedido pedido = new Pedido("PED-FLUXO", cliente, restaurante, itens, enderecoEntrega, "4510");
        assertEquals(4, pedido.calcularVolume());
        assertEquals(StatusPedido.AGUARDANDO_ACEITE, pedido.getStatus());

        // Saltos inválidos a partir de AGUARDANDO_ACEITE
        assertThrows(TransicaoStatusInvalidaException.class, () -> pedido.iniciarEntrega(motoboy));
        assertThrows(TransicaoStatusInvalidaException.class, () -> pedido.confirmarEntrega("4510"));

        pedido.aceitar();
        assertEquals(StatusPedido.EM_PREPARO, pedido.getStatus());

        // Não pode recusar depois que entrou EM_PREPARO nem pular direto para ENTREGUE
        assertThrows(TransicaoStatusInvalidaException.class, pedido::recusar);
        assertThrows(TransicaoStatusInvalidaException.class, () -> pedido.confirmarEntrega("4510"));

        pedido.iniciarEntrega(motoboy);
        assertEquals(StatusPedido.EM_ENTREGA, pedido.getStatus());
        assertTrue(pedido.getMotoboy().isPresent());

        // Código de entrega incorreto deve lançar CodigoEntregaInvalidoException e manter EM_ENTREGA
        assertThrows(CodigoEntregaInvalidoException.class, () -> pedido.confirmarEntrega("0000"));
        assertEquals(StatusPedido.EM_ENTREGA, pedido.getStatus());

        // Código de entrega correto encerra pedido
        pedido.confirmarEntrega(" 4510 ");
        assertEquals(StatusPedido.ENTREGUE, pedido.getStatus());

        // Estado final não aceita novas transições
        assertThrows(TransicaoStatusInvalidaException.class, pedido::recusar);

        // Avaliação pós-entrega (1 a 5 estrelas) + gorjeta opcional debitada do cliente
        BigDecimal saldoAntesGorjeta = cliente.getSaldo();
        pedido.avaliarEntrega(5, "Comida quentinha!", 4, "Pontual", new BigDecimal("5.00"));

        assertEquals(5.0, restaurante.calcularMediaAvaliacoes(), 0.001);
        assertEquals(4.0, motoboy.calcularMediaAvaliacoes(), 0.001);
        assertEquals(0, motoboy.getSaldoGorjetas().compareTo(new BigDecimal("5.00")));
        assertEquals(0, cliente.getSaldo().compareTo(saldoAntesGorjeta.subtract(new BigDecimal("5.00"))));
    }
}
