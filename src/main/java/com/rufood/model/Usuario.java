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
        this(proximoID + 1, nome, email, senha, endereco);
    }


    protected Usuario(int id, String nome, String email, String senha, Endereco endereco) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.endereco = endereco;
        if (id > proximoID) {
            proximoID = id;
        }
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getSenha() {
        return senha;
    }

    public Endereco getEndereco() {
        return endereco;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public void setEndereco(Endereco endereco) {
        this.endereco = endereco;
    }
}