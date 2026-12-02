package me.jdelg.generadorrutas.rutas;

import me.jdelg.generadorrutas.Printable;
import me.jdelg.generadorrutas.Punto;
import me.jdelg.generadorrutas.trazados.Ruta;
import me.jdelg.generadorrutas.trazados.Segmento;

import java.util.ArrayList;

public class Recorrido extends Ruta implements Printable {
    private final ArrayList<Punto> paraderos = new ArrayList<>();
    private final ArrayList<Segmento> segmentos = new ArrayList<>();
    private final String destino;

    public Recorrido(String nombre/*, String operador*/, String destino) {
        super(nombre/*, operador*/);

        this.destino = destino;
    }

    public String destino() {
        return destino;
    }

    public ArrayList<Punto> paraderos() {
        return new ArrayList<>(paraderos);
    }

    @Override
    public ArrayList<Segmento> segmentos() {
        return new ArrayList<>(segmentos);
    }

    @Override
    public void registrarSegmento(Segmento segmento) {
        if (segmentos.contains(segmento))
            return;

        super.registrarSegmento(segmento);
        segmentos.add(segmento);
    }

    public void registrarParadero(Punto paradero) {
        if (!paraderos.contains(paradero))
            paraderos.add(paradero);
    }

    // TODO: Implement
    public int costoOperacional() {
        return 0;
    }

    public String toPrintableString(Printable.Format format) {
        switch (format) {
            case HUMAN_READABLE:
                return "Recorrido %s a %s (%f): %d intersecciones, %d segmentos, %d paraderos".formatted(
                    nombre(),
                    this.destino,
                    distanciaTotal(10),
                    intersecciones().size(),
                    segmentos().size(),
                    paraderos().size()
                );
            case MACHINE_READABLE:
                return "%s;%s;[%s];[%s]".formatted(
                    nombre(),
                    this.destino,
                    segmentos().stream()
                        .map(segmento -> segmento.toPrintableString(format))
                        .reduce((a, b) -> a + "," + b)
                        .orElse(""),
                    paraderos().stream()
                        .map(paradero -> paradero.toPrintableString(format))
                        .reduce((a, b) -> a + "," + b)
                        .orElse("")
                );
            default:
                throw new RuntimeException("Formato no soportado: " + format);
        }
    }
}
