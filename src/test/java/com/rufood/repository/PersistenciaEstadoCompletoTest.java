package com.rufood.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.rufood.exception.CupomInvalidoException;
import com.rufood.exception.ItemInvalidoException;
import com.rufood.exception.PersistenciaException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Avaliacao;
import com.rufood.model.Cliente;
import com.rufood.model.Cupom;
import com.rufood.model.Endereco;
import com.rufood.model.EntradaCardapio;
import com.rufood.model.Item;
import com.rufood.model.Motoboy;
import com.rufood.model.Pedido;
import com.rufood.model.Produto;
import com.rufood.model.Restaurante;
import com.rufood.model.StatusPedido;
import com.rufood.model.Usuario;
import com.rufood.service.ClienteService;
import com.rufood.service.CupomService;

class PersistenciaEstadoCompletoTest {

    @TempDir
    Path pastaTemp;

    @Test
    void devePersistirERecuperarPedidosCuponsAvaliacoesESaldos()
            throws PersistenciaException, ValidacaoException, CupomInvalidoException, ItemInvalidoException {
        UsuarioRepositorio usuarioRepo = new UsuarioRepositorio(pastaTemp.resolve("usuarios.csv"));
        CardapioRepositorio cardapioRepo = new CardapioRepositorio(pastaTemp.resolve("cardapio.csv"));
        CupomRepositorio cupomRepo = new CupomRepositorio(pastaTemp.resolve("cupons.csv"));
        AvaliacaoRepositorio avaliacaoRepo = new AvaliacaoRepositorio(pastaTemp.resolve("avaliacoes.csv"));
        PedidoItemRepositorio itemRepo = new PedidoItemRepositorio(pastaTemp.resolve("pedido_itens.csv"));

        Cliente cliente = new Cliente("Ana", "ana@rufood.com", "123", new Endereco(0, 0), "52998224725", 20.0);
        Restaurante restaurante = new Restaurante("Cantina", "cantina@rufood.com", "123",
                new Endereco(3, 4), "11222333000181", "Caseira", 10, 22, true, 5);
        Motoboy motoboy = new Motoboy("Beto", "beto@rufood.com", "123",
                new Endereco(1, 1), "11144477735", 5.0, 10, true);

        ClienteService clienteService = new ClienteService(usuarioRepo);
        clienteService.adicionarCreditoEPersistir(cliente, 30.0);
        usuarioRepo.salvar(restaurante);
        usuarioRepo.salvar(motoboy);

        restaurante.adicionarSecao("Pratos");
        Produto produto = new Produto("PF", "Arroz e feijao", 25.0, true, true);
        restaurante.adicionarProduto("Pratos", produto);
        EntradaCardapio entrada = new EntradaCardapio(restaurante.getId(), "Pratos", produto);
        cardapioRepo.salvar(entrada);

        CupomService cupomService = new CupomService();
        Cupom cupom = cupomService.criarCupomFixo(String.valueOf(restaurante.getId()), "RU5",
                LocalDate.now().plusDays(2), new BigDecimal("5.00"));
        cupomRepo.salvarTodos(cupomService.listarTodos());

        Pedido pedido = new Pedido(new Endereco(0, 0), motoboy, cliente, cupom, restaurante);
        pedido.addItem(new Item(produto, 2));

        PedidoRepositorio pedidoRepo = new PedidoRepositorio(pastaTemp.resolve("pedidos.csv"), itemRepo,
                usuarioRepo.listar(), cardapioRepo.listar(), cupomService);
        pedidoRepo.salvar(pedido);

        Avaliacao avaliacao = new Avaliacao(5, "Excelente", pedido.getId(), cliente.getId(), restaurante.getId());
        restaurante.adicionarAvaliacao(avaliacao);
        avaliacaoRepo.salvarTodos(AvaliacaoRepositorio.coletar(List.of(restaurante, motoboy)));

        // Simula reinicialização lendo tudo do disco
        List<Usuario> usuariosLidos = new UsuarioRepositorio(pastaTemp.resolve("usuarios.csv")).listar();
        List<EntradaCardapio> cardapioLido = new CardapioRepositorio(pastaTemp.resolve("cardapio.csv")).listar();
        CupomService cuponsLidos = new CupomService();
        cuponsLidos.carregar(new CupomRepositorio(pastaTemp.resolve("cupons.csv")).carregar());

        AvaliacaoRepositorio.vincular(
                new AvaliacaoRepositorio(pastaTemp.resolve("avaliacoes.csv")).carregar(),
                usuariosLidos);

        PedidoRepositorio pedidoRepoReiniciado = new PedidoRepositorio(
                pastaTemp.resolve("pedidos.csv"),
                new PedidoItemRepositorio(pastaTemp.resolve("pedido_itens.csv")),
                usuariosLidos, cardapioLido, cuponsLidos);
        List<Pedido> pedidosLidos = pedidoRepoReiniciado.carregar();

        assertEquals(1, pedidosLidos.size());
        Pedido recuperado = pedidosLidos.get(0);
        assertEquals(pedido.getId(), recuperado.getId());
        assertEquals(StatusPedido.PREENCHENDO_PEDIDO, recuperado.getSituacao().getStatus());
        assertEquals(2, recuperado.getVolume());
        assertEquals(pedido.getValorCobrado(), recuperado.getValorCobrado(), 0.0001);
        assertNotNull(recuperado.getCupom());
        assertEquals("RU5", recuperado.getCupom().getCodigo());
        assertEquals(50.0, recuperado.getCliente().getSaldo(), 0.0001);
        assertEquals(1, recuperado.getRestaurante().getAvaliacoes().size());
        assertEquals("Excelente", recuperado.getRestaurante().getAvaliacoes().get(0).getComentario());
    }
}
