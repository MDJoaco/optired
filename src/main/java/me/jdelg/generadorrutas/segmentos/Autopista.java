package me.jdelg.generadorrutas.segmentos;

import me.jdelg.generadorrutas.trazados.Interseccion;
import me.jdelg.generadorrutas.trazados.Segmento;

public class Autopista extends Segmento {
    private final int costo;
    private final int carrilesInicio;
    private final int carrilesFin;

    public Autopista(int id, Interseccion inicio, Interseccion fin, double radio, boolean mayor, boolean abierto, int costo, int carrilesInicio, int carrilesFin) {
        super(id, inicio, fin, radio, mayor, abierto);

        this.costo = costo;
        this.carrilesInicio = carrilesInicio;
        this.carrilesFin = carrilesFin;
    }
}
