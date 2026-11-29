package me.jdelg.generadorrutas.trazados;

import me.jdelg.generadorrutas.Printable;
import me.jdelg.generadorrutas.Punto;

import java.util.ArrayList;

public abstract class Segmento implements Printable {
    private final int id;
    private final Interseccion inicio;
    private final Interseccion fin;
    private final Punto bezier;
    private final boolean abierto;
    private final ArrayList<Punto> paradas;

    public Segmento(int id, Interseccion inicio, Interseccion fin, Punto bezier, boolean abierto) {
        this.id = id;
        this.inicio = inicio;
        this.fin = fin;
        this.bezier = bezier;
        this.abierto = abierto;
        this.paradas = new ArrayList<>();
    }

    public int id() {
        return id;
    }

    public Interseccion inicio() {
        return inicio;
    }

    public Interseccion fin() {
        return fin;
    }

    public Punto bezier() {
        return bezier;
    }

    public boolean abierto() {
        return abierto;
    }

    public ArrayList<Punto> paradas() {
        return new ArrayList<>(paradas); // Retorna clon
    }

    // TODO: Crear métodos de edición de paradas.

    public double longitud(int accuracy) {
        double longitud = 0;
        Punto previo = inicio.ubicacion();

        for (int i = 1; i <= accuracy; i++) {
            double t = i / accuracy;
            double u = 1 - t;
            double x = u * u * inicio.ubicacion().x() + 2 * u * t * bezier.x() + t * t * fin.ubicacion().x();
            double y = u * u * inicio.ubicacion().y() + 2 * u * t * bezier.y() + t * t * fin.ubicacion().y();

            longitud += Math.hypot(x - previo.x(), y - previo.y());
            previo = new Punto(x, y);
        }

        return longitud;
    }

    public String toPrintableString(Printable.Format format) {
        switch (format) {
            case HUMAN_READABLE:
                return "Segmento #%d: (%f, %f) -> (%f, %f) [Bezier: (%f, %f)]".formatted(
                    id,
                    inicio.ubicacion().x(),
                    inicio.ubicacion().y(),
                    fin.ubicacion().x(),
                    fin.ubicacion().y(),
                    bezier.x(),
                    bezier.y()
                );
            case MACHINE_READABLE:
                return "%d;%s;%s;%s".formatted(
                    id,
                    inicio.toPrintableString(format),
                    fin.toPrintableString(format),
                    bezier.toPrintableString(format)
                );
            default:
                throw new RuntimeException("Formato no soportado: " + format);
        }
    }
}
