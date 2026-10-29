package me.jdelg.generadorrutas.comandos;

import me.jdelg.generadorrutas.Ciudad;
import me.jdelg.generadorrutas.consola.Comando;
import me.jdelg.generadorrutas.consola.ContextoComando;
import me.jdelg.generadorrutas.rutas.Calle;
import me.jdelg.generadorrutas.rutas.Recorrido;
import me.jdelg.generadorrutas.transporte.Pasajero;
import me.jdelg.generadorrutas.transporte.Viaje;

import java.nio.file.Path;

public class ComandoListar implements Comando {
    @Override
    public String nombre() {
        return "listar";
    }

    @Override
    public String descripcion() {
        return "Lista los datos cargados en el programa";
    }

    @Override
    public String ejemplo() {
        return "listar <calles/pasajeros/viajes> [identificador]";
    }

    private String formatoCalle(Calle calle) {
        return "Calle %s (%d): (%d, %d) -> (%d, %d)".formatted(
                calle.nombre(),
                calle.distanciaTotal()
        );
    }

    private String formatoPasajero(Pasajero pasajero) {
    }

    private String formatoViajes(Viaje viaje) {
    }

    private String formatoRecorridos(Recorrido recorrido) {
        throw new RuntimeException("Not implemented");
    }

    @Override
    public int ejecutar(ContextoComando contexto) {
        if (!contexto.argumentos().existe(1))
            return -1;

        Ciudad ciudad = contexto.valor("ciudad", Ciudad.class);
        String tipo = contexto.argumentos().siguiente();

        if (contexto.argumentos().existe(1)) {
            // TODO: Búsqueda por identificador
            return 0;
        }

        switch (tipo.toLowerCase()) {
            case "calles":
                for (Calle calle : ciudad.calles()) {
                    contexto.logger().info(
                    );
                }
            case "pasajeros":
                break;
            case "viajes":
                break;
            case "recorridos":
                throw new RuntimeException("Not implemented");
            default:
                return -1;
        }

        return 0;
    }
}
