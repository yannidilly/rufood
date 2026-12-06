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
package com.rufood.exception;

public final class PersistenciaException extends RufoodException {
    private static final long serialVersionUID = 1L;

    // Mensagem padrão
    public PersistenciaException() {
        super("Não foi possível salvar ou carregar os dados. Verifique os arquivos do sistema e tente novamente.");
    }

    // Construtor caso seja uma mensagem personalizada.
    public PersistenciaException(String mensagem) {
        super(mensagem);
    }

    public PersistenciaException(String mensagem, Throwable causa) {
        super(mensagem);
        initCause(causa); // RufoodException só aceita a mensagem no construtor
    }
}
