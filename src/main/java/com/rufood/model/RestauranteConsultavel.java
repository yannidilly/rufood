package com.rufood.model;

// Interface para expor na busca só os dados de leitura do restaurante (encapsulamento e polimorfismo).
public interface RestauranteConsultavel {

    int getId();

    String getNome();

    String getTipoComida();

    boolean isAberto();

    int getLimitePedidos();
}
