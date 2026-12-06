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

import com.rufood.exception.SaldoInsuficienteException;
import com.rufood.exception.ValidacaoException;
import com.rufood.util.Validador;

public final class Cliente extends Usuario {
    private String cpf;
    private double saldo;

    @Override
    public String descreverPerfil() {
        return "Cliente: " + getNome();
    }

    public Cliente(String nome, String email, String senha, Endereco endereco, String cpf, double saldo)
            throws ValidacaoException {
        super(nome, email, senha, endereco);
        setCpf(cpf);
        Validador.validarNaoNegativo(saldo, "Saldo");
        this.saldo = saldo;
    }

    public Cliente(int id, String nome, String email, String senha, Endereco endereco, String cpf, double saldo)
            throws ValidacaoException {
        super(id, nome, email, senha, endereco);
        setCpf(cpf);
        Validador.validarNaoNegativo(saldo, "Saldo");
        this.saldo = saldo;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) throws ValidacaoException {
        Validador.validarCpf(cpf);
        this.cpf = cpf.trim();
    }

    public double getSaldo() {
        return saldo;
    }

    public void adicionarCredito(double valor) throws ValidacaoException {
        if (valor <= 0 || !Double.isFinite(valor)) {
            throw new ValidacaoException("O valor para adicionar crédito deve ser maior que zero.");
        }
        this.saldo += valor;
    }

    // Compara em centavos para não recusar um pedido por erro de arredondamento do double.
    public boolean temSaldoPara(double valor) {
        return Math.round(saldo * 100) >= Math.round(valor * 100);
    }

    public void debitar(double valor) throws SaldoInsuficienteException {
        if (valor <= 0 || !Double.isFinite(valor)) {
            throw new IllegalArgumentException("O valor a debitar deve ser maior que zero.");
        }
        if (!temSaldoPara(valor)) {
            throw new SaldoInsuficienteException();
        }
        this.saldo = Math.round((saldo - valor) * 100) / 100.0;
    }
}
