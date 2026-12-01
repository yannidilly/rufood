package com.rufood.model;

import java.util.ArrayList;
import java.util.List;

public class Restaurante extends Usuario implements Avaliavel {
    private String cnpj;
    private String tipoComida;
    private int horaAbertura;
    private int horaFechamento;
    private boolean aberto;
    private int limitePedidos;
    private List<Avaliacao> avaliacoes;

    @Override
    public String descreverPerfil() {
        return "Restaurante: " + getNome();
    }

    //Adicionar avaliacao -> interface Avaliavel
    @Override
    public void adicionarAvaliacao(Avaliacao avaliacao){
        if(avaliacao != null)
            avaliacoes.add(avaliacao);
    }
    // Get Avaliacoes -> interface Avaliavel
    @Override 
    public List<Avaliacao> getAvaliacoes(){
        List<Avaliacao> copiaAvaliacoes = avaliacoes;
        return copiaAvaliacoes;
        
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
        avaliacoes = new ArrayList<>();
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
