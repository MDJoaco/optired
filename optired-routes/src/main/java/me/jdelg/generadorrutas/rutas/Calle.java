package me.jdelg.generadorrutas.rutas;

import me.jdelg.generadorrutas.trazados.Interseccion;
import me.jdelg.generadorrutas.trazados.Ruta;

public class Calle extends Ruta {
    private final Interseccion inicio;
    private final Interseccion fin;

    public Calle(String nombre/*, String operador*/, Interseccion inicio, Interseccion fin) {
        super(nombre/*, operador*/);

        this.inicio = inicio;
        this.fin = fin;
    }

    public Interseccion inicio() {
        return inicio;
    }

    public Interseccion fin() {
        return fin;
    }
}
