package me.jdelg.generadorrutas.comandos;

import me.jdelg.generadorrutas.Ciudad;
import me.jdelg.generadorrutas.Printable;
import me.jdelg.generadorrutas.consola.Comando;
import me.jdelg.generadorrutas.consola.ContextoComando;
import me.jdelg.generadorrutas.rutas.Calle;
import me.jdelg.generadorrutas.rutas.Recorrido;
import me.jdelg.generadorrutas.transporte.Pasajero;
import me.jdelg.generadorrutas.transporte.Viaje;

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
        return "listar <calles/pasajeros/viajes/recorridos> [identificador]";
    }

    @Override
    public int ejecutar(ContextoComando contexto) {
        if (!contexto.argumentos().existe(1))
            return -1;

        Ciudad ciudad = contexto.valor("ciudad", Ciudad.class);
        Printable.Format formato = contexto.valor("output", Printable.Format.class);
        String tipo = contexto.argumentos().siguiente();

        if (contexto.argumentos().existe(1)) {
            // TODO: Búsqueda por identificador
            return 0;
        }

        switch (tipo.toLowerCase()) {
            case "calles":
                for (Calle calle : ciudad.calles())
                    contexto.logger().info(calle.toPrintableString(formato));

                break;
            case "pasajeros":
                for (Pasajero pasajero : ciudad.pasajeros())
                    contexto.logger().info(pasajero.toPrintableString(formato));

                break;
            case "viajes":
                for (Viaje viaje : ciudad.viajes())
                    contexto.logger().info(viaje.toPrintableString(formato));

                break;
            case "recorridos":
                for (Recorrido recorrido : ciudad.recorridos())
                    contexto.logger().info(recorrido.toPrintableString(formato));
                break;
            default:
                return -1;
        }

        return 0;
    }
}
