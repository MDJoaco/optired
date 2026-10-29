package me.jdelg.generadorrutas.rutas;

import me.jdelg.generadorrutas.Punto;
import me.jdelg.generadorrutas.trazados.Ruta;

import java.util.ArrayList;

public class Recorrido extends Ruta {
    private final ArrayList<Punto> paraderos = new ArrayList<>();
    private final String destino;

    public Recorrido(String nombre/*, String operador*/, String destino) {
        super(nombre/*, operador*/);

        this.destino = destino;
    }

    // TODO: Implement
    public int costoOperacional() {
        return 0;
    }
}
