package com.rufood.model;

public class Motoboy extends Usuario {
    private String cpf;
    private boolean disponivel;
    private double freteMinimo;
    private int volumeMaximo;

    @Override
    public String descreverPerfil() {
        return "Motoboy: " + getNome();
    }

    public Motoboy(int id, String nome, String email, String senha, Endereco endereco, String cpf,
            double freteMinimo, int volumeMaximo, boolean disponivel) {
        super(id, nome, email, senha, endereco);
        this.cpf = cpf;
        this.freteMinimo = freteMinimo;
        this.volumeMaximo = volumeMaximo;
        this.disponivel = disponivel;
    }

    public String getCpf() {
        return cpf;
    }

    public boolean isDisponivel() {
        return disponivel;
    }

    public double getFreteMinimo() {
        return freteMinimo;
    }

    public int getVolumeMaximo() {
        return volumeMaximo;
    }

    public void setDisponivel(boolean disponivel) {
        this.disponivel = disponivel;
    }

    public void setFreteMinimo(double freteMinimo) {
        this.freteMinimo = freteMinimo;
    }

    public void setVolumeMaximo(int volumeMaximo) {
        this.volumeMaximo = volumeMaximo;
    }
}