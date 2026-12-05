package com.rufood.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JList;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import com.rufood.model.Endereco;
import com.rufood.model.Produto;
import com.rufood.model.Restaurante;

class PainelRestauranteTest {
    @Test
    void mostraProdutosDoCardapioEAplicaFuncionamento() throws Exception {
        Restaurante restaurante = new Restaurante("Restaurante", "r@example.com", "", new Endereco(1, 2),
                "11222333000181", "Variada", 10, 22, true, 10);
        restaurante.adicionarSecao("Combos");
        restaurante.adicionarProduto("Combos", new Produto("Sanduíche", "Descrição", 25, false, false));

        SwingUtilities.invokeAndWait(() -> {
            JTabbedPane abas = buscar(new PainelRestaurante(restaurante), JTabbedPane.class).getFirst();
            JList<?> lista = buscar((Container) abas.getComponentAt(0), JList.class).getFirst();
            assertEquals("Combos", lista.getModel().getElementAt(0));
            assertTrue(lista.getModel().getElementAt(1).toString().contains("Sanduíche"));
            assertTrue(lista.getModel().getElementAt(1).toString().contains("indisponível"));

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

        SwingUtilities.invokeAndWait(() -> {
            JList<?> lista = buscar(new PainelRestaurante(restaurante), JList.class).getFirst();
            assertEquals("Pratos do dia", lista.getModel().getElementAt(0));
            assertTrue(lista.getModel().getElementAt(1).toString().contains("Sanduíche"));
            assertTrue(lista.getModel().getElementAt(2).toString().contains("Bolo"));
            assertEquals("Combos", lista.getModel().getElementAt(3));
            assertTrue(lista.getModel().getElementAt(7).toString().contains("Torta"));
        });
    }

    private static <T extends Component> List<T> buscar(Container painel, Class<T> tipo) {
        List<T> encontrados = new ArrayList<>();
        for (Component componente : painel.getComponents()) {
            if (tipo.isInstance(componente)) {
                encontrados.add(tipo.cast(componente));
            }
            if (componente instanceof Container interno) {
                encontrados.addAll(buscar(interno, tipo));
            }
        }
        return encontrados;
    }
}
