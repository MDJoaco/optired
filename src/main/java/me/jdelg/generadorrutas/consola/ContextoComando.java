package me.jdelg.generadorrutas.consola;

import me.jdelg.generadorrutas.Argumentos;

import java.util.HashMap;
import java.util.logging.Logger;

public class ContextoComando {
    private final Argumentos argumentos;
    private final Logger logger;
    private final Consola consola;
    private final HashMap<String, Object> valores;

    public ContextoComando(Argumentos argumentos, Logger logger, Consola consola, HashMap<String, Object> valores) {
        this.argumentos = argumentos;
        this.logger = logger;
        this.consola = consola;
        this.valores = valores;
    }

    public Argumentos argumentos() {
        return argumentos;
    }

    public Logger logger() {
        return logger;
    }

    public Consola consola() {
        return consola;
    }

    // Discúlpeme profe, pero no quiero hacer casts siempre
    public <T> T valor(String llave, Class<T> clazz) {
        return clazz.cast(valores.get(llave));
    }
}
