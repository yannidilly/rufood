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
package com.rufood.repository;

import com.rufood.exception.PersistenciaException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Avaliacao;
import com.rufood.model.Avaliavel;
import com.rufood.model.Usuario;
import com.rufood.util.LinhaArquivo;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AvaliacaoRepositorio extends RepositorioArquivo<Avaliacao> {

    private static final int CAMPOS = 7;

    public AvaliacaoRepositorio() {
        this(Path.of("data", "avaliacoes.csv"));
    }

    public AvaliacaoRepositorio(Path arquivo) {
        super(arquivo);
    }

    @Override
    protected String serializar(Avaliacao a) {
        return LinhaArquivo.montar(a.getPedidoId(), a.getClienteId(), a.getAvaliadoId(),
                a.getNota(), a.getComentario(), a.getHorario(), a.getGorjeta());
    }// Sobreposição do método desserializar para criar uma instância de Avaliacao a partir de um array de campos lidos do arquivo

    @Override
    protected Avaliacao desserializar(String[] campos) throws PersistenciaException {
        if (campos.length != CAMPOS) {
            throw new PersistenciaException(
                    "esperados " + CAMPOS + " campos, encontrados " + campos.length);
        }
        int pedidoId = Integer.parseInt(campos[0]);
        int clienteId = Integer.parseInt(campos[1]);
        int avaliadoId = Integer.parseInt(campos[2]);
        int nota = Integer.parseInt(campos[3]);
        String comentario = campos[4];
        LocalDateTime horario = LocalDateTime.parse(campos[5]);
        double gorjeta = Double.parseDouble(campos[6]);

        try {
            return new Avaliacao(nota, comentario, horario, pedidoId, clienteId, avaliadoId, gorjeta);
        } catch (ValidacaoException e) {
            throw new PersistenciaException("avaliação inválida: " + e.getMessage(), e);
        }
    }// é usado o try catch para capturar a exceção ValidacaoException lançada pelo construtor de Avaliacao. Se a exceção for lançada, 
    // ela é encapsulada em uma PersistenciaException com uma mensagem apropriada e lançada novamente. 


    public static void vincular(Collection<Avaliacao> avaliacoes, Collection<? extends Usuario> usuarios) {
        Map<Integer, Usuario> porId = new HashMap<>();
        for (Usuario usuario : usuarios) {
            porId.put(usuario.getId(), usuario);
        }
        for (Avaliacao avaliacao : avaliacoes) {
            Usuario alvo = porId.get(avaliacao.getAvaliadoId());
            if (alvo instanceof Avaliavel) {
                Avaliavel avaliado = (Avaliavel) alvo;
                avaliado.adicionarAvaliacao(avaliacao);
            }
        }
    }//Essa função usa uma coleção de avaliações e uma coleção de usuários para vincular cada avaliação ao usuário correspondente.

    public static List<Avaliacao> coletar(Collection<? extends Usuario> usuarios) {
        List<Avaliacao> todas = new ArrayList<>();
        for (Usuario usuario : usuarios) {
            if (usuario instanceof Avaliavel) {
                Avaliavel avaliavel = (Avaliavel) usuario;
                if (avaliavel.getAvaliacoes() != null) {
                    todas.addAll(avaliavel.getAvaliacoes());
                }
            }
        }
        return todas;
    }// Essa função coleta todas as avaliações de uma coleção de usuários. Ela percorre cada usuário, verifica se ele é do tipo Avaliavel
    //  e se possui avaliações, e adiciona essas avaliações a uma lista que é retornada no final.
}

// A coleção foi usada para permitir que qualquer tipo de coleção seja passada para os métodos, proporcionando flexibilidade.