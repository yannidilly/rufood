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
package com.rufood.model;

public interface ItemConsultavel {

    String getNome();

    String getDescricao();

    double getPreco();

    boolean isDisponivel();

    boolean isPratoDoDia();

    Secao getSecao();

    default String getNomeSecao() {
        Secao secao = getSecao();
        return secao == null ? "" : secao.getNome();
    }
}
