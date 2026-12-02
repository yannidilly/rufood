/*
 * Autores
 * Bernardo Guimarães Paio Martins (202535042)
 * Davi Herinque da Costa Santos (202565136AC)
 * Marcos César Castilhos Zamboni (202565192AB)
 * Diego Gilberto Marques (202565516B)
 * Mariana Silva Piffano (202565610C)
 * Yanni Abritta Brito Dilly (202565107AC)
 * Davi Reis Ciribelli (202465105A)
 */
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
        return new ArrayList<>(avaliacoes);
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
