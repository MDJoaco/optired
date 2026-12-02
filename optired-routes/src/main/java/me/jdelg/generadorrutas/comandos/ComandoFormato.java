package me.jdelg.generadorrutas.comandos;

import me.jdelg.generadorrutas.Printable;
import me.jdelg.generadorrutas.consola.Comando;
import me.jdelg.generadorrutas.consola.ContextoComando;

public class ComandoFormato implements Comando {
    @Override
    public String nombre() {
        return "formato";
    }

    @Override
    public String descripcion() {
        return "Establece el formato de salida de los comandos.";
    }

    @Override
    public String ejemplo() {
        return "formato <humano/maquina>";
    }

    @Override
    public int ejecutar(ContextoComando contexto) {
        if (!contexto.argumentos().existe(1))
            return -1;

        String formato = contexto.argumentos().siguiente();

        switch (formato.toLowerCase()) {
            case "humano":
                contexto.consola().valor("output", Printable.Format.HUMAN_READABLE);
                break;
            case "maquina":
                contexto.consola().valor("output", Printable.Format.MACHINE_READABLE);
                break;
            default:
                contexto.logger().warning("Formato desconocido: %s".formatted(formato));
                return 1;
        }

        contexto.logger().info("Formato de salida establecido a: %s".formatted(formato));
        return 0;
    }
}
