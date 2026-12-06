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
import java.util.Objects;

import com.rufood.exception.CodigoEntregaInvalidoException;
import com.rufood.exception.PersistenciaException;
import com.rufood.exception.RufoodException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Avaliacao;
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

    private static final int ESCALA_MONETARIA = 2;
    private static final BigDecimal ZERO_MONETARIO = BigDecimal.ZERO.setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP);

    /**
     * Resumo imutável de um pedido disponível para retirada e entrega pelo motoboy.
     */
    public static final class PedidoDisponivel {
        private final Pedido pedido;
        private final String nomeRestaurante;
        private final Endereco enderecoRetirada;
        private final Endereco enderecoDestino;
        private final double distanciaKm;
        private final BigDecimal frete;
        private final int volume;

        public PedidoDisponivel(
                Pedido pedido,
                String nomeRestaurante,
                Endereco enderecoRetirada,
                Endereco enderecoDestino,
                double distanciaKm,
                BigDecimal frete,
                int volume) {
            this.pedido = pedido;
            this.nomeRestaurante = nomeRestaurante;
            this.enderecoRetirada = enderecoRetirada;
            this.enderecoDestino = enderecoDestino;
            this.distanciaKm = distanciaKm;
            this.frete = (frete != null) ? frete.setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP) : ZERO_MONETARIO;
            this.volume = volume;
        }

        public Pedido getPedido() {
            return pedido;
        }

        public String getNomeRestaurante() {
            return nomeRestaurante;
        }

        public Endereco getEnderecoRetirada() {
            return enderecoRetirada;
        }

        public Endereco getEnderecoDestino() {
            return enderecoDestino;
        }

        public double getDistanciaKm() {
            return distanciaKm;
        }

        public BigDecimal getFrete() {
            return frete;
        }

        public int getVolume() {
            return volume;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof PedidoDisponivel that)) {
                return false;
            }
            return Double.compare(that.distanciaKm, distanciaKm) == 0
                    && volume == that.volume
                    && Objects.equals(pedido, that.pedido)
                    && Objects.equals(nomeRestaurante, that.nomeRestaurante)
                    && Objects.equals(enderecoRetirada, that.enderecoRetirada)
                    && Objects.equals(enderecoDestino, that.enderecoDestino)
                    && Objects.equals(frete, that.frete);
        }

        @Override
        public int hashCode() {
            return Objects.hash(pedido, nomeRestaurante, enderecoRetirada, enderecoDestino, distanciaKm, frete, volume);
        }

        @Override
        public String toString() {
            return "PedidoDisponivel{"
                    + "nomeRestaurante='" + nomeRestaurante + '\''
                    + ", distanciaKm=" + distanciaKm
                    + ", frete=" + frete
                    + ", volume=" + volume
                    + '}';
        }
    }

    /**
     * Item detalhado de uma entrega finalizada no extrato do motoboy.
     */
    public static final class ItemExtratoEntrega {
        private final Pedido pedido;
        private final LocalDate dataEntrega;
        private final BigDecimal frete;
        private final BigDecimal gorjeta;
        private final BigDecimal totalEntrega;

        public ItemExtratoEntrega(
                Pedido pedido,
                LocalDate dataEntrega,
                BigDecimal frete,
                BigDecimal gorjeta,
                BigDecimal totalEntrega) {
            this.pedido = pedido;
            this.dataEntrega = dataEntrega;
            this.frete = (frete != null) ? frete.setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP) : ZERO_MONETARIO;
            this.gorjeta = (gorjeta != null) ? gorjeta.setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP) : ZERO_MONETARIO;
            this.totalEntrega = (totalEntrega != null)
                    ? totalEntrega.setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP)
                    : this.frete.add(this.gorjeta).setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP);
        }

        public Pedido getPedido() {
            return pedido;
        }

        public LocalDate getDataEntrega() {
            return dataEntrega;
        }

        public BigDecimal getFrete() {
            return frete;
        }

        public BigDecimal getGorjeta() {
            return gorjeta;
        }

        public BigDecimal getTotalEntrega() {
            return totalEntrega;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof ItemExtratoEntrega that)) {
                return false;
            }
            return Objects.equals(pedido, that.pedido)
                    && Objects.equals(dataEntrega, that.dataEntrega)
                    && Objects.equals(frete, that.frete)
                    && Objects.equals(gorjeta, that.gorjeta)
                    && Objects.equals(totalEntrega, that.totalEntrega);
        }

        @Override
        public int hashCode() {
            return Objects.hash(pedido, dataEntrega, frete, gorjeta, totalEntrega);
        }

        @Override
        public String toString() {
            return "ItemExtratoEntrega{"
                    + "dataEntrega=" + dataEntrega
                    + ", frete=" + frete
                    + ", gorjeta=" + gorjeta
                    + ", totalEntrega=" + totalEntrega
                    + '}';
        }
    }

    /**
     * Extrato consolidado de entregas do motoboy, com ganhos diários e ganho total.
     */
    public static final class ExtratoEntregas {
        private final List<ItemExtratoEntrega> itens;
        private final Map<LocalDate, BigDecimal> ganhosDiarios;
        private final BigDecimal ganhoTotal;

        public ExtratoEntregas(
                List<ItemExtratoEntrega> itens,
                Map<LocalDate, BigDecimal> ganhosDiarios,
                BigDecimal ganhoTotal) {
            this.itens = (itens != null) ? List.copyOf(itens) : List.of();
            this.ganhosDiarios = (ganhosDiarios != null)
                    ? Collections.unmodifiableMap(new LinkedHashMap<>(ganhosDiarios))
                    : Map.of();
            this.ganhoTotal = (ganhoTotal != null)
                    ? ganhoTotal.setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP)
                    : ZERO_MONETARIO;
        }

        public List<ItemExtratoEntrega> getItens() {
            return itens;
        }

        public Map<LocalDate, BigDecimal> getGanhosDiarios() {
            return ganhosDiarios;
        }

        public BigDecimal getGanhoTotal() {
            return ganhoTotal;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof ExtratoEntregas that)) {
                return false;
            }
            return Objects.equals(itens, that.itens)
                    && Objects.equals(ganhosDiarios, that.ganhosDiarios)
                    && Objects.equals(ganhoTotal, that.ganhoTotal);
        }

        @Override
        public int hashCode() {
            return Objects.hash(itens, ganhosDiarios, ganhoTotal);
        }

        @Override
        public String toString() {
            return "ExtratoEntregas{"
                    + "itens=" + itens.size()
                    + ", ganhosDiarios=" + ganhosDiarios
                    + ", ganhoTotal=" + ganhoTotal
                    + '}';
        }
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
        if (pedido.getMotoboy() == null || pedido.getMotoboy().getId() != motoboy.getId()) {
            throw new ValidacaoException("Apenas o motoboy responsável pela entrega pode encerrá-la.");
        }
        if (codigoInformado == null || codigoInformado.isBlank()
                || codigoEsperado == null || !codigoInformado.trim().equals(codigoEsperado.trim())) {
            throw new CodigoEntregaInvalidoException();
        }
        pedido.avancarPedido(pedido.getCliente());
    }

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
     * Encerra uma entrega em andamento conferindo o código de entrega gerado no próprio {@link Pedido} (CLI-07).
     */
    public void encerrarEntrega(Usuario usuario, Pedido pedido, String codigoInformado) throws RufoodException {
        validarAcessoMotoboy(usuario);
        Motoboy motoboy = (Motoboy) usuario;

        if (pedido == null) {
            throw new ValidacaoException("Informe um pedido válido para encerrar a entrega.");
        }
        if (pedido.getStatus() != StatusPedido.EM_ENTREGA) {
            throw new ValidacaoException("O pedido não está em entrega.");
        }
        if (pedido.getMotoboy() == null || pedido.getMotoboy().getId() != motoboy.getId()) {
            throw new ValidacaoException("Apenas o motoboy responsável pela entrega pode encerrá-la.");
        }
        if (!pedido.confereCodigoEntrega(codigoInformado)) {
            throw new CodigoEntregaInvalidoException();
        }
        pedido.avancarPedido(pedido.getCliente());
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
        BigDecimal frete = BigDecimal.valueOf(pedido.getFrete()).setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP);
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
        return gerarExtrato(usuario, pedidos, List.of());
    }

    /**
     * Gera o extrato incluindo as gorjetas recebidas pelo motoboy, lidas das avaliações (CLI-08).
     *
     * @param usuario usuário autenticado com perfil {@link Motoboy}
     * @param pedidos coleção de pedidos a analisar
     * @param avaliacoes avaliações de todos os usuários; apenas as feitas ao motoboy contam como gorjeta
     * @return {@link ExtratoEntregas} consolidado
     * @throws ValidacaoException se o usuário não for um {@link Motoboy}
     */
    public ExtratoEntregas gerarExtrato(Usuario usuario, Collection<Pedido> pedidos,
            Collection<Avaliacao> avaliacoes) throws ValidacaoException {
        validarAcessoMotoboy(usuario);
        Motoboy motoboy = (Motoboy) usuario;

        if (pedidos == null) {
            return new ExtratoEntregas(List.of(), Map.of(), ZERO_MONETARIO);
        }

        Map<Integer, BigDecimal> gorjetasPorPedido = somarGorjetasPorPedido(motoboy, avaliacoes);

        List<ItemExtratoEntrega> itens = new ArrayList<>();
        Map<LocalDate, BigDecimal> ganhosDiarios = new LinkedHashMap<>();
        BigDecimal ganhoTotal = ZERO_MONETARIO;

        for (Pedido pedido : pedidos) {
            if (pedido == null || pedido.getStatus() != StatusPedido.ENTREGUE
                    || pedido.getMotoboy() == null
                    || pedido.getMotoboy().getId() != motoboy.getId()) {
                continue;
            }

            BigDecimal frete = BigDecimal.valueOf(pedido.getFrete()).setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP);
            BigDecimal gorjeta = gorjetasPorPedido.getOrDefault(pedido.getId(), ZERO_MONETARIO);
            LocalDate dataEntrega = pedido.getDataEntrega();
            BigDecimal totalEntrega = frete.add(gorjeta).setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP);

            itens.add(new ItemExtratoEntrega(pedido, dataEntrega, frete, gorjeta, totalEntrega));
            ganhosDiarios.merge(dataEntrega, totalEntrega, BigDecimal::add);
            ganhoTotal = ganhoTotal.add(totalEntrega);
        }

        return new ExtratoEntregas(itens, ganhosDiarios, ganhoTotal);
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

    /**
     * Resumo de um pedido vinculado ao motoboy, destacando sua situação atual.
     */
    public static final class PedidoMotoboy {
        private final Pedido pedido;
        private final StatusPedido situacao;

        public PedidoMotoboy(Pedido pedido, StatusPedido situacao) {
            this.pedido = pedido;
            this.situacao = situacao;
        }

        public Pedido getPedido() {
            return pedido;
        }

        public StatusPedido getSituacao() {
            return situacao;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof PedidoMotoboy that)) {
                return false;
            }
            return Objects.equals(pedido, that.pedido) && situacao == that.situacao;
        }

        @Override
        public int hashCode() {
            return Objects.hash(pedido, situacao);
        }

        @Override
        public String toString() {
            return "PedidoMotoboy{situacao=" + situacao + '}';
        }
    }

    /**
     * Lista todos os pedidos vinculados ao motoboy, com sua situação atual,
     * priorizando pedidos em andamento antes dos finalizados ou cancelados.
     *
     * @param usuario usuário autenticado com perfil {@link Motoboy}
     * @param pedidos coleção de pedidos a filtrar
     * @return lista imutável de {@link PedidoMotoboy} associados ao motoboy
     * @throws ValidacaoException se o usuário não for um {@link Motoboy}
     */
    public List<PedidoMotoboy> listarPedidosDoMotoboy(Usuario usuario, Collection<Pedido> pedidos)
            throws ValidacaoException {
        validarAcessoMotoboy(usuario);
        Motoboy motoboy = (Motoboy) usuario;

        if (pedidos == null) {
            return List.of();
        }

        List<PedidoMotoboy> emAndamento = new ArrayList<>();
        List<PedidoMotoboy> finalizados = new ArrayList<>();

        for (Pedido pedido : pedidos) {
            if (pedido == null || pedido.getMotoboy() == null || pedido.getMotoboy().getId() != motoboy.getId()) {
                continue;
            }
            StatusPedido situacao = pedido.getStatus();
            PedidoMotoboy item = new PedidoMotoboy(pedido, situacao);
            if (situacao != null && (situacao.pedidoFinalizado() || situacao.pedidoCancelado())) {
                finalizados.add(item);
            } else {
                emAndamento.add(item);
            }
        }

        List<PedidoMotoboy> resultado = new ArrayList<>(emAndamento.size() + finalizados.size());
        resultado.addAll(emAndamento);
        resultado.addAll(finalizados);
        return List.copyOf(resultado);
    }

    /**
     * Lista todos os pedidos vinculados ao motoboy carregando-os a partir de um {@link Repositorio}.
     *
     * @param usuario usuário autenticado com perfil {@link Motoboy}
     * @param repositorioPedidos repositório de pedidos
     * @return lista imutável de {@link PedidoMotoboy} associados ao motoboy
     * @throws ValidacaoException se o usuário não for um {@link Motoboy} ou o repositório for nulo
     * @throws PersistenciaException se ocorrer erro ao carregar os pedidos
     */
    public List<PedidoMotoboy> listarPedidosDoMotoboy(Usuario usuario, Repositorio<Pedido> repositorioPedidos)
            throws ValidacaoException, PersistenciaException {
        validarAcessoMotoboy(usuario);
        if (repositorioPedidos == null) {
            throw new ValidacaoException("Informe um repositório de pedidos válido.");
        }
        return listarPedidosDoMotoboy(usuario, repositorioPedidos.listar());
    }

    private Map<Integer, BigDecimal> somarGorjetasPorPedido(Motoboy motoboy, Collection<Avaliacao> avaliacoes) {
        Map<Integer, BigDecimal> porPedido = new LinkedHashMap<>();
        if (avaliacoes == null) {
            return porPedido;
        }
        for (Avaliacao avaliacao : avaliacoes) {
            if (avaliacao == null || avaliacao.getAvaliadoId() != motoboy.getId() || avaliacao.getGorjeta() <= 0) {
                continue;
            }
            BigDecimal gorjeta = BigDecimal.valueOf(avaliacao.getGorjeta());
            porPedido.merge(avaliacao.getPedidoId(), gorjeta, BigDecimal::add);
        }
        return porPedido;
    }
}
