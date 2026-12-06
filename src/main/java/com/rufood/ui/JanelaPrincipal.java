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
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.util.Collection;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

import com.rufood.exception.PersistenciaException;
import com.rufood.model.Cliente;
import com.rufood.model.EntradaCardapio;
import com.rufood.model.Motoboy;
import com.rufood.model.Restaurante;
import com.rufood.model.Usuario;
import com.rufood.repository.AvaliacaoRepositorio;
import com.rufood.repository.CardapioRepositorio;
import com.rufood.repository.CupomRepositorio;
import com.rufood.repository.PedidoRepositorio;
import com.rufood.repository.UsuarioRepositorio;
import com.rufood.service.AutenticacaoService;
import com.rufood.service.CadastroService;
import com.rufood.service.ContaService;
import com.rufood.service.CupomService;
import com.rufood.service.VerificadorIntegridadeConta;

public class JanelaPrincipal {
    private static final int LARGURA = 1280;
    private static final int ALTURA = 800;
    // Mínimo menor que as telas comuns (1366x768), senão o sistema operacional não deixa maximizar
    private static final int LARGURA_MINIMA = 1000;
    private static final int ALTURA_MINIMA = 600;

    private JFrame janela;
    private ContaService contaService;
    private AutenticacaoService autenticacaoService;
    private CadastroService cadastroService;
    private final CupomService cupons = new CupomService();
    private final UsuarioRepositorio usuarioRepositorioPadrao = new UsuarioRepositorio();
    private PedidoRepositorio pedidoRepositorio;

    public JanelaPrincipal() {
        this(null);
    }

    public JanelaPrincipal(ContaService contaService) {
        this.contaService = contaService;
    }

    public void configurarFluxoLogin(AutenticacaoService autenticacaoService, CadastroService cadastroService) {
        this.autenticacaoService = autenticacaoService;
        this.cadastroService = cadastroService;
    }

    // Cria e configura a janela principal do sistema
    public void desenha() {
        janela = new JFrame("RUFood");
        // Abre no tamanho padrão, limitado à área útil da tela (descontando barras do sistema)
        Rectangle tela = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        janela.setSize(Math.min(LARGURA, tela.width), Math.min(ALTURA, tela.height));
        janela.setMinimumSize(new Dimension(LARGURA_MINIMA, ALTURA_MINIMA));
        janela.setLocationRelativeTo(null);
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setLayout(new BorderLayout());
        janela.setVisible(true);
    }

    // Troca a tela que aparece dentro da janela
    public void mostrarTela(JPanel tela) {
        janela.getContentPane().removeAll();
        janela.getContentPane().add(tela, BorderLayout.CENTER);
        janela.revalidate();
        janela.repaint();
    }

    // Navegação por perfil integrada ao gerenciamento de conta (GUI-06)
    public void abrirAreaDoUsuario(Usuario usuario) {
        JPanel conteudo;
        if (usuario instanceof Restaurante restaurante) {
            conteudo = new PainelRestaurante(restaurante, cupons, obterPedidoRepositorio(usuario),
                    usuarioRepositorioPadrao);
        } else if (usuario instanceof Cliente cliente) {
            conteudo = new PainelCliente(cliente, obterPedidoRepositorio(usuario), obterUsuarios(usuario), cupons);
        } else if (usuario instanceof Motoboy motoboy) {
            conteudo = new PainelMotoboy(motoboy, obterPedidoRepositorio(usuario), usuarioRepositorioPadrao,
                    new AvaliacaoRepositorio());
        } else {
            JPanel painel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
            painel.add(new JLabel(usuario.descreverPerfil()));
            conteudo = painel;
        }

        JPanel container = new JPanel(new BorderLayout());
        JPanel barraSuperior = new JPanel(new BorderLayout(8, 4));
        barraSuperior.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        barraSuperior.add(new JLabel(usuario.descreverPerfil()), BorderLayout.WEST);

        JButton btnGerenciarConta = new JButton("Gerenciar Conta");
        btnGerenciarConta.addActionListener(e -> abrirGerenciamentoConta(usuario));
        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        acoes.add(btnGerenciarConta);
        if (autenticacaoService != null && cadastroService != null) {
            JButton sair = new JButton("Sair");
            sair.addActionListener(evento -> exibirSessaoEncerrada());
            acoes.add(sair);
        }
        barraSuperior.add(acoes, BorderLayout.EAST);

        container.add(barraSuperior, BorderLayout.NORTH);
        container.add(conteudo, BorderLayout.CENTER);
        mostrarTela(container);
    }

    /**
     * Abre a tela de gerenciamento de conta (GUI-06) dentro da janela principal.
     */
    public void abrirGerenciamentoConta(Usuario usuario) {
        ContaService servico = obterOuCriarContaService(usuario);
        abrirGerenciamentoConta(usuario, servico, () -> exibirSessaoEncerrada());
    }

    public void abrirGerenciamentoConta(Usuario usuario, ContaService servico, Runnable aoRemoverConta) {
        PainelGerenciamentoConta painelConta = new PainelGerenciamentoConta(
                usuario,
                servico,
                aoRemoverConta,
                () -> abrirAreaDoUsuario(usuario));
        mostrarTela(painelConta);
    }

    // Um único repositório por execução: todos os perfis enxergam e alteram os mesmos pedidos,
    // e os pedidos apontam para os mesmos objetos de usuário usados no login
    private PedidoRepositorio obterPedidoRepositorio(Usuario usuario) {
        if (pedidoRepositorio == null) {
            List<EntradaCardapio> cardapio = List.of();
            try {
                cardapio = new CardapioRepositorio().carregar();
            } catch (PersistenciaException e) {
                System.err.println("Erro ao carregar o cardápio dos pedidos: " + e.getMessage());
            }
            pedidoRepositorio = new PedidoRepositorio(obterUsuarios(usuario), cardapio, cupons);
            try {
                cupons.carregar(new CupomRepositorio().carregar());
                // A primeira leitura recoloca os pedidos gravados nos restaurantes (limite de pedidos em preparo)
                pedidoRepositorio.listar();
            } catch (PersistenciaException e) {
                System.err.println("Erro ao carregar os pedidos: " + e.getMessage());
            }
        }
        return pedidoRepositorio;
    }

    // Usuários da sessão: a lista viva do login, ou apenas o usuário atual quando não há login (modo demonstração)
    private Collection<? extends Usuario> obterUsuarios(Usuario usuario) {
        return (autenticacaoService != null) ? autenticacaoService.getUsuarios() : List.of(usuario);
    }

    private ContaService obterOuCriarContaService(Usuario usuario) {
        if (contaService != null) {
            return contaService;
        }
        UsuarioRepositorio usuarioRepositorio = new UsuarioRepositorio();
        AutenticacaoService autenticacao = (autenticacaoService != null)
                ? autenticacaoService
                : new AutenticacaoService(List.of(usuario));
        VerificadorIntegridadeConta verificador = VerificadorIntegridadeConta.porRepositoriosArquivo(
                usuarioRepositorio,
                new CardapioRepositorio(),
                new CupomRepositorio());
        contaService = new ContaService(usuarioRepositorio, autenticacao, verificador);
        return contaService;
    }

    private void exibirSessaoEncerrada() {
        if (autenticacaoService != null && cadastroService != null) {
            autenticacaoService.sair();
            mostrarTela(new TelaLogin(this, autenticacaoService, cadastroService));
            return;
        }
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 24));
        painel.add(new JLabel("Conta removida com sucesso. Sessão encerrada."));
        mostrarTela(painel);
    }
}
