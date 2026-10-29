package me.jdelg.generadorrutas;

import me.jdelg.generadorrutas.comandos.ComandoAyuda;
import me.jdelg.generadorrutas.comandos.ComandoCargar;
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

        consola.valor("ciudad", ciudad);

        consola.corriendo(true);
        consola.loop();

        /*
        String tripsPath = argumentos.string();
        Path path = Path.of(tripsPath);

        if (!Files.isRegularFile(path)) {
            logger.warning("Trips path provided is not a file!");
            System.exit(0);
            return;
        }

        List<Transit> transits = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            int index = 0;

            while (true) {
                if (index == 0) {
                    index++;
                    continue;
                }

                String line = reader.readLine();

                if (line == null)
                    break;

                Transit transit = Transit.readTransit(line.split(","));

                transits.add(transit);

                index++;
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        List<Passenger> passengers = Transit.toPassengers(transits);

        // Do something.
         */
    }
}
