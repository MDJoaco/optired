package me.jdelg.generadorrutas;

import me.jdelg.generadorrutas.comandos.ComandoAyuda;
import me.jdelg.generadorrutas.comandos.ComandoCargar;
import me.jdelg.generadorrutas.comandos.ComandoFormato;
import me.jdelg.generadorrutas.comandos.ComandoGenerar;
import me.jdelg.generadorrutas.comandos.ComandoListar;
import me.jdelg.generadorrutas.comandos.ComandoSalir;
import me.jdelg.generadorrutas.consola.Consola;

import java.util.logging.Logger;

public class Main {
    public static void main(String[] args) {
        System.setProperty("java.util.logging.SimpleFormatter.format", "%1$tF %1$tT [%4$-7s] %5$s%6$s%n");
        Logger logger = Logger.getLogger("Main-Thread");
        Consola consola = new Consola(logger);
        Ciudad ciudad = new Ciudad();

        consola.registrar(new ComandoSalir());
        consola.registrar(new ComandoAyuda());
        consola.registrar(new ComandoCargar());
        consola.registrar(new ComandoListar());
        consola.registrar(new ComandoFormato());
        consola.registrar(new ComandoGenerar());

        consola.valor("ciudad", ciudad);
        consola.valor("output", Printable.Format.HUMAN_READABLE);
        
        consola.corriendo(true);
        consola.loop();
    }
}
