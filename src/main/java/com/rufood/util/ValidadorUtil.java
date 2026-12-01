/*
 * Autor: Davi Santos - Matrícula: 202565136AC
 * Projeto RUFood — DCC025 Orientação a Objetos (UFJF)
 */
package com.rufood.util;

import com.rufood.exception.DadosInvalidosException;

import java.math.BigDecimal;

/**
 * Classe utilitária estática para validações reutilizáveis do domínio RUFood.
 * Segue Effective Java (Item 4): construtor privado e ausência de estado estático mutável.
 */
public final class ValidadorUtil {

    private static final int TAMANHO_CPF = 11;
    private static final int TAMANHO_CNPJ = 14;
    private static final int TAMANHO_MINIMO_NOME = 2;

    private ValidadorUtil() {
        throw new AssertionError("Classe utilitária não deve ser instanciada.");
    }

    public static String validarTextoObrigatorio(String valor, String nomeCampo)
            throws DadosInvalidosException {
        if (valor == null) {
            throw new DadosInvalidosException("O campo '" + nomeCampo + "' é obrigatório.");
        }
        String textoLimpo = valor.trim();
        if (textoLimpo.isEmpty()) {
            throw new DadosInvalidosException("O campo '" + nomeCampo + "' não pode ficar vazio.");
        }
        return textoLimpo;
    }

    public static String validarNome(String nome) throws DadosInvalidosException {
        String nomeLimpo = validarTextoObrigatorio(nome, "Nome");
        if (nomeLimpo.length() < TAMANHO_MINIMO_NOME) {
            throw new DadosInvalidosException(
                    "O nome deve possuir mais de 1 caractere (informado: '" + nomeLimpo + "').");
        }
        return nomeLimpo;
    }

    public static String validarCpf(String cpf) throws DadosInvalidosException {
        String texto = validarTextoObrigatorio(cpf, "CPF");
        String digitos = texto.replaceAll("\\D", "");

        if (digitos.length() != TAMANHO_CPF || possuiTodosDigitosIguais(digitos)) {
            throw new DadosInvalidosException("CPF inválido: " + cpf);
        }

        int primeiroDigito = calcularDigitoCpf(digitos, 9, 10);
        int segundoDigito = calcularDigitoCpf(digitos, 10, 11);

        if (digitos.charAt(9) - '0' != primeiroDigito
                || digitos.charAt(10) - '0' != segundoDigito) {
            throw new DadosInvalidosException("CPF inválido (dígitos verificadores incorretos): " + cpf);
        }

        return digitos;
    }

    public static String validarCnpj(String cnpj) throws DadosInvalidosException {
        String texto = validarTextoObrigatorio(cnpj, "CNPJ");
        String digitos = texto.replaceAll("\\D", "");

        if (digitos.length() != TAMANHO_CNPJ || possuiTodosDigitosIguais(digitos)) {
            throw new DadosInvalidosException("CNPJ inválido: " + cnpj);
        }

        int[] pesosPrimeiro = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
        int[] pesosSegundo = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

        int primeiroDigito = calcularDigitoCnpj(digitos, pesosPrimeiro);
        int segundoDigito = calcularDigitoCnpj(digitos, pesosSegundo);

        if (digitos.charAt(12) - '0' != primeiroDigito
                || digitos.charAt(13) - '0' != segundoDigito) {
            throw new DadosInvalidosException("CNPJ inválido (dígitos verificadores incorretos): " + cnpj);
        }

        return digitos;
    }

    public static BigDecimal validarValorPositivo(BigDecimal valor, String nomeCampo) {
        if (valor == null) {
            throw new IllegalArgumentException("O valor de '" + nomeCampo + "' não pode ser nulo.");
        }
        if (valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "O valor de '" + nomeCampo + "' deve ser estritamente positivo.");
        }
        return valor;
    }

    public static BigDecimal validarValorNaoNegativo(BigDecimal valor, String nomeCampo) {
        if (valor == null) {
            throw new IllegalArgumentException("O valor de '" + nomeCampo + "' não pode ser nulo.");
        }
        if (valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "O valor de '" + nomeCampo + "' não pode ser negativo.");
        }
        return valor;
    }

    public static int validarInteiroPositivo(int valor, String nomeCampo) {
        if (valor <= 0) {
            throw new IllegalArgumentException(
                    "O campo '" + nomeCampo + "' deve ser um inteiro positivo (maior que zero).");
        }
        return valor;
    }

    private static boolean possuiTodosDigitosIguais(String digitos) {
        char primeiro = digitos.charAt(0);
        for (int i = 1; i < digitos.length(); i++) {
            if (digitos.charAt(i) != primeiro) {
                return false;
            }
        }
        return true;
    }

    private static int calcularDigitoCpf(String digitos, int quantidadeBase, int pesoInicial) {
        int soma = 0;
        for (int i = 0; i < quantidadeBase; i++) {
            soma += (digitos.charAt(i) - '0') * (pesoInicial - i);
        }
        int resto = soma % 11;
        return (resto < 2) ? 0 : (11 - resto);
    }

    private static int calcularDigitoCnpj(String digitos, int[] pesos) {
        int soma = 0;
        for (int i = 0; i < pesos.length; i++) {
            soma += (digitos.charAt(i) - '0') * pesos[i];
        }
        int resto = soma % 11;
        return (resto < 2) ? 0 : (11 - resto);
    }
}
