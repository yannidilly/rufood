package com.rufood.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.rufood.exception.CupomInvalidoException;
import com.rufood.exception.ItemInvalidoException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Cliente;
import com.rufood.model.Cupom;
import com.rufood.model.CupomFixo;
import com.rufood.model.CupomPercentual;
import com.rufood.model.Endereco;
import com.rufood.model.Motoboy;
import com.rufood.model.Pedido;
import com.rufood.model.Produto;
import com.rufood.model.Restaurante;
import com.rufood.model.ResumoPedido;
import com.rufood.model.StatusPedido;

class MontarPedidoServiceTest {
    private static final double TOLERANCIA = 0.0001;
    private static final LocalDate HOJE = LocalDate.of(2026, 12, 5);
    private static final Clock RELOGIO = Clock.fixed(HOJE.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);

    private Restaurante restaurante;
    private Restaurante outroRestaurante;
    private Cliente cliente;
    private Cliente outroCliente;
    private Motoboy motoboy;

    private Produto prato;
    private List<Cupom> cupons;
    private MontarPedidoService service;

    @BeforeEach
    void setUp() throws Exception {
        restaurante = new Restaurante("Restaurante", "restaurante@email.com", "senha",
            new Endereco(0, 0), "11222333000181", "Caseira", 8, 22, true, 10);
        outroRestaurante = new Restaurante("Outro", "outro@email.com", "senha",
            new Endereco(0, 0), "11444777000161", "Caseira", 8, 22, true, 10);
        cliente = new Cliente("Ana", "ana@email.com", "senha", new Endereco(2, 1),
            "52998224725", 100.0);
        outroCliente = new Cliente("Bia", "bia@email.com", "senha", new Endereco(5, 5),
            "11144477735", 100.0);
        motoboy = new Motoboy("Motoboy", "motoboy@email.com", "senha", new Endereco(1, 1),
            "71428793860", 5.0, 10, true);
        restaurante.adicionarSecao("Pratos");
        prato = new Produto("Prato feito", "Arroz, feijão e bife", 20.0, true, false);
        restaurante.adicionarProduto("Pratos", prato);
        String id = String.valueOf(restaurante.getId());
        cupons = List.of(
                new CupomFixo("RU10", id, HOJE.plusDays(3), new BigDecimal("10.00")),
                new CupomPercentual("VIP20", id, HOJE, new BigDecimal("20")),
                new CupomFixo("VENCIDO", id, HOJE.minusDays(1), new BigDecimal("5.00")),
                new CupomFixo("OUTRO", String.valueOf(outroRestaurante.getId()), HOJE, new BigDecimal("5.00")));
        service = new MontarPedidoService(() -> cupons, RELOGIO);
    }

    private Pedido pedidoComPrato(int quantidade) throws Exception {
        Pedido pedido = service.iniciarPedido(cliente, restaurante, null);
        service.adicionarItem(cliente, pedido, prato, quantidade);
        return pedido;
    }

    // ---------- iniciar ----------

    @Test
    void deveIniciarPedidoNoEnderecoDoCadastroQuandoNaoInformarOutro() throws ValidacaoException {
        Pedido pedido = service.iniciarPedido(cliente, restaurante, null);

        assertSame(cliente, pedido.getCliente());
        assertSame(cliente.getEndereco(), pedido.getEndereco());
        assertSame(restaurante, pedido.getRestaurante());
    }

    @Test
    void deveUsarOEnderecoDeEntregaInformado() throws ValidacaoException {
        Endereco trabalho = new Endereco(9, 9);

        Pedido pedido = service.iniciarPedido(cliente, restaurante, trabalho);

        assertSame(trabalho, pedido.getEndereco());
    }

    @Test
    void apenasClientePodeMontarPedido() {
        ValidacaoException erro = assertThrows(ValidacaoException.class,
                () -> service.iniciarPedido(motoboy, restaurante, null));
        assertEquals("Apenas usuários com perfil Cliente podem montar pedidos.", erro.getMessage());
        assertThrows(ValidacaoException.class, () -> service.iniciarPedido(restaurante, restaurante, null));
        assertThrows(ValidacaoException.class, () -> service.iniciarPedido(null, restaurante, null));
    }

    @Test
    void naoDeveIniciarPedidoSemRestaurante() {
        assertThrows(ValidacaoException.class, () -> service.iniciarPedido(cliente, null, null));
    }

    // ---------- itens ----------

    @Test
    void deveAdicionarAlterarERemoverItens() throws Exception {
        Pedido pedido = pedidoComPrato(1);

        service.adicionarItem(cliente, pedido, prato, 1);
        assertEquals(2, pedido.getVolume());

        service.alterarQuantidade(cliente, pedido, prato, 5);
        assertEquals(5, pedido.getVolume());

        service.removerItem(cliente, pedido, prato);
        assertEquals(0, pedido.getVolume());
    }

    @Test
    void naoDeveAdicionarProdutoForaDoCardapio() throws Exception {
        Pedido pedido = service.iniciarPedido(cliente, restaurante, null);
        Produto avulso = new Produto("Avulso", "Fora do cardápio", 5.0, true, false);

        assertThrows(ItemInvalidoException.class, () -> service.adicionarItem(cliente, pedido, avulso, 1));
    }

    @Test
    void outroClienteNaoDeveMexerNoPedido() throws Exception {
        Pedido pedido = pedidoComPrato(1);

        ValidacaoException erro = assertThrows(ValidacaoException.class,
                () -> service.adicionarItem(outroCliente, pedido, prato, 1));
        assertEquals("Esse pedido pertence a outro cliente.", erro.getMessage());
        assertThrows(ValidacaoException.class, () -> service.alterarQuantidade(outroCliente, pedido, prato, 3));
        assertThrows(ValidacaoException.class, () -> service.removerItem(outroCliente, pedido, prato));
        assertThrows(ValidacaoException.class, () -> service.aplicarCupom(outroCliente, pedido, "RU10"));
        assertThrows(ValidacaoException.class, () -> service.gerarResumo(outroCliente, pedido));
        assertEquals(1, pedido.getVolume());
    }

    @Test
    void naoDeveOperarSemPedido() {
        assertThrows(ValidacaoException.class, () -> service.adicionarItem(cliente, null, prato, 1));
        assertThrows(ValidacaoException.class, () -> service.gerarResumo(cliente, null));
    }

    // ---------- cupom ----------

    @Test
    void deveAplicarCupomPeloCodigoIgnorandoMaiusculasEEspacos() throws Exception {
        Pedido pedido = pedidoComPrato(2);

        Cupom cupom = service.aplicarCupom(cliente, pedido, "  ru10 ");

        assertEquals("RU10", cupom.getCodigo());
        assertSame(cupom, pedido.getCupom());
        assertEquals(10.0, pedido.getDesconto(), TOLERANCIA);
    }

    @Test
    void cupomQueVenceHojeAindaDeveValer() throws Exception {
        Pedido pedido = pedidoComPrato(1);

        service.aplicarCupom(cliente, pedido, "VIP20");

        assertEquals(4.0, pedido.getDesconto(), TOLERANCIA);
    }

    @Test
    void naoDeveAplicarCupomInexistente() throws Exception {
        Pedido pedido = pedidoComPrato(1);

        CupomInvalidoException erro = assertThrows(CupomInvalidoException.class,
                () -> service.aplicarCupom(cliente, pedido, "nada"));
        assertEquals("Cupom NADA não encontrado neste restaurante.", erro.getMessage());
        assertNull(pedido.getCupom());
    }

    @Test
    void naoDeveAplicarCupomDeOutroRestaurante() throws Exception {
        Pedido pedido = pedidoComPrato(1);

        assertThrows(CupomInvalidoException.class, () -> service.aplicarCupom(cliente, pedido, "OUTRO"));
        assertNull(pedido.getCupom());
    }

    @Test
    void naoDeveAplicarCupomVencido() throws Exception {
        Pedido pedido = pedidoComPrato(1);

        assertThrows(CupomInvalidoException.class, () -> service.aplicarCupom(cliente, pedido, "VENCIDO"));
        assertNull(pedido.getCupom());
    }

    @Test
    void naoDeveAplicarCupomSemCodigo() throws Exception {
        Pedido pedido = pedidoComPrato(1);

        assertThrows(CupomInvalidoException.class, () -> service.aplicarCupom(cliente, pedido, " "));
        assertThrows(CupomInvalidoException.class, () -> service.aplicarCupom(cliente, pedido, null));
    }

    @Test
    void semFonteDeCuponsNenhumCupomDeveSerEncontrado() throws Exception {
        MontarPedidoService semCupons = new MontarPedidoService(null, RELOGIO);
        Pedido pedido = semCupons.iniciarPedido(cliente, restaurante, null);
        semCupons.adicionarItem(cliente, pedido, prato, 1);

        assertThrows(CupomInvalidoException.class, () -> semCupons.aplicarCupom(cliente, pedido, "RU10"));
    }

    @Test
    void deveRemoverOCupom() throws Exception {
        Pedido pedido = pedidoComPrato(1);
        service.aplicarCupom(cliente, pedido, "RU10");

        service.removerCupom(cliente, pedido);

        assertNull(pedido.getCupom());
    }

    // ---------- resumo ----------

    @Test
    void resumoDeveMostrarValorDosItensDescontoEFreteAntesDeConfirmar() throws Exception {
        Pedido pedido = pedidoComPrato(2);
        service.aplicarCupom(cliente, pedido, "RU10");

        ResumoPedido resumo = service.gerarResumo(cliente, pedido);

        // entrega no endereço do cadastro (2, 1): 3 km, frete = 5,00 + 1,50 * 3 = 9,50
        assertEquals(40.0, resumo.getValorItens(), TOLERANCIA);
        assertEquals(10.0, resumo.getDesconto(), TOLERANCIA);
        assertEquals(9.5, resumo.getFrete(), TOLERANCIA);
        assertEquals(39.5, resumo.getTotal(), TOLERANCIA);
        assertEquals(StatusPedido.PREENCHENDO_PEDIDO, pedido.getStatus());
    }
}
