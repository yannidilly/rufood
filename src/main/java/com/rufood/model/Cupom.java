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
package com.rufood.model;

import com.rufood.exception.CupomInvalidoException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public abstract class Cupom implements Descontavel {

    private final String codigo;
    private final String restauranteId;
    private final LocalDate validade;

    // Construtor protegido para ser chamado pelas subclasses, garantindo que os cupons sejam criados com dados válidos.
    protected Cupom(String codigo, String restauranteId, LocalDate validade)
    //Checa se o código, o restaurante e a validade são validas
            throws CupomInvalidoException {
        if (codigo == null || codigo.isBlank()) {
            throw new CupomInvalidoException("O código do cupom é obrigatório.");
        }
        if (restauranteId == null || restauranteId.isBlank()) {
            throw new CupomInvalidoException("O restaurante do cupom é obrigatório.");
        }
        if (validade == null) {
            throw new CupomInvalidoException("A data de validade do cupom é obrigatória.");
        }
        this.codigo = normalizarCodigo(codigo); // Normaliza o código para evitar problemas de busca
        this.restauranteId = restauranteId.trim(); // Normaliza o ID do restaurante para evitar problemas de busca
        this.validade = validade; // Armazena a data de validade do cupom
    }

    public static String normalizarCodigo(String codigo) {
        return codigo.trim().toUpperCase();
    }

    public abstract String getTipo();

    public abstract BigDecimal getValor();

    public boolean estaVigente(LocalDate hoje) {
        return !hoje.isAfter(validade);
    }// Vê se o cupom está valido

    public boolean pertenceAoRestaurante(String idRestaurante) {
        return restauranteId.equals(idRestaurante);
    }//Vê se pertence ao restaurante

    public final BigDecimal aplicar(String idRestaurante, BigDecimal subtotal, LocalDate hoje)
            throws CupomInvalidoException {
        if (!pertenceAoRestaurante(idRestaurante)) {
            throw new CupomInvalidoException(
                    "O cupom " + codigo + " não é válido para este restaurante.");
        }
        if (!estaVigente(hoje)) {
            throw new CupomInvalidoException("O cupom " + codigo + " está vencido.");
        }
        return calcularDesconto(subtotal);
    }
//Faz uma verificação se o cupom pertence ao restaurante e se está vigente, caso contrário lança uma exceção. Se estiver tudo certo, calcula o desconto aplicando o cupom no subtotal.


    public String getCodigo() {
        return codigo;
    }

    public String getRestauranteId() {
        return restauranteId;
    }

    public LocalDate getValidade() {
        return validade;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cupom)) return false;
        Cupom outro = (Cupom) o;
        return codigo.equals(outro.codigo) && restauranteId.equals(outro.restauranteId);
    }// Verifica se dois cupons são iguais

    @Override
    public int hashCode() {
        return Objects.hash(codigo, restauranteId);
    }// O hash code é usado para armazenar objetos em coleções baseadas em hash, como HashMap e HashSet.
    // Ele garante que dois objetos iguais tenham o mesmo hash code, permitindo uma busca eficiente. O Gleiph passou na aula 8
}