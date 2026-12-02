package me.jdelg.generadorrutas;

import java.nio.file.Path;
import java.util.List;

public class Argumentos {
    private static final List<Character> COMILLAS = List.of('"', '\'');
    private String[] argumentos;
    private int posicion = 0;

    public Argumentos(String[] argumentos) {
        this.argumentos = argumentos;
    }

    public boolean existe() {
        return posicion < argumentos.length;
    }

    public boolean existe(int cantidad) {
        return posicion + cantidad <= argumentos.length;
    }

    public String siguiente() {
        if (!existe())
            return null;

        return argumentos[posicion++];
    }

    public String string() {
        String actual = siguiente();

        if (actual == null || actual.isEmpty())
            return "";

        char comilla = actual.charAt(0);
        if (!COMILLAS.contains(comilla))
            return actual;

        int ultimoIndice = actual.length() - 1;
        if (ultimoIndice > 0 && actual.charAt(ultimoIndice) == comilla)
            return actual.substring(1, ultimoIndice);

        StringBuilder builder = new StringBuilder(actual.substring(1));
        while (existe()) {
            actual = siguiente();
            if (actual.isEmpty())
                continue;

            ultimoIndice = actual.length() - 1;
            builder.append(" ");

            if (actual.charAt(ultimoIndice) == comilla)
                return builder.append(actual, 0, ultimoIndice).toString();

            builder.append(actual);
        }

        return builder.toString();
    }

    public Path camino() {
        String str = string();

        if (str == null || str.isEmpty())
            return null;

        return Path.of(str);
    }
}
