package com.rufood.model;

public abstract class Usuario {
    private int id;
    private String nome;
    private String email;
    private String senha;
    private Endereco endereco;
    private static int proximoID;
    public abstract String descreverPerfil();


}
