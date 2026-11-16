package me.jdelg.generadorrutas.comandos;

import me.jdelg.generadorrutas.consola.Comando;
import me.jdelg.generadorrutas.consola.ContextoComando;

public class ComandoSalir implements Comando {
    @Override
    public String nombre() {
        return "salir";
    }

    @Override
    public String descripcion() {
        return "Termina la ejecución del programa";
    }

    @Override
    public String ejemplo() {
        return "salir";
    }

    @Override
    public int ejecutar(ContextoComando contexto) {
        contexto.consola().corriendo(false);

        contexto.logger().info("Adios!");

        return 0;
    }
}
