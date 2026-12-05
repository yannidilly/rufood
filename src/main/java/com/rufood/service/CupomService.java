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

public class CupomService {

    private final Map<String, Cupom> cupons = new LinkedHashMap<>();

    public Cupom criarCupomFixo(String restauranteId, String codigo, LocalDate validade,
                                BigDecimal valor) throws CupomInvalidoException {
        return registrar(new CupomFixo(codigo, restauranteId, validade, valor));
    } // Essa função cria um cupom fixo, chamando o construtor da classe CupomFixo e registrando o cupom criado no mapa de cupons

    public Cupom criarCupomPercentual(String restauranteId, String codigo, LocalDate validade,
                                      BigDecimal percentual) throws CupomInvalidoException {
        return registrar(new CupomPercentual(codigo, restauranteId, validade, percentual));
    }// Essa função cria um cupom percentual, chamando o construtor da classe CupomPercentual e registrando o cupom criado no mapa de cupons

    public Cupom buscarParaPedido(String restauranteId, String codigo, LocalDate hoje)
            throws CupomInvalidoException {
        if (codigo == null || codigo.isBlank()) {
            throw new CupomInvalidoException("Informe o código do cupom.");
        }// Essa função busca um cupom para um pedido, verificando se o código é válido e se o cupom está vigente
        Cupom cupom = cupons.get(chave(restauranteId, codigo));
        if (cupom == null) {
            throw new CupomInvalidoException("Cupom " + Cupom.normalizarCodigo(codigo)
                    + " não encontrado neste restaurante.");
        }// Verifica se o cupom existe no mapa de cupons, caso não exista lança uma exceção
        if (!cupom.estaVigente(hoje)) {
            throw new CupomInvalidoException("O cupom " + cupom.getCodigo() + " está vencido.");
        }// Verifica se o cupom está vigente, caso não esteja lança uma exceção
        return cupom;
        //retorna o cupom 
    }


    public List<Cupom> listarPorRestaurante(String restauranteId) {
        List<Cupom> resultado = new ArrayList<>();
        for (Cupom cupom : cupons.values()) {
            if (cupom.pertenceAoRestaurante(restauranteId)) {
                resultado.add(cupom);// Adiciona o cupom à lista de resultado se ele pertence ao restaurante
            }
        }// O for pequisa sobre todos os cupons do restaurante e adiciona na lista de resultado
        return resultado;
    }

    public List<Cupom> listarTodos() {
        return Collections.unmodifiableList(new ArrayList<>(cupons.values()));
    }

    // carrega a Coleção de cupons. A coleção foi usada pois ela é generica, e pode ser usada qualquer coleção. Lista ou conjunto
    public void carregar(Collection<Cupom> existentes) {
        for (Cupom cupom : existentes) {
            cupons.put(chave(cupom.getRestauranteId(), cupom.getCodigo()), cupom);
        }
    }

    private Cupom registrar(Cupom cupom) throws CupomInvalidoException {
        String chave = chave(cupom.getRestauranteId(), cupom.getCodigo());
        if (cupons.containsKey(chave)) {
            throw new CupomInvalidoException(
                    "Já existe o cupom " + cupom.getCodigo() + " neste restaurante."); // Vê se o Cupom já existe
        }
        cupons.put(chave, cupom); //Se não existe, adiciona na lista de cupons
        return cupom;
    }

    private String chave(String restauranteId, String codigo) { // Cria uma chave única para o cupom, combinando o ID do restaurante e o código do cupom
        return restauranteId.trim() + "|" + Cupom.normalizarCodigo(codigo);
    }
}