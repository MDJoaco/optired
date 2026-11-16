package me.jdelg.generadorrutas.comandos;

import me.jdelg.generadorrutas.Ciudad;
import me.jdelg.generadorrutas.consola.Comando;
import me.jdelg.generadorrutas.consola.ContextoComando;

import java.nio.file.Path;
import java.util.logging.Level;

public class ComandoCargar implements Comando {
    @Override
    public String nombre() {
        return "cargar";
    }

    @Override
    public String descripcion() {
        return "Carga los archivos generados";
    }

    @Override
    public String ejemplo() {
        return "cargar <mapa/viajes> <archivo>";
    }

    @Override
    public int ejecutar(ContextoComando contexto) {
        if (!contexto.argumentos().existe(2))
            return -1;

        Ciudad ciudad = contexto.valor("ciudad", Ciudad.class);

        String tipo = contexto.argumentos().siguiente();
        Path camino = contexto.argumentos().camino();

        if (camino == null)
            return -1;

        try {
            switch (tipo.toLowerCase()) {
                case "mapa":
                    ciudad.cargarMapa(camino);
                    break;
                case "viajes":
                    ciudad.cargarViajes(camino);
                    break;
                default:
                    return -1;
            }

            contexto.logger().info("Datos cargados correctamente!");
        } catch (Exception e) {
            contexto.logger().log(Level.SEVERE, "Error producido cargando datos.", e);
            return 1;
        }

        return 0;
    }
}
