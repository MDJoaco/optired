package me.jdelg.generadorrutas.comandos;

import me.jdelg.generadorrutas.consola.Comando;
import me.jdelg.generadorrutas.consola.ContextoComando;

public class ComandoAyuda implements Comando {
    @Override
    public String nombre() {
        return "ayuda";
    }

    @Override
    public String descripcion() {
        return "Muestra una lista de comandos";
    }

    @Override
    public String ejemplo() {
        return "ayuda [comando]";
    }

    @Override
    public int ejecutar(ContextoComando contexto) {
        if (contexto.argumentos().existe(1)) {
            String nombre = contexto.argumentos().siguiente();
            Comando comando = contexto.consola().comando(nombre);

            if (comando == null) {
                contexto.logger().info("Ese comando no existe!");
                return 0;
            }

            contexto.logger().info("Comando %s\n%s\nEj: %s".formatted(comando.nombre(), comando.descripcion(), comando.ejemplo()));
            return 0;
        }

        contexto.logger().info("Listado de comandos:");

        for (Comando comando : contexto.consola().comandos())
            contexto.logger().info(" - %s: %s".formatted(comando.nombre(), comando.descripcion()));

        return 0;
    }
}
