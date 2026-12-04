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
}
