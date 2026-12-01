package com.rufood.model;

public class Cliente extends Usuario {
    private String cpf;
    private double saldo;

    @Override
    public String descreverPerfil() {
        return "Cliente:";
    }
}