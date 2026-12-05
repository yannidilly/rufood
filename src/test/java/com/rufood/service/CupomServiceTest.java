package com.rufood.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.rufood.exception.CupomInvalidoException;
import com.rufood.model.Cupom;

class CupomServiceTest {

    @Test
    void deveCriarEListarCuponsApenasDoRestauranteCriador() throws CupomInvalidoException {
        CupomService service = new CupomService();
        LocalDate amanha = LocalDate.now().plusDays(1);

        service.criarCupomFixo("1", "ru10", amanha, new BigDecimal("10.00"));
        service.criarCupomPercentual("1", "dez", amanha, new BigDecimal("10"));
        service.criarCupomFixo("2", "ru10", amanha, new BigDecimal("5.00"));

        List<Cupom> doRestaurante1 = service.listarPorRestaurante("1");
        assertEquals(2, doRestaurante1.size());
        assertEquals(1, service.listarPorRestaurante("2").size());
        assertEquals(3, service.listarTodos().size());
    }

    @Test
    void deveImpedirCodigoDuplicadoNoMesmoRestaurante() throws CupomInvalidoException {
        CupomService service = new CupomService();
        LocalDate amanha = LocalDate.now().plusDays(1);

        service.criarCupomFixo("1", "PROMO", amanha, new BigDecimal("10.00"));

        assertThrows(CupomInvalidoException.class,
                () -> service.criarCupomPercentual("1", " promo ", amanha, new BigDecimal("15")));
    }

    @Test
    void deveValidarRestauranteEPrazoAoBuscarCupomParaPedido() throws CupomInvalidoException {
        CupomService service = new CupomService();
        LocalDate hoje = LocalDate.of(2026, 12, 4);

        service.criarCupomFixo("1", "ATIVO", hoje.plusDays(1), new BigDecimal("8.00"));
        service.criarCupomFixo("1", "VENCIDO", hoje.minusDays(1), new BigDecimal("8.00"));

        Cupom encontrado = service.buscarParaPedido("1", "ativo", hoje);
        assertEquals("ATIVO", encontrado.getCodigo());

        assertThrows(CupomInvalidoException.class, () -> service.buscarParaPedido("2", "ATIVO", hoje));
        assertThrows(CupomInvalidoException.class, () -> service.buscarParaPedido("1", "VENCIDO", hoje));
    }
}
