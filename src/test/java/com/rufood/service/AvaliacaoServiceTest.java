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
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.rufood.exception.SaldoInsuficienteException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Avaliacao;
import com.rufood.model.Avaliavel;
import com.rufood.model.Cliente;
import com.rufood.model.Endereco;
import com.rufood.model.Item;
import com.rufood.model.Motoboy;
import com.rufood.model.Pedido;
import com.rufood.model.Produto;
import com.rufood.model.Restaurante;
import com.rufood.model.StatusPedido;
import com.rufood.repository.AvaliacaoRepositorio;
import com.rufood.repository.UsuarioRepositorio;
import com.rufood.service.BuscaRestauranteService.CriterioBusca;
import com.rufood.service.BuscaRestauranteService.ResultadoBusca;

class AvaliacaoServiceTest {

    @TempDir
    Path pastaTemp;

    private static final class CenarioPedido {
        final Cliente cliente;
        final Restaurante restaurante;
        final Motoboy motoboy;
        final Pedido pedido;

        CenarioPedido(double saldoInicial, boolean entregar) throws Exception {
            cliente = new Cliente("Ana", "ana@rufood.com", "123",
                    new Endereco(1, 2), "52998224725", saldoInicial);
            restaurante = new Restaurante("Cantina", "cantina@rufood.com", "123",
                    new Endereco(2, 3), "11222333000181", "Caseira", 10, 22, true, 10);
            Produto prato = new Produto("PF", "Arroz e feijão", 20.0, true, false);
            restaurante.adicionarSecao("Pratos");
            restaurante.adicionarProduto("Pratos", prato);
            motoboy = new Motoboy("Beto", "beto@rufood.com", "123",
                    new Endereco(3, 4), "11144477735", 5.0, 10, true);

            pedido = new Pedido(cliente, cliente.getEndereco(), restaurante);
            pedido.addItem(new Item(prato, 1));
            pedido.confirmar(cliente, LocalDate.now());
            if (entregar) {
                pedido.avancarPedido(restaurante);
                pedido.avancarPedido(restaurante);
                pedido.retirarPedido(motoboy);
                pedido.avancarPedido(cliente);
            }
        }
    }

    @Test
    void deveAvaliarRestauranteEMotoboyComGorjetaEPersistir() throws Exception {
        AvaliacaoRepositorio avaliacaoRepo = new AvaliacaoRepositorio(pastaTemp.resolve("avaliacoes.csv"));
        UsuarioRepositorio usuarioRepo = new UsuarioRepositorio(pastaTemp.resolve("usuarios.csv"));
        AvaliacaoService service = new AvaliacaoService(avaliacaoRepo, usuarioRepo);

        CenarioPedido cenario = new CenarioPedido(100.0, true);
        usuarioRepo.salvar(cenario.cliente);
        double saldoAposPedido = cenario.cliente.getSaldo();

        Avaliacao avRestaurante = service.avaliar(
                cenario.cliente, cenario.pedido, cenario.restaurante, 5, "Excelente!");
        Avaliacao avMotoboy = service.avaliar(
                cenario.cliente, cenario.pedido, cenario.motoboy, 4, "Rápido", 5.0);

        assertEquals(5, avRestaurante.getNota());
        assertEquals(4, avMotoboy.getNota());
        assertEquals(5.0, cenario.restaurante.calcularMediaAvaliacoes(), 0.0001);
        assertEquals(4.0, cenario.motoboy.calcularMediaAvaliacoes(), 0.0001);
        assertEquals(saldoAposPedido - 5.0, cenario.cliente.getSaldo(), 0.0001);

        // Verifica persistência de avaliações e saldo debitado
        assertEquals(2, avaliacaoRepo.carregar().size());
        Cliente clienteSalvo = assertInstanceOf(Cliente.class, usuarioRepo.buscar(cenario.cliente.getId()));
        assertEquals(cenario.cliente.getSaldo(), clienteSalvo.getSaldo(), 0.0001);

        // CLI-09: média exibida polimorficamente junto ao nome
        assertTrue(cenario.restaurante.descreverPerfil().contains("Cantina (5.0 ★)"));
        assertTrue(cenario.motoboy.descreverPerfil().contains("Beto (4.0 ★)"));
        assertTrue(Avaliavel.formatarNomeComMedia("Cantina", cenario.restaurante).contains("5.0"));

        BuscaRestauranteService busca = new BuscaRestauranteService();
        List<ResultadoBusca> resultados = busca.buscar(
                cenario.cliente, List.of(cenario.restaurante), "Cantina", CriterioBusca.NOME);
        assertTrue(resultados.getFirst().toString().contains("Cantina (5.0 ★)"));
    }

    @Test
    void deveImpedirAvaliacaoAntesDeEntregue() throws Exception {
        AvaliacaoService service = new AvaliacaoService();
        CenarioPedido cenario = new CenarioPedido(100.0, false);

        assertEquals(StatusPedido.AGUARDANDO_ACEITE, cenario.pedido.getStatus());
        assertThrows(ValidacaoException.class, () -> service.avaliar(
                cenario.cliente, cenario.pedido, cenario.restaurante, 5, "Bom"));
    }

    @Test
    void deveImpedirNotaInvalidaAvaliacaoDuplicadaEGorjetaInvalidaOuSemSaldo() throws Exception {
        AvaliacaoService service = new AvaliacaoService();
        CenarioPedido cenario = new CenarioPedido(30.0, true);
        double saldoAtual = cenario.cliente.getSaldo();

        // Nota fora de 1-5 não deve debitar gorjeta
        assertThrows(ValidacaoException.class, () -> service.avaliar(
                cenario.cliente, cenario.pedido, cenario.motoboy, 0, "Ruim", 2.0));
        assertThrows(ValidacaoException.class, () -> service.avaliar(
                cenario.cliente, cenario.pedido, cenario.motoboy, 6, "Bom", 2.0));
        assertEquals(saldoAtual, cenario.cliente.getSaldo(), 0.0001);

        // Gorjeta negativa ou para restaurante
        assertThrows(ValidacaoException.class, () -> service.avaliar(
                cenario.cliente, cenario.pedido, cenario.motoboy, 5, "Bom", -1.0));
        assertThrows(ValidacaoException.class, () -> service.avaliar(
                cenario.cliente, cenario.pedido, cenario.restaurante, 5, "Bom", 3.0));

        // Gorjeta acima do saldo
        assertThrows(SaldoInsuficienteException.class, () -> service.avaliar(
                cenario.cliente, cenario.pedido, cenario.motoboy, 5, "Bom", saldoAtual + 10.0));
        assertEquals(0, cenario.motoboy.getAvaliacoes().size());

        // Avalia uma vez e impede segunda avaliação para o mesmo pedido/avaliado
        service.avaliar(cenario.cliente, cenario.pedido, cenario.restaurante, 5, "Ótimo");
        assertThrows(ValidacaoException.class, () -> service.avaliar(
                cenario.cliente, cenario.pedido, cenario.restaurante, 3, "Repetida"));
    }
}
