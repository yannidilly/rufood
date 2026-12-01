/*
 * Autor: Davi Santos - Matrícula: 202565136AC
 * Projeto RUFood — DCC025 Orientação a Objetos (UFJF)
 */
package com.rufood.service;

import com.rufood.exception.CupomInvalidoException;
import com.rufood.model.Cupom;
import com.rufood.model.CupomFixo;
import com.rufood.model.CupomPercentual;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Serviço para registro e busca validada de cupons promocionais por restaurante.
 */
// TODO: Substituir pela implementação real do [Marcos / DOM-07] na integração
public class CupomService {

    private final Map<String, Cupom> cupons = new LinkedHashMap<>();

    public Cupom criarCupomFixo(String restauranteId, String codigo, LocalDate validade,
                                BigDecimal valor) throws CupomInvalidoException {
        return registrar(new CupomFixo(codigo, restauranteId, validade, valor));
    }

    public Cupom criarCupomPercentual(String restauranteId, String codigo, LocalDate validade,
                                      BigDecimal percentual) throws CupomInvalidoException {
        return registrar(new CupomPercentual(codigo, restauranteId, validade, percentual));
    }

    public Cupom buscarParaPedido(String restauranteId, String codigo, LocalDate hoje)
            throws CupomInvalidoException {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new CupomInvalidoException("Informe o código do cupom.");
        }
        if (restauranteId == null || restauranteId.trim().isEmpty()) {
            throw new CupomInvalidoException("Informe o restaurante do pedido.");
        }
        Cupom cupom = cupons.get(chave(restauranteId, codigo));
        if (cupom == null) {
            throw new CupomInvalidoException("Cupom " + Cupom.normalizarCodigo(codigo)
                    + " não encontrado neste restaurante.");
        }
        if (!cupom.estaVigente(hoje)) {
            throw new CupomInvalidoException("O cupom " + cupom.getCodigo() + " está vencido.");
        }
        return cupom;
    }

    public List<Cupom> listarPorRestaurante(String restauranteId) {
        List<Cupom> resultado = new ArrayList<>();
        for (Cupom cupom : cupons.values()) {
            if (cupom.pertenceAoRestaurante(restauranteId)) {
                resultado.add(cupom);
            }
        }
        return Collections.unmodifiableList(resultado);
    }

    public List<Cupom> listarTodos() {
        return Collections.unmodifiableList(new ArrayList<>(cupons.values()));
    }

    public void carregar(Collection<Cupom> existentes) {
        if (existentes == null) {
            throw new IllegalArgumentException("A coleção de cupons não pode ser nula.");
        }
        for (Cupom cupom : existentes) {
            cupons.put(chave(cupom.getRestauranteId(), cupom.getCodigo()), cupom);
        }
    }

    private Cupom registrar(Cupom cupom) throws CupomInvalidoException {
        String chaveUnica = chave(cupom.getRestauranteId(), cupom.getCodigo());
        if (cupons.containsKey(chaveUnica)) {
            throw new CupomInvalidoException(
                    "Já existe o cupom " + cupom.getCodigo() + " neste restaurante.");
        }
        cupons.put(chaveUnica, cupom);
        return cupom;
    }

    private String chave(String restauranteId, String codigo) {
        return restauranteId.trim() + "|" + Cupom.normalizarCodigo(codigo);
    }
}
