package me.jdelg.generadorrutas.trazados;

import java.util.ArrayList;

public abstract class Ruta {
    private final ArrayList<Interseccion> intersecciones;
    private final String nombre;
    //private final String operador;

    public Ruta(String nombre/*, String operador*/) {
        this.intersecciones = new ArrayList<>();
        this.nombre = nombre;
        //this.operador = operador;
    }

    public ArrayList<Interseccion> intersecciones() {
        return new ArrayList<>(intersecciones); // Retorna clon
    }

    public void registrarIntersecciones(ArrayList<Interseccion> intersecciones) {
        this.intersecciones.addAll(intersecciones);
    }

    // TODO: Métodos de edición de intersecciones

    public String nombre() {
        return nombre;
    }

    //public String operador() {
    //    return operador;
    //}

    public ArrayList<Segmento> segmentos() {
        ArrayList<Segmento> segmentos = new ArrayList<>();

        for (Interseccion interseccion : intersecciones) {
            segmentos.addAll(interseccion.segmentos());
        }

        return segmentos;
    }

    public void registrarSegmento(Segmento segmento) {
        if (!intersecciones.contains(segmento.inicio()))
            intersecciones.add(segmento.inicio());

        if (!intersecciones.contains(segmento.fin()))
            intersecciones.add(segmento.fin());

        segmento.inicio().registrarSegmento(segmento);
        segmento.fin().registrarSegmento(segmento);
    }

    public void registrarSegmentos(ArrayList<Segmento> segmentos) {
        for (Segmento segmento : segmentos)
            registrarSegmento(segmento);
    }

    public double distanciaTotal(int accuracy) {
        double distancia = 0;

        for (Segmento segmento : segmentos())
            distancia += segmento.longitud(accuracy);

        return distancia;
    }
}
