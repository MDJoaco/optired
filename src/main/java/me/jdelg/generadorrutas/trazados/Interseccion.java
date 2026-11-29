package me.jdelg.generadorrutas.trazados;

import me.jdelg.generadorrutas.Printable;
import me.jdelg.generadorrutas.Punto;

import java.util.ArrayList;

public class Interseccion implements Printable {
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

    @Override
    public String toPrintableString(Printable.Format format) {
        switch (format) {
            case HUMAN_READABLE:
                return "Intersección: (%f, %f)".formatted(
                    ubicacion.x(),
                    ubicacion.y()
                );
            case MACHINE_READABLE:
                return "%f;%f".formatted(
                    ubicacion.x(),
                    ubicacion.y()
                );
            default:
                throw new RuntimeException("Formato no soportado: " + format);
        }
    }
}
