package com.rufood.model;

import java.util.ArrayList;
import java.util.List;

import com.rufood.exception.LimitePedidosException;
import com.rufood.exception.RestauranteFechadoException;
import com.rufood.exception.ValidacaoException;
import com.rufood.util.Validador;

public final class Restaurante extends Usuario implements Avaliavel, RestauranteConsultavel {
    private String cnpj;
    private String tipoComida;
    private int horaAbertura;
    private int horaFechamento;
    private boolean aberto;
    private int limitePedidos;
    private List<Avaliacao> avaliacoes;
    private final List<Secao> cardapio = new ArrayList<>();
    private final List<Pedido> pedidos = new ArrayList<>();

    public List<Secao> getCardapio() {
        return new ArrayList<>(cardapio);
    }

    public List<Secao> copiarCardapio() throws ValidacaoException {
        List<Secao> copia = new ArrayList<>();
        for (Secao secao : cardapio) {
            Secao clonada = new Secao(secao.getNome());
            for (Produto produto : secao.getProdutos()) {
                clonada.adicionarProduto(produto);
            }
            copia.add(clonada);
        }
        return copia;
    }

    public void substituirCardapio(List<Secao> secoes) {
        for (Secao secao : secoes) {
            for (Produto produto : secao.getProdutos()) {
                produto.vincularRestaurante(this);
            }
        }
        cardapio.clear();
        cardapio.addAll(secoes);
    }

    public List<Produto> getPratosDoDia() {
        List<Produto> pratosDoDia = new ArrayList<>();
        for (Secao secao : cardapio) {
            for (Produto produto : secao.getProdutos()) {
                if (produto.isPratoDoDia()) {
                    pratosDoDia.add(produto);
                }
            }
        }
        return pratosDoDia;
    }

    public void definirPratoDoDia(String nomeSecao, Produto produto, boolean pratoDoDia)
            throws ValidacaoException {
        Secao secao = buscarSecao(nomeSecao == null ? "" : nomeSecao.trim());
        if (secao == null) {
            throw new ValidacaoException("A seção informada não existe no cardápio.");
        }
        secao.definirPratoDoDia(produto, pratoDoDia);
    }

    public void adicionarSecao(String nome) throws ValidacaoException {
        Secao novaSecao = new Secao(nome);
        if (buscarSecao(novaSecao.getNome()) != null) {
            throw new ValidacaoException("Já existe uma seção com esse nome no cardápio.");
        }
        cardapio.add(novaSecao);
    }

    public void adicionarProduto(String nomeSecao, Produto produto) throws ValidacaoException {
        Secao secao = exigirSecao(nomeSecao);
        if (produto == null) {
            throw new ValidacaoException("Informe um produto para adicionar à seção.");
        }
        if (produto.getRestaurante() != null && !this.equals(produto.getRestaurante())) {
            throw new ValidacaoException("Esse produto já pertence ao cardápio de outro restaurante.");
        }
        if (buscarProdutoPorNome(produto.getNome()) != null) {
            throw new ValidacaoException("Já existe um produto com esse nome no cardápio.");
        }
        secao.adicionarProduto(produto);
        produto.vincularRestaurante(this);
    }

    // true se o produto é deste restaurante, está no cardápio e está disponível para pedido
    public boolean estaDisponivel(Produto produto) {
        if (produto == null || !this.equals(produto.getRestaurante())) {
            return false;
        }
        Produto doCardapio = buscarProduto(produto);
        return doCardapio != null && doCardapio.isDisponivel();
    }

    private Produto buscarProduto(Produto produto) {
        if (produto == null) {
            return null;
        }
        for (Secao secao : cardapio) {
            for (Produto doCardapio : secao.getProdutos()) {
                if (doCardapio.equals(produto)) {
                    return doCardapio;
                }
            }
        }
        return null;
    }

    // regra de negócio do cardápio: não pode haver dois produtos com o mesmo nome (a identidade é o id)
    private Produto buscarProdutoPorNome(String nome) {
        for (Secao secao : cardapio) {
            for (Produto doCardapio : secao.getProdutos()) {
                if (doCardapio.getNome().equalsIgnoreCase(nome)) {
                    return doCardapio;
                }
            }
        }
        return null;
    }

    public void editarProduto(String nomeSecao, Produto produtoAtual, Produto produtoAtualizado)
            throws ValidacaoException {
        Secao secao = exigirSecao(nomeSecao);
        if (produtoAtualizado == null) {
            throw new ValidacaoException("Informe os novos dados do produto.");
        }
        if (produtoAtualizado.getRestaurante() != null && !this.equals(produtoAtualizado.getRestaurante())) {
            throw new ValidacaoException("Esse produto já pertence ao cardápio de outro restaurante.");
        }
        Produto mesmoNome = buscarProdutoPorNome(produtoAtualizado.getNome());
        if (mesmoNome != null && !mesmoNome.equals(produtoAtual)) {
            throw new ValidacaoException("Já existe um produto com esse nome no cardápio.");
        }
        secao.editarProduto(produtoAtual, produtoAtualizado);
        produtoAtualizado.vincularRestaurante(this);
    }

    public void removerProduto(String nomeSecao, Produto produto) throws ValidacaoException {
        exigirSecao(nomeSecao).removerProduto(produto);
    }

    private Secao exigirSecao(String nomeSecao) throws ValidacaoException {
        if (nomeSecao == null || nomeSecao.isBlank()) {
            throw new ValidacaoException("Informe a seção do cardápio.");
        }
        Secao secao = buscarSecao(nomeSecao.trim());
        if (secao == null) {
            throw new ValidacaoException("A seção informada não existe no cardápio.");
        }
        return secao;
    }

    private Secao buscarSecao(String nome) {
        for (Secao secao : cardapio) {
            if (secao.getNome().equalsIgnoreCase(nome)) {
                return secao;
            }
        }
        return null;
    }

    @Override
    public String descreverPerfil() {
        return "Restaurante: " + Avaliavel.formatarNomeComMedia(getNome(), this);
    }

    //Adicionar avaliacao -> interface Avaliavel
    @Override
    public void adicionarAvaliacao(Avaliacao avaliacao){
        if(avaliacao != null)
            avaliacoes.add(avaliacao);
    }
    // Get Avaliacoes -> interface Avaliavel
    @Override 
    public List<Avaliacao> getAvaliacoes(){
        return new ArrayList<>(avaliacoes);
    }

    public Restaurante(String nome, String email, String senha, Endereco endereco, String cnpj, String tipoComida,
            int horaAbertura, int horaFechamento, boolean aberto, int limitePedidos) throws ValidacaoException {
        super(nome, email, senha, endereco);
        setCnpj(cnpj);
        this.tipoComida = tipoComida;
        this.horaAbertura = horaAbertura;
        this.horaFechamento = horaFechamento;
        this.aberto = aberto;
        this.limitePedidos = limitePedidos;
        avaliacoes = new ArrayList<>();
    }

    public Restaurante(int id, String nome, String email, String senha, Endereco endereco, String cnpj,
            String tipoComida, int horaAbertura, int horaFechamento, boolean aberto, int limitePedidos)
            throws ValidacaoException {
        super(id, nome, email, senha, endereco);
        setCnpj(cnpj);
        this.tipoComida = tipoComida;
        this.horaAbertura = horaAbertura;
        this.horaFechamento = horaFechamento;
        this.aberto = aberto;
        this.limitePedidos = limitePedidos;
        this.avaliacoes = new ArrayList<>();
    }

    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String cnpj) throws ValidacaoException {
        Validador.validarCnpj(cnpj);
        this.cnpj = cnpj.trim();
    }

    public String getTipoComida() {
        return tipoComida;
    }

    public int getHoraAbertura() {
        return horaAbertura;
    }

    public int getHoraFechamento() {
        return horaFechamento;
    }

    public boolean isAberto() {
        return aberto;
    }

    public int getLimitePedidos() {
        return limitePedidos;
    }

    public void configurarFuncionamento(String tipoComida, int horaAbertura, int horaFechamento, boolean aberto)
            throws ValidacaoException {
        if (tipoComida == null || tipoComida.isBlank()) {
            throw new ValidacaoException("Informe o tipo de comida do restaurante.");
        }
        if (horaAbertura < 0 || horaAbertura > 23 || horaFechamento < 0 || horaFechamento > 23) {
            throw new ValidacaoException("Informe horários entre 0 e 23 horas.");
        }
        setTipoComida(tipoComida.trim());
        setHoraAbertura(horaAbertura);
        setHoraFechamento(horaFechamento);
        setAberto(aberto);
    }

    public void validarRecebimentoPedido() throws RestauranteFechadoException, LimitePedidosException {
        if (!isAberto()) {
            throw new RestauranteFechadoException();
        }
        if (limiteAtingido()) {
            throw new LimitePedidosException();
        }
    }

    // Antes de aceitar um pedido: aceitar coloca o pedido em preparo, então não pode passar do limite.
    public void validarAceitePedido() throws LimitePedidosException {
        if (limiteAtingido()) {
            throw new LimitePedidosException(
                    "Limite de pedidos em preparo atingido. Finalize um pedido em preparo antes de aceitar outro.");
        }
    }

    // Só pedidos em preparo contam para o limite. A contagem é calculada a partir da situação de cada pedido,
    // então a vaga é liberada assim que um pedido sai de EM_PREPARO.
    public int getPedidosEmPreparo() {
        int total = 0;
        for (Pedido pedido : pedidos) {
            if (pedido.getStatus() == StatusPedido.EM_PREPARO) {
                total++;
            }
        }
        return total;
    }

    public boolean limiteAtingido() {
        return getPedidosEmPreparo() >= limitePedidos;
    }

    public List<Pedido> getPedidos() {
        return new ArrayList<>(pedidos);
    }

    // Chamado pelo Pedido quando o cliente envia o pedido para este restaurante.
    void registrarPedido(Pedido pedido) {
        if (pedido != null && !pedidos.contains(pedido)) {
            pedidos.add(pedido);
        }
    }

    public void setTipoComida(String tipoComida) {
        this.tipoComida = tipoComida;
    }

    public void setHoraAbertura(int horaAbertura) {
        this.horaAbertura = horaAbertura;
    }

    public void setHoraFechamento(int horaFechamento) {
        this.horaFechamento = horaFechamento;
    }

    public void setAberto(boolean aberto) {
        this.aberto = aberto;
    }

    public void setLimitePedidos(int limitePedidos) throws ValidacaoException {
        Validador.validarPositivo(limitePedidos, "Limite de pedidos");
        this.limitePedidos = limitePedidos;
    }
}
