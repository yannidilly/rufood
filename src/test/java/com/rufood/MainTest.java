package com.rufood;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.rufood.model.Cliente;
import com.rufood.model.Endereco;
import com.rufood.model.Restaurante;
import com.rufood.repository.UsuarioRepositorio;
import com.rufood.service.ClienteService;

class MainTest {

    @TempDir
    Path pastaTemp;

    @Test
    void deveCriarClienteDemoSemSobrescreverExistentesEReutilizarSaldoPersistido() throws Exception {
        Path arquivo = pastaTemp.resolve("usuarios.csv");
        UsuarioRepositorio repo = new UsuarioRepositorio(arquivo);
        Cliente existente = new Cliente(1, "Cliente Demonstração", "cliente@example.com", "123",
                new Endereco(5, 1), "52998224725", 100.0);
        Restaurante restaurante = new Restaurante(2, "Restaurante Demonstração", "restaurante@example.com", "123",
                new Endereco(2, 3), "11222333000181", "Lanches", 10, 22, true, 10);
        repo.salvar(existente);
        repo.salvar(restaurante);

        Cliente ana = Main.carregarOuCriarClienteDemo(repo);
        assertNotEquals(1, ana.getId());
        assertNotEquals(2, ana.getId());

        new ClienteService(repo).adicionarCredito(ana, 20.0);

        assertEquals(3, repo.listar().size());
        assertEquals("Cliente Demonstração", repo.buscar(1).getNome());
        Cliente anaRecarregada = Main.carregarOuCriarClienteDemo(repo);
        assertEquals(ana.getId(), anaRecarregada.getId());
        assertEquals(70.0, anaRecarregada.getSaldo(), 0.0001);
    }
}
