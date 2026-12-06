package com.rufood.model;

import java.util.List;

public interface Avaliavel {
    public void adicionarAvaliacao(Avaliacao avaliacao);
    public List<Avaliacao> getAvaliacoes();

    public default double calcularMediaAvaliacoes(){
        List<Avaliacao> avaliacoes = getAvaliacoes();
        
        if(avaliacoes == null || avaliacoes.isEmpty())
            return 0.0;

        int numAvaliacoes = 0;
        double totalAvaliacoes = 0;
        for(Avaliacao avaliacao : avaliacoes){
            if(avaliacao != null){
                totalAvaliacoes += avaliacao.getNota();
                numAvaliacoes += 1;
            }
        }

        if(numAvaliacoes == 0)
            return 0.0;

        return totalAvaliacoes/numAvaliacoes;
    }

    // CLI-09: formata polimorficamente o nome de qualquer Avaliavel com sua média de avaliações.
    public static String formatarNomeComMedia(String nome, Avaliavel avaliado) {
        String nomeBase = nome == null ? "" : nome;
        if (avaliado == null) {
            return nomeBase;
        }
        double media = Math.round(avaliado.calcularMediaAvaliacoes() * 10) / 10.0;
        return nomeBase + " (" + media + " ★)";
    }
}
