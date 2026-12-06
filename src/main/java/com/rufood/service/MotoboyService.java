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

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.rufood.exception.PersistenciaException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Endereco;
import com.rufood.model.Motoboy;
import com.rufood.model.Pedido;
import com.rufood.model.StatusPedido;
import com.rufood.model.Usuario;
import com.rufood.repository.Repositorio;

/**
 * Serviço responsável pelas consultas e operações de entrega do perfil {@link Motoboy}.
 */
public class MotoboyService {

    /**
     * Resumo imutável de um pedido disponível para retirada e entrega pelo motoboy.
     */
    public record PedidoDisponivel(
            Pedido pedido,
            String nomeRestaurante,
            Endereco enderecoRetirada,
            Endereco enderecoDestino,
            double distanciaKm,
            BigDecimal frete,
            int volume) {
    }

    /**
     * Item detalhado de uma entrega finalizada no extrato do motoboy.
     */
    public record ItemExtratoEntrega(
            Pedido pedido,
            LocalDate dataEntrega,
            BigDecimal frete,
            BigDecimal gorjeta,
            BigDecimal totalEntrega) {
    }

    /**
     * Extrato consolidado de entregas do motoboy, com ganhos diários e ganho total.
     */
    public record ExtratoEntregas(
            List<ItemExtratoEntrega> itens,
            Map<LocalDate, BigDecimal> ganhosDiarios,
            BigDecimal ganhoTotal) {
    }

    /**
     * Garante que o usuário informado possui perfil {@link Motoboy}.
     *
     * @param usuario usuário autenticado
     * @throws ValidacaoException se o usuário for nulo ou não for um {@link Motoboy}
     */
    public void validarAcessoMotoboy(Usuario usuario) throws ValidacaoException {
        if (!(usuario instanceof Motoboy)) {
            throw new ValidacaoException("Apenas usuários com perfil Motoboy podem acessar esta funcionalidade.");
        }
    }

    /**
     * Lista os pedidos elegíveis para entrega pelo motoboy, com retirada, destino, distância e frete.
     *
     * @param usuario usuário autenticado com perfil {@link Motoboy}
     * @param pedidos coleção de pedidos a filtrar
     * @return lista imutável de {@link PedidoDisponivel} compatíveis com o motoboy
     * @throws ValidacaoException se o usuário não for um {@link Motoboy}
     */
    public List<PedidoDisponivel> listarPedidosDisponiveis(Usuario usuario, Collection<Pedido> pedidos)
            throws ValidacaoException {
        validarAcessoMotoboy(usuario);
        Motoboy motoboy = (Motoboy) usuario;

        if (pedidos == null || !motoboy.isDisponivel()) {
            return List.of();
        }

        List<PedidoDisponivel> disponiveis = new ArrayList<>();
        for (Pedido pedido : pedidos) {
            if (!isPedidoElegivel(motoboy, pedido)) {
                continue;
            }
            disponiveis.add(criarResumo(pedido));
        }
        return List.copyOf(disponiveis);
    }

    /**
     * Lista os pedidos elegíveis para entrega carregando-os a partir de um {@link Repositorio}.
     *
     * @param usuario usuário autenticado com perfil {@link Motoboy}
     * @param repositorioPedidos repositório de pedidos
     * @return lista imutável de {@link PedidoDisponivel} compatíveis com o motoboy
     * @throws ValidacaoException se o usuário não for um {@link Motoboy} ou o repositório for nulo
     * @throws PersistenciaException se ocorrer erro ao carregar os pedidos
     */
    public List<PedidoDisponivel> listarPedidosDisponiveis(Usuario usuario, Repositorio<Pedido> repositorioPedidos)
            throws ValidacaoException, PersistenciaException {
        validarAcessoMotoboy(usuario);
        if (repositorioPedidos == null) {
            throw new ValidacaoException("Informe um repositório de pedidos válido.");
        }
        return listarPedidosDisponiveis(usuario, repositorioPedidos.listar());
    }

    /**
     * Atribui um pedido disponível ao motoboy e avança sua situação para {@link StatusPedido#EM_ENTREGA}.
     *
     * @param usuario usuário autenticado com perfil {@link Motoboy}
     * @param pedido pedido a ser assumido para entrega
     * @throws ValidacaoException se o usuário não for {@link Motoboy}, estiver indisponível,
     *                            o pedido for nulo, já possuir motoboy ou não estiver em {@link StatusPedido#AGUARDANDO_RETIRADA}
     */
    public void assumirEntrega(Usuario usuario, Pedido pedido) throws ValidacaoException {
        validarAcessoMotoboy(usuario);
        Motoboy motoboy = (Motoboy) usuario;

        if (!motoboy.isDisponivel()) {
            throw new ValidacaoException("Motoboy indisponível para assumir entregas.");
        }
        if (pedido == null) {
            throw new ValidacaoException("Informe um pedido válido para assumir a entrega.");
        }
        if (pedido.getMotoboy() != null) {
            throw new ValidacaoException("Este pedido já possui um motoboy atribuído.");
        }
        if (pedido.getStatus() != StatusPedido.AGUARDANDO_RETIRADA) {
            throw new ValidacaoException("O pedido não está disponível para retirada.");
        }

        pedido.retirarPedido(motoboy);
    }

    /**
     * Atribui um pedido disponível ao motoboy, avança sua situação para {@link StatusPedido#EM_ENTREGA}
     * e persiste a alteração no repositório.
     *
     * @param usuario usuário autenticado com perfil {@link Motoboy}
     * @param pedido pedido a ser assumido para entrega
     * @param repositorioPedidos repositório de pedidos para persistência
     * @throws ValidacaoException se alguma validação de regra de negócio falhar ou o repositório for nulo
     * @throws PersistenciaException se ocorrer erro ao salvar o pedido atualizado
     */
    public void assumirEntrega(Usuario usuario, Pedido pedido, Repositorio<Pedido> repositorioPedidos)
            throws ValidacaoException, PersistenciaException {
        validarAcessoMotoboy(usuario);
        if (repositorioPedidos == null) {
            throw new ValidacaoException("Informe um repositório de pedidos válido.");
        }
        assumirEntrega(usuario, pedido);
        repositorioPedidos.salvar(pedido);
    }

    private boolean isPedidoElegivel(Motoboy motoboy, Pedido pedido) {
        if (pedido == null || pedido.getRestaurante() == null || pedido.getEndereco() == null
                || pedido.getRestaurante().getEndereco() == null) {
            return false;
        }
        if (pedido.getMotoboy() != null) {
            return false;
        }
        if (pedido.getStatus() != StatusPedido.AGUARDANDO_RETIRADA) {
            return false;
        }
        if (pedido.getFrete() < motoboy.getFreteMinimo()) {
            return false;
        }
        return pedido.getVolume() <= motoboy.getVolumeMaximo();
    }

    private PedidoDisponivel criarResumo(Pedido pedido) {
        Endereco enderecoRetirada = pedido.getRestaurante().getEndereco();
        Endereco enderecoDestino = pedido.getEndereco();
        double distanciaKm = Endereco.calculaDistanciaEmKm(enderecoRetirada, enderecoDestino);
        BigDecimal frete = BigDecimal.valueOf(pedido.getFrete()).setScale(2, RoundingMode.HALF_UP);
        return new PedidoDisponivel(
                pedido,
                pedido.getRestaurante().getNome(),
                enderecoRetirada,
                enderecoDestino,
                distanciaKm,
                frete,
                pedido.getVolume());
    }

    /**
     * Gera o extrato de entregas finalizadas ({@link StatusPedido#ENTREGUE}) do motoboy,
     * calculando fretes, gorjetas, ganhos diários e ganho total com {@link BigDecimal}.
     *
     * @param usuario usuário autenticado com perfil {@link Motoboy}
     * @param pedidos coleção de pedidos a analisar
     * @return {@link ExtratoEntregas} consolidado
     * @throws ValidacaoException se o usuário não for um {@link Motoboy}
     */
    public ExtratoEntregas gerarExtrato(Usuario usuario, Collection<Pedido> pedidos) throws ValidacaoException {
        validarAcessoMotoboy(usuario);
        Motoboy motoboy = (Motoboy) usuario;

        if (pedidos == null) {
            return new ExtratoEntregas(List.of(), Map.of(), BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        }

        List<ItemExtratoEntrega> itens = new ArrayList<>();
        Map<LocalDate, BigDecimal> ganhosDiarios = new LinkedHashMap<>();
        BigDecimal ganhoTotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        for (Pedido pedido : pedidos) {
            if (pedido == null || pedido.getStatus() != StatusPedido.ENTREGUE
                    || !motoboy.equals(pedido.getMotoboy())) {
                continue;
            }

            BigDecimal frete = BigDecimal.valueOf(pedido.getFrete()).setScale(2, RoundingMode.HALF_UP);
            BigDecimal gorjeta = obterGorjeta(pedido);
            LocalDate dataEntrega = obterDataEntrega(pedido);
            BigDecimal totalEntrega = frete.add(gorjeta).setScale(2, RoundingMode.HALF_UP);

            itens.add(new ItemExtratoEntrega(pedido, dataEntrega, frete, gorjeta, totalEntrega));
            ganhosDiarios.merge(dataEntrega, totalEntrega, BigDecimal::add);
            ganhoTotal = ganhoTotal.add(totalEntrega);
        }

        return new ExtratoEntregas(
                List.copyOf(itens),
                Collections.unmodifiableMap(ganhosDiarios),
                ganhoTotal.setScale(2, RoundingMode.HALF_UP));
    }

    /**
     * Gera o extrato de entregas carregando os pedidos de um {@link Repositorio}.
     *
     * @param usuario usuário autenticado com perfil {@link Motoboy}
     * @param repositorioPedidos repositório de pedidos
     * @return {@link ExtratoEntregas} consolidado
     * @throws ValidacaoException se o usuário não for um {@link Motoboy} ou o repositório for nulo
     * @throws PersistenciaException se ocorrer erro ao listar os pedidos
     */
    public ExtratoEntregas gerarExtrato(Usuario usuario, Repositorio<Pedido> repositorioPedidos)
            throws ValidacaoException, PersistenciaException {
        validarAcessoMotoboy(usuario);
        if (repositorioPedidos == null) {
            throw new ValidacaoException("Informe um repositório de pedidos válido.");
        }
        return gerarExtrato(usuario, repositorioPedidos.listar());
    }

    private BigDecimal obterGorjeta(Pedido pedido) {
        
        return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    private LocalDate obterDataEntrega(Pedido pedido) {

        return LocalDate.now();
    }
}
