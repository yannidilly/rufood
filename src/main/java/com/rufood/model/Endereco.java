package com.rufood.model;

public class Endereco {
    private int x;
    private int y;

    public Endereco(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public Endereco(double x, double y) {
        this((int) Math.round(x), (int) Math.round(y));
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
}
