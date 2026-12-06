package com.rufood.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.rufood.exception.AlteracaoPedidoNegadaException;
import com.rufood.exception.CupomInvalidoException;
import com.rufood.exception.QuantidadeInvalidaException;
import com.rufood.exception.QuantidadeNegativaException;
import com.rufood.exception.ValidacaoException;

// CLI-03: itens e quantidades do pedido, cupom validado e resumo (itens, desconto e frete) antes de confirmar.
class MontagemPedidoTest {
    private static final double TOLERANCIA = 0.0001;
    private static final LocalDate HOJE = LocalDate.of(2026, 12, 5);

    // restaurante em (0, 0) e entrega em (2, 1): 3 km, frete = 5,00 + 1,50 * 3 = 9,50
    private static final Endereco ENTREGA = new Endereco(2, 1);
    private static final double FRETE = 9.50;

    private Restaurante restaurante;
    private Restaurante outroRestaurante;
    private Cliente cliente;
    private Produto prato;
    private Produto suco;
    private Pedido pedido;

    @BeforeEach
    void setUp() throws ValidacaoException {
        restaurante = new Restaurante("Restaurante", "restaurante@email.com", "senha",
            new Endereco(0, 0), "11222333000181", "Caseira", 8, 22, true, 10);
        outroRestaurante = new Restaurante("Outro", "outro@email.com", "senha",
            new Endereco(0, 0), "11444777000161", "Caseira", 8, 22, true, 10);
        cliente = new Cliente("Cliente", "cliente@email.com", "senha", ENTREGA,
            "52998224725", 100.0);
        restaurante.adicionarSecao("Pratos");
        prato = new Produto("Prato feito", "Arroz, feijão e bife", 20.0, true, false);
        suco = new Produto("Suco", "Laranja", 7.5, true, false);
        restaurante.adicionarProduto("Pratos", prato);
        restaurante.adicionarProduto("Pratos", suco);
        pedido = new Pedido(cliente, ENTREGA, restaurante);
    }

    private String idDo(Restaurante r) {
        return String.valueOf(r.getId());
    }

    private Cupom cupomFixo(String valor) throws CupomInvalidoException {
        return new CupomFixo("RU10", idDo(restaurante), HOJE.plusDays(1), new BigDecimal(valor));
    }

    private Cupom cupomPercentual(String percentual) throws CupomInvalidoException {
        return new CupomPercentual("VIP", idDo(restaurante), HOJE, new BigDecimal(percentual));
    }

    // ---------- cliente ----------

    @Test
    void pedidoDeveGuardarOCliente() {
        assertSame(cliente, pedido.getCliente());
    }

    @Test
    void naoDeveCriarPedidoSemCliente() {
        assertThrows(IllegalArgumentException.class, () -> new Pedido(null, ENTREGA, restaurante));
    }

    // ---------- itens e quantidades ----------

    @Test
    void adicionarOMesmoProdutoDeveSomarAQuantidade() throws Exception {
        pedido.addItem(new Item(prato, 1));
        pedido.addItem(new Item(prato, 2));

        assertEquals(1, pedido.getItens().size());
        assertEquals(3, pedido.getItens().get(0).getQuantidade());
        assertEquals(60.0, pedido.getSubtotal(), TOLERANCIA);
    }

    @Test
    void produtosDiferentesDevemFicarEmItensSeparados() throws Exception {
        pedido.addItem(new Item(prato, 1));
        pedido.addItem(new Item(suco, 2));

        assertEquals(2, pedido.getItens().size());
        assertEquals(35.0, pedido.getSubtotal(), TOLERANCIA);
    }

    @Test
    void deveAlterarAQuantidadeDeUmItem() throws Exception {
        pedido.addItem(new Item(prato, 1));

        pedido.alterarQuantidade(prato, 4);

        assertEquals(4, pedido.getVolume());
        assertEquals(80.0, pedido.getSubtotal(), TOLERANCIA);
    }

    @Test
    void alterarQuantidadeParaZeroDeveRemoverOItem() throws Exception {
        pedido.addItem(new Item(prato, 1));
        pedido.addItem(new Item(suco, 1));

        pedido.alterarQuantidade(prato, 0);

        assertEquals(1, pedido.getItens().size());
        assertSame(suco, pedido.getItens().get(0).getProduto());
    }

    @Test
    void naoDeveAlterarParaQuantidadeNegativa() throws Exception {
        pedido.addItem(new Item(prato, 2));

        assertThrows(QuantidadeNegativaException.class, () -> pedido.alterarQuantidade(prato, -1));
        assertEquals(2, pedido.getVolume());
    }

    @Test
    void naoDeveAdicionarItemComQuantidadeZero() {
        assertThrows(QuantidadeInvalidaException.class, () -> pedido.addItem(new Item(prato, 0)));
        assertTrue(pedido.getItens().isEmpty());
    }

    @Test
    void deveRemoverUmItem() throws Exception {
        pedido.addItem(new Item(prato, 1));
        pedido.addItem(new Item(suco, 1));

        pedido.removerItem(suco);

        assertEquals(1, pedido.getItens().size());
        assertEquals(20.0, pedido.getSubtotal(), TOLERANCIA);
    }

    @Test
    void naoDeveAlterarOuRemoverProdutoQueNaoEstaNoPedido() throws Exception {
        pedido.addItem(new Item(prato, 1));

        AlteracaoPedidoNegadaException erro = assertThrows(AlteracaoPedidoNegadaException.class,
                () -> pedido.alterarQuantidade(suco, 2));
        assertEquals("Esse produto não está no pedido", erro.getMessage());
        assertThrows(AlteracaoPedidoNegadaException.class, () -> pedido.removerItem(suco));
        assertThrows(AlteracaoPedidoNegadaException.class, () -> pedido.removerItem(null));
    }

    @Test
    void naoDeveAlterarItensDepoisDoEnvio() throws Exception {
        pedido.addItem(new Item(prato, 1));
        pedido.confirmar(cliente, HOJE);

        assertThrows(AlteracaoPedidoNegadaException.class, () -> pedido.alterarQuantidade(prato, 3));
        assertThrows(AlteracaoPedidoNegadaException.class, () -> pedido.removerItem(prato));
        assertEquals(1, pedido.getVolume());
    }

    // ---------- cupom ----------

    @Test
    void deveAplicarCupomFixoSobreOValorDosItens() throws Exception {
        pedido.addItem(new Item(prato, 2));

        pedido.aplicarCupom(cupomFixo("10.00"), HOJE);

        assertEquals(10.0, pedido.getDesconto(), TOLERANCIA);
        assertEquals(40.0 - 10.0 + FRETE, pedido.getTotal(), TOLERANCIA);
    }

    @Test
    void cupomFixoMaiorQueOsItensNaoDeveDescontarOFrete() throws Exception {
        pedido.addItem(new Item(suco, 1));

        pedido.aplicarCupom(cupomFixo("50.00"), HOJE);

        assertEquals(7.5, pedido.getDesconto(), TOLERANCIA);
        assertEquals(FRETE, pedido.getTotal(), TOLERANCIA);
    }

    @Test
    void descontoPercentualDeveAcompanharMudancasNosItens() throws Exception {
        pedido.addItem(new Item(prato, 1));
        pedido.aplicarCupom(cupomPercentual("10"), HOJE);
        assertEquals(2.0, pedido.getDesconto(), TOLERANCIA);

        pedido.alterarQuantidade(prato, 3);

        assertEquals(6.0, pedido.getDesconto(), TOLERANCIA);
    }

    @Test
    void naoDeveAplicarCupomDeOutroRestaurante() throws Exception {
        pedido.addItem(new Item(prato, 1));
        Cupom deOutro = new CupomFixo("RU10", idDo(outroRestaurante), HOJE, new BigDecimal("5"));

        assertThrows(CupomInvalidoException.class, () -> pedido.aplicarCupom(deOutro, HOJE));
        assertNull(pedido.getCupom());
    }

    @Test
    void naoDeveAplicarCupomVencido() throws Exception {
        pedido.addItem(new Item(prato, 1));
        Cupom vencido = new CupomFixo("RU10", idDo(restaurante), HOJE.minusDays(1), new BigDecimal("5"));

        CupomInvalidoException erro = assertThrows(CupomInvalidoException.class,
                () -> pedido.aplicarCupom(vencido, HOJE));
        assertEquals("O cupom RU10 está vencido.", erro.getMessage());
        assertEquals(0.0, pedido.getDesconto(), TOLERANCIA);
    }

    @Test
    void naoDeveAplicarCupomNulo() {
        assertThrows(CupomInvalidoException.class, () -> pedido.aplicarCupom(null, HOJE));
    }

    @Test
    void novoCupomDeveSubstituirOAnterior() throws Exception {
        pedido.addItem(new Item(prato, 1));
        pedido.aplicarCupom(cupomFixo("5.00"), HOJE);

        Cupom vip = cupomPercentual("50");
        pedido.aplicarCupom(vip, HOJE);

        assertSame(vip, pedido.getCupom());
        assertEquals(10.0, pedido.getDesconto(), TOLERANCIA);
    }

    @Test
    void deveRemoverOCupom() throws Exception {
        pedido.addItem(new Item(prato, 1));
        pedido.aplicarCupom(cupomFixo("5.00"), HOJE);

        pedido.removerCupom();

        assertNull(pedido.getCupom());
        assertEquals(20.0 + FRETE, pedido.getTotal(), TOLERANCIA);
    }

    @Test
    void naoDeveAplicarCupomDepoisDoEnvio() throws Exception {
        pedido.addItem(new Item(prato, 1));
        pedido.confirmar(cliente, HOJE);
        Cupom cupom = cupomFixo("5.00");

        assertThrows(AlteracaoPedidoNegadaException.class, () -> pedido.aplicarCupom(cupom, HOJE));
        assertNull(pedido.getCupom());
    }

    // ---------- resumo ----------

    @Test
    void resumoDeveMostrarItensDescontoEFrete() throws Exception {
        pedido.addItem(new Item(prato, 2));
        pedido.addItem(new Item(suco, 1));
        pedido.aplicarCupom(cupomFixo("10.00"), HOJE);

        ResumoPedido resumo = ResumoPedido.de(pedido);

        assertEquals(2, resumo.getLinhas().size());
        ResumoPedido.LinhaResumo primeira = resumo.getLinhas().get(0);
        assertEquals("Prato feito", primeira.getProduto());
        assertEquals(2, primeira.getQuantidade());
        assertEquals(20.0, primeira.getPrecoUnitario(), TOLERANCIA);
        assertEquals(40.0, primeira.getSubtotal(), TOLERANCIA);
        assertEquals(47.5, resumo.getValorItens(), TOLERANCIA);
        assertTrue(resumo.temCupom());
        assertEquals("RU10", resumo.getCodigoCupom());
        assertEquals(10.0, resumo.getDesconto(), TOLERANCIA);
        assertEquals(FRETE, resumo.getFrete(), TOLERANCIA);
        assertEquals(47.5 - 10.0 + FRETE, resumo.getTotal(), TOLERANCIA);
        assertEquals(pedido.getTotal(), resumo.getTotal(), TOLERANCIA);
    }

    @Test
    void resumoSemCupomDeveTerDescontoZero() throws Exception {
        pedido.addItem(new Item(prato, 1));

        ResumoPedido resumo = ResumoPedido.de(pedido);

        assertFalse(resumo.temCupom());
        assertNull(resumo.getCodigoCupom());
        assertEquals(0.0, resumo.getDesconto(), TOLERANCIA);
        assertEquals(20.0 + FRETE, resumo.getTotal(), TOLERANCIA);
    }

    @Test
    void resumoDeveSerFormatadoEmReais() throws Exception {
        pedido.addItem(new Item(prato, 2));
        pedido.aplicarCupom(cupomFixo("10.00"), HOJE);

        String texto = ResumoPedido.de(pedido).toString();

        assertTrue(texto.contains("2x Prato feito (R$ 20,00 cada) = R$ 40,00"));
        assertTrue(texto.contains("Valor dos itens: R$ 40,00"));
        assertTrue(texto.contains("Desconto (RU10): -R$ 10,00"));
        assertTrue(texto.contains("Frete: R$ 9,50"));
        assertTrue(texto.contains("Total: R$ 39,50"));
    }

    @Test
    void resumoNaoDeveMudarQuandoOPedidoMudaDepois() throws Exception {
        pedido.addItem(new Item(prato, 1));
        ResumoPedido resumo = ResumoPedido.de(pedido);

        pedido.addItem(new Item(suco, 1));

        assertEquals(1, resumo.getLinhas().size());
        assertEquals(20.0, resumo.getValorItens(), TOLERANCIA);
        assertThrows(UnsupportedOperationException.class, () -> resumo.getLinhas().clear());
    }

    @Test
    void gerarResumoNaoDeveAlterarOPedido() throws Exception {
        pedido.addItem(new Item(prato, 1));
        pedido.aplicarCupom(cupomFixo("5.00"), HOJE);
        double antes = pedido.getTotal();

        ResumoPedido.de(pedido);

        assertEquals(antes, pedido.getTotal(), TOLERANCIA);
        assertEquals(StatusPedido.PREENCHENDO_PEDIDO, pedido.getStatus());
    }
}
