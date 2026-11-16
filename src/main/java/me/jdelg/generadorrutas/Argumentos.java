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
        StringBuilder builder = new StringBuilder();
        int i = 0;

        String actual = siguiente();

        if (actual == null || actual.isEmpty())
            return "";

        if (COMILLAS.contains(actual.charAt(0)))
            builder.append(actual.substring(1));
        else
            return actual;

        while (i < 1000) { // Máximo en caso de loop infinito
            actual = siguiente();

            if (actual.isEmpty()) {
                i++;
                continue;
            }

            int ultimoIndice = actual.length() - 1;
            char ultimo = actual.charAt(ultimoIndice);

            builder.append(" ");

            if (COMILLAS.contains(ultimo))
                return builder
                        .append(actual, 0, ultimoIndice - 1)
                        .toString();
            else
                builder.append(actual);

            i++;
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
