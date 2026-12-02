package com.rufood.model;


public interface ItemConsultavel {

    String getNome();

    String getDescricao();

    double getPreco();

    boolean isDisponivel();

    boolean isPratoDoDia();

    String getSecao();
}