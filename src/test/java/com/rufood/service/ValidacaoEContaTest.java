/*
 * Autor: Davi Santos - Matrícula: 202565136AC
 * Projeto RUFood — DCC025 Orientação a Objetos (UFJF)
 */
package com.rufood.service;

import com.rufood.exception.DadosInvalidosException;
import com.rufood.exception.RemocaoContaException;
import com.rufood.exception.UsuarioNaoEncontradoException;
import com.rufood.model.Cliente;
import com.rufood.model.Endereco;
import com.rufood.model.ItemCardapio;
import com.rufood.model.ItemPedido;
import com.rufood.model.Motoboy;
import com.rufood.model.Restaurante;
import com.rufood.model.Usuario;
import com.rufood.repository.RepositorioMemoria;
import com.rufood.util.ValidadorUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testes automatizados (QUA-01) cobrindo validações de dados cadastrais (Cenário 1)
 * e fluxos completos de edição e remoção de contas (Cenário 6 — CON-03 e CON-04).
 */
class ValidacaoEContaTest {

    private static final String CPF_VALIDO_1 = "52998224725";
    private static final String CPF_VALIDO_2 = "11144477735";
    private static final String CNPJ_VALIDO_1 = "11222333000181";
    private static final String CNPJ_VALIDO_2 = "11444777000161";

    private RepositorioMemoria<Usuario> repositorio;
    private GerenciadorSessao sessao;
    private ContaService contaService;
    private Endereco enderecoBase;

    @BeforeEach
    void configurarAmbiente() throws DadosInvalidosException {
        repositorio = new RepositorioMemoria<>();
        sessao = new GerenciadorSessao();
        contaService = new ContaService(repositorio, sessao);
        enderecoBase = new Endereco("Rua da Bahia", "100", "Centro", 2, 3);
    }

    @Test
    @DisplayName("Deve rejeitar nomes vazios, nulos ou com apenas 1 caractere")
    void deveRejeitarNomeCurtoOuVazio() {
        assertThrows(DadosInvalidosException.class, () -> ValidadorUtil.validarNome(null));
        assertThrows(DadosInvalidosException.class, () -> ValidadorUtil.validarNome("   "));
        assertThrows(DadosInvalidosException.class, () -> ValidadorUtil.validarNome("A"));
        assertThrows(DadosInvalidosException.class, () -> ValidadorUtil.validarNome(" Z "));
    }

    @Test
    @DisplayName("Deve rejeitar CPF e CNPJ inválidos (dígitos incorretos ou repetidos)")
    void deveRejeitarCpfECnpjInvalidos() {
        assertThrows(DadosInvalidosException.class, () -> ValidadorUtil.validarCpf("111.111.111-11"));
        assertThrows(DadosInvalidosException.class, () -> ValidadorUtil.validarCpf("52998224720"));
        assertThrows(DadosInvalidosException.class, () -> ValidadorUtil.validarCpf("12345"));

        assertThrows(DadosInvalidosException.class, () -> ValidadorUtil.validarCnpj("00.000.000/0000-00"));
        assertThrows(DadosInvalidosException.class, () -> ValidadorUtil.validarCnpj("11222333000189"));
        assertThrows(DadosInvalidosException.class, () -> ValidadorUtil.validarCnpj("999999"));
    }

    @Test
    @DisplayName("Deve rejeitar preços e quantidades negativos ou iguais a zero")
    void deveRejeitarPrecosEQuantidadesNaoPositivos() throws DadosInvalidosException {
        assertThrows(IllegalArgumentException.class,
                () -> new ItemCardapio("IT-1", "Suco Natural", "Laranja", new BigDecimal("0.00")));
        assertThrows(IllegalArgumentException.class,
                () -> new ItemCardapio("IT-2", "Suco Natural", "Limão", new BigDecimal("-5.00")));

        ItemCardapio itemValido = new ItemCardapio(
                "IT-3", "Prato Executivo", "Arroz e feijão", new BigDecimal("22.00"));
        assertThrows(IllegalArgumentException.class, () -> new ItemPedido(itemValido, 0));
        assertThrows(IllegalArgumentException.class, () -> new ItemPedido(itemValido, -3));
    }

    @Test
    @DisplayName("Deve editar dados cadastrais de Cliente, Restaurante e Motoboy com persistência")
    void deveEditarTresPerfisComSucesso() throws Exception {
        Cliente cliente = new Cliente(
                "C1", "João Silva", "joao", "senha1", "32999990000", enderecoBase, CPF_VALIDO_1);
        Restaurante restaurante = new Restaurante(
                "R1", "Restaurante Central", "central", "senha2", "3232110000", enderecoBase, CNPJ_VALIDO_1);
        Motoboy motoboy = new Motoboy(
                "M1", "Pedro Moto", "pedro", "senha3", "32988881111", enderecoBase, CPF_VALIDO_1, "ABC-1234");

        repositorio.salvar(cliente);
        repositorio.salvar(restaurante);
        repositorio.salvar(motoboy);

        Endereco novoEndereco = new Endereco("Av. Independência", "500", "São Mateus", 6, 4);

        Cliente clienteEditado = contaService.editarCliente(
                "C1", "João Pedro Silva", "joao.pedro", "32999997777", novoEndereco, CPF_VALIDO_2);
        assertEquals("João Pedro Silva", clienteEditado.getNome());
        assertEquals("joao.pedro", clienteEditado.getLogin());
        assertEquals(CPF_VALIDO_2, clienteEditado.getCpf());
        assertEquals(novoEndereco, clienteEditado.getEndereco());

        Restaurante restauranteEditado = contaService.editarRestaurante(
                "R1", "Bistrô Universitário", "bistro.ufjf", "3232159999", novoEndereco, CNPJ_VALIDO_2, 12);
        assertEquals("Bistrô Universitário", restauranteEditado.getNome());
        assertEquals(CNPJ_VALIDO_2, restauranteEditado.getCnpj());
        assertEquals(12, restauranteEditado.getLimitePedidosSimultaneos());

        Motoboy motoboyEditado = contaService.editarMotoboy(
                "M1", "Pedro Henrique", "pedro.moto", "32988882222", novoEndereco, CPF_VALIDO_2, "xyz-9876");
        assertEquals("XYZ-9876", motoboyEditado.getPlacaVeiculo());
        assertEquals(3, repositorio.getContadorPersistencia());
    }

    @Test
    @DisplayName("Deve impedir edição para login já pertencente a outro usuário e manter atomicidade")
    void deveImpedirLoginDuplicadoEManterAtomicidade() throws Exception {
        Cliente cliente1 = new Cliente(
                "C1", "Maria Oliveira", "maria", "1234", "32911112222", enderecoBase, CPF_VALIDO_1);
        Cliente cliente2 = new Cliente(
                "C2", "Lucas Mendes", "lucas", "1234", "32933334444", enderecoBase, CPF_VALIDO_2);
        repositorio.salvar(cliente1);
        repositorio.salvar(cliente2);

        assertThrows(DadosInvalidosException.class, () -> contaService.editarCliente(
                "C1", "Maria Clara", "LUCAS", "32911112222", enderecoBase, CPF_VALIDO_1));

        assertThrows(DadosInvalidosException.class, () -> contaService.editarCliente(
                "C1", "Maria Alterada", "maria.nova", "32900000000", enderecoBase, "00000000000"));
        assertEquals("Maria Oliveira", cliente1.getNome());
        assertEquals("maria", cliente1.getLogin());
    }

    @Test
    @DisplayName("Deve remover conta existente, encerrar sessão ativa e bloquear remoção inválida")
    void deveRemoverContaEEncerrarSessaoComSeguranca() throws Exception {
        Cliente cliente = new Cliente(
                "C1", "Beatriz Costa", "bia", "segredo", "32977776666", enderecoBase, CPF_VALIDO_1);
        repositorio.salvar(cliente);
        sessao.iniciarSessao(cliente);
        assertTrue(sessao.possuiSessaoAtiva());

        contaService.removerConta("C1");

        assertFalse(sessao.possuiSessaoAtiva());
        assertTrue(repositorio.buscarPorId("C1").isEmpty());
        assertEquals(1, repositorio.getContadorPersistencia());

        assertThrows(UsuarioNaoEncontradoException.class, () -> contaService.removerConta("C1"));
    }

    @Test
    @DisplayName("Deve impedir exclusão de conta quando verificador de integridade apontar restrição")
    void deveImpedirRemocaoComRestricaoDeIntegridade() throws Exception {
        Cliente cliente = new Cliente(
                "C9", "Rafael Alves", "rafael", "123456", "32955554444", enderecoBase, CPF_VALIDO_1);
        repositorio.salvar(cliente);
        sessao.iniciarSessao(cliente);

        ContaService serviceComRegra = new ContaService(
                repositorio,
                sessao,
                usuario -> {
                    throw new RemocaoContaException("Usuário possui pedido em andamento.");
                });

        assertThrows(RemocaoContaException.class, () -> serviceComRegra.removerConta("C9"));
        assertTrue(repositorio.buscarPorId("C9").isPresent());
        assertTrue(sessao.possuiSessaoAtiva());
    }
}
