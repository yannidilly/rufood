package com.rufood.model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.rufood.exception.AdicaoItemNegadaException;
import com.rufood.exception.AlteracaoPedidoNegadaException;
import com.rufood.exception.AvancoStatusNegadoException;
import com.rufood.exception.CupomInvalidoException;
import com.rufood.exception.ItemInvalidoException;
import com.rufood.exception.RecusaDoPedidoNegadaException;
import com.rufood.exception.RufoodException;
import com.rufood.exception.ValidacaoException;

class PedidoTest {
    private static final double TOLERANCIA = 0.0001;

    // frete = restaurante (ORIGEM) até o endereço de entrega (DESTINO): 5 km, logo 5,00 + 1,50 * 5 = 12,50
    private static final Endereco ORIGEM = new Endereco(2, 3);
    private static final Endereco DESTINO = new Endereco(5, 1);
    // endereço distante, usado para garantir que a posição do motoboy não entra no frete
    private static final Endereco LONGE = new Endereco(100, 100);
    private static final double FRETE = 12.50;

    // O cliente só pede o que está no cardápio: o item é montado com um produto cadastrado no cardápio
    // do restaurante (seção "Pratos"). Cada preço vira um produto ("Produto 10.0"), criado na primeira vez.
    private static Item item(Restaurante restaurante, double preco, int quantidade) {
        String nome = "Produto " + preco;
        try {
            Produto produto = doCardapio(restaurante, nome);
            if (produto == null) {
                produto = new Produto(nome, "Produto de teste", preco, true, false);
                restaurante.adicionarProduto("Pratos", produto);
            }
            return new Item(produto, quantidade);
        } catch (ValidacaoException e) {
            throw new IllegalStateException(e);
        }
    }

    private Item item(double preco, int quantidade) {
        return item(restaurante, preco, quantidade);
    }

    private static Produto doCardapio(Restaurante restaurante, String nome) {
        for (Secao secao : restaurante.getCardapio()) {
            for (Produto produto : secao.getProdutos()) {
                if (produto.getNome().equals(nome)) {
                    return produto;
                }
            }
        }
        return null;
    }

    // Cupom de teste com desconto arbitrário para verificar o limite não-negativo de Pedido.getTotal().
    private static Cupom cupomComDesconto(double desconto) {
        try {
            return new Cupom("TESTE", "1", LocalDate.now().plusDays(1)) {
                @Override
                public BigDecimal calcularDesconto(BigDecimal subtotal) {
                    return BigDecimal.valueOf(desconto);
                }

                @Override
                public String getTipo() {
                    return "TESTE";
                }

                @Override
                public BigDecimal getValor() {
                    return BigDecimal.valueOf(desconto);
                }
            };
        } catch (CupomInvalidoException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Motoboy motoboyEm(Endereco endereco) {
        try {
            return new Motoboy("Motoboy", "motoboy@email.com", "senha", endereco, "11144477735", 5.0, 10, true);
        } catch (ValidacaoException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Cliente clienteEm(Endereco endereco) {
        try {
            return new Cliente("Cliente", "cliente@email.com", "senha", endereco, "52998224725", 100.0);
        } catch (ValidacaoException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Restaurante restauranteEm(Endereco endereco) {
        try {
            return new Restaurante("Restaurante", "restaurante@email.com", "senha", endereco, "11222333000181",
                    "Caseira", 8, 22, true, 10);
        } catch (ValidacaoException e) {
            throw new IllegalStateException(e);
        }
    }

    private final Restaurante restaurante = restauranteEm(ORIGEM);
    private final Restaurante outroRestaurante = restauranteEm(ORIGEM);
    private final Cliente cliente = clienteEm(DESTINO);
    private final Motoboy motoboy = motoboyEm(LONGE);

    private static Produto produto(String nome, boolean disponivel) {
        try {
            return new Produto(nome, "Produto de teste", 10.0, disponivel, false);
        } catch (ValidacaoException e) {
            throw new IllegalStateException(e);
        }
    }

    // cria a seção usada por item() e cadastra um produto indisponível
    private static Restaurante comCardapio(Restaurante restaurante) throws ValidacaoException {
        restaurante.adicionarSecao("Pratos");
        restaurante.adicionarProduto("Pratos", produto("Esgotado", false));
        return restaurante;
    }

    @BeforeEach
    void setUp() throws ValidacaoException {
        comCardapio(restaurante);
    }

    private Pedido pedidoComCupom(Cupom cupom) {
        Pedido pedido = new Pedido(cliente, DESTINO, restaurante);
        pedido.setCupom(cupom);
        return pedido;
    }

    private Pedido pedidoSemCupom() {
        return new Pedido(cliente, DESTINO, restaurante);
    }

    private Pedido pedidoComItem() throws ItemInvalidoException {
        Pedido pedido = pedidoSemCupom();
        pedido.addItem(item(10.0, 1));
        return pedido;
    }

    private Pedido aguardandoAceite() throws ItemInvalidoException, RufoodException {
        Pedido pedido = pedidoComItem();
        pedido.confirmar(cliente, LocalDate.now());
        return pedido;
    }

    private Pedido emPreparo() throws ItemInvalidoException, RufoodException {
        Pedido pedido = aguardandoAceite();
        pedido.avancarPedido(restaurante);
        return pedido;
    }

    private Pedido aguardandoRetirada() throws ItemInvalidoException, RufoodException {
        Pedido pedido = emPreparo();
        pedido.avancarPedido(restaurante);
        return pedido;
    }

    private Pedido emEntrega() throws ItemInvalidoException, RufoodException {
        Pedido pedido = aguardandoRetirada();
        pedido.retirarPedido(motoboy);
        return pedido;
    }

    // ---------- addItem ----------

    @Test
    void deveAdicionarItemSemLancarErro() {
        Pedido pedido = pedidoSemCupom();

        assertDoesNotThrow(() -> pedido.addItem(item(10.0, 1)));
        assertEquals(1, pedido.getVolume());
    }

    @Test
    void itensDeUmPedidoNaoDevemAparecerEmOutro() throws ItemInvalidoException {
        Pedido pedido = pedidoSemCupom();
        Pedido outroPedido = pedidoSemCupom();

        pedido.addItem(item(10.0, 2));

        assertEquals(2, pedido.getVolume());
        assertEquals(0, outroPedido.getVolume());
    }

    // ---------- getVolume ----------

    @Test
    void volumeDeveSerZeroSemItens() {
        assertEquals(0, pedidoSemCupom().getVolume());
    }

    @Test
    void volumeDeveSerAQuantidadeDoItem() throws ItemInvalidoException {
        Pedido pedido = pedidoSemCupom();
        pedido.addItem(item(10.0, 3));

        assertEquals(3, pedido.getVolume());
    }

    @Test
    void volumeDeveSomarAsQuantidadesDeTodosOsItens() throws ItemInvalidoException {
        Pedido pedido = pedidoSemCupom();
        pedido.addItem(item(10.0, 3));
        pedido.addItem(item(5.0, 1));
        pedido.addItem(item(2.0, 4));

        assertEquals(8, pedido.getVolume());
    }

    // ---------- getTotal ----------

    @Test
    void totalSemItensDeveSerApenasOFrete() {
        assertEquals(FRETE, pedidoSemCupom().getTotal(), TOLERANCIA);
    }

    @Test
    void totalDeveSomarItemEFrete() throws ItemInvalidoException {
        Pedido pedido = pedidoSemCupom();
        pedido.addItem(item(20.0, 2));

        assertEquals(40.0 + FRETE, pedido.getTotal(), TOLERANCIA);
    }

    @Test
    void totalDeveSomarTodosOsItensEFrete() throws ItemInvalidoException {
        Pedido pedido = pedidoSemCupom();
        pedido.addItem(item(20.0, 2));
        pedido.addItem(item(7.50, 1));
        pedido.addItem(item(3.25, 4));

        assertEquals(60.50 + FRETE, pedido.getTotal(), TOLERANCIA);
    }

    @Test
    void totalDeveCobrarApenasATaxaFixaDeFreteNoMesmoEndereco() throws ItemInvalidoException, ValidacaoException {
        Restaurante vizinho = comCardapio(restauranteEm(DESTINO));
        Pedido pedido = new Pedido(cliente, DESTINO, vizinho);
        pedido.addItem(item(vizinho, 20.0, 1));

        assertEquals(25.0, pedido.getTotal(), TOLERANCIA);
    }

    @Test
    void freteDeveIrDoRestauranteAteOEnderecoDeEntrega() {
        Pedido pedido = new Pedido(cliente, DESTINO, restauranteEm(ORIGEM));

        assertEquals(FRETE, pedido.getTotal(), TOLERANCIA);
    }

    @Test
    void freteNaoDeveMudarQuandoOMotoboyRetiraOPedido() throws ItemInvalidoException, RufoodException {
        Pedido pedido = aguardandoRetirada();
        double antes = pedido.getTotal();

        pedido.retirarPedido(motoboyEm(LONGE));

        assertEquals(antes, pedido.getTotal(), TOLERANCIA);
    }

    @Test
    void cupomNuloDeveSerAceitoEnquantoPreenche() {
        Pedido pedido = pedidoComCupom(cupomComDesconto(10.0));

        pedido.setCupom(null);

        assertEquals(FRETE, pedido.getTotal(), TOLERANCIA);
    }

    @Test
    void totalDeveDescontarOCupom() throws ItemInvalidoException {
        Pedido pedido = pedidoComCupom(cupomComDesconto(10.0));
        pedido.addItem(item(20.0, 2));

        assertEquals(40.0 + FRETE - 10.0, pedido.getTotal(), TOLERANCIA);
    }

    @Test
    void cupomSemDescontoNaoDeveAlterarOTotal() throws ItemInvalidoException {
        Pedido pedido = pedidoComCupom(cupomComDesconto(0.0));
        pedido.addItem(item(20.0, 2));

        assertEquals(40.0 + FRETE, pedido.getTotal(), TOLERANCIA);
    }

    @Test
    void consultarTotalEVolumeNaoDeveAlterarOPedido() throws ItemInvalidoException {
        Pedido pedido = pedidoComCupom(cupomComDesconto(10.0));
        pedido.addItem(item(20.0, 2));

        pedido.getTotal();
        pedido.getVolume();

        assertEquals(40.0 + FRETE - 10.0, pedido.getTotal(), TOLERANCIA);
        assertEquals(2, pedido.getVolume());
    }

    @Test
    void totalDeveSerZeroQuandoDescontoForMaiorQueItensEFrete() throws ItemInvalidoException {
        Pedido pedido = pedidoComCupom(cupomComDesconto(100.0));
        pedido.addItem(item(20.0, 1));

        assertEquals(0.0, pedido.getTotal(), TOLERANCIA);
    }

    @Test
    void totalDeveSerZeroQuandoDescontoForIgualAItensEFrete() throws ItemInvalidoException {
        Pedido pedido = pedidoComCupom(cupomComDesconto(20.0 + FRETE));
        pedido.addItem(item(20.0, 1));

        assertEquals(0.0, pedido.getTotal(), TOLERANCIA);
    }

    @Test
    void totalDeveDescontarCupomMaiorQueOsItensMasMenorQueItensEFrete() throws ItemInvalidoException {
        Pedido pedido = pedidoComCupom(cupomComDesconto(25.0));
        pedido.addItem(item(20.0, 1));

        assertEquals(20.0 + FRETE - 25.0, pedido.getTotal(), TOLERANCIA);
    }

    // ---------- fluxo do pedido ----------

    @Test
    void pedidoNovoDeveComecarPreenchendoESemMotoboy() {
        Pedido pedido = pedidoSemCupom();

        assertEquals(StatusPedido.PREENCHENDO_PEDIDO, pedido.getStatus());
        assertNull(pedido.getMotoboy());
    }

    @Test
    void devePercorrerOFluxoCompletoAteEntregue() throws ItemInvalidoException, RufoodException {
        Pedido pedido = pedidoComItem();

        pedido.confirmar(cliente, LocalDate.now());
        assertEquals(StatusPedido.AGUARDANDO_ACEITE, pedido.getStatus());

        pedido.avancarPedido(restaurante);
        assertEquals(StatusPedido.EM_PREPARO, pedido.getStatus());

        pedido.avancarPedido(restaurante);
        assertEquals(StatusPedido.AGUARDANDO_RETIRADA, pedido.getStatus());

        pedido.retirarPedido(motoboy);
        assertEquals(StatusPedido.EM_ENTREGA, pedido.getStatus());
        assertSame(motoboy, pedido.getMotoboy());

        pedido.avancarPedido(cliente);
        assertEquals(StatusPedido.ENTREGUE, pedido.getStatus());
    }

    @Test
    void naoDeveEnviarPedidoVazio() throws RufoodException {
        Pedido pedido = pedidoSemCupom();

        AvancoStatusNegadoException erro = assertThrows(AvancoStatusNegadoException.class,
                () -> pedido.avancarPedido(cliente));
        assertEquals("Não é permitido avançar o status com a lista de itens vazia", erro.getMessage());
        assertEquals(StatusPedido.PREENCHENDO_PEDIDO, pedido.getStatus());
    }

    @Test
    void pedidosDiferentesDevemTerSituacoesIndependentes() throws ItemInvalidoException, RufoodException {
        Pedido enviado = aguardandoAceite();
        Pedido naoEnviado = pedidoComItem();

        assertEquals(StatusPedido.AGUARDANDO_ACEITE, enviado.getStatus());
        assertEquals(StatusPedido.PREENCHENDO_PEDIDO, naoEnviado.getStatus());
    }

    // ---------- alterações depois do envio ----------

    @Test
    void naoDeveAdicionarItemDepoisDoEnvio() throws ItemInvalidoException, RufoodException {
        Pedido pedido = aguardandoAceite();

        AdicaoItemNegadaException erro = assertThrows(AdicaoItemNegadaException.class,
                () -> pedido.addItem(item(5.0, 2)));
        assertEquals("Não é permitido adicionar um item a um pedido que já foi enviado para o restaurante",
                erro.getMessage());
        assertEquals(1, pedido.getVolume());
    }

    @Test
    void naoDeveAlterarCupomDepoisDoEnvio() throws ItemInvalidoException, RufoodException {
        Pedido pedido = aguardandoAceite();
        double antes = pedido.getTotal();

        AlteracaoPedidoNegadaException erro = assertThrows(AlteracaoPedidoNegadaException.class,
                () -> pedido.setCupom(cupomComDesconto(5.0)));
        assertEquals("Não é permitido alterar o cupom de um pedido que já foi enviado para o restaurante",
                erro.getMessage());
        assertEquals(antes, pedido.getTotal(), TOLERANCIA);
    }

    // ---------- restaurante ----------

    @Test
    void outroRestauranteNaoDeveAceitarOPedido() throws ItemInvalidoException, RufoodException {
        Pedido pedido = aguardandoAceite();

        AvancoStatusNegadoException erro = assertThrows(AvancoStatusNegadoException.class,
                () -> pedido.avancarPedido(outroRestaurante));
        assertEquals("Esse restaurante não está autorizado a avançar esse pedido", erro.getMessage());
        assertEquals(StatusPedido.AGUARDANDO_ACEITE, pedido.getStatus());
    }

    @Test
    void outroRestauranteNaoDeveFinalizarOPreparo() throws ItemInvalidoException, RufoodException {
        Pedido pedido = emPreparo();

        assertThrows(AvancoStatusNegadoException.class, () -> pedido.avancarPedido(outroRestaurante));
        assertEquals(StatusPedido.EM_PREPARO, pedido.getStatus());
    }

    @Test
    void restauranteDoPedidoDeveRecusarPedido() throws ItemInvalidoException, RufoodException {
        Pedido pedido = aguardandoAceite();

        pedido.recusarPedido(restaurante);

        assertEquals(StatusPedido.CANCELADO, pedido.getStatus());
    }

    @Test
    void outroRestauranteNaoDeveRecusarPedido() throws ItemInvalidoException, RufoodException {
        Pedido pedido = aguardandoAceite();

        AvancoStatusNegadoException erro = assertThrows(AvancoStatusNegadoException.class,
                () -> pedido.recusarPedido(outroRestaurante));
        assertEquals("Esse usuário não está autorizado a cancelar esse pedido", erro.getMessage());
        assertEquals(StatusPedido.AGUARDANDO_ACEITE, pedido.getStatus());
    }

    @Test
    void naoDeveRecusarPedidoEmPreparo() throws ItemInvalidoException, RufoodException {
        Pedido pedido = emPreparo();

        assertThrows(RecusaDoPedidoNegadaException.class, () -> pedido.recusarPedido(restaurante));
        assertEquals(StatusPedido.EM_PREPARO, pedido.getStatus());
    }

    @Test
    void clienteNaoDeveAceitarOProprioPedido() throws ItemInvalidoException, RufoodException {
        Pedido pedido = aguardandoAceite();

        assertThrows(AvancoStatusNegadoException.class, () -> pedido.avancarPedido(cliente));
        assertEquals(StatusPedido.AGUARDANDO_ACEITE, pedido.getStatus());
    }

    // ---------- REST-05: aceitar e recusar ----------

    @Test
    void aceitarPedidoDeveColocarEmPreparo() throws ItemInvalidoException, RufoodException {
        Pedido pedido = aguardandoAceite();

        pedido.aceitarPedido(restaurante);

        assertEquals(StatusPedido.EM_PREPARO, pedido.getStatus());
    }

    @Test
    void outroRestauranteNaoDeveAceitarPeloAceitePedido() throws ItemInvalidoException, RufoodException {
        Pedido pedido = aguardandoAceite();

        AvancoStatusNegadoException erro = assertThrows(AvancoStatusNegadoException.class,
                () -> pedido.aceitarPedido(outroRestaurante));
        assertEquals("Esse usuário não está autorizado a aceitar esse pedido", erro.getMessage());
        assertEquals(StatusPedido.AGUARDANDO_ACEITE, pedido.getStatus());
    }

    @Test
    void naoDeveAceitarPedidoJaEmPreparo() throws ItemInvalidoException, RufoodException {
        Pedido pedido = emPreparo();

        assertThrows(AvancoStatusNegadoException.class, () -> pedido.aceitarPedido(restaurante));
        assertEquals(StatusPedido.EM_PREPARO, pedido.getStatus());
    }

    @Test
    void recusarPedidoDeveDevolverOValorCobradoAoSaldo() throws ItemInvalidoException, RufoodException {
        double saldoInicial = cliente.getSaldo();
        Pedido pedido = aguardandoAceite();
        assertEquals(saldoInicial - pedido.getTotal(), cliente.getSaldo(), TOLERANCIA);

        pedido.recusarPedido(restaurante);

        assertEquals(StatusPedido.CANCELADO, pedido.getStatus());
        assertEquals(saldoInicial, cliente.getSaldo(), TOLERANCIA);
        assertEquals(pedido.getTotal(), pedido.getValorCobrado(), TOLERANCIA);
    }

    @Test
    void recusarPedidoComCupomDeveDevolverSoOValorPago() throws ItemInvalidoException, RufoodException {
        double saldoInicial = cliente.getSaldo();
        Pedido pedido = pedidoComItem();
        // o cupom precisa ser do restaurante do pedido para passar na confirmação
        pedido.setCupom(new CupomFixo("TESTE", String.valueOf(restaurante.getId()),
                LocalDate.now().plusDays(1), new BigDecimal("5.00")));
        pedido.confirmar(cliente, LocalDate.now());

        pedido.recusarPedido(restaurante);

        assertEquals(saldoInicial, cliente.getSaldo(), TOLERANCIA);
    }

    @Test
    void recusaNegadaNaoDeveAlterarOSaldo() throws ItemInvalidoException, RufoodException {
        Pedido pedido = emPreparo();
        double saldoAntes = cliente.getSaldo();

        assertThrows(RecusaDoPedidoNegadaException.class, () -> pedido.recusarPedido(restaurante));
        assertEquals(saldoAntes, cliente.getSaldo(), TOLERANCIA);
        assertEquals(StatusPedido.EM_PREPARO, pedido.getStatus());
    }

    @Test
    void outroRestauranteNaoDeveRecusarNemDevolverSaldo() throws ItemInvalidoException, RufoodException {
        Pedido pedido = aguardandoAceite();
        double saldoAntes = cliente.getSaldo();

        assertThrows(AvancoStatusNegadoException.class, () -> pedido.recusarPedido(outroRestaurante));
        assertEquals(saldoAntes, cliente.getSaldo(), TOLERANCIA);
        assertEquals(StatusPedido.AGUARDANDO_ACEITE, pedido.getStatus());
    }

    // ---------- motoboy ----------

    @Test
    void naoDeveSairParaEntregaSemRetirarPedido() throws ItemInvalidoException, RufoodException {
        Pedido pedido = aguardandoRetirada();

        AvancoStatusNegadoException erro = assertThrows(AvancoStatusNegadoException.class,
                () -> pedido.avancarPedido(motoboy));
        assertEquals("Não é permitido retirar o pedido sem um motoboy, utilize retirarPedido()", erro.getMessage());
        assertEquals(StatusPedido.AGUARDANDO_RETIRADA, pedido.getStatus());
        assertNull(pedido.getMotoboy());
    }

    @Test
    void motoboyNaoDeveRetirarPedidoAindaEmPreparo() throws ItemInvalidoException, RufoodException {
        Pedido pedido = emPreparo();

        assertThrows(AvancoStatusNegadoException.class, () -> pedido.retirarPedido(motoboy));
        assertEquals(StatusPedido.EM_PREPARO, pedido.getStatus());
        assertNull(pedido.getMotoboy());
    }

    @Test
    void outroMotoboyNaoDeveRetirarPedidoJaRetirado() throws ItemInvalidoException, RufoodException {
        Pedido pedido = emEntrega();
        Motoboy outroMotoboy = motoboyEm(ORIGEM);

        assertThrows(AvancoStatusNegadoException.class, () -> pedido.retirarPedido(outroMotoboy));
        assertSame(motoboy, pedido.getMotoboy());
    }

    @Test
    void motoboyNaoDeveConfirmarAEntrega() throws ItemInvalidoException, RufoodException {
        Pedido pedido = emEntrega();

        assertThrows(AvancoStatusNegadoException.class, () -> pedido.avancarPedido(motoboy));
        assertEquals(StatusPedido.EM_ENTREGA, pedido.getStatus());
    }

    // ---------- validação do cardápio no addItem ----------

    @Test
    void deveAdicionarItemComProdutoDoCardapioDoRestaurante() {
        Pedido pedido = pedidoSemCupom();

        assertDoesNotThrow(() -> pedido.addItem(item(10.0, 2)));
        assertEquals(2, pedido.getVolume());
    }

    @Test
    void naoDeveAceitarProdutoDeOutroRestaurante() throws ValidacaoException {
        Pedido pedidoDoBar = pedidoSemCupom();
        Restaurante padaria = comCardapio(restauranteEm(ORIGEM));

        assertThrows(ItemInvalidoException.class, () -> pedidoDoBar.addItem(item(padaria, 10.0, 1)));
        assertEquals(0, pedidoDoBar.getVolume());
    }

    @Test
    void naoDeveAceitarProdutoDeOutroRestauranteMesmoComNomeIgual() throws ValidacaoException {
        Pedido pedidoDoBar = pedidoSemCupom();
        Restaurante padaria = comCardapio(restauranteEm(ORIGEM));
        item(10.0, 1); // o bar também tem um "Produto 10.0" no cardápio

        assertThrows(ItemInvalidoException.class, () -> pedidoDoBar.addItem(item(padaria, 10.0, 1)));
    }

    @Test
    void deveLancarItemInvalidoQuandoProdutoNaoEstiverEmNenhumCardapio() {
        Pedido pedido = pedidoSemCupom();

        assertThrows(ItemInvalidoException.class, () -> pedido.addItem(new Item(produto("Pizza", true), 1)));
    }

    @Test
    void deveLancarItemInvalidoQuandoProdutoEstiverIndisponivelNoCardapio() {
        Pedido pedido = pedidoSemCupom();
        Produto esgotado = doCardapio(restaurante, "Esgotado");

        assertThrows(ItemInvalidoException.class, () -> pedido.addItem(new Item(esgotado, 1)));
    }

    @Test
    void itemInvalidoNaoDeveAlterarVolumeNemTotal() throws ItemInvalidoException {
        Pedido pedido = pedidoComItem();
        double totalAntes = pedido.getTotal();

        assertThrows(ItemInvalidoException.class, () -> pedido.addItem(new Item(produto("Pizza", true), 3)));
        assertEquals(1, pedido.getVolume());
        assertEquals(totalAntes, pedido.getTotal(), TOLERANCIA);
    }

    @Test
    void naoDeveAdicionarItemNulo() {
        Pedido pedido = pedidoSemCupom();

        assertThrows(AdicaoItemNegadaException.class, () -> pedido.addItem(null));
        assertEquals(0, pedido.getVolume());
    }

    // ---------- regras dos cupons reais ----------

    @Test
    void totalDeveSeguirAsRegrasDoCupomReal() throws ItemInvalidoException, CupomInvalidoException {
        LocalDate amanha = LocalDate.now().plusDays(1);
        Pedido pedidoFixo = pedidoComCupom(new CupomFixo("FIXO15", "1", amanha, BigDecimal.valueOf(15.0)));
        pedidoFixo.addItem(item(20.0, 2)); // subtotal 40, desconto 15 -> 25 + frete
        assertEquals(25.0 + FRETE, pedidoFixo.getTotal(), TOLERANCIA);

        Pedido pedidoFixoLimitado = pedidoComCupom(new CupomFixo("FIXO100", "1", amanha, BigDecimal.valueOf(100.0)));
        pedidoFixoLimitado.addItem(item(20.0, 1)); // desconto limitado ao subtotal (20) -> 0 + frete
        assertEquals(FRETE, pedidoFixoLimitado.getTotal(), TOLERANCIA);

        Pedido pedidoPercentual = pedidoComCupom(new CupomPercentual("DEZ10", "1", amanha, BigDecimal.valueOf(10)));
        pedidoPercentual.addItem(item(25.0, 2)); // subtotal 50, desconto 5 -> 45 + frete
        assertEquals(45.0 + FRETE, pedidoPercentual.getTotal(), TOLERANCIA);
    }
}
