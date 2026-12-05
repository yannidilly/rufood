package com.rufood.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.rufood.exception.AcessoNegadoException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Cliente;
import com.rufood.model.Endereco;
import com.rufood.model.Motoboy;
import com.rufood.model.Pedido;
import com.rufood.model.Restaurante;

class CodigoEntregaServiceTest {

    private final Restaurante restaurante = new Restaurante("Restaurante", "restaurante@email.com", "senha",
            new Endereco(0, 0), "33333333000133", "Caseira", 8, 22, true, 10);
    private final Cliente cliente = new Cliente("Ana", "ana@email.com", "senha", new Endereco(2, 1),
            "22222222222", 100.0);
    private final Cliente outroCliente = new Cliente("Bia", "bia@email.com", "senha", new Endereco(2, 1),
            "33333333333", 100.0);
    private final Motoboy motoboy = new Motoboy("Motoboy", "motoboy@email.com", "senha", new Endereco(1, 1),
            "11111111111", 5.0, 10, true);

    private final CodigoEntregaService service = new CodigoEntregaService();
    private final Pedido pedido = new Pedido(cliente, cliente.getEndereco(), restaurante);

    @Test
    void clienteDoPedidoDeveVerOCodigo() throws Exception {
        String codigo = service.exibirCodigoEntrega(cliente, pedido);

        assertTrue(codigo.matches("\\d{4}"));
        assertEquals(codigo, service.exibirCodigoEntrega(cliente, pedido));
    }

    @Test
    void apenasOClienteDoPedidoDeveVerOCodigo() {
        assertThrows(AcessoNegadoException.class, () -> service.exibirCodigoEntrega(outroCliente, pedido));
        assertThrows(AcessoNegadoException.class, () -> service.exibirCodigoEntrega(restaurante, pedido));
        assertThrows(AcessoNegadoException.class, () -> service.exibirCodigoEntrega(motoboy, pedido));
        assertThrows(AcessoNegadoException.class, () -> service.exibirCodigoEntrega(null, pedido));
    }

    @Test
    void naoDeveExibirSemPedido() {
        assertThrows(ValidacaoException.class, () -> service.exibirCodigoEntrega(cliente, null));
    }
}
