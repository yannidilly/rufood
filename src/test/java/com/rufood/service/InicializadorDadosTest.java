/*
 * Autor: Davi Santos - Matrícula: 202565136AC
 * Projeto RUFood — DCC025 Orientação a Objetos (UFJF)
 */
package com.rufood.service;

import com.rufood.exception.RemocaoContaException;
import com.rufood.model.Cupom;
import com.rufood.model.Pedido;
import com.rufood.model.Restaurante;
import com.rufood.model.StatusPedido;
import com.rufood.model.Usuario;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testes automatizados da carga inicial pré-preenchida para apresentação (QUA-05).
 */
class InicializadorDadosTest {

    @TempDir
    Path pastaTemporaria;

    @Test
    @DisplayName("Deve popular três perfis, cardápios com prato do dia/indisponíveis, cupons ativos/vencidos, 5 status de pedido e gravar arquivos")
    void deveCarregarBaseCompletaEGravarArquivos() throws Exception {
        InicializadorDadosStub base = InicializadorDadosStub.carregarBasePadrao(pastaTemporaria);

        assertEquals(7, base.getRepositorioUsuarios().listarTodos().size());
        assertEquals(6, base.getCupons().size());
        assertEquals(5, base.getRepositorioPedidos().listarTodos().size());

        // Verifica que os 5 status possíveis de Pedido estão representados na base
        Set<StatusPedido> statusEncontrados = EnumSet.noneOf(StatusPedido.class);
        for (Pedido pedido : base.getRepositorioPedidos().listarTodos()) {
            statusEncontrados.add(pedido.getStatus());
        }
        assertEquals(EnumSet.allOf(StatusPedido.class), statusEncontrados);

        // Verifica cupons ativos e vencidos
        LocalDate hoje = LocalDate.now();
        boolean temAtivo = false;
        boolean temVencido = false;
        for (Cupom c : base.getCupons()) {
            if (c.estaVigente(hoje)) {
                temAtivo = true;
            } else {
                temVencido = true;
            }
        }
        assertTrue(temAtivo);
        assertTrue(temVencido);

        // Verifica prato do dia e avaliação registrada em restaurante
        Usuario rest01 = base.getRepositorioUsuarios().buscarPorId("REST-01").orElseThrow();
        assertTrue(rest01 instanceof Restaurante);
        Restaurante cantina = (Restaurante) rest01;
        assertTrue(cantina.getCardapio().getPratoDoDia().isPresent());
        assertEquals(5.0, cantina.calcularMediaAvaliacoes(), 0.001);

        // Verifica regra de integridade conectada: CLI-02 tem pedido em andamento, logo não pode remover conta
        assertThrows(RemocaoContaException.class,
                () -> base.getContaService().removerConta("CLI-02"));

        // Verifica arquivos persistidos na pasta de dados
        assertTrue(Files.exists(pastaTemporaria.resolve("usuarios.txt")));
        assertTrue(Files.exists(pastaTemporaria.resolve("cardapios.txt")));
        assertTrue(Files.exists(pastaTemporaria.resolve("cupons.txt")));
        assertTrue(Files.exists(pastaTemporaria.resolve("pedidos.txt")));
    }
}
