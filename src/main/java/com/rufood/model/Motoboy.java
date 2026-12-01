package com.rufood.model;

public class Motoboy extends Usuario {
    private String cpf;
    private boolean disponivel;
    private double freteMinimo;
    private int volumeMaximo;

    @Override
    public String descreverPerfil() {
        return "Motoboy:";
    }
    }

