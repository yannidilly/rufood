package com.rufood.model;

public class Endereco {
    private double x;
    private double y;

    public Endereco(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public static double calculaDistanciaEmKm(Endereco endereco1, Endereco endereco2) {
        double distanciaEmX = Math.abs(endereco1.x - endereco2.x);
        double distanciaEmY = Math.abs(endereco1.y - endereco2.y);

        return distanciaEmX + distanciaEmY;
    }
}
