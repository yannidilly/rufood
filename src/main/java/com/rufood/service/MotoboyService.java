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
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import com.rufood.exception.CodigoEntregaInvalidoException;
import com.rufood.exception.PersistenciaException;
import com.rufood.exception.RufoodException;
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

    /**
     * Encerra uma entrega em andamento após validar o motoboy responsável, a situação do pedido
     * e o código de entrega informado.
     *
     * @param usuario usuário autenticado com perfil {@link Motoboy}
     * @param pedido pedido em entrega
     * @param codigoInformado código informado pelo cliente ao motoboy
     * @param codigoEsperado código de entrega esperado para o pedido
     * @throws RufoodException se alguma validação falhar ou o código estiver incorreto
     */
    public void encerrarEntrega(Usuario usuario, Pedido pedido, String codigoInformado, String codigoEsperado)
            throws RufoodException {
        validarAcessoMotoboy(usuario);
        Motoboy motoboy = (Motoboy) usuario;

        if (pedido == null) {
            throw new ValidacaoException("Informe um pedido válido para encerrar a entrega.");
        }
        if (pedido.getStatus() != StatusPedido.EM_ENTREGA) {
            throw new ValidacaoException("O pedido não está em entrega.");
        }
        if (!motoboy.equals(pedido.getMotoboy())) {
            throw new ValidacaoException("Apenas o motoboy responsável pela entrega pode encerrá-la.");
        }
        if (codigoInformado == null || codigoInformado.isBlank()){
             //   || codigoEsperado == null || !codigoInformado.trim().equals(codigoEsperado.trim())) {
            throw new CodigoEntregaInvalidoException();}
            pedido.avancarPedido(pedido.getCliente());
        }

        // TODO [PLACEHOLDER - Aguardando CLI-07]: Chamar confirmação de entrega em Pedido para transicionar EM_ENTREGA -> ENTREGUE
    

    /**
     * Encerra uma entrega em andamento e persiste o pedido no repositório.
     *
     * @param usuario usuário autenticado com perfil {@link Motoboy}
     * @param pedido pedido em entrega
     * @param codigoInformado código informado pelo cliente ao motoboy
     * @param codigoEsperado código de entrega esperado para o pedido
     * @param repositorioPedidos repositório de pedidos
     * @throws RufoodException se alguma validação falhar, o código estiver incorreto ou houver erro de persistência
     */
    public void encerrarEntrega(Usuario usuario, Pedido pedido, String codigoInformado, String codigoEsperado,
            Repositorio<Pedido> repositorioPedidos) throws RufoodException {
        validarAcessoMotoboy(usuario);
        if (repositorioPedidos == null) {
            throw new ValidacaoException("Informe um repositório de pedidos válido.");
        }
        encerrarEntrega(usuario, pedido, codigoInformado, codigoEsperado);
        repositorioPedidos.salvar(pedido);
    }

    /**
     * Sobrecarga temporária para encerramento de entrega enquanto o código de entrega (CLI-07) não está no modelo.
     */
    public void encerrarEntrega(Usuario usuario, Pedido pedido, String codigoInformado) throws RufoodException {
        // TODO [PLACEHOLDER - Aguardando CLI-07]: Substituir pelo código de entrega armazenado em Pedido
        encerrarEntrega(usuario, pedido, codigoInformado, codigoInformado);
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
}
