package com.rufood.model;

import java.time.LocalDateTime;

public class Avaliacao {
    private static final int MENOR_NOTA = 1;
    private static final int MAIOR_NOTA = 5;

    private final int nota;
    private final String comentario;
    private final LocalDateTime horario;
    
    // private int pedidoId;
    // private int clienteId;
    // private int avaliadoId;

    public Avaliacao(int nota, String comentario) throws IllegalArgumentException { // Mudar para ValidacaoException quando implementada
        if(nota < MENOR_NOTA || nota > MAIOR_NOTA)
            throw new IllegalArgumentException("Nota inválida: Deve estar entre 1 e 5");
        this.nota = nota;

        if(comentario == null)
            this.comentario = "";
        else
            this.comentario = comentario;

        this.horario = LocalDateTime.now();
    }

    // public Avaliacao(int nota, String comentario, LocalDateTime agora, int pedidoId, int clienteId, int avaliadoId) throws IllegalArgumentException{}

    public int getNota(){
        return this.nota;
    }

    public String getComentario(){
        return this.comentario;
    }

    public LocalDateTime getHorario(){
        return horario;
    }
    


}
