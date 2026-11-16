package me.jdelg.generadorrutas.trazados;

import me.jdelg.generadorrutas.Punto;

import java.util.ArrayList;

public class Interseccion {
    private final Punto ubicacion;
    private final ArrayList<Segmento> segmentos;

    public Interseccion(Punto ubicacion) {
        this.ubicacion = ubicacion;
        this.segmentos = new ArrayList<>();
    }

    public Punto ubicacion() {
        return ubicacion;
    }

    public void registrarSegmento(Segmento segmento) {
        if (!segmentos.contains(segmento))
            segmentos.add(segmento);
    }

    // TODO: Métodos de edición de segmentos

    public ArrayList<Segmento> segmentos() {
        return new ArrayList<>(segmentos); // Retorna clon
    }
}
