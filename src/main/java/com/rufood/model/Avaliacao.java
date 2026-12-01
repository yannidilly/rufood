package com.rufood.model;

import java.time.LocalDateTime;

public class Avaliacao {
    private static final int menorNota = 1;
    private static final int maiorNota = 5;

    private int nota;
    private String comentario;
    private LocalDateTime horario;
    
    private int pedidoId;
    private int clienteId;
    private int avaliadoId;

    Avaliacao(int nota, String comentario) throws IllegalArgumentException { // Mudar para ValidacaoException quando implementada
        if(nota < menorNota || nota > maiorNota)
            throw new IllegalArgumentException();
        this.nota = nota;
        this.comentario = comentario;
        this.horario = LocalDateTime.now();
    }
    


}
