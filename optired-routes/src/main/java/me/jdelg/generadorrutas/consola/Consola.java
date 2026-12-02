package me.jdelg.generadorrutas.consola;

import me.jdelg.generadorrutas.Argumentos;
import me.jdelg.generadorrutas.Printable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;
import java.util.logging.Logger;

public class Consola {
    private static final String MARCADOR_FIN_COMANDO = "__OPTIRED_COMANDO_FIN_";
    private final ArrayList<Comando> comandos = new ArrayList<>();
    private final HashMap<String, Object> valores = new HashMap<>();
    private final Logger logger;
    private boolean corriendo = false;

    public Consola(Logger logger) {
        this.logger = logger;
    }

    public void corriendo(boolean corriendo) {
        this.corriendo = corriendo;
    }

    public void registrar(Comando comando) {
        comandos.add(comando);
    }

    public void valor(String llave, Object valor) {
        valores.put(llave, valor);
    }

    public Comando comando(String nombre) {
        for (Comando busqueda : comandos) {
            if (!busqueda.nombre().equalsIgnoreCase(nombre))
                continue;

            return busqueda;
        }

        return null;
    }

    public ArrayList<Comando> comandos() {
        return new ArrayList<>(comandos);
    }

    public void loop() {
        Scanner scanner = new Scanner(System.in);

        logger.info("Consola iniciada. Escribe 'ayuda' para ver los comandos disponibles.");

        while (corriendo) {
            String entrada = scanner.nextLine();

            if (entrada.isEmpty())
                continue;

            String[] linea = entrada.split(" ");

            Argumentos argumentos = new Argumentos(linea);
            ContextoComando contexto = new ContextoComando(argumentos, logger, this, valores);

            String nombre = argumentos.siguiente();
            Comando comando = comando(nombre);

            if (comando == null) {
                logger.info("Ese comando no existe! Usa 'ayuda' para mostrar una lista de comandos.");
                continue;
            }

            long timer = System.currentTimeMillis();
            int codigo = comando.ejecutar(contexto);

            if (codigo == -1)
                logger.info("Uso incorrecto! Ejemplo: %s".formatted(comando.ejemplo()));
            else if (codigo != 0)
                logger.warning("El comando terminó la ejecución con errores.");
            
            if (valores.get("output") == Printable.Format.MACHINE_READABLE)
                logger.info(MARCADOR_FIN_COMANDO);
            else
                logger.info("Tiempo de ejecución: %d ms".formatted(System.currentTimeMillis() - timer));
        }

        logger.info("Finalizando consola...");
        scanner.close();
    }
}
