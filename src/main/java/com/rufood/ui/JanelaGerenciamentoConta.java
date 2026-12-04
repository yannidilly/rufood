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

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import com.rufood.exception.PersistenciaException;
import com.rufood.exception.RufoodException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Avaliacao;
import com.rufood.model.Cliente;
import com.rufood.model.Endereco;
import com.rufood.model.Motoboy;
import com.rufood.model.Restaurante;
import com.rufood.model.Usuario;
import com.rufood.repository.Repositorio;
import com.rufood.service.ContaService;
import com.rufood.service.GerenciadorSessao;
import com.rufood.service.VerificadorIntegridadeConta;

/**
 * Janela Swing avulsa para visualização e teste imediato do {@link PainelGerenciamentoConta} (GUI-06).
 * Permite alternar entre perfis de demonstração (Cliente, Restaurante e Motoboy) enquanto o fluxo
 * completo de login e navegação em {@link JanelaPrincipal} não estiver acoplado.
 */
// TODO [PLACEHOLDER - Aguardando GUI-01/GUI-02]: abrir PainelGerenciamentoConta a partir de JanelaPrincipal após autenticação em TelaLogin
public final class JanelaGerenciamentoConta extends JFrame {

    private static final long serialVersionUID = 1L;

    private final transient ContaService contaService;
    private final DefaultComboBoxModel<Usuario> modeloComboUsuarios = new DefaultComboBoxModel<>();
    private final JComboBox<Usuario> comboUsuarios = new JComboBox<>(modeloComboUsuarios);
    private PainelGerenciamentoConta painelConta;
    private boolean atualizandoComboProgramaticamente;

    public JanelaGerenciamentoConta(Usuario usuarioInicial, ContaService contaService) {
        super("RUFood — Gerenciamento de Conta");
        if (usuarioInicial == null || contaService == null) {
            throw new IllegalArgumentException("Usuário inicial e ContaService são obrigatórios.");
        }
        this.contaService = contaService;

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        configurarRenderizadorCombo();
        montarSeletorSessao(usuarioInicial);
        painelConta = new PainelGerenciamentoConta(
                usuarioInicial,
                contaService,
                this::atualizarListaAposRemocao);

        add(painelConta, BorderLayout.CENTER);
        registrarWindowListener();
        pack();
        setLocationRelativeTo(null);
    }

    private void configurarRenderizadorCombo() {
        comboUsuarios.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Usuario usuario) {
                    setText(usuario.descreverPerfil() + " (" + usuario.getEmail() + ")");
                }
                return this;
            }
        });
    }

    private void montarSeletorSessao(Usuario usuarioInicial) {
        Repositorio<Usuario> repo = contaService.getRepositorioUsuarios();
        if (repo == null) {
            return;
        }
        try {
            List<Usuario> cadastrados = repo.listar();
            if (cadastrados != null) {
                for (Usuario u : cadastrados) {
                    modeloComboUsuarios.addElement(u);
                }
            }
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Não foi possível carregar a lista de contas: " + ex.getMessage(),
                    "Erro de Persistência",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (modeloComboUsuarios.getSize() > 1) {
            modeloComboUsuarios.setSelectedItem(usuarioInicial);
            JPanel barraTopo = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
            barraTopo.setBorder(BorderFactory.createTitledBorder("Alternar Conta em Sessão (Modo Demonstração)"));
            barraTopo.add(new JLabel("Conta ativa:"));
            barraTopo.add(comboUsuarios);

            comboUsuarios.addItemListener(new TrocarUsuarioSessaoListener());
            add(barraTopo, BorderLayout.NORTH);
        }
    }

    private void atualizarListaAposRemocao() {
        Repositorio<Usuario> repo = contaService.getRepositorioUsuarios();
        if (repo == null) {
            return;
        }
        atualizandoComboProgramaticamente = true;
        try {
            modeloComboUsuarios.removeAllElements();
            List<Usuario> restantes = repo.listar();
            if (restantes != null) {
                for (Usuario restante : restantes) {
                    modeloComboUsuarios.addElement(restante);
                }
            }
            comboUsuarios.setSelectedItem(null);
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Não foi possível atualizar a lista de contas: " + ex.getMessage(),
                    "Erro de Persistência",
                    JOptionPane.ERROR_MESSAGE);
        } finally {
            atualizandoComboProgramaticamente = false;
        }
    }

    private void registrarWindowListener() {
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent evento) {
                dispose();
            }
        });
    }

    private final class TrocarUsuarioSessaoListener implements ItemListener {
        @Override
        public void itemStateChanged(ItemEvent evento) {
            if (!atualizandoComboProgramaticamente
                    && evento.getStateChange() == ItemEvent.SELECTED
                    && evento.getItem() instanceof Usuario selecionado
                    && painelConta != null) {
                try {
                    contaService.getGerenciadorSessao().iniciarSessao(selecionado);
                    painelConta.carregarDadosUsuario(selecionado);
                    pack();
                } catch (ValidacaoException ex) {
                    JOptionPane.showMessageDialog(
                            JanelaGerenciamentoConta.this,
                            ex.getMessage(),
                            "Erro de Sessão",
                            JOptionPane.WARNING_MESSAGE);
                }
            }
        }
    }

    // TODO [PLACEHOLDER - Aguardando PER-02]: substituir pelo UsuarioRepositorio definitivo com persistência em arquivo
    private static final class RepositorioUsuariosDemonstracao implements Repositorio<Usuario> {
        private final Map<Integer, Usuario> usuarios = new LinkedHashMap<>();

        @Override
        public void salvar(Usuario objeto) {
            usuarios.put(objeto.getId(), objeto);
        }

        @Override
        public Usuario buscar(int id) {
            return usuarios.get(id);
        }

        @Override
        public List<Usuario> listar() {
            return new ArrayList<>(usuarios.values());
        }

        @Override
        public void remover(int id) {
            usuarios.remove(id);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // TODO [PLACEHOLDER - Aguardando PER-02]: usar repositório em arquivo de usuários
                Repositorio<Usuario> repositorio = new RepositorioUsuariosDemonstracao();
                // TODO [PLACEHOLDER - Aguardando CON-02]: usar gerenciador de sessão oficial do módulo de login
                GerenciadorSessao sessao = new GerenciadorSessao();

                Cliente cliente = new Cliente(
                        "Ana Carolina Souza",
                        "ana.souza@rufood.com",
                        "123456",
                        new Endereco(5, 1),
                        "529.982.247-25",
                        85.50);

                Restaurante restaurante = new Restaurante(
                        "Cantina Universitária UFJF",
                        "cantina@rufood.com",
                        "123456",
                        new Endereco(2, 3),
                        "11.222.333/0001-81",
                        "Brasileira",
                        10,
                        22,
                        true,
                        8);
                restaurante.adicionarAvaliacao(new Avaliacao(5, "Comida excelente!", 1, cliente.getId(), restaurante.getId()));

                Motoboy motoboy = new Motoboy(
                        "Carlos Eduardo Lima",
                        "carlos.moto@rufood.com",
                        "123456",
                        new Endereco(3, 2),
                        "111.444.777-35",
                        7.50,
                        10,
                        true);
                motoboy.adicionarAvaliacao(new Avaliacao(5, "Entrega rápida!", 1, cliente.getId(), motoboy.getId()));

                repositorio.salvar(cliente);
                repositorio.salvar(restaurante);
                repositorio.salvar(motoboy);
                sessao.iniciarSessao(cliente);

                // TODO [PLACEHOLDER - Aguardando DOM-05/DOM-06]: conectar VerificadorIntegridadeConta à consulta real de pedidos em andamento
                ContaService service = new ContaService(
                        repositorio,
                        sessao,
                        VerificadorIntegridadeConta.semRestricoes());
                JanelaGerenciamentoConta janela = new JanelaGerenciamentoConta(cliente, service);
                janela.setVisible(true);
            } catch (RufoodException ex) {
                JOptionPane.showMessageDialog(
                        null,
                        "Erro ao inicializar dados de demonstração: " + ex.getMessage(),
                        "Erro de Inicialização",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
