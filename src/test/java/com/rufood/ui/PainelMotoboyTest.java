package com.rufood.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.rufood.exception.PersistenciaException;
import com.rufood.model.Avaliacao;
import com.rufood.model.Cliente;
import com.rufood.model.Endereco;
import com.rufood.model.Item;
import com.rufood.model.Motoboy;
import com.rufood.model.Pedido;
import com.rufood.model.Produto;
import com.rufood.model.Restaurante;
import com.rufood.model.Usuario;
import com.rufood.repository.AvaliacaoRepositorio;
import com.rufood.repository.Repositorio;

class PainelMotoboyTest {

    @TempDir
    Path pastaTemp;

    @Test
    void formataValoresEDatasNoPadraoBrasileiro() {
        assertEquals("R$ 12,50", PainelMotoboy.formatarValor(new java.math.BigDecimal("12.5")).replace(' ', ' '));
        assertEquals("05/12/2026", PainelMotoboy.formatarData(LocalDate.of(2026, 12, 5)));
        assertEquals("—", PainelMotoboy.formatarData(null));
    }

    @Test
    void extratoMostraEntregasGorjetaGanhosPorDiaETotal() throws Exception {
        Endereco endereco = new Endereco(2, 3);
        Restaurante restaurante = new Restaurante("Cantina", "cantina@rufood.com", "123", new Endereco(0, 0),
                "11222333000181", "Caseira", 0, 24, true, 5);
        restaurante.adicionarSecao("Pratos");
        Produto prato = new Produto("PF", "Arroz", 20.0, true, false);
        restaurante.adicionarProduto("Pratos", prato);
        Cliente cliente = new Cliente("Ana", "ana@rufood.com", "123", endereco, "52998224725", 500.0);
        Motoboy motoboy = new Motoboy("Beto", "beto@rufood.com", "123", new Endereco(1, 1), "11144477735",
                0.0, 10, true);

        Pedido pedido = new Pedido(cliente, endereco, restaurante);
        pedido.addItem(new Item(prato, 1));
        pedido.confirmar(cliente, LocalDate.now());
        pedido.avancarPedido(restaurante);
        pedido.avancarPedido(restaurante);
        pedido.retirarPedido(motoboy);
        pedido.avancarPedido(cliente);

        AvaliacaoRepositorio avaliacoes = new AvaliacaoRepositorio(pastaTemp.resolve("avaliacoes.csv"));
        avaliacoes.salvarTodos(List.of(
                new Avaliacao(5, "ótimo", LocalDateTime.now(), pedido.getId(), cliente.getId(), motoboy.getId(), 3.5)));

        Repositorio<Pedido> pedidos = new Repositorio<>() {
            @Override
            public void salvar(Pedido p) {
            }

            @Override
            public Pedido buscar(int id) {
                return null;
            }

            @Override
            public List<Pedido> listar() throws PersistenciaException {
                return List.of(pedido);
            }

            @Override
            public void remover(int id) {
            }
        };
        Repositorio<Usuario> usuarios = new Repositorio<>() {
            @Override
            public void salvar(Usuario u) {
            }

            @Override
            public Usuario buscar(int id) {
                return null;
            }

            @Override
            public List<Usuario> listar() {
                return List.of();
            }

            @Override
            public void remover(int id) {
            }
        };

        SwingUtilities.invokeAndWait(() -> {
            PainelMotoboy painel = new PainelMotoboy(motoboy, pedidos, usuarios, avaliacoes);

            List<JTable> tabelas = buscar(painel, JTable.class);
            // tabelas: disponíveis, meus pedidos, entregas do extrato, ganhos por dia
            JTable entregas = tabelas.get(2);
            JTable porDia = tabelas.get(3);

            assertEquals(1, entregas.getRowCount());
            assertEquals(LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    entregas.getValueAt(0, 0));
            assertTrue(entregas.getValueAt(0, 3).toString().contains("3,50"));
            assertEquals(1, porDia.getRowCount());
            assertEquals(entregas.getValueAt(0, 4), porDia.getValueAt(0, 1));
            assertTrue(buscar(painel, JLabel.class).stream()
                    .anyMatch(l -> l.getText() != null && l.getText().startsWith("Ganho total: R$")
                            && l.getText().contains(entregas.getValueAt(0, 4).toString())));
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
