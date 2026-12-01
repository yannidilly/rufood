package com.rufood.model;

public abstract class Usuario {
    private int id;
    private String nome;
    private String email;
    private String senha;
    private Endereco endereco;
    private static int proximoID;

    public abstract String descreverPerfil();

    public Usuario(String nome, String email, String senha, Endereco endereco) {
        proximoID++;
        this.id = proximoID;
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.endereco = endereco;

    }

    public int getId() {
        return id;
    }

    public String getNome(){
        return nome;
    }
}
