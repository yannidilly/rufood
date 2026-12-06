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

import java.util.Objects;

public class Endereco {
    private int x;
    private int y;

    public Endereco(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public static double calculaDistanciaEmKm(Endereco endereco1, Endereco endereco2) {
        double distanciaEmX = Math.abs(endereco1.x - endereco2.x);
        double distanciaEmY = Math.abs(endereco1.y - endereco2.y);

        return distanciaEmX + distanciaEmY;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Endereco)) {
            return false;
        }
        Endereco outro = (Endereco) o;
        return x == outro.x && y == outro.y;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ")";
    }
}
