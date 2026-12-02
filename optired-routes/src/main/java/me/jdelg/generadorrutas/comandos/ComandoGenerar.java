package me.jdelg.generadorrutas.comandos;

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
        return "Genera rutas según la prioridad elegida.";
    }

    @Override
    public String ejemplo() {
        return "generar <normal/menos-rutas/comodidad>";
    }

    @Override
    public int ejecutar(ContextoComando contexto) {
        if (!contexto.argumentos().existe(1))
            return -1;

        Ciudad ciudad = contexto.valor("ciudad", Ciudad.class);

        String prioridad = contexto.argumentos().siguiente().toLowerCase();

        try {
            switch (prioridad) {
                case "normal" -> ciudad.generarRecorridos();
                case "menos-rutas" -> ciudad.generarRecorridos(true);
                case "comodidad" -> ciudad.generarRecorridos(false);
                default -> {
                    contexto.logger().warning("Prioridad desconocida: %s".formatted(prioridad));
                    return -1;
                }
            }

            contexto.logger().info("Rutas generadas correctamente!");
        } catch (Exception e) {
            contexto.logger().log(Level.SEVERE, "Error producido generando rutas.", e);
            return 1;
        }

        return 0;
    }
    
}
