package com.rufood.model;

import java.time.LocalDateTime;

import com.rufood.exception.ValidacaoException;

public class Avaliacao {
    private static final int MENOR_NOTA = 1;
    private static final int MAIOR_NOTA = 5;

    private final int nota;
    private final String comentario;
    private final LocalDateTime horario;
    
    private final int pedidoId;
    private final int clienteId;
    private final int avaliadoId;

    public Avaliacao(int nota, String comentario, int pedidoId, int clienteId, int avaliadoId) throws ValidacaoException{
        this(nota, comentario, LocalDateTime.now(), pedidoId, clienteId, avaliadoId);
    }

    public Avaliacao(int nota, String comentario, LocalDateTime agora, int pedidoId, int clienteId, int avaliadoId) throws ValidacaoException {
        if(nota < MENOR_NOTA || nota > MAIOR_NOTA)
            throw new ValidacaoException("Nota inválida: Deve estar entre 1 e 5");
        this.nota = nota;

        if(comentario == null)
            this.comentario = "";
        else
            this.comentario = comentario;

        if(agora == null)
            this.horario = LocalDateTime.now();
        else
            this.horario = agora;

        validarId(pedidoId, "ID do pedido");
        this.pedidoId = pedidoId;

        validarId(clienteId, "ID do cliente");
        this.clienteId = clienteId;

        validarId(avaliadoId, "ID do avaliado");
        this.avaliadoId = avaliadoId;

    }

    public int getNota(){
        return this.nota;
    }

    public String getComentario(){
        return this.comentario;
    }

    public LocalDateTime getHorario(){
        return this.horario;
    }

    public int getPedidoId(){
        return this.pedidoId;
    }

    public int getClienteId(){
        return this.clienteId;
    }

    public int getAvaliadoId(){
        return this.avaliadoId;
    }

    private void validarId(int valor, String campo) throws ValidacaoException {
        if(valor <= 0)
            throw new ValidacaoException("O campo " + campo + " deve ser maior que zero.");
    }
    
}
