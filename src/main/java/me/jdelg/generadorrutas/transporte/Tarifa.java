package me.jdelg.generadorrutas.transporte;

public enum Tarifa {
    REGULAR(900),
    ESTUDIANTE(260),
    TAM(390);

    private final int costo;

    Tarifa(int costo) {
        this.costo = costo;
    }

    public int costo() {
        return costo;
    }
}
