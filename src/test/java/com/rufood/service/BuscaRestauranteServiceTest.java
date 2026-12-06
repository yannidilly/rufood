package com.rufood.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.rufood.exception.PersistenciaException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Cliente;
import com.rufood.model.Endereco;
import com.rufood.model.Item;
import com.rufood.model.Motoboy;
import com.rufood.model.Pedido;
import com.rufood.model.Produto;
import com.rufood.model.Restaurante;
import com.rufood.service.BuscaRestauranteService.CriterioBusca;
import com.rufood.service.BuscaRestauranteService.RespostaBusca;
import com.rufood.service.BuscaRestauranteService.ResultadoBusca;

class BuscaRestauranteServiceTest {

    private final BuscaRestauranteService service = new BuscaRestauranteService();
    private final Cliente cliente = criarCliente();

    private static Cliente criarCliente() {
        try {
            return new Cliente("Ana", "ana@rufood.com", "123",
                    new Endereco(0, 0), "52998224725", 50.0);
        } catch (ValidacaoException e) {
            throw new IllegalStateException(e);
        }
    }

    private List<Restaurante> restaurantesExemplo() throws ValidacaoException {
        Restaurante pizzaria = new Restaurante("Pizzaria do Zé", "pizza@rufood.com", "123",
                new Endereco(1, 1), "11222333000181", "pizza", 18, 23, true, 5);
        Restaurante sushi = new Restaurante("Sushi Kan", "sushi@rufood.com", "123",
                new Endereco(2, 2), "11444777000161", "japonesa", 11, 22, false, 5);
        Restaurante lanches = new Restaurante("Zé Lanches", "ze@rufood.com", "123",
                new Endereco(3, 3), "11222333000181", "lanches", 10, 22, true, 2);
        return List.of(pizzaria, sushi, lanches);
    }

    @Test
    void deveBuscarPorNomeParcialIgnorandoMaiusculasEAcentos() throws ValidacaoException {
        List<Restaurante> restaurantes = restaurantesExemplo();

        List<ResultadoBusca> resultados = service.buscar(cliente, restaurantes, "ze", CriterioBusca.NOME);

        assertEquals(2, resultados.size());
        assertEquals("Pizzaria do Zé", resultados.get(0).getNome());
        assertEquals("Zé Lanches", resultados.get(1).getNome());
    }

    @Test
    void deveIncluirRestauranteFechadoSinalizadoNaBusca() throws ValidacaoException {
        List<Restaurante> restaurantes = restaurantesExemplo();

        List<ResultadoBusca> resultados = service.buscar(cliente, restaurantes, "SUSHI", CriterioBusca.NOME);

        assertEquals(1, resultados.size());
        assertEquals("Sushi Kan", resultados.get(0).getNome());
        assertFalse(resultados.get(0).isAberto());
        assertEquals("Fechado", resultados.get(0).getSituacao());
    }

    @Test
    void deveBuscarPorTipoDeComidaParcial() throws ValidacaoException {
        List<Restaurante> restaurantes = restaurantesExemplo();

        List<ResultadoBusca> pizza = service.buscar(cliente, restaurantes, "pizza", CriterioBusca.TIPO_COMIDA);
        List<ResultadoBusca> japo = service.buscar(cliente, restaurantes, "japon", CriterioBusca.TIPO_COMIDA);

        assertEquals(1, pizza.size());
        assertEquals("Pizzaria do Zé", pizza.get(0).getNome());
        assertEquals(1, japo.size());
        assertEquals("Sushi Kan", japo.get(0).getNome());
    }

    @Test
    void deveSinalizarRestauranteQueAtingiuLimiteDePedidosEmPreparo() throws ValidacaoException {
        List<Restaurante> restaurantes = restaurantesExemplo();
        Restaurante zeLanches = restaurantes.get(2);

        List<ResultadoBusca> resultados = service.buscar(cliente, restaurantes, "Zé Lanches",
                CriterioBusca.NOME, Map.of(zeLanches.getId(), 2));

        assertEquals(1, resultados.size());
        assertTrue(resultados.get(0).isAberto());
        assertTrue(resultados.get(0).isLimiteAtingido());
        assertEquals("Aberto (limite de pedidos atingido)", resultados.get(0).getSituacao());
    }

    @Test
    void deveSinalizarLimiteUsandoOsPedidosEmPreparoDoProprioRestaurante() throws Exception {
        List<Restaurante> restaurantes = restaurantesExemplo();
        Restaurante zeLanches = restaurantes.get(2);
        zeLanches.adicionarSecao("Lanches");
        Produto xBurguer = new Produto("X-Burguer", "Pão, carne e queijo", 15.0, true, false);
        zeLanches.adicionarProduto("Lanches", xBurguer);
        cliente.adicionarCredito(100.0);
        for (int i = 0; i < zeLanches.getLimitePedidos(); i++) {
            Pedido pedido = new Pedido(cliente, new Endereco(0, 0), zeLanches);
            pedido.addItem(new Item(xBurguer, 1));
            pedido.confirmar(cliente, LocalDate.now());
            pedido.avancarPedido(zeLanches);
        }

        List<ResultadoBusca> resultados = service.buscar(cliente, restaurantes, "Zé Lanches", CriterioBusca.NOME);

        assertEquals(2, resultados.get(0).getPedidosEmPreparo());
        assertTrue(resultados.get(0).isLimiteAtingido());
        assertEquals("Aberto (limite de pedidos atingido)", resultados.get(0).getSituacao());
    }

    @Test
    void deveRetornarMensagemQuandoNaoEncontrarResultados() throws ValidacaoException {
        List<Restaurante> restaurantes = restaurantesExemplo();

        RespostaBusca resposta = service.buscarComMensagem(cliente, () -> restaurantes, "xyz",
                CriterioBusca.NOME, Map.of());

        assertTrue(resposta.isVazia());
        assertEquals(BuscaRestauranteService.MENSAGEM_NENHUM_ENCONTRADO, resposta.getMensagem());
    }

    @Test
    void deveListarTodosQuandoTermoForVazio() throws ValidacaoException {
        List<Restaurante> restaurantes = restaurantesExemplo();

        List<ResultadoBusca> resultados = service.buscar(cliente, restaurantes, "   ", CriterioBusca.NOME);

        assertEquals(3, resultados.size());
    }

    @Test
    void deveRestringirBuscaApenasParaPerfilCliente() throws ValidacaoException {
        Motoboy motoboy = new Motoboy("Carlos", "carlos@rufood.com", "123",
                new Endereco(0, 0), "11144477735", 5.0, 10, true);

        List<Restaurante> restaurantes = restaurantesExemplo();
        assertThrows(ValidacaoException.class,
                () -> service.buscar(motoboy, restaurantes, "pizza", CriterioBusca.NOME));
    }

    @Test
    void naoDeveDerrubarAplicacaoQuandoFalharLeitura() throws ValidacaoException {
        RespostaBusca resposta = service.buscarComMensagem(
                cliente,
                () -> {
                    throw new PersistenciaException("erro de disco");
                },
                "pizza",
                CriterioBusca.NOME,
                Map.of());

        assertTrue(resposta.isVazia());
        assertTrue(resposta.getMensagem().contains("Não foi possível carregar os restaurantes"));
    }
}
