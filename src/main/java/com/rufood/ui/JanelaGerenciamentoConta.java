/*
 * Autor: Davi Santos - Matrícula: 202565136AC
 * Projeto RUFood — DCC025 Orientação a Objetos (UFJF)
 */
package com.rufood.ui;

import com.rufood.exception.DadosInvalidosException;
import com.rufood.model.Avaliacao;
import com.rufood.model.Cliente;
import com.rufood.model.Endereco;
import com.rufood.model.Motoboy;
import com.rufood.model.Restaurante;
import com.rufood.model.Usuario;
import com.rufood.repository.RepositorioMemoria;
import com.rufood.service.ContaService;
import com.rufood.service.GerenciadorSessao;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.math.BigDecimal;
import java.util.List;

/**
 * Janela Swing avulsa para visualização e teste imediato do {@link PainelGerenciamentoConta} (GUI-06).
 * Permite alternar entre perfis de demonstração (Cliente, Restaurante e Motoboy) enquanto a janela
 * principal integrada do sistema não estiver acoplada.
 */
// TODO: Integrar abertura desta tela/painel a partir do menu principal [Membro responsável / GUI-01 e GUI-02]
public final class JanelaGerenciamentoConta extends JFrame {

    private static final long serialVersionUID = 1L;

    private final transient ContaService contaService;
    private final DefaultComboBoxModel<Usuario> modeloComboUsuarios = new DefaultComboBoxModel<>();
    private final JComboBox<Usuario> comboUsuarios = new JComboBox<>(modeloComboUsuarios);
    private PainelGerenciamentoConta painelConta;

    public JanelaGerenciamentoConta(Usuario usuarioInicial, ContaService contaService) {
        super("RUFood — Gerenciamento de Conta");
        if (usuarioInicial == null || contaService == null) {
            throw new IllegalArgumentException("Usuário inicial e ContaService são obrigatórios.");
        }
        this.contaService = contaService;

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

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

    private void montarSeletorSessao(Usuario usuarioInicial) {
        List<Usuario> cadastrados = contaService.getRepositorioUsuarios().listarTodos();
        for (Usuario u : cadastrados) {
            modeloComboUsuarios.addElement(u);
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

    private boolean atualizandoComboProgramaticamente;

    private void atualizarListaAposRemocao() {
        atualizandoComboProgramaticamente = true;
        try {
            modeloComboUsuarios.removeAllElements();
            List<Usuario> restantes = contaService.getRepositorioUsuarios().listarTodos();
            for (Usuario restante : restantes) {
                modeloComboUsuarios.addElement(restante);
            }
            comboUsuarios.setSelectedItem(null);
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
                contaService.getGerenciadorSessao().iniciarSessao(selecionado);
                painelConta.carregarDadosUsuario(selecionado);
                pack();
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                RepositorioMemoria<Usuario> repositorio = new RepositorioMemoria<>();
                GerenciadorSessao sessao = new GerenciadorSessao();

                Cliente cliente = new Cliente(
                        "CLI-01",
                        "Ana Carolina Souza",
                        "ana.souza",
                        "123456",
                        "(32) 99111-2233",
                        new Endereco("Rua São Mateus", "450", "São Mateus", 5, 1),
                        "52998224725",
                        new BigDecimal("85.50"));

                Restaurante restaurante = new Restaurante(
                        "REST-01",
                        "Cantina Universitária UFJF",
                        "cantina.ufjf",
                        "123456",
                        "(32) 3229-1000",
                        new Endereco("Campus Universitário", "100", "Martelos", 2, 3),
                        "11222333000181",
                        8,
                        true);
                restaurante.adicionarAvaliacao(new Avaliacao(5, "Comida excelente!"));

                Motoboy motoboy = new Motoboy(
                        "MOT-01",
                        "Carlos Eduardo Lima",
                        "carlos.moto",
                        "123456",
                        "(32) 98877-6655",
                        new Endereco("Av. Rio Branco", "1200", "Centro", 3, 2),
                        "11144477735",
                        "RUF-2026",
                        true);
                motoboy.adicionarAvaliacao(new Avaliacao(5, "Entrega rápida!"));

                repositorio.salvar(cliente);
                repositorio.salvar(restaurante);
                repositorio.salvar(motoboy);
                sessao.iniciarSessao(cliente);

                ContaService service = new ContaService(repositorio, sessao);
                JanelaGerenciamentoConta janela = new JanelaGerenciamentoConta(cliente, service);
                janela.setVisible(true);
            } catch (DadosInvalidosException ex) {
                JOptionPane.showMessageDialog(
                        null,
                        "Erro ao inicializar dados de demonstração: " + ex.getMessage(),
                        "Erro de Inicialização",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
