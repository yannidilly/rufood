package com.rufood.model;

import java.util.ArrayList;
import java.util.List;

import com.rufood.exception.ValidacaoException;

public class Restaurante extends Usuario implements Avaliavel {
    private String cnpj;
    private String tipoComida;
    private int horaAbertura;
    private int horaFechamento;
    private boolean aberto;
    private int limitePedidos;
    private List<Avaliacao> avaliacoes;
    private final List<Secao> cardapio = new ArrayList<>();

    public List<Secao> getCardapio() {
        return new ArrayList<>(cardapio);
    }

    public void adicionarSecao(String nome) throws ValidacaoException {
        Secao novaSecao = new Secao(nome);
        if (buscarSecao(novaSecao.getNome()) != null) {
            throw new ValidacaoException("Já existe uma seção com esse nome no cardápio.");
        }
        cardapio.add(novaSecao);
    }

    public void adicionarProduto(String nomeSecao, Produto produto) throws ValidacaoException {
        exigirSecao(nomeSecao).adicionarProduto(produto);
    }

    public void editarProduto(String nomeSecao, Produto produtoAtual, Produto produtoAtualizado)
            throws ValidacaoException {
        exigirSecao(nomeSecao).editarProduto(produtoAtual, produtoAtualizado);
    }

    public void removerProduto(String nomeSecao, Produto produto) throws ValidacaoException {
        exigirSecao(nomeSecao).removerProduto(produto);
    }

    private Secao exigirSecao(String nomeSecao) throws ValidacaoException {
        if (nomeSecao == null || nomeSecao.isBlank()) {
            throw new ValidacaoException("Informe a seção do cardápio.");
        }
        Secao secao = buscarSecao(nomeSecao.trim());
        if (secao == null) {
            throw new ValidacaoException("A seção informada não existe no cardápio.");
        }
        return secao;
    }

    private Secao buscarSecao(String nome) {
        for (Secao secao : cardapio) {
            if (secao.getNome().equalsIgnoreCase(nome)) {
                return secao;
            }
        }
        return null;
    }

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
