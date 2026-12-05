package com.rufood.service;

import java.time.LocalDate;
import java.util.Collection;
import java.util.function.Supplier;

import com.rufood.exception.CupomInvalidoException;
import com.rufood.exception.ItemInvalidoException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Cliente;
import com.rufood.model.Cupom;
import com.rufood.model.Endereco;
import com.rufood.model.Item;
import com.rufood.model.Pedido;
import com.rufood.model.Produto;
import com.rufood.model.Restaurante;
import com.rufood.model.ResumoPedido;
import com.rufood.model.Usuario;

// CLI-03: o cliente monta o pedido (itens e quantidades), aplica um cupom e vê o resumo antes de confirmar.
// A confirmação (saldo, restaurante aberto e limite) fica no ConfirmarPedidoService (CLI-04).
public class MontarPedidoService {

    // Desacopla a origem dos cupons (arquivo ou memória) da montagem do pedido.
    @FunctionalInterface
    public interface FonteCupons {
        Collection<? extends Cupom> listar();
    }

    private final FonteCupons fonteCupons;
    private final Supplier<LocalDate> hoje;

    public MontarPedidoService(FonteCupons fonteCupons) {
        this(fonteCupons, LocalDate::now);
    }

    // Permite fixar a data nos testes para verificar a validade dos cupons.
    public MontarPedidoService(FonteCupons fonteCupons, Supplier<LocalDate> hoje) {
        this.fonteCupons = fonteCupons;
        this.hoje = hoje;
    }

    public Pedido iniciarPedido(Usuario usuario, Restaurante restaurante, Endereco enderecoEntrega)
            throws ValidacaoException {
        Cliente cliente = exigirCliente(usuario);
        if (restaurante == null) {
            throw new ValidacaoException("Informe o restaurante do pedido.");
        }
        Endereco endereco = enderecoEntrega == null ? cliente.getEndereco() : enderecoEntrega;
        return new Pedido(cliente, endereco, restaurante);
    }

    public void adicionarItem(Usuario usuario, Pedido pedido, Produto produto, int quantidade)
            throws ValidacaoException, ItemInvalidoException {
        exigirDono(usuario, pedido);
        pedido.addItem(new Item(produto, quantidade));
    }

    public void alterarQuantidade(Usuario usuario, Pedido pedido, Produto produto, int quantidade)
            throws ValidacaoException {
        exigirDono(usuario, pedido);
        pedido.alterarQuantidade(produto, quantidade);
    }

    public void removerItem(Usuario usuario, Pedido pedido, Produto produto) throws ValidacaoException {
        exigirDono(usuario, pedido);
        pedido.removerItem(produto);
    }

    public Cupom aplicarCupom(Usuario usuario, Pedido pedido, String codigo)
            throws ValidacaoException, CupomInvalidoException {
        exigirDono(usuario, pedido);
        if (codigo == null || codigo.isBlank()) {
            throw new CupomInvalidoException("Informe o código do cupom.");
        }
        Cupom cupom = buscarCupom(pedido.getRestaurante(), Cupom.normalizarCodigo(codigo));
        pedido.aplicarCupom(cupom, hoje.get());
        return cupom;
    }

    public void removerCupom(Usuario usuario, Pedido pedido) throws ValidacaoException {
        exigirDono(usuario, pedido);
        pedido.removerCupom();
    }

    public ResumoPedido gerarResumo(Usuario usuario, Pedido pedido) throws ValidacaoException {
        exigirDono(usuario, pedido);
        return ResumoPedido.de(pedido);
    }

    private Cupom buscarCupom(Restaurante restaurante, String codigo) throws CupomInvalidoException {
        String idRestaurante = String.valueOf(restaurante.getId());
        Collection<? extends Cupom> cupons = fonteCupons == null ? null : fonteCupons.listar();
        if (cupons != null) {
            for (Cupom cupom : cupons) {
                if (cupom != null && cupom.getCodigo().equals(codigo) && cupom.pertenceAoRestaurante(idRestaurante)) {
                    return cupom;
                }
            }
        }
        throw new CupomInvalidoException("Cupom " + codigo + " não encontrado neste restaurante.");
    }

    private Cliente exigirCliente(Usuario usuario) throws ValidacaoException {
        if (!(usuario instanceof Cliente cliente)) {
            throw new ValidacaoException("Apenas usuários com perfil Cliente podem montar pedidos.");
        }
        return cliente;
    }

    private void exigirDono(Usuario usuario, Pedido pedido) throws ValidacaoException {
        Cliente cliente = exigirCliente(usuario);
        if (pedido == null) {
            throw new ValidacaoException("Informe o pedido.");
        }
        if (!cliente.equals(pedido.getCliente())) {
            throw new ValidacaoException("Esse pedido pertence a outro cliente.");
        }
    }
}
