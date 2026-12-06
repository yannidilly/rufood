package com.rufood.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.rufood.model.Cliente;
import com.rufood.model.Endereco;
import com.rufood.model.Motoboy;
import com.rufood.model.Restaurante;
import com.rufood.model.Usuario;
import com.rufood.repository.UsuarioRepositorio;

class CadastroServiceTest {

    @TempDir
    Path pastaTemp;

    @Test
    void devePersistirNovoClienteComProximoIdESemSobrescreverClienteExistenteAoAdicionarCredito()
            throws Exception {
        UsuarioRepositorio repositorio = new UsuarioRepositorio(pastaTemp.resolve("usuarios.csv"));
        Cliente clienteExistente = new Cliente(1, "Cliente Demo", "demo@example.com", "Demo123",
                new Endereco(1, 1), "52998224725", 100.0);
        repositorio.salvar(clienteExistente);

        List<Usuario> usuarios = new ArrayList<>(repositorio.listar());
        CadastroService cadastro = new CadastroService(usuarios, repositorio);

        Cliente novoCliente = cadastro.cadastrarCliente(
                "Novo Cliente",
                "novo@example.com",
                "Senha123",
                new Endereco(3, 4),
                "11144477735");

        assertEquals(2, novoCliente.getId());

        ClienteService clienteService = new ClienteService(repositorio);
        clienteService.adicionarCredito(novoCliente, 50.0);

        List<Usuario> persistidos = repositorio.listar();
        assertEquals(2, persistidos.size());

        Cliente demoNoArquivo = (Cliente) repositorio.buscar(1);
        Cliente novoNoArquivo = (Cliente) repositorio.buscar(2);
        assertNotNull(demoNoArquivo);
        assertNotNull(novoNoArquivo);
        assertEquals("Cliente Demo", demoNoArquivo.getNome());
        assertEquals(100.0, demoNoArquivo.getSaldo(), 0.0001);
        assertEquals("Novo Cliente", novoNoArquivo.getNome());
        assertEquals(50.0, novoNoArquivo.getSaldo(), 0.0001);
    }

    @Test
    void deveGerarIdsSequenciaisAoCadastrarDiferentesPerfis() throws Exception {
        UsuarioRepositorio repositorio = new UsuarioRepositorio(pastaTemp.resolve("usuarios.csv"));
        List<Usuario> usuarios = new ArrayList<>();
        CadastroService cadastro = new CadastroService(usuarios, repositorio);

        Cliente cliente = cadastro.cadastrarCliente("Cliente Um", "c1@example.com", "Senha123",
                new Endereco(1, 1), "52998224725");
        Restaurante restaurante = cadastro.cadastrarRestaurante("Restaurante Um", "r1@example.com", "Senha123",
                new Endereco(2, 2), "11222333000181", "Lanches", 10, 22, 10);
        Motoboy motoboy = cadastro.cadastrarMotoboy("Motoboy Um", "m1@example.com", "Senha123",
                new Endereco(3, 3), "11144477735", 5.0, 10);

        assertEquals(1, cliente.getId());
        assertEquals(2, restaurante.getId());
        assertEquals(3, motoboy.getId());
        assertEquals(3, repositorio.listar().size());
    }
}
