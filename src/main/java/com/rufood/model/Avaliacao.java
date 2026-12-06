package com.rufood.model;

import java.time.LocalDateTime;

import com.rufood.exception.ValidacaoException;
import com.rufood.util.Validador;

public class Avaliacao {
    private static final int MENOR_NOTA = 1;
    private static final int MAIOR_NOTA = 5;

    private final int nota;
    private final String comentario;
    private final LocalDateTime horario;
    
    private final int pedidoId;
    private final int clienteId;
    private final int avaliadoId;
    // CLI-08: gorjeta opcional paga ao motoboy junto com a avaliação (0 quando não houver)
    private final double gorjeta;

    public Avaliacao(int nota, String comentario, int pedidoId, int clienteId, int avaliadoId) throws ValidacaoException{
        this(nota, comentario, LocalDateTime.now(), pedidoId, clienteId, avaliadoId, 0);
    }

    public Avaliacao(int nota, String comentario, LocalDateTime agora, int pedidoId, int clienteId, int avaliadoId) throws ValidacaoException {
        this(nota, comentario, agora, pedidoId, clienteId, avaliadoId, 0);
    }

    public Avaliacao(int nota, String comentario, LocalDateTime agora, int pedidoId, int clienteId, int avaliadoId,
            double gorjeta) throws ValidacaoException {
        if(nota < MENOR_NOTA || nota > MAIOR_NOTA)
            throw new ValidacaoException("Nota inválida: Deve estar entre 1 e 5");
        if (!Double.isFinite(gorjeta) || gorjeta < 0)
            throw new ValidacaoException("A gorjeta não pode ser negativa.");
        this.nota = nota;
        this.gorjeta = gorjeta;

        if(comentario == null)
            this.comentario = "";
        else
            this.comentario = comentario;

        if(agora == null)
            this.horario = LocalDateTime.now();
        else
            this.horario = agora;

        Validador.validarPositivo(pedidoId, "ID do pedido");
        this.pedidoId = pedidoId;

        Validador.validarPositivo(clienteId, "ID do cliente");
        this.clienteId = clienteId;

        Validador.validarPositivo(avaliadoId, "ID do avaliado");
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

    /**
     * Gorjeta paga ao motoboy junto com esta avaliação (0 quando não houve). Ela aparece no extrato do motoboy
     * (MOT-05), mas não é creditada em saldo: o {@link Motoboy} não possui saldo.
     */
    public double getGorjeta(){
        return this.gorjeta;
    }

}
