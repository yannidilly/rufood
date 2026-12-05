package com.rufood.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.rufood.exception.AcessoNegadoException;
import com.rufood.exception.ValidacaoException;

// CLI-07: código de entrega gerado na criação do pedido e visível apenas ao cliente.
class CodigoEntregaTest {
    private static final String MENSAGEM_ACESSO = "O código de entrega é visível apenas ao cliente do pedido.";

    private Restaurante restaurante;
    private Cliente cliente;
    private Cliente outroCliente;
    private Motoboy motoboy;

    private Produto prato;

    @BeforeEach
    void setUp() throws ValidacaoException {
        restaurante = new Restaurante("Restaurante", "restaurante@email.com", "senha",
                new Endereco(0, 0), "11222333000181", "Caseira", 8, 22, true, 10);
        cliente = new Cliente("Ana", "ana@email.com", "senha", new Endereco(2, 1),
                "52998224725", 100.0);
        outroCliente = new Cliente("Bia", "bia@email.com", "senha", new Endereco(2, 1),
                "71428793860", 100.0);
        motoboy = new Motoboy("Motoboy", "motoboy@email.com", "senha", new Endereco(1, 1),
                "11144477735", 5.0, 10, true);
        restaurante.adicionarSecao("Pratos");
        prato = new Produto("Prato feito", "Arroz, feijão e bife", 20.0, true, false);
        restaurante.adicionarProduto("Pratos", prato);
    }

    private Pedido pedidoComCodigo(String codigo) {
        return new Pedido(cliente, cliente.getEndereco(), restaurante, () -> codigo);
    }

    // ---------- geração ----------

    @Test
    void codigoDeveSerGeradoNaCriacaoDoPedido() throws Exception {
        Pedido pedido = new Pedido(cliente, cliente.getEndereco(), restaurante);

        assertTrue(pedido.getCodigoEntrega(cliente).matches("\\d{4}"));
    }

    @Test
    void codigoDeveUsarOGeradorNaCriacao() throws Exception {
        assertEquals("0042", pedidoComCodigo("0042").getCodigoEntrega(cliente));
    }

    @Test
    void codigosGeradosDevemTerSempreQuatroDigitos() throws Exception {
        for (int i = 0; i < 200; i++) {
            Pedido pedido = new Pedido(cliente, cliente.getEndereco(), restaurante);
            assertTrue(pedido.getCodigoEntrega(cliente).matches("\\d{4}"));
        }
    }

    @Test
    void codigoNaoDeveMudarAoLongoDoPedido() throws Exception {
        Pedido pedido = pedidoComCodigo("1234");
        pedido.addItem(new Item(prato, 1));

        pedido.confirmar(cliente, LocalDate.now());
        pedido.avancarPedido(restaurante);
        pedido.avancarPedido(restaurante);
        pedido.retirarPedido(motoboy);

        assertEquals(StatusPedido.EM_ENTREGA, pedido.getStatus());
        assertEquals("1234", pedido.getCodigoEntrega(cliente));
    }

    // ---------- visível apenas ao cliente ----------

    @Test
    void restauranteNaoDeveVerOCodigo() {
        Pedido pedido = pedidoComCodigo("1234");

        AcessoNegadoException erro = assertThrows(AcessoNegadoException.class,
                () -> pedido.getCodigoEntrega(restaurante));
        assertEquals(MENSAGEM_ACESSO, erro.getMessage());
    }

    @Test
    void motoboyNaoDeveVerOCodigoMesmoDepoisDeRetirarOPedido() throws Exception {
        Pedido pedido = pedidoComCodigo("1234");
        pedido.addItem(new Item(prato, 1));
        pedido.confirmar(cliente, LocalDate.now());
        pedido.avancarPedido(restaurante);
        pedido.avancarPedido(restaurante);
        pedido.retirarPedido(motoboy);

        assertThrows(AcessoNegadoException.class, () -> pedido.getCodigoEntrega(motoboy));
    }

    @Test
    void outroClienteNaoDeveVerOCodigo() {
        Pedido pedido = pedidoComCodigo("1234");

        assertThrows(AcessoNegadoException.class, () -> pedido.getCodigoEntrega(outroCliente));
        assertThrows(AcessoNegadoException.class, () -> pedido.getCodigoEntrega(null));
    }

    @Test
    void resumoDoPedidoNaoDeveMostrarOCodigo() throws Exception {
        Pedido pedido = pedidoComCodigo("9876");
        pedido.addItem(new Item(prato, 1));

        assertFalse(ResumoPedido.de(pedido).toString().contains("9876"));
    }

    // ---------- conferência na entrega ----------

    @Test
    void deveConferirOCodigoInformado() {
        Pedido pedido = pedidoComCodigo("0420");

        assertTrue(pedido.confereCodigoEntrega("0420"));
        assertTrue(pedido.confereCodigoEntrega(" 0420 "));
    }

    @Test
    void naoDeveConferirCodigoErradoOuVazio() {
        Pedido pedido = pedidoComCodigo("0420");

        assertFalse(pedido.confereCodigoEntrega("420"));
        assertFalse(pedido.confereCodigoEntrega("0421"));
        assertFalse(pedido.confereCodigoEntrega(""));
        assertFalse(pedido.confereCodigoEntrega(null));
    }
}
