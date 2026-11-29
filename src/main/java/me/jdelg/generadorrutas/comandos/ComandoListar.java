package me.jdelg.generadorrutas.comandos;

import me.jdelg.generadorrutas.Ciudad;
import me.jdelg.generadorrutas.consola.Comando;
import me.jdelg.generadorrutas.consola.ContextoComando;
import me.jdelg.generadorrutas.rutas.Calle;
import me.jdelg.generadorrutas.rutas.Recorrido;
import me.jdelg.generadorrutas.transporte.Pasajero;
import me.jdelg.generadorrutas.transporte.Viaje;
import me.jdelg.generadorrutas.trazados.Interseccion;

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

    private String formatoInterseccion(Interseccion interseccion) {
        return "Intersección: (%f, %f)".formatted(
                interseccion.ubicacion().x(),
                interseccion.ubicacion().y()
        );
    }

    private String formatoCalle(Calle calle, int accuracy) {
        StringBuilder builder = new StringBuilder();

        for (Interseccion interseccion : calle.intersecciones())
            builder.append("\n - ").append(formatoInterseccion(interseccion));

        return "Calle %s (%f): (%f, %f) -> (%f, %f):%s".formatted(
                calle.nombre(),
                calle.distanciaTotal(accuracy),
                calle.inicio().ubicacion().x(),
                calle.inicio().ubicacion().y(),
                calle.fin().ubicacion().x(),
                calle.fin().ubicacion().y(),
                builder.toString()
        );
    }

    private String formatoPasajero(Pasajero pasajero) {
        return "Pasajero %s: %d viajes".formatted(
                pasajero.nombre(),
                pasajero.viajes().size()
        );
    }

    private String formatoViajes(Viaje viaje) {
        return "Viaje #%d (Tarifa %s) (Motivo %s) (%f, %f) -> (%f, %f) [%s]".formatted(
                viaje.id(),
                viaje.tarifa().name(),
                viaje.motivo().name(),
                viaje.inicio().x(),
                viaje.inicio().y(),
                viaje.fin().x(),
                viaje.fin().y(),
                viaje.timestamp().toString()
        );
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
                for (Calle calle : ciudad.calles())
                    contexto.logger().info(formatoCalle(calle, 100));

                break;
            case "pasajeros":
                for (Pasajero pasajero : ciudad.pasajeros())
                    contexto.logger().info(formatoPasajero(pasajero));

                break;
            case "viajes":
                for (Viaje viaje : ciudad.viajes())
                    contexto.logger().info(formatoViajes(viaje));

                break;
            case "recorridos":
                throw new RuntimeException("Not implemented");
            default:
                return -1;
        }

        return 0;
    }
}
