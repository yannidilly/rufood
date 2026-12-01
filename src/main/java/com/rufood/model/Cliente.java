package com.rufood.model;

public class Cliente extends Usuario {
    private String cpf;
    private double saldo;

    @Override
    public String descreverPerfil() {
        return "Cliente: " + getNome();
    }

      public Cliente(int id, String nome, String email, String senha, Endereco endereco, String cpf, double saldo) {
        super(id, nome, email, senha, endereco);
        this.cpf = cpf;
        this.saldo = saldo;
    }
    
    public String getCpf() {
        return cpf;
    }

    public double getSaldo() {
        return saldo;
    }
}