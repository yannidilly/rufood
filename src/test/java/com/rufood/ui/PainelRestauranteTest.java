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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.rufood.model.Endereco;
import com.rufood.model.Produto;
import com.rufood.model.Restaurante;
import com.rufood.repository.CardapioRepositorio;
import com.rufood.service.CardapioService;

class PainelRestauranteTest {
    @TempDir
    Path pasta;

    private CardapioService gravarCardapio(Restaurante restaurante) throws Exception {
        CardapioRepositorio repositorio = new CardapioRepositorio(pasta.resolve("cardapio.csv"));
        repositorio.salvarCardapioDoRestaurante(restaurante);
        return new CardapioService(repositorio);
    }
    @Test
    void mostraProdutosDoCardapioEAplicaFuncionamento() throws Exception {
        Restaurante restaurante = new Restaurante("Restaurante", "r@example.com", "", new Endereco(1, 2),
                "11222333000181", "Variada", 10, 22, true, 10);
        restaurante.adicionarSecao("Combos");
        restaurante.adicionarProduto("Combos", new Produto("Sanduíche", "Descrição", 25, false, false));

        CardapioService servico = gravarCardapio(restaurante);
        SwingUtilities.invokeAndWait(() -> {
            JTabbedPane abas = buscar(new PainelRestaurante(restaurante, servico), JTabbedPane.class).getFirst();
            JList<?> lista = buscar((Container) abas.getComponentAt(0), JList.class).getFirst();
            JComboBox<?> secoes = buscar((Container) abas.getComponentAt(0), JComboBox.class).getFirst();
            assertEquals("Combos", secoes.getSelectedItem());
            assertTrue(lista.getModel().getElementAt(0).toString().contains("Sanduíche"));
            assertTrue(lista.getModel().getElementAt(0).toString().contains("indisponível"));

            Container funcionamento = (Container) abas.getComponentAt(1);
            List<JTextField> campos = buscar(funcionamento, JTextField.class);
            campos.get(0).setText("Massas");
            campos.get(1).setText("22");
            campos.get(2).setText("6");
            buscar(funcionamento, JCheckBox.class).getFirst().setSelected(false);
            buscar(funcionamento, JButton.class).getFirst().doClick();
            assertEquals("Massas", restaurante.getTipoComida());
            assertEquals(22, restaurante.getHoraAbertura());
            assertEquals(6, restaurante.getHoraFechamento());
            assertFalse(restaurante.isAberto());

            campos.get(1).setText("24");
            buscar(funcionamento, JCheckBox.class).getFirst().setSelected(true);
            buscar(funcionamento, JButton.class).getFirst().doClick();
            assertEquals(22, restaurante.getHoraAbertura());
            assertFalse(restaurante.isAberto());
        });
    }

    @Test
    void destacaProdutosMarcadosDeSecoesDiferentes() throws Exception {
        Restaurante restaurante = new Restaurante("Restaurante", "r@example.com", "", new Endereco(1, 2),
                "11222333000181", "Variada", 10, 22, true, 10);
        restaurante.adicionarSecao("Combos");
        restaurante.adicionarProduto("Combos", new Produto("Sanduíche", "Descrição", 25, true, true));
        restaurante.adicionarSecao("Sobremesas");
        restaurante.adicionarProduto("Sobremesas", new Produto("Bolo", "Descrição", 12, true, true));
        restaurante.adicionarProduto("Sobremesas", new Produto("Torta", "Descrição", 14, true, false));

        CardapioService servico = gravarCardapio(restaurante);
        SwingUtilities.invokeAndWait(() -> {
            List<JList> listas = buscar(new PainelRestaurante(restaurante, servico), JList.class);
            assertEquals(2, listas.get(1).getModel().getSize());
            assertEquals("Sanduíche", listas.get(1).getModel().getElementAt(0));
            assertEquals("Bolo", listas.get(1).getModel().getElementAt(1));
        });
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
