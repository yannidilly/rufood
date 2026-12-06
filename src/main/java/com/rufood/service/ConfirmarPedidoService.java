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

import java.time.Clock;
import java.time.LocalDate;

import com.rufood.exception.CupomInvalidoException;
import com.rufood.exception.LimitePedidosException;
import com.rufood.exception.PersistenciaException;
import com.rufood.exception.RestauranteFechadoException;
import com.rufood.exception.SaldoInsuficienteException;
import com.rufood.exception.ValidacaoException;
import com.rufood.model.Cliente;
import com.rufood.model.Pedido;
import com.rufood.model.ResumoPedido;
import com.rufood.model.Usuario;
import com.rufood.repository.Repositorio;

// CLI-04: confirma o pedido montado na CLI-03, envia ao restaurante (AGUARDANDO_ACEITE) e debita o saldo.
public class ConfirmarPedidoService {

    private final Clock clock;
    // Quando informados, o pedido confirmado e o saldo debitado do cliente são gravados (PER-03);
    // sem eles o serviço só altera o modelo em memória
    private final Repositorio<Pedido> pedidos;
    private final Repositorio<Usuario> usuarios;

    public ConfirmarPedidoService() {
        this(Clock.systemDefaultZone());
    }

    // Permite fixar o relógio nos testes para verificar a validade do cupom na confirmação.
    public ConfirmarPedidoService(Clock clock) {
        this(clock, null);
    }

    public ConfirmarPedidoService(Repositorio<Pedido> pedidos) {
        this(Clock.systemDefaultZone(), pedidos);
    }

    public ConfirmarPedidoService(Clock clock, Repositorio<Pedido> pedidos) {
        this(clock, pedidos, null);
    }

    public ConfirmarPedidoService(Clock clock, Repositorio<Pedido> pedidos, Repositorio<Usuario> usuarios) {
        this.clock = clock;
        this.pedidos = pedidos;
        this.usuarios = usuarios;
    }

    // Devolve o resumo do que foi cobrado, para mostrar ao cliente.
    public ResumoPedido confirmar(Usuario usuario, Pedido pedido) throws ValidacaoException,
            SaldoInsuficienteException, RestauranteFechadoException, LimitePedidosException,
            CupomInvalidoException, PersistenciaException {
        if (!(usuario instanceof Cliente cliente)) {
            throw new ValidacaoException("Apenas usuários com perfil Cliente podem confirmar pedidos.");
        }
        if (pedido == null) {
            throw new ValidacaoException("Informe o pedido.");
        }
        if (!cliente.equals(pedido.getCliente())) {
            throw new ValidacaoException("Esse pedido pertence a outro cliente.");
        }
        pedido.confirmar(cliente, LocalDate.now(clock));
        if (pedidos != null) {
            pedidos.salvar(pedido);
        }
        if (usuarios != null) {
            usuarios.salvar(cliente);
        }
        return ResumoPedido.de(pedido);
    }
}
