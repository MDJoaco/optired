package me.jdelg.generadorrutas.segmentos;

import me.jdelg.generadorrutas.trazados.Interseccion;
import me.jdelg.generadorrutas.trazados.Segmento;

public class Pasaje extends Segmento {
    private final boolean bidireccional;

    public Pasaje(int id, Interseccion inicio, Interseccion fin, double radio, boolean mayor, boolean abierto, boolean bidireccional) {
        super(id, inicio, fin, radio, mayor, abierto);

        this.bidireccional = bidireccional;
    }
}
