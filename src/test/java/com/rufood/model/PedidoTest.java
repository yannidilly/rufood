package com.rufood.model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import com.rufood.exception.ItemInvalidoException;

class PedidoTest {
    private static final double TOLERANCIA = 0.0001;

    // a distância entre os dois é de 5 km, logo o frete é 5,00 + 1,50 * 5 = 12,50
    private static final Endereco ORIGEM = new Endereco(2, 3);
    private static final Endereco DESTINO = new Endereco(5, 1);
    private static final double FRETE = 12.50;

    // DOM-04: Produto ainda é um esqueleto (getPreco sempre devolve 0), por isso o preço é simulado aqui.
    // Quando o Produto real chegar, basta trocar o corpo deste método (e incluir o produto no cardápio
    // do restaurante usado pelos testes, porque o addItem vai passar a fazer essa verificação).
    private static Item item(double preco, int quantidade) {
        Produto produto = new Produto() {
            @Override
            public double getPreco() {
                return preco;
            }
        };
        return new Item(produto, quantidade);
    }

    // DOM-07: Cupom ainda é um esqueleto (getDesconto sempre devolve 0), por isso o desconto é simulado aqui.
    private static Cupom cupomComDesconto(double desconto) {
        return new Cupom() {
            @Override
            public double getDesconto() {
                return desconto;
            }
        };
    }

    private static Motoboy motoboyEm(Endereco endereco) {
        return new Motoboy("Motoboy", "motoboy@email.com", "senha", endereco, "11111111111", 5.0, 10, true);
    }

    private static Cliente clienteEm(Endereco endereco) {
        return new Cliente("Cliente", "cliente@email.com", "senha", endereco, "22222222222", 100.0);
    }

    private static Restaurante restauranteEm(Endereco endereco) {
        return new Restaurante("Restaurante", "restaurante@email.com", "senha", endereco, "33333333000133",
                "Caseira", 8, 22, true, 10);
    }

    private static Pedido pedidoComCupom(Cupom cupom) {
        return new Pedido(DESTINO, motoboyEm(ORIGEM), clienteEm(DESTINO), cupom, restauranteEm(ORIGEM));
    }

    private static Pedido pedidoSemCupom() {
        return pedidoComCupom(null);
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
    void totalDeveCobrarApenasATaxaFixaDeFreteNoMesmoEndereco() throws ItemInvalidoException {
        Pedido pedido = new Pedido(DESTINO, motoboyEm(DESTINO), clienteEm(DESTINO), null, restauranteEm(DESTINO));
        pedido.addItem(item(20.0, 1));

        assertEquals(25.0, pedido.getTotal(), TOLERANCIA);
    }

    // registra o comportamento atual: o endereço do restaurante não entra no cálculo do frete
    @Test
    void freteDeveUsarAsPosicoesDoMotoboyEDoCliente() {
        Pedido pedido = new Pedido(DESTINO, motoboyEm(ORIGEM), clienteEm(DESTINO), null,
                restauranteEm(new Endereco(100, 100)));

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

    // ---------- NÃO TESTADO: depende de outra branch ----------

    @Test
    @Disabled("Depende de DOM-04: addItem ainda não verifica o cardápio do restaurante")
    void deveLancarItemInvalidoQuandoProdutoNaoForDoRestaurante() {
        // assertThrows(ItemInvalidoException.class, () -> pedido.addItem(itemDeOutroRestaurante))
    }

    @Test
    @Disabled("Depende de DOM-04: addItem ainda não verifica o cardápio do restaurante")
    void itemInvalidoNaoDeveAlterarVolumeNemTotal() {
        // depois do ItemInvalidoException, getVolume e getTotal devem continuar iguais
    }

    @Test
    @Disabled("Depende de DOM-04: addItem ainda não verifica o cardápio do restaurante")
    void deveAdicionarItemComProdutoDoCardapioDoRestaurante() {
        // cadastrar um Produto real no cardápio do restaurante e adicionar ao pedido sem erro
    }

    @Test
    @Disabled("Depende de DOM-07: regras de desconto do cupom ainda serão refatoradas")
    void totalDeveSeguirAsRegrasDoCupomReal() {
        // trocar cupomComDesconto pelos cupons reais e cobrir desconto maior que o valor do pedido
    }
}
