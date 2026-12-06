package com.rufood.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

import com.rufood.exception.ValidacaoException;

class UsuarioTest {

    private static final Endereco ENDERECO = new Endereco(1, 1);

    @Test
    void usuariosComMesmaClasseEMesmoIdDevemSerIguais() throws ValidacaoException {
        Cliente original = new Cliente(90, "Ana", "ana@rufood.com", "senha123", ENDERECO, "52998224725", 10.0);
        Cliente recarregado = new Cliente(90, "Ana", "ana@rufood.com", "senha123", ENDERECO, "52998224725", 10.0);

        assertEquals(original, recarregado);
        assertEquals(original.hashCode(), recarregado.hashCode());
    }

    @Test
    void usuariosComIdsDiferentesOuClassesDiferentesNaoDevemSerIguais() throws ValidacaoException {
        Cliente cliente = new Cliente(91, "Ana", "ana@rufood.com", "senha123", ENDERECO, "52998224725", 10.0);
        Cliente outroCliente = new Cliente(92, "Ana", "ana@rufood.com", "senha123", ENDERECO, "52998224725", 10.0);
        Motoboy motoboyMesmoId = new Motoboy(91, "Bia", "bia@rufood.com", "senha123", ENDERECO, "11144477735",
                5.0, 5, true);

        assertNotEquals(cliente, outroCliente);
        assertNotEquals(cliente, motoboyMesmoId);
        assertNotEquals(cliente, null);
    }
}
