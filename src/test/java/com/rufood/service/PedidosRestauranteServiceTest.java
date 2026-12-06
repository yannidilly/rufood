/*
 * Autores
 * Bernardo Guimarães Paio Martins (202535042)
 * Davi Henrique Da Costa Santos (202565136AC)
 * Marcos César Castilhos Zamboni (202565192AB)
 * Diego Gilberto Marques (202565516B)
 * Mariana Silva Piffano (202565610C)
 * Yanni Abritta Brito Dilly (202565107AC)
 * Davi Reis Ciribelli (202465105A)
 */
package com.rufood.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.rufood.exception.ValidacaoException;
import com.rufood.model.Cliente;
import com.rufood.model.Endereco;
import com.rufood.model.Item;
import com.rufood.model.Motoboy;
import com.rufood.model.Pedido;
import com.rufood.model.Produto;
import com.rufood.model.Restaurante;
import com.rufood.model.StatusPedido;

class PedidosRestauranteServiceTest {
    @Test
    void priorizaPedidosQueAguardamAcaoEIgnoraRascunhosEOutrosRestaurantes() throws Exception {
        Endereco endereco = new Endereco(2, 3);
        Restaurante restaurante = restaurante(21, endereco);
        Restaurante mesmoRestaurante = restaurante(21, endereco);
        Restaurante outro = restaurante(22, endereco);
        Cliente cliente = new Cliente("Cliente", "c@example.com", "", endereco, "52998224725", 200);
        Motoboy motoboy = new Motoboy("Motoboy", "m@example.com", "", endereco, "11144477735", 5, 10, true);

        Pedido entregue = novoPedido(restaurante, endereco, cliente);
        entregue.confirmar(cliente, LocalDate.now());
        entregue.avancarPedido(restaurante);
        entregue.avancarPedido(restaurante);
        entregue.retirarPedido(motoboy);
        entregue.avancarPedido(cliente);

        Pedido emRetirada = novoPedido(restaurante, endereco, cliente);
        emRetirada.confirmar(cliente, LocalDate.now());
        emRetirada.avancarPedido(restaurante);
        emRetirada.avancarPedido(restaurante);

        Pedido aguardando = novoPedido(restaurante, endereco, cliente);
        aguardando.confirmar(cliente, LocalDate.now());
        Pedido emPreparo = novoPedido(restaurante, endereco, cliente);
        emPreparo.confirmar(cliente, LocalDate.now());
        emPreparo.avancarPedido(restaurante);

        Pedido alheio = novoPedido(outro, endereco, cliente);
        alheio.confirmar(cliente, LocalDate.now());
        Pedido rascunho = novoPedido(restaurante, endereco, cliente);

        List<Pedido> pedidos = List.of(entregue, alheio, emRetirada, rascunho, aguardando, emPreparo);
        List<Pedido> listados = new PedidosRestauranteService().listar(mesmoRestaurante, pedidos);

        assertEquals(List.of(aguardando, emPreparo, entregue, emRetirada), listados);
        assertEquals(StatusPedido.ENTREGUE, listados.get(2).getStatus());
    }

    @Test
    void aceitarEhRecusarPassamPelasRegrasDoPedido() throws Exception {
        Endereco endereco = new Endereco(2, 3);
        Restaurante restaurante = restaurante(23, endereco);
        Cliente cliente = new Cliente("Cliente", "c@example.com", "", endereco, "52998224725", 200);
        PedidosRestauranteService servico = new PedidosRestauranteService();

        Pedido aceito = novoPedido(restaurante, endereco, cliente);
        aceito.confirmar(cliente, LocalDate.now());
        Pedido recusado = novoPedido(restaurante, endereco, cliente);
        recusado.confirmar(cliente, LocalDate.now());
        double saldoAposConfirmar = cliente.getSaldo();

        servico.aceitar(restaurante, aceito);
        servico.recusar(restaurante, recusado);

        assertEquals(StatusPedido.EM_PREPARO, aceito.getStatus());
        assertEquals(StatusPedido.CANCELADO, recusado.getStatus());
        // Só o pedido recusado devolve o valor: o aceito continua pago
        assertEquals(saldoAposConfirmar + recusado.getValorCobrado(), cliente.getSaldo(), 0.0001);
    }

    @Test
    void deveMarcarPedidoEmPreparoComoProntoParaRetirada() throws Exception {
        Endereco endereco = new Endereco(2, 3);
        Restaurante restaurante = restaurante(25, endereco);
        Cliente cliente = new Cliente("Cliente", "c25@example.com", "", endereco, "52998224725", 200);
        PedidosRestauranteService servico = new PedidosRestauranteService();

        Pedido pedido = novoPedido(restaurante, endereco, cliente);
        pedido.confirmar(cliente, LocalDate.now());
        servico.aceitar(restaurante, pedido);
        servico.marcarProntoParaRetirada(restaurante, pedido);

        assertEquals(StatusPedido.AGUARDANDO_RETIRADA, pedido.getStatus());
        assertThrows(ValidacaoException.class, () -> servico.marcarProntoParaRetirada(restaurante, pedido));
    }

    @Test
    void acoesSemRestauranteOuPedidoDevemSerRecusadas() throws Exception {
        PedidosRestauranteService servico = new PedidosRestauranteService();
        Restaurante restaurante = restaurante(24, new Endereco(2, 3));

        assertThrows(ValidacaoException.class, () -> servico.aceitar(null, null));
        assertThrows(ValidacaoException.class, () -> servico.recusar(restaurante, null));
    }

    private Restaurante restaurante(int id, Endereco endereco) throws ValidacaoException {
        return new Restaurante(id, "Restaurante " + id, "r" + id + "@example.com", "", endereco,
                "11222333000181", "Variada", 8, 20, true, 10);
    }

    private Pedido novoPedido(Restaurante restaurante, Endereco endereco, Cliente cliente) throws Exception {
        if (restaurante.getCardapio().isEmpty()) {
            restaurante.adicionarSecao("Combos");
            restaurante.adicionarProduto("Combos", new Produto("Combo", "Descrição", 20, true, false));
        }
        Produto produto = restaurante.getCardapio().getFirst().getProdutos().getFirst();
        Pedido pedido = new Pedido(cliente, endereco, restaurante);
        pedido.addItem(new Item(produto, 1));
        return pedido;
    }
}
