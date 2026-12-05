package com.rufood.service;

import java.time.LocalDate;
import java.util.function.Supplier;

import com.rufood.exception.CupomInvalidoException;
import com.rufood.exception.LimitePedidosException;
import com.rufood.exception.RestauranteFechadoException;
import com.rufood.exception.SaldoInsuficienteException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Cliente;
import com.rufood.model.Pedido;
import com.rufood.model.ResumoPedido;
import com.rufood.model.Usuario;

// CLI-04: confirma o pedido montado na CLI-03, envia ao restaurante (AGUARDANDO_ACEITE) e debita o saldo.
public class ConfirmarPedidoService {

    private final Supplier<LocalDate> hoje;

    public ConfirmarPedidoService() {
        this(LocalDate::now);
    }

    // Permite fixar a data nos testes para verificar a validade do cupom na confirmação.
    public ConfirmarPedidoService(Supplier<LocalDate> hoje) {
        this.hoje = hoje;
    }

    // Devolve o resumo do que foi cobrado, para mostrar ao cliente.
    public ResumoPedido confirmar(Usuario usuario, Pedido pedido) throws ValidacaoException,
            SaldoInsuficienteException, RestauranteFechadoException, LimitePedidosException,
            CupomInvalidoException {
        if (!(usuario instanceof Cliente cliente)) {
            throw new ValidacaoException("Apenas usuários com perfil Cliente podem confirmar pedidos.");
        }
        if (pedido == null) {
            throw new ValidacaoException("Informe o pedido.");
        }
        if (!cliente.equals(pedido.getCliente())) {
            throw new ValidacaoException("Esse pedido pertence a outro cliente.");
        }
        pedido.confirmar(cliente, hoje.get());
        return ResumoPedido.de(pedido);
    }
}
