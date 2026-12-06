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
package com.rufood.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.rufood.model.Cliente;
import com.rufood.model.Endereco;
import com.rufood.model.Item;
import com.rufood.model.Motoboy;
import com.rufood.model.Pedido;
import com.rufood.model.Produto;
import com.rufood.model.Restaurante;
import com.rufood.model.StatusPedido;
import com.rufood.repository.UsuarioRepositorio;
import com.rufood.service.AvaliacaoService;
import com.rufood.service.BuscaRestauranteService;
import com.rufood.service.BuscaRestauranteService.CriterioBusca;
import com.rufood.service.ClienteService;
import com.rufood.service.PedidosClienteService;

class PainelClienteTest {

    @TempDir
    Path pastaTemp;

    @Test
    void deveBuscarRestaurantesExibirCardapioEAdicionarCreditoPersistindoSaldo() throws Exception {
        Path arquivoUsuarios = pastaTemp.resolve("usuarios.csv");
        UsuarioRepositorio repositorio = new UsuarioRepositorio(arquivoUsuarios);

        Cliente cliente = new Cliente("Ana", "ana@rufood.com", "123",
                new Endereco(1, 2), "52998224725", 50.0);
        repositorio.salvar(cliente);

        Restaurante pizzaria = new Restaurante("Pizzaria Central", "pizza@rufood.com", "123",
                new Endereco(2, 3), "11222333000181", "Pizza", 18, 23, true, 5);
        pizzaria.adicionarSecao("Pizzas");
        pizzaria.adicionarProduto("Pizzas", new Produto("Mussarela", "Queijo", 45.0, true, true));
        pizzaria.adicionarProduto("Pizzas", new Produto("Calabresa", "Calabresa", 48.0, false, false));

        Restaurante sushi = new Restaurante("Sushi House", "sushi@rufood.com", "123",
                new Endereco(4, 5), "11444777000161", "Japonesa", 11, 22, true, 4);
        sushi.adicionarSecao("Combinados");
        sushi.adicionarProduto("Combinados", new Produto("Combo 12", "Salmão", 60.0, true, false));

        List<Restaurante> restaurantes = List.of(pizzaria, sushi);

        SwingUtilities.invokeAndWait(() -> {
            PainelCliente painel = new PainelCliente(
                    cliente,
                    new ClienteService(repositorio),
                    new BuscaRestauranteService(),
                    () -> restaurantes,
                    Restaurante::getCardapio);

            JTabbedPane abas = buscar(painel, JTabbedPane.class).getFirst();
            assertEquals(5, abas.getTabCount());

            // Aba Restaurantes e Cardápio
            Container abaBusca = (Container) abas.getComponentAt(abas.indexOfTab("Restaurantes e Cardápio"));
            List<JList> listas = buscar(abaBusca, JList.class);
            JList<?> listaRestaurantes = listas.get(0);
            JList<?> listaCardapio = listas.get(1);

            assertEquals(2, listaRestaurantes.getModel().getSize());
            assertEquals("Pratos do dia (destaque)", listaCardapio.getModel().getElementAt(0));
            assertTrue(listaCardapio.getModel().getElementAt(1).toString().contains("[Prato do dia] Mussarela"));
            assertTrue(contemTexto(listaCardapio, "Calabresa") && contemTexto(listaCardapio, "indisponível"));

            // Filtra por tipo de comida
            JComboBox<?> combo = buscar(abaBusca, JComboBox.class).getFirst();
            combo.setSelectedItem(CriterioBusca.TIPO_COMIDA);
            JTextField campoBusca = buscar(abaBusca, JTextField.class).getFirst();
            campoBusca.setText("japonesa");
            buscarBotao(abaBusca, "Buscar").doClick();

            assertEquals(1, listaRestaurantes.getModel().getSize());
            assertTrue(listaRestaurantes.getModel().getElementAt(0).toString().contains("Sushi House"));
            assertTrue(contemTexto(listaCardapio, "Combo 12"));

            // Busca sem resultado mostra mensagem padrão
            campoBusca.setText("churrasco");
            buscarBotao(abaBusca, "Buscar").doClick();
            assertEquals(0, listaRestaurantes.getModel().getSize());
            assertTrue(algumLabelContem(abaBusca, BuscaRestauranteService.MENSAGEM_NENHUM_ENCONTRADO));

            // Aba Saldo
            Container abaSaldo = (Container) abas.getComponentAt(abas.indexOfTab("Saldo"));
            JTextField campoValor = buscar(abaSaldo, JTextField.class).getFirst();
            JButton botaoAdicionar = buscarBotao(abaSaldo, "Adicionar crédito");

            // Valor inválido mantém saldo original
            campoValor.setText("-10");
            botaoAdicionar.doClick();
            assertEquals(50.0, cliente.getSaldo(), 0.0001);

            // Valor com vírgula soma e persiste
            campoValor.setText("25,50");
            botaoAdicionar.doClick();
            assertEquals(75.5, cliente.getSaldo(), 0.0001);
            assertTrue(algumLabelContem(abaSaldo, "75"));
            assertTrue(algumLabelContem(abaSaldo, "Crédito adicionado com sucesso."));
        });

        UsuarioRepositorio recarregado = new UsuarioRepositorio(arquivoUsuarios);
        Cliente salvo = assertInstanceOf(Cliente.class, recarregado.buscar(cliente.getId()));
        assertEquals(75.5, salvo.getSaldo(), 0.0001);
    }

    @Test
    void deveCriarPedidoListarEmMeusPedidosEAvaliarPedidoEntregue() throws Exception {
        Cliente cliente = new Cliente("Ana", "ana@rufood.com", "123",
                new Endereco(1, 2), "52998224725", 150.0);
        Restaurante restaurante = new Restaurante("Cantina", "cantina@rufood.com", "123",
                new Endereco(2, 3), "11222333000181", "Caseira", 10, 22, true, 5);
        Produto prato = new Produto("PF", "Arroz e feijão", 20.0, true, true);
        restaurante.adicionarSecao("Pratos");
        restaurante.adicionarProduto("Pratos", prato);

        Motoboy motoboy = new Motoboy("Beto", "beto@rufood.com", "123",
                new Endereco(3, 4), "11144477735", 5.0, 10, true);

        // Garante pedidoEntregue com id >= 1 (Avaliacao exige pedidoId positivo)
        new Pedido(cliente, cliente.getEndereco(), restaurante);
        Pedido pedidoEntregue = new Pedido(cliente, cliente.getEndereco(), restaurante);
        pedidoEntregue.addItem(new Item(prato, 1));
        pedidoEntregue.confirmar(cliente, LocalDate.now());
        pedidoEntregue.avancarPedido(restaurante);
        pedidoEntregue.avancarPedido(restaurante);
        pedidoEntregue.retirarPedido(motoboy);
        pedidoEntregue.avancarPedido(cliente);
        assertEquals(StatusPedido.ENTREGUE, pedidoEntregue.getStatus());

        Pedido pedidoEmEntrega = new Pedido(cliente, cliente.getEndereco(), restaurante);
        pedidoEmEntrega.addItem(new Item(prato, 1));
        pedidoEmEntrega.confirmar(cliente, LocalDate.now());
        pedidoEmEntrega.avancarPedido(restaurante);
        pedidoEmEntrega.avancarPedido(restaurante);
        pedidoEmEntrega.retirarPedido(motoboy);
        assertEquals(StatusPedido.EM_ENTREGA, pedidoEmEntrega.getStatus());

        List<Pedido> pedidos = new ArrayList<>();
        pedidos.add(pedidoEntregue);
        pedidos.add(pedidoEmEntrega);

        SwingUtilities.invokeAndWait(() -> {
            PainelCliente painel = new PainelCliente(
                    cliente,
                    new ClienteService(null),
                    new BuscaRestauranteService(),
                    () -> List.of(restaurante),
                    Restaurante::getCardapio,
                    pedidos,
                    new PedidosClienteService(),
                    new AvaliacaoService());

            JTabbedPane abas = buscar(painel, JTabbedPane.class).getFirst();

            // Aba Novo Pedido: adiciona 2 itens e envia
            Container abaNovoPedido = (Container) abas.getComponentAt(abas.indexOfTab("Novo Pedido"));
            JSpinner spinner = buscar(abaNovoPedido, JSpinner.class).getFirst();
            spinner.setValue(2);
            buscarBotao(abaNovoPedido, "Adicionar item").doClick();
            buscarBotao(abaNovoPedido, "Enviar pedido").doClick();

            assertEquals(3, pedidos.size());
            assertEquals(StatusPedido.AGUARDANDO_ACEITE, pedidos.get(2).getStatus());

            // Aba Meus Pedidos: prioriza pedido que aguarda ação (EM_ENTREGA) e exibe média (CLI-06 / CLI-09)
            Container abaMeusPedidos = (Container) abas.getComponentAt(abas.indexOfTab("Meus Pedidos"));
            JList<?> listaPedidos = buscar(abaMeusPedidos, JList.class).getFirst();
            assertEquals(3, listaPedidos.getModel().getSize());
            assertTrue(listaPedidos.getModel().getElementAt(0).toString().startsWith("[Aguarda ação]"));
            assertTrue(listaPedidos.getModel().getElementAt(0).toString().contains("EM_ENTREGA"));
            assertTrue(listaPedidos.getModel().getElementAt(0).toString().contains("Cantina (0.0 ★)"));
            assertTrue(contemTexto(listaPedidos, "ENTREGUE"));
            assertTrue(contemTexto(listaPedidos, "AGUARDANDO_ACEITE"));

            // Aba Avaliação: avalia restaurante e motoboy com gorjeta (CLI-08)
            Container abaAvaliacao = (Container) abas.getComponentAt(abas.indexOfTab("Avaliação"));
            List<JTextField> camposAvaliacao = buscar(abaAvaliacao, JTextField.class);
            JTextField campoComentario = camposAvaliacao.get(0);
            JTextField campoGorjeta = camposAvaliacao.get(1);

            campoComentario.setText("Ótima comida!");
            buscarBotao(abaAvaliacao, "Enviar avaliação").doClick();
            assertEquals(1, restaurante.getAvaliacoes().size());
            assertEquals(5, restaurante.getAvaliacoes().getFirst().getNota());
            assertTrue(algumLabelContem(abaAvaliacao, "Média atual: 5"));

            double saldoAntesGorjeta = cliente.getSaldo();
            JComboBox<?> comboAlvo = buscar(abaAvaliacao, JComboBox.class).get(1);
            comboAlvo.setSelectedIndex(1); // Motoboy
            campoComentario.setText("Entrega rápida!");
            campoGorjeta.setText("5,00");
            buscarBotao(abaAvaliacao, "Enviar avaliação").doClick();

            assertEquals(1, motoboy.getAvaliacoes().size());
            assertEquals(saldoAntesGorjeta - 5.0, cliente.getSaldo(), 0.0001);
            assertTrue(algumLabelContem(abaAvaliacao, "Avaliação (5★) registrada!"));
        });
    }

    @Test
    void deveListarEmMeusPedidosOsPedidosDoClienteGravadosNoRepositorio() throws Exception {
        Restaurante restaurante = new Restaurante("Cantina", "cantina@rufood.com", "123", new Endereco(3, 4),
                "11222333000181", "Caseira", 0, 24, true, 5);
        restaurante.adicionarSecao("Pratos");
        Produto prato = new Produto("PF", "Arroz e feijão", 25.0, true, false);
        restaurante.adicionarProduto("Pratos", prato);
        Cliente cliente = new Cliente("Ana", "ana@rufood.com", "123", new Endereco(0, 0), "52998224725", 200.0);
        Cliente outroCliente = new Cliente("Bia", "bia@rufood.com", "123", new Endereco(0, 0), "11144477735", 200.0);

        Pedido meu = new Pedido(cliente, cliente.getEndereco(), restaurante);
        meu.addItem(new Item(prato, 1));
        meu.confirmar(cliente, LocalDate.now());
        Pedido deOutro = new Pedido(outroCliente, outroCliente.getEndereco(), restaurante);
        deOutro.addItem(new Item(prato, 1));
        deOutro.confirmar(outroCliente, LocalDate.now());

        List<Pedido> gravados = new ArrayList<>(List.of(meu, deOutro));
        com.rufood.repository.Repositorio<Pedido> repositorio = new com.rufood.repository.Repositorio<>() {
            @Override
            public void salvar(Pedido pedido) {
                gravados.add(pedido);
            }

            @Override
            public Pedido buscar(int id) {
                return null;
            }

            @Override
            public List<Pedido> listar() {
                return List.copyOf(gravados);
            }

            @Override
            public void remover(int id) {
            }
        };

        SwingUtilities.invokeAndWait(() -> {
            PainelCliente painel = new PainelCliente(cliente, repositorio, List.of(cliente, restaurante));

            JTabbedPane abas = buscar(painel, JTabbedPane.class).getFirst();
            Container abaMeusPedidos = (Container) abas.getComponentAt(abas.indexOfTab("Meus Pedidos"));
            JList<?> listaPedidos = buscar(abaMeusPedidos, JList.class).getFirst();

            // Só o pedido do próprio cliente aparece, mesmo sem ele ter sido criado nesta tela
            assertEquals(1, listaPedidos.getModel().getSize());
            assertTrue(contemTexto(listaPedidos, "AGUARDANDO_ACEITE"));
        });
    }

    private static JButton buscarBotao(Container container, String texto) {
        for (JButton botao : buscar(container, JButton.class)) {
            if (texto.equals(botao.getText())) {
                return botao;
            }
        }
        throw new AssertionError("Botão não encontrado: " + texto);
    }

    private static boolean contemTexto(JList<?> lista, String trecho) {
        for (int i = 0; i < lista.getModel().getSize(); i++) {
            if (lista.getModel().getElementAt(i).toString().contains(trecho)) {
                return true;
            }
        }
        return false;
    }

    private static boolean algumLabelContem(Container container, String trecho) {
        for (JLabel label : buscar(container, JLabel.class)) {
            if (label.getText() != null && label.getText().contains(trecho)) {
                return true;
            }
        }
        return false;
    }

    private static <T extends Component> List<T> buscar(Container painel, Class<T> tipo) {
        List<T> encontrados = new ArrayList<>();
        for (Component componente : painel.getComponents()) {
            if (tipo.isInstance(componente)) {
                encontrados.add(tipo.cast(componente));
            }
            if (componente instanceof Container) {
                encontrados.addAll(buscar((Container) componente, tipo));
            }
        }
        return encontrados;
    }
}
