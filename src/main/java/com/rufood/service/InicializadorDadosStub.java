/*
 * Autor: Davi Santos - Matrícula: 202565136AC
 * Projeto RUFood — DCC025 Orientação a Objetos (UFJF)
 */
package com.rufood.service;

import com.rufood.exception.CodigoEntregaInvalidoException;
import com.rufood.exception.CupomInvalidoException;
import com.rufood.exception.DadosInvalidosException;
import com.rufood.exception.RemocaoContaException;
import com.rufood.exception.SaldoInsuficienteException;
import com.rufood.exception.TransicaoStatusInvalidaException;
import com.rufood.model.Cliente;
import com.rufood.model.Cupom;
import com.rufood.model.CupomFixo;
import com.rufood.model.CupomPercentual;
import com.rufood.model.Endereco;
import com.rufood.model.ItemCardapio;
import com.rufood.model.ItemPedido;
import com.rufood.model.Motoboy;
import com.rufood.model.Pedido;
import com.rufood.model.Restaurante;
import com.rufood.model.SecaoCardapio;
import com.rufood.model.Usuario;
import com.rufood.repository.Repositorio;
import com.rufood.repository.RepositorioMemoria;

import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Gerador da base de dados pré-preenchida do RUFood para apresentação e entrevista (QUA-05).
 * Instancia usuários dos três perfis, cardápios com seções/prato do dia/itens indisponíveis,
 * cupons ativos e vencidos, pedidos nos cinco status e avaliações com gorjeta, além de exportar
 * os arquivos em {@code data/} utilizando {@code try-with-resources}.
 */
// TODO: Substituir gravação temporária pela integração com os repositórios de arquivos definitivos [PER-02, PER-03 e PER-04]
public final class InicializadorDadosStub {

    private final Repositorio<Usuario> repositorioUsuarios;
    private final Repositorio<Pedido> repositorioPedidos;
    private final CupomService cupomService;
    private final ContaService contaService;

    private InicializadorDadosStub(Repositorio<Usuario> repositorioUsuarios,
                                   Repositorio<Pedido> repositorioPedidos,
                                   CupomService cupomService,
                                   ContaService contaService) {
        this.repositorioUsuarios = repositorioUsuarios;
        this.repositorioPedidos = repositorioPedidos;
        this.cupomService = cupomService;
        this.contaService = contaService;
    }

    public static InicializadorDadosStub carregarBasePadrao(Path diretorioDados)
            throws DadosInvalidosException, CupomInvalidoException,
            SaldoInsuficienteException, TransicaoStatusInvalidaException,
            CodigoEntregaInvalidoException, IOException {
        if (diretorioDados == null) {
            throw new IllegalArgumentException("O diretório de dados não pode ser nulo.");
        }

        RepositorioMemoria<Pedido> repoPedidos = new RepositorioMemoria<>();
        CupomService servicoCupons = new CupomService();

        RepositorioMemoria<Usuario> repoUsuarios = new RepositorioMemoria<>();
        GerenciadorSessao sessao = new GerenciadorSessao();

        VerificadorIntegridadeConta verificadorPedidosAtivos = usuario -> {
            for (Pedido pedido : repoPedidos.listarTodos()) {
                if (!pedido.getStatus().estaEmAndamento()) {
                    continue;
                }
                boolean vinculadoAoCliente = pedido.getCliente().equals(usuario);
                boolean vinculadoAoRestaurante = pedido.getRestaurante().equals(usuario);
                boolean vinculadoAoMotoboy = pedido.getMotoboy()
                        .map(m -> m.equals(usuario))
                        .orElse(false);
                if (vinculadoAoCliente || vinculadoAoRestaurante || vinculadoAoMotoboy) {
                    throw new RemocaoContaException(
                            "Não é possível remover a conta de '" + usuario.getNome()
                                    + "' pois há pedido em andamento (" + pedido.getId()
                                    + " - " + pedido.getStatus() + ").");
                }
            }
        };

        ContaService servicoConta = new ContaService(repoUsuarios, sessao, verificadorPedidosAtivos);
        popularEntidadesDemonstracao(repoUsuarios, repoPedidos, servicoCupons);

        InicializadorDadosStub contexto = new InicializadorDadosStub(
                repoUsuarios, repoPedidos, servicoCupons, servicoConta);
        contexto.gravarArquivosPersistencia(diretorioDados);
        return contexto;
    }

    private static void popularEntidadesDemonstracao(Repositorio<Usuario> repoUsuarios,
                                                     Repositorio<Pedido> repoPedidos,
                                                     CupomService servicoCupons)
            throws DadosInvalidosException, CupomInvalidoException,
            SaldoInsuficienteException, TransicaoStatusInvalidaException,
            CodigoEntregaInvalidoException {
        LocalDate hoje = LocalDate.now();

        // 1. Clientes
        Cliente ana = new Cliente(
                "CLI-01", "Ana Carolina Souza", "ana.souza", "123456", "(32) 99111-2233",
                new Endereco("Rua São Mateus", "450", "São Mateus", 5, 1),
                "52998224725", new BigDecimal("250.00"));

        Cliente bruno = new Cliente(
                "CLI-02", "Bruno Henrique Costa", "bruno.costa", "123456", "(32) 99222-3344",
                new Endereco("Av. Presidente Itamar Franco", "900", " São Mateus", 1, 4),
                "11144477735", new BigDecimal("220.00"));

        Cliente mariana = new Cliente(
                "CLI-03", "Mariana Ferreira", "mariana.ufjf", "123456", "(32) 99333-4455",
                new Endereco("Rua Olegário Maciel", "310", "Santa Helena", 4, 6),
                "98765432100", new BigDecimal("120.00"));

        // 2. Restaurantes + Cardápios em Seções + Prato do Dia + Itens Indisponíveis
        Restaurante cantinaUfjf = new Restaurante(
                "REST-01", "Cantina Universitária UFJF", "cantina.ufjf", "123456", "(32) 3229-1000",
                new Endereco("Campus Universitário", "100", "Martelos", 2, 3),
                "11222333000181", 8, true);

        SecaoCardapio secaoExecutivos = new SecaoCardapio("Pratos Executivos");
        ItemCardapio tropeiro = new ItemCardapio(
                "IT-101", "Tropeiro Mineiro Completo",
                "Feijão tropeiro, arroz branco, couve e lombo", new BigDecimal("24.90"), true, false);
        ItemCardapio parmegiana = new ItemCardapio(
                "IT-102", "Parmegiana de Frango",
                "Filé empanado com molho artesanal e purê", new BigDecimal("27.50"), true, false);
        ItemCardapio lasanhaIndisponivel = new ItemCardapio(
                "IT-103", "Lasanha Artesanal Bolonhesa",
                "Massa fresca gratinada (esgotada hoje)", new BigDecimal("29.00"), false, false);
        secaoExecutivos.adicionarItem(tropeiro);
        secaoExecutivos.adicionarItem(parmegiana);
        secaoExecutivos.adicionarItem(lasanhaIndisponivel);

        SecaoCardapio secaoBebidasCantina = new SecaoCardapio("Bebidas Naturais e Latas");
        ItemCardapio sucoLaranja = new ItemCardapio(
                "IT-104", "Suco de Laranja 500ml", "Natural espremido na hora", new BigDecimal("8.50"));
        ItemCardapio refriLata = new ItemCardapio(
                "IT-105", "Refrigerante Lata 350ml", "Guaraná ou Cola gelado", new BigDecimal("6.00"));
        secaoBebidasCantina.adicionarItem(sucoLaranja);
        secaoBebidasCantina.adicionarItem(refriLata);

        cantinaUfjf.getCardapio().adicionarSecao(secaoExecutivos);
        cantinaUfjf.getCardapio().adicionarSecao(secaoBebidasCantina);
        cantinaUfjf.getCardapio().definirPratoDoDia(tropeiro);

        Restaurante pizzariaCampus = new Restaurante(
                "REST-02", "Pizzaria Forno do Campus", "forno.campus", "123456", "(32) 3232-8080",
                new Endereco("Rua Benjamin Constant", "780", "Centro", 6, 2),
                "11444777000161", 6, true);

        SecaoCardapio secaoPizzas = new SecaoCardapio("Pizzas Tradicionais");
        ItemCardapio pizzaMarguerita = new ItemCardapio(
                "IT-201", "Pizza Marguerita Grande",
                "Muçarela, tomate italiano e manjericão fresco", new BigDecimal("48.00"));
        ItemCardapio pizzaCalabresa = new ItemCardapio(
                "IT-202", "Pizza Calabresa Artesanal",
                "Calabresa defumada e cebola roxa", new BigDecimal("52.00"));
        ItemCardapio pizzaTrufadaIndisponivel = new ItemCardapio(
                "IT-203", "Pizza Trufada Especial",
                "Cogumelos frescos e azeite trufado (indisponível)", new BigDecimal("68.00"), false, false);
        secaoPizzas.adicionarItem(pizzaMarguerita);
        secaoPizzas.adicionarItem(pizzaCalabresa);
        secaoPizzas.adicionarItem(pizzaTrufadaIndisponivel);

        SecaoCardapio secaoSobremesas = new SecaoCardapio("Bebidas e Sobremesas");
        ItemCardapio petitGateau = new ItemCardapio(
                "IT-204", "Petit Gâteau", "Bolo quente de chocolate com sorvete", new BigDecimal("18.00"));
        ItemCardapio aguaGas = new ItemCardapio(
                "IT-205", "Água com Gás 500ml", "Garrafa gelada", new BigDecimal("5.50"));
        secaoSobremesas.adicionarItem(petitGateau);
        secaoSobremesas.adicionarItem(aguaGas);

        pizzariaCampus.getCardapio().adicionarSecao(secaoPizzas);
        pizzariaCampus.getCardapio().adicionarSecao(secaoSobremesas);
        pizzariaCampus.getCardapio().definirPratoDoDia(pizzaMarguerita);

        // 3. Motoboys
        Motoboy carlosMoto = new Motoboy(
                "MOT-01", "Carlos Eduardo Lima", "carlos.moto", "123456", "(32) 98877-6655",
                new Endereco("Av. Rio Branco", "1200", "Centro", 2, 2),
                "39053344705", "RUF-2026", true);

        Motoboy julianaMoto = new Motoboy(
                "MOT-02", "Juliana Rocha", "juliana.moto", "123456", "(32) 98765-4321",
                new Endereco("Rua Halfeld", "620", "Centro", 5, 3),
                "12345678909", "JFA-9080", true);

        repoUsuarios.salvar(ana);
        repoUsuarios.salvar(bruno);
        repoUsuarios.salvar(mariana);
        repoUsuarios.salvar(cantinaUfjf);
        repoUsuarios.salvar(pizzariaCampus);
        repoUsuarios.salvar(carlosMoto);
        repoUsuarios.salvar(julianaMoto);

        // 4. Cupons ativos e vencidos nos dois restaurantes
        List<Cupom> listaCupons = new ArrayList<>();
        listaCupons.add(new CupomFixo("BEMVINDO10", "REST-01", hoje.plusDays(30), new BigDecimal("10.00")));
        Cupom cupomUfjf15 = new CupomPercentual("UFJF15", "REST-01", hoje.plusDays(15), new BigDecimal("15"));
        listaCupons.add(cupomUfjf15);
        listaCupons.add(new CupomFixo("EXPIRADO20", "REST-01", hoje.minusDays(10), new BigDecimal("20.00")));

        Cupom cupomPizza12 = new CupomFixo("PIZZA12", "REST-02", hoje.plusDays(20), new BigDecimal("12.00"));
        listaCupons.add(cupomPizza12);
        listaCupons.add(new CupomPercentual("CALOURO10", "REST-02", hoje.plusDays(25), new BigDecimal("10")));
        listaCupons.add(new CupomFixo("ANTIGO5", "REST-02", hoje.minusDays(5), new BigDecimal("5.00")));
        servicoCupons.carregar(listaCupons);

        // 5. Cinco pedidos cobrindo todas as situações + avaliação e gorjeta
        // PED-01: AGUARDANDO_ACEITE
        Pedido ped01 = new Pedido(
                "PED-01",
                bruno,
                cantinaUfjf,
                List.of(new ItemPedido(parmegiana, 1), new ItemPedido(sucoLaranja, 1)),
                bruno.getEndereco(),
                "1042");

        // PED-02: EM_PREPARO (com cupom fixo PIZZA12)
        Pedido ped02 = new Pedido(
                "PED-02",
                ana,
                pizzariaCampus,
                List.of(new ItemPedido(pizzaMarguerita, 1), new ItemPedido(petitGateau, 1)),
                ana.getEndereco(),
                cupomPizza12,
                hoje,
                "2085");
        ped02.aceitar();

        // PED-03: EM_ENTREGA (com motoboy Juliana, código 3099 pronto para encerrar na apresentação)
        Pedido ped03 = new Pedido(
                "PED-03",
                bruno,
                pizzariaCampus,
                List.of(new ItemPedido(pizzaCalabresa, 1), new ItemPedido(aguaGas, 2)),
                bruno.getEndereco(),
                "3099");
        ped03.aceitar();
        ped03.iniciarEntrega(julianaMoto);

        // PED-04: ENTREGUE + Avaliado + Gorjeta opcional debitada do saldo
        Pedido ped04 = new Pedido(
                "PED-04",
                ana,
                cantinaUfjf,
                List.of(new ItemPedido(tropeiro, 2), new ItemPedido(refriLata, 2)),
                ana.getEndereco(),
                cupomUfjf15,
                hoje,
                "4011");
        ped04.aceitar();
        ped04.iniciarEntrega(carlosMoto);
        ped04.confirmarEntrega("4011");
        ped04.avaliarEntrega(
                5, "Tropeiro impecável e muito bem servido!",
                5, "Entrega rápida e cordial!",
                new BigDecimal("6.00"));

        // PED-05: RECUSADO (saldo de Mariana estornado automaticamente)
        Pedido ped05 = new Pedido(
                "PED-05",
                mariana,
                cantinaUfjf,
                List.of(new ItemPedido(parmegiana, 1)),
                mariana.getEndereco(),
                "5077");
        ped05.recusar();

        repoPedidos.salvar(ped01);
        repoPedidos.salvar(ped02);
        repoPedidos.salvar(ped03);
        repoPedidos.salvar(ped04);
        repoPedidos.salvar(ped05);
    }

    public void gravarArquivosPersistencia(Path diretorioDados) throws IOException {
        Files.createDirectories(diretorioDados);
        gravarUsuarios(diretorioDados.resolve("usuarios.txt"));
        gravarCardapios(diretorioDados.resolve("cardapios.txt"));
        gravarCupons(diretorioDados.resolve("cupons.txt"));
        gravarPedidos(diretorioDados.resolve("pedidos.txt"));
    }

    private void gravarUsuarios(Path arquivo) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(arquivo, StandardCharsets.UTF_8)) {
            writer.write("#id|perfil|nome|login|senhaPadraoDemo|telefone|logradouro|numero|bairro|x|y|doc|extra");
            writer.newLine();
            for (Usuario u : repositorioUsuarios.listarTodos()) {
                Endereco e = u.getEndereco();
                String doc = "-";
                String extra = "-";
                if (u instanceof Cliente c) {
                    doc = c.getCpf();
                    extra = "SALDO=" + c.getSaldo();
                } else if (u instanceof Restaurante r) {
                    doc = r.getCnpj();
                    extra = "ABERTO=" + r.isAberto() + ";LIMITE=" + r.getLimitePedidosSimultaneos()
                            + ";MEDIA=" + r.calcularMediaAvaliacoes();
                } else if (u instanceof Motoboy m) {
                    doc = m.getCpf();
                    extra = "PLACA=" + m.getPlacaVeiculo() + ";GORJETAS=" + m.getSaldoGorjetas()
                            + ";MEDIA=" + m.calcularMediaAvaliacoes();
                }
                writer.write(String.join("|",
                        u.getId(), u.getPerfil(), u.getNome(), u.getLogin(), "123456",
                        u.getTelefone(), e.getLogradouro(), e.getNumero(), e.getBairro(),
                        Integer.toString(e.getCoordenadaX()), Integer.toString(e.getCoordenadaY()),
                        doc, extra));
                writer.newLine();
            }
        }
    }

    private void gravarCardapios(Path arquivo) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(arquivo, StandardCharsets.UTF_8)) {
            writer.write("#restauranteId|secao|itemId|nome|preco|disponivel|pratoDoDia|descricao");
            writer.newLine();
            for (Usuario u : repositorioUsuarios.listarTodos()) {
                if (u instanceof Restaurante restaurante) {
                    for (SecaoCardapio secao : restaurante.getCardapio().getSecoes()) {
                        for (ItemCardapio item : secao.getItens()) {
                            writer.write(String.join("|",
                                    restaurante.getId(),
                                    secao.getNome(),
                                    item.getId(),
                                    item.getNome(),
                                    item.getPreco().toPlainString(),
                                    Boolean.toString(item.isDisponivel()),
                                    Boolean.toString(item.isPratoDoDia()),
                                    item.getDescricao()));
                            writer.newLine();
                        }
                    }
                }
            }
        }
    }

    private void gravarCupons(Path arquivo) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(arquivo, StandardCharsets.UTF_8)) {
            writer.write("#restauranteId|codigo|tipo|valor|validade|vigenteHoje");
            writer.newLine();
            LocalDate hoje = LocalDate.now();
            for (Cupom c : cupomService.listarTodos()) {
                writer.write(String.join("|",
                        c.getRestauranteId(),
                        c.getCodigo(),
                        c.getTipo(),
                        c.getValor().toPlainString(),
                        c.getValidade().toString(),
                        Boolean.toString(c.estaVigente(hoje))));
                writer.newLine();
            }
        }
    }

    private void gravarPedidos(Path arquivo) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(arquivo, StandardCharsets.UTF_8)) {
            writer.write("#pedidoId|status|clienteId|restauranteId|motoboyId|volume|subtotal|desconto|frete|total|gorjeta|codigoEntrega");
            writer.newLine();
            for (Pedido p : repositorioPedidos.listarTodos()) {
                String idMotoboy = p.getMotoboy().map(Motoboy::getId).orElse("-");
                writer.write(String.join("|",
                        p.getId(),
                        p.getStatus().name(),
                        p.getCliente().getId(),
                        p.getRestaurante().getId(),
                        idMotoboy,
                        Integer.toString(p.calcularVolume()),
                        p.calcularSubtotal().toPlainString(),
                        p.getDesconto().toPlainString(),
                        p.calcularFrete().toPlainString(),
                        p.calcularValorTotal().toPlainString(),
                        p.getGorjeta().toPlainString(),
                        p.getCodigoEntrega()));
                writer.newLine();
            }
        }
    }

    public Repositorio<Usuario> getRepositorioUsuarios() {
        return repositorioUsuarios;
    }

    public Repositorio<Pedido> getRepositorioPedidos() {
        return repositorioPedidos;
    }

    public List<Cupom> getCupons() {
        return Collections.unmodifiableList(cupomService.listarTodos());
    }

    public ContaService getContaService() {
        return contaService;
    }
}
