package me.jdelg.generadorrutas.segmentos;

import me.jdelg.generadorrutas.Punto;
import me.jdelg.generadorrutas.trazados.Interseccion;
import me.jdelg.generadorrutas.trazados.Segmento;

public class Pasaje extends Segmento {
    private final boolean bidireccional;

    public Pasaje(int id, Interseccion inicio, Interseccion fin, Punto bezier, boolean abierto, boolean bidireccional) {
        super(id, inicio, fin, bezier, abierto);

        this.bidireccional = bidireccional;
    }

    public boolean bidireccional() {
        return bidireccional;
    }
}
