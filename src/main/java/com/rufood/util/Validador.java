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
package com.rufood.util;

import com.rufood.exception.ValidacaoException;

public class Validador {

    // Erro se o campo vier null, vazio ou só com espaços
    public static void validarObrigatorio(String valor, String campo) throws ValidacaoException {
        if (valor == null || valor.trim().length() == 0) {
            throw new ValidacaoException("O campo " + campo + " é obrigatório.");
        }
    }

    // Erro se o nome estiver vazio ou tiver só 1 caractere
    public static void validarNome(String nome) throws ValidacaoException {
        validarObrigatorio(nome, "Nome");
        if (nome.trim().length() <= 1) {
            throw new ValidacaoException("O nome deve ter mais de um caractere.");
        }
    }

    // Erro se o valor (ex.: preço) for zero ou negativo
    public static void validarPositivo(double valor, String campo) throws ValidacaoException {
        if (!Double.isFinite(valor) || valor <= 0) {
            throw new ValidacaoException("O campo " + campo + " deve ser maior que zero.");
        }
    }

    // Erro se o valor (ex.: frete mínimo, saldo inicial) for negativo ou inválido
    public static void validarNaoNegativo(double valor, String campo) throws ValidacaoException {
        if (!Double.isFinite(valor) || valor < 0) {
            throw new ValidacaoException("O campo " + campo + " não pode ser negativo.");
        }
    }

    // Mesmo método para inteiros (ex.: quantidade) — sobrecarga
    public static void validarPositivo(int valor, String campo) throws ValidacaoException {
        if (valor <= 0) {
            throw new ValidacaoException("O campo " + campo + " deve ser maior que zero.");
        }
    }

    // ---------- CPF e CNPJ ----------

    // Guarda só os números (tira pontos, traço e barra): "529.982.247-25" vira
    // "52998224725"
    private static String somenteDigitos(String texto) {
        String digitos = "";
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (c >= '0' && c <= '9') {
                digitos += c;
            }
        }
        return digitos;
    }

    // true se todos os dígitos forem iguais (ex.: "11111111111"), que passam na
    // conta mas são inválidos
    private static boolean todosIguais(String digitos) {
        for (int i = 1; i < digitos.length(); i++) {
            if (digitos.charAt(i) != digitos.charAt(0)) {
                return false;
            }
        }
        return true;
    }

    // Calcula um dígito verificador: multiplica cada dígito pelo peso, soma e
    // aplica o resto da divisão por 11
    private static int calcularDigito(String digitos, int[] pesos) {
        int soma = 0;
        for (int i = 0; i < pesos.length; i++) {
            int numero = digitos.charAt(i) - '0'; // converte o caractere '7' no número 7
            soma += numero * pesos[i];
        }
        int resto = soma % 11;
        if (resto < 2) {
            return 0;
        }
        return 11 - resto;
    }

    public static void validarCpf(String cpf) throws ValidacaoException {
        validarObrigatorio(cpf, "CPF");
        String digitos = somenteDigitos(cpf);
        if (digitos.length() != 11 || todosIguais(digitos)) {
            throw new ValidacaoException("CPF inválido.");
        }

        int[] pesos1 = { 10, 9, 8, 7, 6, 5, 4, 3, 2 };
        int[] pesos2 = { 11, 10, 9, 8, 7, 6, 5, 4, 3, 2 };
        int digito1 = calcularDigito(digitos, pesos1);
        int digito2 = calcularDigito(digitos, pesos2);

        if (digito1 != digitos.charAt(9) - '0' || digito2 != digitos.charAt(10) - '0') {
            throw new ValidacaoException("CPF inválido.");
        }
    }

    public static void validarCnpj(String cnpj) throws ValidacaoException {
        validarObrigatorio(cnpj, "CNPJ");
        String digitos = somenteDigitos(cnpj);
        if (digitos.length() != 14 || todosIguais(digitos)) {
            throw new ValidacaoException("CNPJ inválido.");
        }

        int[] pesos1 = { 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2 };
        int[] pesos2 = { 6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2 };
        int digito1 = calcularDigito(digitos, pesos1);
        int digito2 = calcularDigito(digitos, pesos2);

        if (digito1 != digitos.charAt(12) - '0' || digito2 != digitos.charAt(13) - '0') {
            throw new ValidacaoException("CNPJ inválido.");
        }
    }
}