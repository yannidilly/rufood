package com.rufood.model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.rufood.exception.LimitePedidosException;
import com.rufood.exception.RestauranteFechadoException;
import com.rufood.exception.ValidacaoException;

// REST-04: só pedidos EM_PREPARO contam para o limite; ao atingir, o restaurante deixa de receber pedidos
// até algum sair de EM_PREPARO, e o cliente é avisado pela LimitePedidosException.
class LimitePedidosTest {
    private static final int LIMITE = 2;

    private Restaurante restaurante;
    private Cliente cliente;
    private Motoboy motoboy;
    private Produto produto;

    @BeforeEach
    void setUp() throws ValidacaoException {
        restaurante = new Restaurante("Restaurante", "restaurante@email.com", "senha",
                new Endereco(0, 0), "11222333000181", "Caseira", 8, 22, true, LIMITE);
        cliente = new Cliente("Cliente", "cliente@email.com", "senha", new Endereco(1, 1),
                "52998224725", 1000.0);
        motoboy = new Motoboy("Motoboy", "motoboy@email.com", "senha", new Endereco(2, 2),
                "71428793860", 5.0, 10, true);
        restaurante.adicionarSecao("Pratos");
        produto = new Produto("Prato feito", "Arroz, feijão e bife", 20.0, true, false);
        restaurante.adicionarProduto("Pratos", produto);
    }

    private Pedido pedidoComItem() throws Exception {
        Pedido pedido = new Pedido(cliente, new Endereco(1, 1), restaurante);
        pedido.addItem(new Item(produto, 1));
        return pedido;
    }

    private Pedido aguardandoAceite() throws Exception {
        Pedido pedido = pedidoComItem();
        pedido.confirmar(cliente, LocalDate.now());
        return pedido;
    }

    private Pedido emPreparo() throws Exception {
        Pedido pedido = aguardandoAceite();
        pedido.avancarPedido(restaurante);
        return pedido;
    }

    private void lotar() throws Exception {
        for (int i = 0; i < LIMITE; i++) {
            emPreparo();
        }
    }

    // ---------- contagem ----------

    @Test
    void restauranteNovoNaoDeveTerPedidosEmPreparo() {
        assertEquals(0, restaurante.getPedidosEmPreparo());
        assertFalse(restaurante.limiteAtingido());
    }

    @Test
    void pedidoAguardandoAceiteNaoDeveContarParaOLimite() throws Exception {
        aguardandoAceite();

        assertEquals(1, restaurante.getPedidos().size());
        assertEquals(0, restaurante.getPedidosEmPreparo());
    }

    @Test
    void pedidoAindaPreenchendoNaoDeveSerRegistradoNoRestaurante() throws Exception {
        pedidoComItem();

        assertTrue(restaurante.getPedidos().isEmpty());
    }

    @Test
    void pedidoEmPreparoDeveContarParaOLimite() throws Exception {
        emPreparo();

        assertEquals(1, restaurante.getPedidosEmPreparo());
    }

    // REST-05: aceitar respeita o limite; com o limite cheio o pedido continua aguardando aceite
    @Test
    void aceitarComLimiteAtingidoDeveManterPedidoAguardandoAceite() throws Exception {
        // confirma antes de lotar: com o limite cheio o restaurante não recebe novos pedidos
        Pedido pedido = aguardandoAceite();
        lotar();

        assertThrows(LimitePedidosException.class, () -> pedido.aceitarPedido(restaurante));
        assertEquals(StatusPedido.AGUARDANDO_ACEITE, pedido.getStatus());
        assertEquals(LIMITE, restaurante.getPedidosEmPreparo());
    }

    @Test
    void pedidosQueSairamDeEmPreparoNaoDevemContar() throws Exception {
        Pedido aguardandoRetirada = emPreparo();
        aguardandoRetirada.avancarPedido(restaurante);

        Pedido entregue = emPreparo();
        entregue.avancarPedido(restaurante);
        entregue.retirarPedido(motoboy);
        entregue.avancarPedido(cliente);

        Pedido cancelado = aguardandoAceite();
        cancelado.recusarPedido(restaurante);

        assertEquals(StatusPedido.AGUARDANDO_RETIRADA, aguardandoRetirada.getStatus());
        assertEquals(StatusPedido.ENTREGUE, entregue.getStatus());
        assertEquals(StatusPedido.CANCELADO, cancelado.getStatus());
        assertEquals(0, restaurante.getPedidosEmPreparo());
    }

    // ---------- bloqueio do envio ----------

    @Test
    void deveAtingirOLimiteQuandoPedidosEmPreparoChegamAoLimite() throws Exception {
        lotar();

        assertEquals(LIMITE, restaurante.getPedidosEmPreparo());
        assertTrue(restaurante.limiteAtingido());
    }

    @Test
    void naoDeveEnviarPedidoQuandoOLimiteForAtingido() throws Exception {
        lotar();
        Pedido pedido = pedidoComItem();

        LimitePedidosException erro = assertThrows(LimitePedidosException.class,
                () -> pedido.confirmar(cliente, LocalDate.now()));
        assertEquals("O restaurante atingiu o limite de pedidos em andamento. Tente novamente em alguns minutos.",
                erro.getMessage());
        assertEquals(StatusPedido.PREENCHENDO_PEDIDO, pedido.getStatus());
        assertFalse(restaurante.getPedidos().contains(pedido));
    }

    @Test
    void deveVoltarAReceberPedidosQuandoUmSairDeEmPreparo() throws Exception {
        Pedido primeiro = emPreparo();
        emPreparo();
        Pedido pedido = pedidoComItem();
        assertThrows(LimitePedidosException.class, () -> pedido.confirmar(cliente, LocalDate.now()));

        primeiro.avancarPedido(restaurante);

        assertFalse(restaurante.limiteAtingido());
        assertDoesNotThrow(() -> pedido.confirmar(cliente, LocalDate.now()));
        assertEquals(StatusPedido.AGUARDANDO_ACEITE, pedido.getStatus());
    }

    @Test
    void pedidosAguardandoAceiteNaoDevemImpedirNovosEnvios() throws Exception {
        for (int i = 0; i < LIMITE + 1; i++) {
            aguardandoAceite();
        }

        assertDoesNotThrow(() -> aguardandoAceite());
    }

    @Test
    void restauranteFechadoDeveTerPrioridadeSobreOLimite() throws Exception {
        lotar();
        restaurante.setAberto(false);
        Pedido pedido = pedidoComItem();

        assertThrows(RestauranteFechadoException.class, () -> pedido.confirmar(cliente, LocalDate.now()));
        assertEquals(StatusPedido.PREENCHENDO_PEDIDO, pedido.getStatus());
    }

    // ---------- bloqueio do aceite ----------

    @Test
    void naoDeveAceitarPedidoQuandoOLimiteForAtingido() throws Exception {
        Pedido pedido = aguardandoAceite();
        lotar();

        LimitePedidosException erro = assertThrows(LimitePedidosException.class,
                () -> pedido.avancarPedido(restaurante));
        assertEquals("Limite de pedidos em preparo atingido. Finalize um pedido em preparo antes de aceitar outro.",
                erro.getMessage());
        assertEquals(StatusPedido.AGUARDANDO_ACEITE, pedido.getStatus());
        assertEquals(LIMITE, restaurante.getPedidosEmPreparo());
    }

    @Test
    void deveAceitarPedidoQuandoUmSairDeEmPreparo() throws Exception {
        Pedido aguardando = aguardandoAceite();
        Pedido primeiro = emPreparo();
        emPreparo();

        primeiro.avancarPedido(restaurante);

        assertDoesNotThrow(() -> aguardando.avancarPedido(restaurante));
        assertEquals(StatusPedido.EM_PREPARO, aguardando.getStatus());
    }

    @Test
    void pedidoAguardandoAceiteAindaPodeSerRecusadoComOLimiteAtingido() throws Exception {
        Pedido pedido = aguardandoAceite();
        lotar();

        pedido.recusarPedido(restaurante);

        assertEquals(StatusPedido.CANCELADO, pedido.getStatus());
    }

    // ---------- configuração do limite ----------

    @Test
    void naoDeveAceitarLimiteZeroOuNegativo() {
        assertThrows(ValidacaoException.class, () -> restaurante.setLimitePedidos(0));
        assertThrows(ValidacaoException.class, () -> restaurante.setLimitePedidos(-1));
        assertEquals(LIMITE, restaurante.getLimitePedidos());
    }

    @Test
    void aumentarOLimiteDeveLiberarNovosPedidos() throws Exception {
        lotar();

        restaurante.setLimitePedidos(LIMITE + 1);

        assertFalse(restaurante.limiteAtingido());
        assertDoesNotThrow(() -> aguardandoAceite());
    }
}
