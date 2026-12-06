package com.rufood.repository;

import com.rufood.exception.CupomInvalidoException;
import com.rufood.exception.PersistenciaException;
import com.rufood.model.Cupom;
import com.rufood.model.CupomFixo;
import com.rufood.model.CupomPercentual;
import com.rufood.util.LinhaArquivo;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;

public class CupomRepositorio extends RepositorioArquivo<Cupom> {

    private static final int CAMPOS = 5;

    public CupomRepositorio() {
        this(Path.of("data", "cupons.csv"));
    }

    public CupomRepositorio(Path arquivo) {
        super(arquivo);
    }

    @Override
    protected String serializar(Cupom cupom) {
        return LinhaArquivo.montar(cupom.getTipo(), cupom.getRestauranteId(), cupom.getCodigo(),
                cupom.getValidade(), cupom.getValor().toPlainString());
    }

    @Override
    protected Cupom desserializar(String[] campos) throws PersistenciaException {
        if (campos.length != CAMPOS) {
            throw new PersistenciaException(
                    "esperados " + CAMPOS + " campos, encontrados " + campos.length);
        }
        String tipo = campos[0];
        String restauranteId = campos[1];
        String codigo = campos[2];
        LocalDate validade = LocalDate.parse(campos[3]);
        BigDecimal valor = new BigDecimal(campos[4]);

        try {
            switch (tipo) {
                case "FIXO":
                    return new CupomFixo(codigo, restauranteId, validade, valor);
                case "PERCENTUAL":
                    return new CupomPercentual(codigo, restauranteId, validade, valor);
                default:
                    throw new PersistenciaException("tipo de cupom desconhecido: " + tipo);
            }
        } catch (CupomInvalidoException e) {
            throw new PersistenciaException("cupom inválido: " + e.getMessage(), e);
        }
    }
}