package com.rufood.repository;

import java.nio.file.Path;

import com.rufood.exception.PersistenciaException;
import com.rufood.model.Pedido;

public class PedidoRepositorio extends RepositorioArquivoPorId<Pedido> {

    public PedidoRepositorio(){
        super(Path.of("data", "pedidos.csv"));
    }

    @Override
    protected int idDe(Pedido pedido) {
        return pedido.getId();
    }

    @Override
    protected String serializar(Pedido item) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'serializar'");
    }

    @Override
    protected Pedido desserializar(String[] campos) throws PersistenciaException {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'desserializar'");
    }
    
}
