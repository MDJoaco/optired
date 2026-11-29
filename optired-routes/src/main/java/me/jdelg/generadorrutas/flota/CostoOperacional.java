package me.jdelg.generadorrutas.flota;

public interface CostoOperacional {
    int costoCombustible = 1;
    int costoElectrico = 1;

    int costoRecorrido();
}
