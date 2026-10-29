package me.jdelg.generadorrutas.trazados;

import me.jdelg.generadorrutas.Punto;

import java.util.ArrayList;

public abstract class Segmento {
    private final int id;
    private final Interseccion inicio;
    private final Interseccion fin;
    private final double radio;
    private final boolean mayor;
    private final boolean abierto;
    private final ArrayList<Punto> paradas;

    public Segmento(int id, Interseccion inicio, Interseccion fin, double radio, boolean mayor, boolean abierto) {
        this.id = id;
        this.inicio = inicio;
        this.fin = fin;
        this.radio = radio;
        this.mayor = mayor;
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

    public double radio() {
        return radio;
    }

    public boolean mayor() {
        return mayor;
    }

    public boolean abierto() {
        return abierto;
    }

    public ArrayList<Punto> paradas() {
        return new ArrayList<>(paradas); // Retorna clon
    }

    // TODO: Crear métodos de edición de paradas.

    public double longitud() {
        double distancia = inicio.ubicacion().distancia(fin.ubicacion());
        double absradio = Math.abs(radio);

        if (absradio == 0)
            return distancia;

        if (distancia > 2 * absradio)
            throw new ArithmeticException("Radio muy pequeño");

        double theta = 2 * Math.asin(distancia / (2 * absradio));

        if (mayor)
            theta = 2 * Math.PI - theta;

        return absradio * theta;
    }
}
