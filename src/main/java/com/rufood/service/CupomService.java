package com.rufood.service;

import java.util.Collection;

import com.rufood.exception.PersistenciaException;
import com.rufood.model.Cupom;

@FunctionalInterface
public interface CupomService {
    Collection<? extends Cupom> listarPorRestaurante(String restauranteId) throws PersistenciaException;
}
