package com.rufood.model;

import com.rufood.exception.ValidacaoException;
import com.rufood.util.Validador;

public class Cliente extends Usuario {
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
        if(valor <= 0 || !Double.isFinite(valor))
            throw new ValidacaoException("O valor para adicionar crédito deve ser maior que zero.");
        this.saldo += valor;
    }
}