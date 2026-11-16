package me.jdelg.generadorrutas;

public class Punto {
    private double x;
    private double y;

    public Punto(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public Punto(String a, String b) {
        this(Double.parseDouble(a), Double.parseDouble(b));
    }

    public double x() {
        return x;
    }

    public double y() {
        return y;
    }

    public double distancia(Punto punto) {
        double a = Math.pow(punto.x - x, 2);
        double b = Math.pow(punto.y - y, 2);

        return Math.sqrt(a + b);
    }

    @Override
    public boolean equals(Object o) {
        if (o instanceof Punto punto) {
            return punto.x == this.x && punto.y == this.y;
        }

        return false;
    }
}
