package com.rufood.model;

public class Restaurante extends Usuario {
    private String cnpj;
    private String tipoComida;
    private int horaAbertura;
    private int horaFechamento;
    private boolean aberto;
    private int limitePedidos;

    @Override
    public String descreverPerfil() {
        return "Restaurante:";
    }
}
