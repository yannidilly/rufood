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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.rufood.exception.CodigoEntregaInvalidoException;
import com.rufood.exception.ItemInvalidoException;
import com.rufood.exception.PersistenciaException;
import com.rufood.exception.RufoodException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Avaliacao;
import com.rufood.model.Cliente;
import com.rufood.model.Endereco;
import com.rufood.model.Item;
import com.rufood.model.Motoboy;
import com.rufood.model.Pedido;
import com.rufood.model.Produto;
import com.rufood.model.Restaurante;
import com.rufood.model.StatusPedido;
import com.rufood.repository.Repositorio;
import com.rufood.service.MotoboyService.PedidoDisponivel;

class MotoboyServiceTest {

    private static final Endereco ORIGEM = new Endereco(0, 0);
    private static final Endereco DESTINO_4KM = new Endereco(2, 2); // |2-0| + |2-0| = 4 km -> frete 11.00
    private static final Endereco DESTINO_2KM = new Endereco(1, 1); // |1-0| + |1-0| = 2 km -> frete 8.00
    private static final Endereco DESTINO_1KM = new Endereco(1, 0); // |1-0| + |0-0| = 1 km -> frete 6.50

    private MotoboyService service;
    private Cliente cliente;
    private Restaurante restaurante;
    private Produto produto;

    @BeforeEach
    void setUp() throws ValidacaoException {
        service = new MotoboyService();
        cliente = new Cliente("Cliente Teste", "cliente@rufood.com", "senha123", DESTINO_4KM, "52998224725", 1000.0);
        restaurante = new Restaurante("Restaurante Central", "rest@rufood.com", "senha123", ORIGEM,
                "11222333000181", "Caseira", 8, 22, true, 10);
        restaurante.adicionarSecao("Pratos");
        produto = new Produto("Prato Feito", "Arroz, feijão e bife", 25.0, true, false);
        restaurante.adicionarProduto("Pratos", produto);
    }

    private Motoboy criarMotoboy(boolean disponivel, double freteMinimo, int volumeMaximo) throws ValidacaoException {
        return new Motoboy("Carlos Motoboy", "carlos@rufood.com", "senha123", ORIGEM, "11144477735",
                freteMinimo, volumeMaximo, disponivel);
    }

    private Pedido criarPedidoPreenchendo(Endereco destino, int quantidade) throws RufoodException, ItemInvalidoException {
        Pedido pedido = new Pedido(cliente, destino, restaurante);
        pedido.addItem(new Item(produto, quantidade));
        return pedido;
    }

    private Pedido criarPedidoAguardandoAceite(Endereco destino, int quantidade)
            throws RufoodException, ItemInvalidoException {
        Pedido pedido = criarPedidoPreenchendo(destino, quantidade);
        pedido.confirmar(cliente, LocalDate.now());
        return pedido;
    }

    private Pedido criarPedidoEmPreparo(Endereco destino, int quantidade)
            throws RufoodException, ItemInvalidoException {
        Pedido pedido = criarPedidoAguardandoAceite(destino, quantidade);
        pedido.avancarPedido(restaurante);
        return pedido;
    }

    private Pedido criarPedidoAguardandoRetirada(Endereco destino, int quantidade)
            throws RufoodException, ItemInvalidoException {
        Pedido pedido = criarPedidoEmPreparo(destino, quantidade);
        pedido.avancarPedido(restaurante);
        return pedido;
    }

    private Pedido criarPedidoEmEntrega(Endereco destino, int quantidade, Motoboy entregador)
            throws RufoodException, ItemInvalidoException {
        Pedido pedido = criarPedidoAguardandoRetirada(destino, quantidade);
        pedido.retirarPedido(entregador);
        return pedido;
    }

    private Pedido criarPedidoEntregue(Endereco destino, int quantidade, Motoboy entregador)
            throws RufoodException, ItemInvalidoException {
        Pedido pedido = criarPedidoEmEntrega(destino, quantidade, entregador);
        pedido.avancarPedido(cliente);
        return pedido;
    }

    private Pedido criarPedidoCancelado(Endereco destino, int quantidade)
            throws RufoodException, ItemInvalidoException {
        Pedido pedido = criarPedidoAguardandoAceite(destino, quantidade);
        pedido.recusarPedido(restaurante);
        return pedido;
    }

    @Test
    void deveListarPedidoCompativelComRetiradaDestinoDistanciaEFrete()
            throws RufoodException, ItemInvalidoException {
        Motoboy motoboy = criarMotoboy(true, 8.0, 5);
        Pedido pedido = criarPedidoAguardandoRetirada(DESTINO_4KM, 3);

        List<PedidoDisponivel> resultado = service.listarPedidosDisponiveis(motoboy, List.of(pedido));

        assertEquals(1, resultado.size());
        PedidoDisponivel resumo = resultado.get(0);
        assertSame(pedido, resumo.getPedido());
        assertEquals("Restaurante Central", resumo.getNomeRestaurante());
        assertSame(ORIGEM, resumo.getEnderecoRetirada());
        assertSame(DESTINO_4KM, resumo.getEnderecoDestino());
        assertEquals(4.0, resumo.getDistanciaKm(), 0.0001);
        assertEquals(new BigDecimal("11.00"), resumo.getFrete());
        assertEquals(3, resumo.getVolume());
    }

    @Test
    void deveRetornarListaVaziaQuandoMotoboyEstiverIndisponivel() throws RufoodException, ItemInvalidoException {
        Motoboy motoboy = criarMotoboy(false, 8.0, 5);
        Pedido pedido = criarPedidoAguardandoRetirada(DESTINO_4KM, 3);

        List<PedidoDisponivel> resultado = service.listarPedidosDisponiveis(motoboy, List.of(pedido));

        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveOmitirPedidosEmOutrosStatus() throws RufoodException, ItemInvalidoException {
        Motoboy motoboy = criarMotoboy(true, 5.0, 10);
        Motoboy outroMotoboy = criarMotoboy(true, 5.0, 10);

        List<Pedido> pedidos = List.of(
                criarPedidoPreenchendo(DESTINO_4KM, 1),
                criarPedidoAguardandoAceite(DESTINO_4KM, 1),
                criarPedidoEmPreparo(DESTINO_4KM, 1),
                criarPedidoEmEntrega(DESTINO_4KM, 1, outroMotoboy),
                criarPedidoEntregue(DESTINO_4KM, 1, outroMotoboy),
                criarPedidoCancelado(DESTINO_4KM, 1));

        List<PedidoDisponivel> resultado = service.listarPedidosDisponiveis(motoboy, pedidos);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveOmitirPedidoComMotoboyJaAtribuido() throws RufoodException, ItemInvalidoException {
        Motoboy motoboy = criarMotoboy(true, 5.0, 10);
        Motoboy outroMotoboy = criarMotoboy(true, 5.0, 10);
        Pedido pedidoComEntregador = criarPedidoEmEntrega(DESTINO_4KM, 2, outroMotoboy);

        List<PedidoDisponivel> resultado = service.listarPedidosDisponiveis(motoboy, List.of(pedidoComEntregador));

        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveOmitirPedidoComFreteAbaixoDoMinimoOuVolumeAcimaDoMaximo()
            throws RufoodException, ItemInvalidoException {
        Motoboy motoboy = criarMotoboy(true, 8.0, 5);
        Pedido freteBaixo = criarPedidoAguardandoRetirada(DESTINO_1KM, 2); // frete 6.50 < 8.00
        Pedido volumeAlto = criarPedidoAguardandoRetirada(DESTINO_4KM, 6); // volume 6 > 5

        List<PedidoDisponivel> resultado = service.listarPedidosDisponiveis(
                motoboy, Arrays.asList(null, freteBaixo, volumeAlto));

        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveIncluirPedidoNosLimitesExatosDeFreteMinimoEVolumeMaximo()
            throws RufoodException, ItemInvalidoException {
        Motoboy motoboy = criarMotoboy(true, 8.0, 5);
        Pedido noLimite = criarPedidoAguardandoRetirada(DESTINO_2KM, 5); // frete 8.00 == 8.00, volume 5 == 5

        List<PedidoDisponivel> resultado = service.listarPedidosDisponiveis(motoboy, List.of(noLimite));

        assertEquals(1, resultado.size());
        assertEquals(new BigDecimal("8.00"), resultado.get(0).getFrete());
        assertEquals(5, resultado.get(0).getVolume());
    }

    @Test
    void deveLancarValidacaoExceptionParaUsuarioNuloOuDeOutroPerfil() throws ValidacaoException {
        assertThrows(ValidacaoException.class, () -> service.listarPedidosDisponiveis(null, List.of()));
        assertThrows(ValidacaoException.class, () -> service.listarPedidosDisponiveis(cliente, List.of()));
        assertThrows(ValidacaoException.class, () -> service.listarPedidosDisponiveis(restaurante, List.of()));
    }

    @Test
    void deveLancarValidacaoExceptionQuandoRepositorioForNulo() throws ValidacaoException {
        Motoboy motoboy = criarMotoboy(true, 8.0, 5);

        assertThrows(ValidacaoException.class,
                () -> service.listarPedidosDisponiveis(motoboy, (Repositorio<Pedido>) null));
    }

    @Test
    void deveListarPedidosCarregadosDeRepositorio() throws RufoodException, ItemInvalidoException {
        Motoboy motoboy = criarMotoboy(true, 8.0, 5);
        Pedido pedido = criarPedidoAguardandoRetirada(DESTINO_4KM, 2);

        Repositorio<Pedido> repositorio = new Repositorio<>() {
            @Override
            public void salvar(Pedido objeto) throws PersistenciaException {
            }

            @Override
            public Pedido buscar(int id) throws PersistenciaException {
                return null;
            }

            @Override
            public List<Pedido> listar() throws PersistenciaException {
                return List.of(pedido);
            }

            @Override
            public void remover(int id) throws PersistenciaException {
            }
        };

        List<PedidoDisponivel> resultado = service.listarPedidosDisponiveis(motoboy, repositorio);

        assertEquals(1, resultado.size());
        assertSame(pedido, resultado.get(0).getPedido());
    }

    @Test
    void deveAssumirEntregaDePedidoDisponivelEAtualizarStatusParaEmEntrega()
            throws RufoodException, ItemInvalidoException {
        Motoboy motoboy = criarMotoboy(true, 8.0, 5);
        Pedido pedido = criarPedidoAguardandoRetirada(DESTINO_4KM, 2);

        service.assumirEntrega(motoboy, pedido);

        assertEquals(StatusPedido.EM_ENTREGA, pedido.getStatus());
        assertSame(motoboy, pedido.getMotoboy());
    }

    @Test
    void deveLancarValidacaoExceptionAoAssumirPedidoComStatusInvalido()
            throws RufoodException, ItemInvalidoException {
        Motoboy motoboy = criarMotoboy(true, 8.0, 5);
        Motoboy outroMotoboy = criarMotoboy(true, 8.0, 5);

        Pedido aguardandoAceite = criarPedidoAguardandoAceite(DESTINO_4KM, 1);
        Pedido emPreparo = criarPedidoEmPreparo(DESTINO_4KM, 1);
        Pedido entregue = criarPedidoEntregue(DESTINO_4KM, 1, outroMotoboy);

        assertThrows(ValidacaoException.class, () -> service.assumirEntrega(motoboy, aguardandoAceite));
        assertThrows(ValidacaoException.class, () -> service.assumirEntrega(motoboy, emPreparo));
        assertThrows(ValidacaoException.class, () -> service.assumirEntrega(motoboy, entregue));
    }

    @Test
    void deveLancarValidacaoExceptionAoAssumirPedidoQueJaPossuiMotoboy()
            throws RufoodException, ItemInvalidoException {
        Motoboy motoboy = criarMotoboy(true, 8.0, 5);
        Motoboy outroMotoboy = criarMotoboy(true, 8.0, 5);
        Pedido pedidoJaAssumido = criarPedidoEmEntrega(DESTINO_4KM, 2, outroMotoboy);

        assertThrows(ValidacaoException.class, () -> service.assumirEntrega(motoboy, pedidoJaAssumido));
        assertSame(outroMotoboy, pedidoJaAssumido.getMotoboy());
    }

    @Test
    void deveLancarValidacaoExceptionAoAssumirEntregaComMotoboyIndisponivelOuDadosInvalidos()
            throws RufoodException, ItemInvalidoException {
        Motoboy indisponivel = criarMotoboy(false, 8.0, 5);
        Motoboy disponivel = criarMotoboy(true, 8.0, 5);
        Pedido pedido = criarPedidoAguardandoRetirada(DESTINO_4KM, 2);

        assertThrows(ValidacaoException.class, () -> service.assumirEntrega(indisponivel, pedido));
        assertThrows(ValidacaoException.class, () -> service.assumirEntrega(disponivel, (Pedido) null));
        assertThrows(ValidacaoException.class, () -> service.assumirEntrega(cliente, pedido));
        assertThrows(ValidacaoException.class, () -> service.assumirEntrega(disponivel, pedido, null));
    }

    @Test
    void deveSalvarPedidoNoRepositorioAoAssumirEntrega() throws RufoodException, ItemInvalidoException {
        Motoboy motoboy = criarMotoboy(true, 8.0, 5);
        Pedido pedido = criarPedidoAguardandoRetirada(DESTINO_4KM, 2);
        List<Pedido> salvos = new ArrayList<>();

        Repositorio<Pedido> repositorio = new Repositorio<>() {
            @Override
            public void salvar(Pedido objeto) throws PersistenciaException {
                salvos.add(objeto);
            }

            @Override
            public Pedido buscar(int id) throws PersistenciaException {
                return null;
            }

            @Override
            public List<Pedido> listar() throws PersistenciaException {
                return List.of(pedido);
            }

            @Override
            public void remover(int id) throws PersistenciaException {
            }
        };

        service.assumirEntrega(motoboy, pedido, repositorio);

        assertEquals(1, salvos.size());
        assertSame(pedido, salvos.get(0));
        assertEquals(StatusPedido.EM_ENTREGA, pedido.getStatus());
        assertSame(motoboy, pedido.getMotoboy());
    }

    @Test
    void deveEncerrarEntregaComCodigoCorretoESalvarNoRepositorio() throws RufoodException, ItemInvalidoException {
        Motoboy motoboy = criarMotoboy(true, 8.0, 5);
        Pedido pedido = criarPedidoEmEntrega(DESTINO_4KM, 2, motoboy);
        List<Pedido> salvos = new ArrayList<>();

        Repositorio<Pedido> repositorio = new Repositorio<>() {
            @Override
            public void salvar(Pedido objeto) throws PersistenciaException {
                salvos.add(objeto);
            }

            @Override
            public Pedido buscar(int id) throws PersistenciaException {
                return null;
            }

            @Override
            public List<Pedido> listar() throws PersistenciaException {
                return List.of(pedido);
            }

            @Override
            public void remover(int id) throws PersistenciaException {
            }
        };

        service.encerrarEntrega(motoboy, pedido, "1234", "1234", repositorio);

        assertEquals(1, salvos.size());
        assertSame(pedido, salvos.get(0));
        assertEquals(StatusPedido.ENTREGUE, pedido.getStatus());
    }

    @Test
    void deveLancarCodigoEntregaInvalidoExceptionQuandoCodigoForIncorretoOuVazio()
            throws RufoodException, ItemInvalidoException {
        Motoboy motoboy = criarMotoboy(true, 8.0, 5);
        Pedido pedido = criarPedidoEmEntrega(DESTINO_4KM, 2, motoboy);

        assertThrows(CodigoEntregaInvalidoException.class,
                () -> service.encerrarEntrega(motoboy, pedido, "9999", "1234"));
        assertThrows(CodigoEntregaInvalidoException.class,
                () -> service.encerrarEntrega(motoboy, pedido, "   ", "1234"));
        assertThrows(CodigoEntregaInvalidoException.class,
                () -> service.encerrarEntrega(motoboy, pedido, null, "1234"));
    }

    @Test
    void deveLancarValidacaoExceptionAoEncerrarEntregaDePedidoQueNaoEstaEmEntregaOuDeOutroMotoboy()
            throws RufoodException, ItemInvalidoException {
        Motoboy motoboy = criarMotoboy(true, 8.0, 5);
        Motoboy outroMotoboy = criarMotoboy(true, 8.0, 5);

        Pedido aguardandoRetirada = criarPedidoAguardandoRetirada(DESTINO_4KM, 2);
        Pedido deOutroMotoboy = criarPedidoEmEntrega(DESTINO_4KM, 2, outroMotoboy);

        assertThrows(ValidacaoException.class,
                () -> service.encerrarEntrega(motoboy, aguardandoRetirada, "1234", "1234"));
        assertThrows(ValidacaoException.class,
                () -> service.encerrarEntrega(motoboy, deOutroMotoboy, "1234", "1234"));
        assertThrows(ValidacaoException.class,
                () -> service.encerrarEntrega(motoboy, null, "1234", "1234"));
    }

    @Test
    void deveIncluirGorjetaDoMotoboyNoExtratoEDataDeEntregaDoPedido() throws RufoodException, ItemInvalidoException {
        Motoboy motoboy = criarMotoboy(true, 8.0, 5);
        Pedido pedido = criarPedidoEntregue(DESTINO_4KM, 2, motoboy);
        Avaliacao gorjetaAoMotoboy = new Avaliacao(5, "Ótimo", LocalDateTime.now(), pedido.getId(),
                cliente.getId(), motoboy.getId(), 3.5);
        Avaliacao avaliacaoAoRestaurante = new Avaliacao(4, "Bom", LocalDateTime.now(), pedido.getId(),
                cliente.getId(), restaurante.getId(), 0);

        MotoboyService.ExtratoEntregas extrato = service.gerarExtrato(motoboy, List.of(pedido),
                List.of(gorjetaAoMotoboy, avaliacaoAoRestaurante));

        assertEquals(1, extrato.getItens().size());
        MotoboyService.ItemExtratoEntrega item = extrato.getItens().get(0);
        assertEquals(new BigDecimal("3.50"), item.getGorjeta());
        assertEquals(item.getFrete().add(new BigDecimal("3.50")), item.getTotalEntrega());
        assertEquals(LocalDate.now(), item.getDataEntrega());
        assertEquals(item.getTotalEntrega(), extrato.getGanhoTotal());
    }

    @Test
    void deveManterGorjetaZeroNoExtratoQuandoNaoHouverAvaliacoes() throws RufoodException, ItemInvalidoException {
        Motoboy motoboy = criarMotoboy(true, 8.0, 5);
        Pedido pedido = criarPedidoEntregue(DESTINO_4KM, 2, motoboy);

        MotoboyService.ExtratoEntregas extrato = service.gerarExtrato(motoboy, List.of(pedido), List.of());

        assertEquals(0, BigDecimal.ZERO.compareTo(extrato.getItens().get(0).getGorjeta()));
    }
}

