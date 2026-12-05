package com.rufood.exception;

public class PersistenciaException extends RufoodException {
    // Mensagem padrão
    public PersistenciaException() {
        super("Não foi possível salvar ou carregar os dados. Verifique os arquivos do sistema e tente novamente.");
    }
    //construtor caso seja uma mensagem personalizada.
    public PersistenciaException(String mensagem) {
        super(mensagem);
    }

    // ESQUELETO: construtor com causa, usado pelo CardapioRepositorio.
    public PersistenciaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
