package me.jdelg.generadorrutas.comandos;

import java.nio.file.Path;
import java.util.logging.Level;

import me.jdelg.generadorrutas.Ciudad;
import me.jdelg.generadorrutas.consola.Comando;
import me.jdelg.generadorrutas.consola.ContextoComando;

public class ComandoGenerar implements Comando {
    @Override
    public String nombre() {
        return "generar";
    }

    @Override
    public String descripcion() {
        return "Genera rutas a partir de un archivo de entrada.";
    }

    @Override
    public String ejemplo() {
        return "generar <prioridad>";
    }

    @Override
    public int ejecutar(ContextoComando contexto) {
        if (!contexto.argumentos().existe(1))
            return -1;

        Ciudad ciudad = contexto.valor("ciudad", Ciudad.class);

        //String prioridad = contexto.argumentos().siguiente();

        //if (camino == null)
        //    return -1;

        try {
            ciudad.generarRecorridos();

            contexto.logger().info("Rutas generadas correctamente!");
        } catch (Exception e) {
            contexto.logger().log(Level.SEVERE, "Error producido generando rutas.", e);
            return 1;
        }

        return 0;
    }
    
}
