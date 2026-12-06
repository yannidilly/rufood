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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

class PedidosClienteServiceTest {

    private final PedidosClienteService service = new PedidosClienteService();

    @Test
    void deveOrdenarComPedidosQueAguardamAcaoPrimeiroEFiltrarPorCliente() throws Exception {
        Cliente cliente = new Cliente("Ana", "ana@rufood.com", "123",
                new Endereco(1, 2), "52998224725", 500.0);
        Cliente outroCliente = new Cliente("João", "joao@rufood.com", "123",
                new Endereco(3, 4), "11144477735", 500.0);
        Restaurante restaurante = new Restaurante("Cantina", "cantina@rufood.com", "123",
                new Endereco(2, 3), "11222333000181", "Caseira", 10, 22, true, 10);
        Produto prato = new Produto("PF", "Arroz e feijão", 20.0, true, false);
        restaurante.adicionarSecao("Pratos");
        restaurante.adicionarProduto("Pratos", prato);
        Motoboy motoboy = new Motoboy("Beto", "beto@rufood.com", "123",
                new Endereco(4, 5), "11144477735", 5.0, 10, true);

        // Pedido finalizado (ENTREGUE)
        Pedido entregue = new Pedido(cliente, cliente.getEndereco(), restaurante);
        entregue.addItem(new Item(prato, 1));
        entregue.confirmar(cliente, LocalDate.now());
        entregue.avancarPedido(restaurante);
        entregue.avancarPedido(restaurante);
        entregue.retirarPedido(motoboy);
        entregue.avancarPedido(cliente);

        // Pedido aguardando aceite do restaurante
        Pedido aguardandoRestaurante = new Pedido(cliente, cliente.getEndereco(), restaurante);
        aguardandoRestaurante.addItem(new Item(prato, 1));
        aguardandoRestaurante.confirmar(cliente, LocalDate.now());

        // Pedido em montagem pelo cliente
        Pedido preenchendo = new Pedido(cliente, cliente.getEndereco(), restaurante);
        preenchendo.addItem(new Item(prato, 1));

        // Pedido em entrega (aguarda ação do cliente: código de entrega)
        Pedido emEntrega = new Pedido(cliente, cliente.getEndereco(), restaurante);
        emEntrega.addItem(new Item(prato, 1));
        emEntrega.confirmar(cliente, LocalDate.now());
        emEntrega.avancarPedido(restaurante);
        emEntrega.avancarPedido(restaurante);
        emEntrega.retirarPedido(motoboy);

        // Pedido de outro cliente (não deve aparecer)
        Pedido deOutro = new Pedido(outroCliente, outroCliente.getEndereco(), restaurante);
        deOutro.addItem(new Item(prato, 1));
        deOutro.confirmar(outroCliente, LocalDate.now());

        List<Pedido> listados = service.listar(
                cliente, List.of(entregue, aguardandoRestaurante, preenchendo, emEntrega, deOutro));

        assertEquals(4, listados.size());
        assertEquals(StatusPedido.EM_ENTREGA, listados.get(0).getStatus());
        assertEquals(StatusPedido.PREENCHENDO_PEDIDO, listados.get(1).getStatus());
        assertEquals(StatusPedido.AGUARDANDO_ACEITE, listados.get(2).getStatus());
        assertEquals(StatusPedido.ENTREGUE, listados.get(3).getStatus());

        assertTrue(service.aguardaAcaoCliente(emEntrega));
        assertTrue(service.aguardaAcaoCliente(preenchendo));
        assertFalse(service.aguardaAcaoCliente(aguardandoRestaurante));
        assertFalse(service.aguardaAcaoCliente(entregue));
    }

    @Test
    void deveRejeitarUsuarioQueNaoEhCliente() throws ValidacaoException {
        Restaurante restaurante = new Restaurante("Cantina", "cantina@rufood.com", "123",
                new Endereco(2, 3), "11222333000181", "Caseira", 10, 22, true, 10);

        assertThrows(ValidacaoException.class, () -> service.listar(restaurante, List.of()));
    }
}
