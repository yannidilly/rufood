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
package com.rufood.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.rufood.exception.PersistenciaException;
import com.rufood.exception.SaldoInsuficienteException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Avaliacao;
import com.rufood.model.Avaliavel;
import com.rufood.model.Cliente;
import com.rufood.model.Motoboy;
import com.rufood.model.Pedido;
import com.rufood.model.StatusPedido;
import com.rufood.model.Usuario;
import com.rufood.repository.AvaliacaoRepositorio;
import com.rufood.repository.Repositorio;

// CLI-08: avalia restaurante ou motoboy via interface Avaliavel somente após entrega, com gorjeta opcional.
public class AvaliacaoService {

    private final AvaliacaoRepositorio avaliacaoRepositorio;
    private final Repositorio<Usuario> usuarioRepositorio;

    public AvaliacaoService() {
        this(null, null);
    }

    public AvaliacaoService(
            AvaliacaoRepositorio avaliacaoRepositorio,
            Repositorio<Usuario> usuarioRepositorio) {
        this.avaliacaoRepositorio = avaliacaoRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
    }

    public Avaliacao avaliar(
            Usuario solicitante,
            Pedido pedido,
            Avaliavel avaliado,
            int nota,
            String comentario)
            throws ValidacaoException, SaldoInsuficienteException, PersistenciaException {
        return avaliar(solicitante, pedido, avaliado, nota, comentario, 0.0);
    }

    /**
     * Registra a avaliação de um pedido entregue, com gorjeta opcional ao motoboy (CLI-08).
     *
     * <p>A gorjeta é debitada do saldo do cliente e gravada na própria {@link Avaliacao}. O motoboy a vê como
     * ganho no extrato de entregas (MOT-05), mas ela <b>não é creditada em um saldo do motoboy</b>: o motoboy
     * não tem saldo no modelo, então o extrato é o único registro do valor recebido.
     *
     * @param gorjeta valor da gorjeta (0 para não dar gorjeta); só é aceita quando o avaliado é o motoboy
     */
    public Avaliacao avaliar(
            Usuario solicitante,
            Pedido pedido,
            Avaliavel avaliado,
            int nota,
            String comentario,
            double gorjeta)
            throws ValidacaoException, SaldoInsuficienteException, PersistenciaException {
        Cliente cliente = exigirClienteDono(solicitante, pedido);
        if (pedido.getStatus() != StatusPedido.ENTREGUE) {
            throw new ValidacaoException("A avaliação só pode ser feita após o pedido ser entregue.");
        }
        int avaliadoId = exigirAvaliadoDoPedido(pedido, avaliado);
        validarGorjeta(avaliado, gorjeta);

        if (jaAvaliadoNestePedido(avaliado, pedido.getId(), avaliadoId)) {
            throw new ValidacaoException("Este pedido já foi avaliado para este destinatário.");
        }

        // Valida nota (1-5) antes de debitar qualquer valor do saldo do cliente.
        Avaliacao avaliacao = new Avaliacao(nota, comentario, LocalDateTime.now(), pedido.getId(), cliente.getId(),
                avaliadoId, gorjeta);
        if (gorjeta > 0) {
            cliente.debitar(gorjeta);
        }

        avaliado.adicionarAvaliacao(avaliacao);
        if (avaliacaoRepositorio != null) {
            List<Avaliacao> todas = new ArrayList<>(avaliacaoRepositorio.carregar());
            todas.add(avaliacao);
            avaliacaoRepositorio.salvarTodos(todas);
        }
        if (gorjeta > 0 && usuarioRepositorio != null) {
            usuarioRepositorio.salvar(cliente);
        }
        return avaliacao;
    }

    private Cliente exigirClienteDono(Usuario solicitante, Pedido pedido) throws ValidacaoException {
        if (!(solicitante instanceof Cliente cliente)) {
            throw new ValidacaoException("Apenas usuários com perfil Cliente podem avaliar pedidos.");
        }
        if (pedido == null) {
            throw new ValidacaoException("Informe o pedido a ser avaliado.");
        }
        if (!cliente.equals(pedido.getCliente())) {
            throw new ValidacaoException("Esse pedido pertence a outro cliente.");
        }
        return cliente;
    }

    private int exigirAvaliadoDoPedido(Pedido pedido, Avaliavel avaliado) throws ValidacaoException {
        if (!(avaliado instanceof Usuario usuarioAvaliado)) {
            throw new ValidacaoException("Informe um restaurante ou motoboy válido para avaliação.");
        }
        boolean eRestaurante = usuarioAvaliado.equals(pedido.getRestaurante());
        boolean eMotoboy = pedido.getMotoboy() != null && usuarioAvaliado.equals(pedido.getMotoboy());
        if (!eRestaurante && !eMotoboy) {
            throw new ValidacaoException("O avaliado informado não faz parte deste pedido.");
        }
        return usuarioAvaliado.getId();
    }

    private void validarGorjeta(Avaliavel avaliado, double gorjeta) throws ValidacaoException {
        if (!Double.isFinite(gorjeta) || gorjeta < 0) {
            throw new ValidacaoException("A gorjeta não pode ser negativa.");
        }
        if (gorjeta > 0 && !(avaliado instanceof Motoboy)) {
            throw new ValidacaoException("A gorjeta opcional é destinada apenas ao motoboy.");
        }
    }

    private boolean jaAvaliadoNestePedido(Avaliavel avaliado, int pedidoId, int avaliadoId)
            throws PersistenciaException {
        List<Avaliacao> emMemoria = avaliado.getAvaliacoes();
        if (emMemoria != null) {
            for (Avaliacao existente : emMemoria) {
                if (existente != null && existente.getPedidoId() == pedidoId) {
                    return true;
                }
            }
        }
        if (avaliacaoRepositorio != null) {
            for (Avaliacao salva : avaliacaoRepositorio.carregar()) {
                if (salva.getPedidoId() == pedidoId && salva.getAvaliadoId() == avaliadoId) {
                    return true;
                }
            }
        }
        return false;
    }
}
