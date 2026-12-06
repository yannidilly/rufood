package com.rufood.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.rufood.exception.AcessoNegadoException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Cliente;
import com.rufood.model.Endereco;
import com.rufood.model.Motoboy;
import com.rufood.model.Pedido;
import com.rufood.model.Restaurante;

class CodigoEntregaServiceTest {

    private Restaurante restaurante;
    private Cliente cliente;
    private Cliente outroCliente;
    private Motoboy motoboy;


    private final CodigoEntregaService service = new CodigoEntregaService();
    private Pedido pedido;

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
        pedido = new Pedido(cliente, cliente.getEndereco(), restaurante);
    }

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
