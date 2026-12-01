package com.rufood.model;

public class Restaurante extends Usuario {
    private String cnpj;
    private String tipoComida;
    private int horaAbertura;
    private int horaFechamento;
    private boolean aberto;
    private int limitePedidos;
    private Endereco endereco;

    @Override
    public String descreverPerfil() {
        return "Restaurante: " + getNome();
    }

    public Restaurante(String nome, String email, String senha, Endereco endereco, String cnpj, String tipoComida,
            int horaAbertura, int horaFechamento, boolean aberto, int limitePedidos) {
        super(nome, email, senha, endereco);
        this.cnpj = cnpj;
        this.tipoComida = tipoComida;
        this.horaAbertura = horaAbertura;
        this.horaFechamento = horaFechamento;
        this.aberto = aberto;
        this.limitePedidos = limitePedidos;
    }

    public String getCnpj() {
        return cnpj;
    }

    public String getTipoComida() {
        return tipoComida;
    }

    public int getHoraAbertura() {
        return horaAbertura;
    }

    public int getHoraFechamento() {
        return horaFechamento;
    }

    public Endereco getEndereco() {
        return this.endereco;
    }

    public boolean isAberto() {
        return aberto;
    }

    public int getLimitePedidos() {
        return limitePedidos;
    }

    public void setTipoComida(String tipoComida) {
        this.tipoComida = tipoComida;
    }

    public void setHoraAbertura(int horaAbertura) {
        this.horaAbertura = horaAbertura;
    }

    public void setHoraFechamento(int horaFechamento) {
        this.horaFechamento = horaFechamento;
    }

    public void setAberto(boolean aberto) {
        this.aberto = aberto;
    }

    public void setLimitePedidos(int limitePedidos) {
        this.limitePedidos = limitePedidos;
    }
}
