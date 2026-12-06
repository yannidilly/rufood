/*
 * Autores
 * Bernardo Guimarães Paio Martins (202535042)
 * Davi Henrique Da Costa Santos (202565136AC)
 * Marcos César Castilhos Zamboni (202565192AB)
 * Diego Gilberto Marques (202565516B)
 * Mariana Silva Piffano (202565610C)
 * Yanni Abritta Brito Dilly (202565107AC)
 * Davi Reis Ciribelli (202465105A)
 */
package com.rufood.model;

import java.util.ArrayList;
import java.util.List;

import com.rufood.exception.ValidacaoException;
import com.rufood.util.Validador;

public final class Motoboy extends Usuario implements Avaliavel {
    private String cpf;
    private boolean disponivel;
    private double freteMinimo;
    private int volumeMaximo;
    private List<Avaliacao> avaliacoes;

    @Override
    public String descreverPerfil() {
        return "Motoboy: " + Avaliavel.formatarNomeComMedia(getNome(), this);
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

    public Motoboy(String nome, String email, String senha, Endereco endereco, String cpf, double freteMinimo,
            int volumeMaximo, boolean disponivel) throws ValidacaoException {
        super(nome, email, senha, endereco);
        setCpf(cpf);
        this.freteMinimo = freteMinimo;
        this.volumeMaximo = volumeMaximo;
        this.disponivel = disponivel;
        avaliacoes = new ArrayList<>();
    }

    public Motoboy(int id, String nome, String email, String senha, Endereco endereco, String cpf,
            double freteMinimo, int volumeMaximo, boolean disponivel) throws ValidacaoException {
        super(id, nome, email, senha, endereco);
        setCpf(cpf);
        this.freteMinimo = freteMinimo;
        this.volumeMaximo = volumeMaximo;
        this.disponivel = disponivel;
        this.avaliacoes = new ArrayList<>();
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) throws ValidacaoException {
        Validador.validarCpf(cpf);
        this.cpf = cpf.trim();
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

    public void setFreteMinimo(double freteMinimo) throws ValidacaoException {
        validarFreteMinimo(freteMinimo);
        this.freteMinimo = freteMinimo;
    }

    public void setVolumeMaximo(int volumeMaximo) throws ValidacaoException {
        validarVolumeMaximo(volumeMaximo);
        this.volumeMaximo = volumeMaximo;
    }

    // MOT-01: valida os dois valores antes de alterar qualquer um, para não deixar as preferências pela metade
    public void atualizarPreferencias(boolean disponivel, double freteMinimo, int volumeMaximo)
            throws ValidacaoException {
        validarFreteMinimo(freteMinimo);
        validarVolumeMaximo(volumeMaximo);
        this.disponivel = disponivel;
        this.freteMinimo = freteMinimo;
        this.volumeMaximo = volumeMaximo;
    }

    private static void validarFreteMinimo(double freteMinimo) throws ValidacaoException {
        if (!Double.isFinite(freteMinimo) || freteMinimo < 0) {
            throw new ValidacaoException("O frete mínimo deve ser um valor numérico maior ou igual a zero.");
        }
    }

    private static void validarVolumeMaximo(int volumeMaximo) throws ValidacaoException {
        Validador.validarPositivo(volumeMaximo, "Volume máximo");
    }
}
