package me.jdelg.generadorrutas;

import me.jdelg.generadorrutas.rutas.Calle;
import me.jdelg.generadorrutas.rutas.Recorrido;
import me.jdelg.generadorrutas.segmentos.Autopista;
import me.jdelg.generadorrutas.segmentos.Avenida;
import me.jdelg.generadorrutas.segmentos.Pasaje;
import me.jdelg.generadorrutas.transporte.Motivo;
import me.jdelg.generadorrutas.transporte.Pasajero;
import me.jdelg.generadorrutas.transporte.Tarifa;
import me.jdelg.generadorrutas.transporte.Viaje;
import me.jdelg.generadorrutas.trazados.Interseccion;
import me.jdelg.generadorrutas.trazados.Segmento;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;

public class Ciudad {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss yyyy-MM-dd");
    private final ArrayList<Calle> calles = new ArrayList<>();
    private final ArrayList<Pasajero> pasajeros = new ArrayList<>();
    private final ArrayList<Recorrido> recorridos = new ArrayList<>();

    public ArrayList<Calle> calles() {
        return new ArrayList<>(calles); // Retornar clon
    }

    public ArrayList<Pasajero> pasajeros() {
        return new ArrayList<>(pasajeros); // Retornar clon
    }

    public ArrayList<Recorrido> recorridos() {
        return new ArrayList<>(recorridos); // Retornar clon
    }

    public Pasajero pasajero(String nombre) {
        for (Pasajero pasajero : pasajeros) {
            if (pasajero.nombre().equalsIgnoreCase(nombre))
                return pasajero;
        }

        return null;
    }

    public ArrayList<Viaje> viajes() {
        ArrayList<Viaje> viajes = new ArrayList<>();

        for (Pasajero pasajero : pasajeros)
            viajes.addAll(pasajero.viajes());

        return viajes;
    }

    public void cargarMapa(Path path) throws IOException {
        BufferedReader reader = Files.newBufferedReader(path);
        int fase = 0;
        String linea;

        HashMap<Integer, Interseccion> intersecciones = new HashMap<>();

        while ((linea = reader.readLine()) != null) {
            if (linea.isEmpty())
                continue;

            switch (linea) {
                case "[VERTICES]":
                    fase = 1;
                    continue;
                case "[CALLES]":
                    fase = 2;
                    continue;
                default:
                    break;
            }

            String[] division = linea.split(", ");

            if (fase == 1) {
                int id = Integer.parseInt(division[0]);
                double x = Double.parseDouble(division[1]);
                double y = Double.parseDouble(division[2]);

                Interseccion interseccion = new Interseccion(new Punto(x, y));
                intersecciones.put(id, interseccion);
            }

            if (fase == 2) {
                /*
                Inicio, fin, intersecciones, nombre
                nombre, tipo, inter_id_1, bezier_x_1, bezier_y_1, inter_id_2...
                 */
                String nombre = division[0];
                int tipo = Integer.parseInt(division[1]);
                int inicio_ids = tipo + 3;
                ArrayList<Interseccion> calle_intersecciones = new ArrayList<>();
                ArrayList<Segmento> calle_segmentos = new ArrayList<>();

                int n = division.length - 3;
                for (int i = inicio_ids; i < n; i+=3) {
                    int interseccion_id = Integer.parseInt(division[i]);
                    int interseccion_fin_id = Integer.parseInt(division[i + 3 > n ? inicio_ids : i + 3]);
                    double segmento_bezier_x = Double.parseDouble(division[i + 1]);
                    double segmento_bezier_y = Double.parseDouble(division[i + 2]);
                    Punto segmento_bezier = new Punto(segmento_bezier_x, segmento_bezier_y);

                    Interseccion interseccion = intersecciones.get(interseccion_id);
                    Interseccion interseccion_fin = intersecciones.get(interseccion_fin_id);

                    calle_intersecciones.add(interseccion);

                    Segmento segmento = switch (tipo) {
                        case 0 -> {
                            boolean pasaje_bidireccional = division[2].equals("true");

                            yield new Pasaje(
                                calles.size(),
                                interseccion,
                                interseccion_fin,
                                segmento_bezier,
                                true,
                                pasaje_bidireccional
                            );
                        }
                        case 1 -> {
                            int avenidaCarrilesInicio = (int) Double.parseDouble(division[2]);
                            int avenidaCarrilesFin = (int) Double.parseDouble(division[3]);

                            yield new Avenida(
                                calles.size(),
                                interseccion,
                                interseccion_fin,
                                segmento_bezier,
                                true,
                                true,
                                avenidaCarrilesInicio,
                                avenidaCarrilesFin
                            );
                        }
                        case 2 -> {
                            int autopistaCarrilesInicio = (int) Double.parseDouble(division[2]);
                            int autopistaCarrilesFin = (int) Double.parseDouble(division[3]);
                            int costo = Integer.parseInt(division[4]);

                            yield new Autopista(
                                calles.size(),
                                interseccion,
                                interseccion_fin,
                                segmento_bezier,
                                true,
                                costo,
                                autopistaCarrilesInicio,
                                autopistaCarrilesFin
                            );
                        }
                        default -> null;
                    };

                    calle_segmentos.add(segmento);
                }

                Calle calle = new Calle(nombre, calle_intersecciones.getFirst(), calle_intersecciones.getLast());
                calle.registrarIntersecciones(calle_intersecciones);
                calle.registrarSegmentos(calle_segmentos);

                calles.add(calle);
            }
        }

        reader.close();
    }

    public void cargarViajes(Path path) throws IOException {
        BufferedReader reader = Files.newBufferedReader(path);
        String linea = reader.readLine();

        while ((linea = reader.readLine()) != null) {
            if (linea.isEmpty())
                continue;

            String[] division = linea.split(",");

            int id = Integer.parseInt(division[0]);
            String nombre = division[1];
            Punto inicio = new Punto(division[2], division[3]);
            Punto fin = new Punto(division[4], division[5]);
            LocalDateTime timestamp = LocalDateTime.parse(division[6], FORMATTER);
            Motivo motivo = Motivo.valueOf(division[7]);
            Tarifa tarifa = Tarifa.REGULAR;

            if (division.length == 9)
                tarifa = Tarifa.valueOf(division[8]);

            Pasajero pasajero = pasajero(nombre);

            if (pasajero == null) {
                pasajero = new Pasajero(nombre);
                pasajeros.add(pasajero);
            }

            Viaje viaje = new Viaje(id, inicio, fin, timestamp, motivo, tarifa);

            pasajero.registrarViaje(viaje);
        }

        reader.close();
    }

    public void generarRutas() {
        throw new RuntimeException("Not implemented");
    }
}
