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

import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

import com.rufood.exception.PersistenciaException;
import com.rufood.exception.RemocaoContaException;
import com.rufood.model.Cliente;
import com.rufood.model.EntradaCardapio;
import com.rufood.model.Motoboy;
import com.rufood.model.Pedido;
import com.rufood.model.Restaurante;
import com.rufood.model.StatusPedido;
import com.rufood.model.Usuario;
import com.rufood.repository.CardapioRepositorio;
import com.rufood.repository.CupomRepositorio;
import com.rufood.repository.PedidoRepositorio;
import com.rufood.repository.UsuarioRepositorio;

/**
 * Contrato de verificação de integridade referencial antes da exclusão de uma conta de usuário (CON-04).
 * Integrado às classes reais {@link Pedido} e {@link StatusPedido} (DOM-05/DOM-06) para impedir
 * a remoção de contas vinculadas a pedidos em andamento.
 */
@FunctionalInterface
public interface VerificadorIntegridadeConta {

    void validarPermissaoRemocao(Usuario usuario) throws RemocaoContaException;

    /**
     * Verifica se um {@link StatusPedido} representa um pedido atualmente em andamento.
     */
    static boolean isPedidoEmAndamento(StatusPedido status) {
        return status != null
                && status != StatusPedido.PREENCHENDO_PEDIDO
                && !status.pedidoFinalizado()
                && !status.pedidoCancelado();
    }

    /**
     * Verifica se o usuário informado está vinculado a um pedido específico.
     */
    static boolean pedidoPertenceAoUsuario(Pedido pedido, Usuario usuario) {
        if (pedido == null || usuario == null) {
            return false;
        }
        if (usuario instanceof Cliente && pedido.getCliente() != null) {
            return pedido.getCliente().getId() == usuario.getId();
        }
        if (usuario instanceof Restaurante && pedido.getRestaurante() != null) {
            return pedido.getRestaurante().getId() == usuario.getId();
        }
        if (usuario instanceof Motoboy && pedido.getMotoboy() != null) {
            return pedido.getMotoboy().getId() == usuario.getId();
        }
        return false;
    }

    /**
     * Cria um verificador real conectado aos repositórios de arquivo (PER-02 e PER-03).
     */
    static VerificadorIntegridadeConta porRepositoriosArquivo(
            UsuarioRepositorio usuarioRepositorio,
            CardapioRepositorio cardapioRepositorio,
            CupomRepositorio cupomRepositorio) {
        return usuario -> {
            if (usuario == null) {
                throw new RemocaoContaException("Não é possível verificar a remoção de um usuário nulo.");
            }
            try {
                List<Usuario> usuarios = usuarioRepositorio.listar();
                List<EntradaCardapio> cardapio = cardapioRepositorio.listar();
                CupomService cupomService = new CupomService();
                cupomService.carregar(cupomRepositorio.carregar());
                PedidoRepositorio pedidoRepositorio = new PedidoRepositorio(usuarios, cardapio, cupomService);
                List<Pedido> pedidos = pedidoRepositorio.listar();
                for (Pedido pedido : pedidos) {
                    if (pedido != null
                            && isPedidoEmAndamento(pedido.getStatus())
                            && pedidoPertenceAoUsuario(pedido, usuario)) {
                        throw new RemocaoContaException(
                                "Não é possível remover a conta (" + usuario.descreverPerfil()
                                        + ") enquanto houver pedidos em andamento.");
                    }
                }
            } catch (PersistenciaException e) {
                throw new RemocaoContaException(
                        "Não foi possível verificar pedidos em andamento no arquivo: " + e.getMessage());
            }
        };
    }

    /**
     * Cria um verificador real baseado em uma coleção de {@link Pedido} e seus {@link StatusPedido}.
     */
    static VerificadorIntegridadeConta porPedidos(Collection<Pedido> pedidos) {
        return porPedidos(() -> pedidos);
    }

    /**
     * Cria um verificador real baseado em um fornecedor dinâmico de {@link Pedido} (ex.: repositório de pedidos).
     */
    static VerificadorIntegridadeConta porPedidos(Supplier<? extends Collection<Pedido>> fornecedorPedidos) {
        return bloqueandoPedidosEmAndamento(usuario -> {
            if (fornecedorPedidos == null) {
                return false;
            }
            Collection<Pedido> pedidos = fornecedorPedidos.get();
            if (pedidos == null) {
                return false;
            }
            for (Pedido pedido : pedidos) {
                if (pedido != null
                        && isPedidoEmAndamento(pedido.getStatus())
                        && pedidoPertenceAoUsuario(pedido, usuario)) {
                    return true;
                }
            }
            return false;
        });
    }

    /**
     * Cria um verificador que bloqueia a remoção da conta sempre que o usuário possuir pedidos em andamento.
     */
    static VerificadorIntegridadeConta bloqueandoPedidosEmAndamento(Predicate<Usuario> possuiPedidosEmAndamento) {
        return usuario -> {
            if (usuario == null) {
                throw new RemocaoContaException("Não é possível verificar a remoção de um usuário nulo.");
            }
            if (possuiPedidosEmAndamento != null && possuiPedidosEmAndamento.test(usuario)) {
                throw new RemocaoContaException(
                        "Não é possível remover a conta (" + usuario.descreverPerfil()
                                + ") enquanto houver pedidos em andamento.");
            }
        };
    }

    /**
     * Verificador neutro para cenários onde não há pedidos cadastrados.
     */
    static VerificadorIntegridadeConta semPedidosAtivos() {
        return usuario -> {
            if (usuario == null) {
                throw new RemocaoContaException("Não é possível verificar a remoção de um usuário nulo.");
            }
        };
    }
}
