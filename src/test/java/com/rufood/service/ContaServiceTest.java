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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.rufood.exception.RemocaoContaException;
import com.rufood.exception.RufoodException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Cliente;
import com.rufood.model.Endereco;
import com.rufood.model.Item;
import com.rufood.model.Motoboy;
import com.rufood.model.Pedido;
import com.rufood.model.Produto;
import com.rufood.model.Restaurante;
import com.rufood.repository.UsuarioRepositorio;

class ContaServiceTest {

    @TempDir
    Path pastaTemp;

    @Test
    void deveRejeitarCpfECnpjInvalidosNaCriacaoDosUsuarios() {
        Endereco endereco = new Endereco(1, 2);

        assertThrows(ValidacaoException.class,
                () -> new Cliente("Ana", "ana@rufood.com", "123", endereco, null, 10.0));
        assertThrows(ValidacaoException.class,
                () -> new Cliente("Ana", "ana@rufood.com", "123", endereco, "", 10.0));
        assertThrows(ValidacaoException.class,
                () -> new Cliente("Ana", "ana@rufood.com", "123", endereco, "111.111.111-11", 10.0));

        assertThrows(ValidacaoException.class,
                () -> new Motoboy("Beto", "beto@rufood.com", "123", endereco, "00000000000", 5.0, 10, true));

        assertThrows(ValidacaoException.class,
                () -> new Restaurante("Cantina", "cantina@rufood.com", "123", endereco, "00000000000000",
                        "Caseira", 10, 22, true, 5));
    }

    @Test
    void deveEditarEPersistirContasComUsuarioRepositorioReal() throws RufoodException {
        Path arquivo = pastaTemp.resolve("usuarios.csv");
        UsuarioRepositorio repo = new UsuarioRepositorio(arquivo);
        Cliente cliente = new Cliente("Ana Silva", "ana@rufood.com", "1234",
                new Endereco(1, 2), "529.982.247-25", 50.0);
        repo.salvar(cliente);

        ContaService service = new ContaService(repo);
        service.editarCliente(cliente.getId(), "Ana Maria", "ana.maria@rufood.com",
                new Endereco(4, 5), "111.444.777-35");

        UsuarioRepositorio repoRecarregado = new UsuarioRepositorio(arquivo);
        Cliente lido = (Cliente) repoRecarregado.buscar(cliente.getId());
        assertNotNull(lido);
        assertEquals("Ana Maria", lido.getNome());
        assertEquals("ana.maria@rufood.com", lido.getEmail());
        assertEquals("111.444.777-35", lido.getCpf());
    }

    @Test
    void deveBloquearRemocaoComPedidoEmAndamentoELiberarAposEntregaOuCancelamento() throws Exception {
        Path arquivo = pastaTemp.resolve("usuarios.csv");
        UsuarioRepositorio repo = new UsuarioRepositorio(arquivo);

        Cliente cliente = new Cliente("Ana Silva", "ana@rufood.com", "1234",
                new Endereco(1, 2), "529.982.247-25", 100.0);
        Restaurante restaurante = new Restaurante("Cantina RU", "cantina@rufood.com", "1234",
                new Endereco(2, 3), "11.222.333/0001-81", "Caseira", 10, 22, true, 5);
        restaurante.adicionarSecao("Pratos");
        Produto prato = new Produto("PF Completo", "Arroz e feijão", 20.0, true, false);
        restaurante.adicionarProduto("Pratos", prato);

        Motoboy motoboy = new Motoboy("Carlos Lima", "carlos@rufood.com", "1234",
                new Endereco(3, 4), "111.444.777-35", 5.0, 10, true);

        repo.salvar(cliente);
        repo.salvar(restaurante);
        repo.salvar(motoboy);

        Pedido pedido = new Pedido(cliente, cliente.getEndereco(), restaurante);
        pedido.addItem(new Item(prato, 1));
        pedido.confirmar(cliente, LocalDate.now()); // AGUARDANDO_ACEITE

        AutenticacaoService auth = new AutenticacaoService(repo.listar());
        auth.entrar(restaurante.getEmail(), restaurante.getSenha());

        ContaService service = new ContaService(repo, auth, () -> List.of(pedido));

        // Bloqueado enquanto AGUARDANDO_ACEITE
        assertThrows(RemocaoContaException.class, () -> service.removerConta(restaurante.getId()));
        assertNotNull(repo.buscar(restaurante.getId()));

        // Avança até EM_ENTREGA com motoboy: ambos bloqueados
        pedido.avancarPedido(restaurante); // EM_PREPARO
        pedido.avancarPedido(restaurante); // AGUARDANDO_RETIRADA
        pedido.retirarPedido(motoboy); // EM_ENTREGA
        assertThrows(RemocaoContaException.class, () -> service.removerConta(motoboy.getId()));

        // Finaliza entrega (ENTREGUE): remoção liberada e persiste exclusão + encerra sessão
        pedido.avancarPedido(cliente); // ENTREGUE
        service.removerContaLogada();

        assertNull(repo.buscar(restaurante.getId()));
        assertNull(auth.getUsuarioLogado());
    }
}
