package me.jdelg.generadorrutas.segmentos;

import me.jdelg.generadorrutas.Punto;
import me.jdelg.generadorrutas.trazados.Interseccion;
import me.jdelg.generadorrutas.trazados.Segmento;

public class Avenida extends Segmento {
    private final boolean soloBuses;
    private final int carrilesInicio;
    private final int carrilesFin;

    public Avenida(int id, Interseccion inicio, Interseccion fin, Punto bezier, boolean abierto, boolean soloBuses, int carrilesInicio, int carrilesFin) {
        super(id, inicio, fin, bezier, abierto);

        this.soloBuses = soloBuses;
        this.carrilesInicio = carrilesInicio;
        this.carrilesFin = carrilesFin;
    }
}
