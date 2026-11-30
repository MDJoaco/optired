package me.jdelg.generadorrutas.trazados;

import java.util.ArrayList;

import me.jdelg.generadorrutas.Printable;

public abstract class Ruta implements Printable {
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
            for (Segmento segmento : interseccion.segmentos()) {
                if (intersecciones.contains(segmento.inicio())
                        && intersecciones.contains(segmento.fin())
                        && !segmentos.contains(segmento)) {
                    segmentos.add(segmento);
                }
            }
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

    public String toPrintableString(Printable.Format format) {
        switch (format) {
            case HUMAN_READABLE:
                return "Ruta %s (%f): %d intersecciones, %d segmentos".formatted(
                    nombre,
                    distanciaTotal(10),
                    intersecciones().size(),
                    segmentos().size()
                );
            case MACHINE_READABLE:
                return "%s;[%s]".formatted(
                    nombre,
                    segmentos().stream()
                        .map(segmento -> segmento.toPrintableString(format))
                        .reduce((a, b) -> a + "," + b)
                        .orElse("")
                );
            default:
                throw new RuntimeException("Formato no soportado: " + format);
        }
    }
}
