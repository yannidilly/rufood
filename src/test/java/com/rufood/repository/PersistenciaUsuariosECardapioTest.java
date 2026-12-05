package com.rufood.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.rufood.exception.PersistenciaException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Cliente;
import com.rufood.model.Endereco;
import com.rufood.model.EntradaCardapio;
import com.rufood.model.Motoboy;
import com.rufood.model.Produto;
import com.rufood.model.Restaurante;
import com.rufood.model.Usuario;

class PersistenciaUsuariosECardapioTest {

    @TempDir
    Path pastaTemp;

    @Test
    void devePersistirERestaurarUsuariosComIdsEstaveis() throws PersistenciaException {
        Path arquivo = pastaTemp.resolve("usuarios.csv");
        UsuarioRepositorio repo = new UsuarioRepositorio(arquivo);

        Cliente cliente = new Cliente("Ana", "ana@rufood.com", "123", new Endereco(1, 2), "11122233344", 35.0);
        Restaurante restaurante = new Restaurante("Cantina", "cantina@rufood.com", "456",
                new Endereco(3, 4), "11222333000144", "Caseira", 10, 22, true, 5);
        Motoboy motoboy = new Motoboy("Beto", "beto@rufood.com", "789",
                new Endereco(5, 6), "99988877766", 6.0, 12, true);

        repo.salvar(cliente);
        repo.salvar(restaurante);
        repo.salvar(motoboy);

        UsuarioRepositorio novoRepo = new UsuarioRepositorio(arquivo);
        List<Usuario> carregados = novoRepo.listar();

        assertEquals(3, carregados.size());
        Cliente cLido = assertInstanceOf(Cliente.class, novoRepo.buscar(cliente.getId()));
        assertEquals("Ana", cLido.getNome());
        assertEquals(35.0, cLido.getSaldo(), 0.0001);

        Restaurante rLido = assertInstanceOf(Restaurante.class, novoRepo.buscar(restaurante.getId()));
        assertEquals("Caseira", rLido.getTipoComida());

        Motoboy mLido = assertInstanceOf(Motoboy.class, novoRepo.buscar(motoboy.getId()));
        assertEquals(12, mLido.getVolumeMaximo());

        Cliente novoDepois = new Cliente("Novo", "novo@rufood.com", "1", new Endereco(0, 0), "000", 0);
        assertTrue(novoDepois.getId() > motoboy.getId());
    }

    @Test
    void deveImpedirEmailDuplicadoEConsultarPorId() throws PersistenciaException {
        Path arquivo = pastaTemp.resolve("usuarios.csv");
        UsuarioRepositorio repo = new UsuarioRepositorio(arquivo);

        Cliente c1 = new Cliente("Ana", "ana@rufood.com", "123", new Endereco(1, 2), "111", 10.0);
        Cliente c2 = new Cliente("Outro", "ANA@rufood.com", "123", new Endereco(1, 2), "222", 10.0);

        repo.salvar(c1);
        assertThrows(PersistenciaException.class, () -> repo.salvar(c2));

        repo.remover(c1.getId());
        assertNull(repo.buscar(c1.getId()));
    }

    @Test
    void devePersistirCardapioPorRestaurante() throws PersistenciaException, ValidacaoException {
        Path arquivo = pastaTemp.resolve("cardapio.csv");
        CardapioRepositorio repo = new CardapioRepositorio(arquivo);

        Produto p1 = new Produto("Pizza", "Mussarela", 45.0, true, true);
        Produto p2 = new Produto("Suco", "Uva", 9.0, true, false);
        repo.salvar(new EntradaCardapio(10, "Pizzas", p1));
        repo.salvar(new EntradaCardapio(20, "Bebidas", p2));

        CardapioRepositorio novoRepo = new CardapioRepositorio(arquivo);
        List<EntradaCardapio> do10 = novoRepo.carregarDoRestaurante(10);

        assertEquals(1, do10.size());
        assertEquals(p1.getId(), do10.get(0).getId());
        assertEquals("Pizza", do10.get(0).getNome());
        assertTrue(do10.get(0).isPratoDoDia());
    }
}
