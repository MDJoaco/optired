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
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

public class Ciudad {
    private static final List<DateTimeFormatter> FORMATTERS = List.of(
            DateTimeFormatter.ofPattern("HH:mm:ss yyyy-MM-dd"),
            DateTimeFormatter.ofPattern("HH:mm:ss dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("HH:mm yyyy-MM-dd"),
            DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy")
    );
    private static final double UMBRAL_SIMILITUD_NORMAL = 0.3;
    private static final double UMBRAL_SIMILITUD_MENOS_RECORRIDOS = 0.25;
    private static final double UMBRAL_SIMILITUD_COMODIDAD = 0.35;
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
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            cargarMapa(reader);
        }
    }

    private void cargarMapa(BufferedReader reader) throws IOException {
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
                // Cada tramo contiene una intersección inicial, un control Bezier y la siguiente intersección.
                String nombre = division[0];
                int tipo = Integer.parseInt(division[1]);
                int inicio_ids = tipo + 3;
                Interseccion inicioCalle = intersecciones.get(Integer.parseInt(division[inicio_ids]));
                Interseccion finCalle = intersecciones.get(
                        Integer.parseInt(division[division.length - 1])
                );
                ArrayList<Interseccion> calle_intersecciones = new ArrayList<>();
                ArrayList<Segmento> calle_segmentos = new ArrayList<>();

                for (int i = inicio_ids; i + 3 < division.length; i += 3) {
                    int interseccion_id = Integer.parseInt(division[i]);
                    int interseccion_fin_id = Integer.parseInt(division[i + 3]);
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

                if (finCalle != inicioCalle)
                    calle_intersecciones.add(finCalle);

                Calle calle = new Calle(nombre, inicioCalle, finCalle);
                calle.registrarIntersecciones(calle_intersecciones);
                calle.registrarSegmentos(calle_segmentos);

                calles.add(calle);
            }
        }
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
            LocalDateTime timestamp = parseTimestamp(division[6]);
            Motivo motivo = parseMotivo(division[7]);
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

    private static LocalDateTime parseTimestamp(String value) {
        for (DateTimeFormatter formatter : FORMATTERS) {
            try {
                return LocalDateTime.parse(value, formatter);
            } catch (DateTimeParseException ignored) {
            }
        }
        throw new DateTimeParseException("Unsupported trip timestamp", value, 0);
    }

    private static Motivo parseMotivo(String value) {
        return switch (value.toLowerCase(Locale.ROOT)) {
            case "educacion", "educación" -> Motivo.EDUCATION;
            case "trabajo", "empleo" -> Motivo.EMPLOYMENT;
            case "servicio" -> Motivo.SERVICE;
            case "comercio" -> Motivo.COMMERCE;
            case "cultural" -> Motivo.CULTURAL;
            case "ocio" -> Motivo.LEISURE;
            case "residencial" -> Motivo.RESIDENTIAL;
            case "transurbano" -> Motivo.TRANSURBAN;
            case "otro", "otros" -> Motivo.OTHER;
            default -> Motivo.valueOf(value.toUpperCase(Locale.ROOT));
        };
    }

    public void generarRecorridos() {
        generarRecorridos(UMBRAL_SIMILITUD_NORMAL);
    }

    public void generarRecorridos(boolean priorizarMenosRutas) {
        double umbralSimilitud = priorizarMenosRutas
                ? UMBRAL_SIMILITUD_MENOS_RECORRIDOS
                : UMBRAL_SIMILITUD_COMODIDAD;
        generarRecorridos(umbralSimilitud);
    }

    private void generarRecorridos(double umbralSimilitud) {
        recorridos.clear();

        ArrayList<Segmento> segmentos = new ArrayList<>();
        for (Calle calle : calles) {
            for (Segmento segmento : calle.segmentos()) {
                if (segmento.abierto() && !segmentos.contains(segmento))
                    segmentos.add(segmento);
            }
        }

        if (segmentos.isEmpty())
            return;

        Map<Interseccion, ArrayList<Segmento>> adyacencias = new HashMap<>();
        for (Segmento segmento : segmentos) {
            adyacencias.computeIfAbsent(segmento.inicio(), ignored -> new ArrayList<>()).add(segmento);
            adyacencias.computeIfAbsent(segmento.fin(), ignored -> new ArrayList<>()).add(segmento);
        }

        ArrayList<GrupoRecorrido> grupos = new ArrayList<>();
        for (Pasajero pasajero : pasajeros) {
            for (Viaje viaje : pasajero.viajes()) {
                Proyeccion destino = puntoMasCercano(viaje.fin(), segmentos);
                Proyeccion inicio = puntoMasCercano(viaje.inicio(), segmentos);
                List<Segmento> camino = caminoMasCorto(inicio, destino, segmentos, adyacencias);

                if (camino == null)
                    continue;

                GrupoRecorrido grupo = grupoPara(destino, camino, grupos, umbralSimilitud);
                for (Segmento segmento : camino)
                    grupo.recorrido.registrarSegmento(segmento);
                grupo.recorrido.registrarParadero(inicio.punto);
                grupo.recorrido.registrarParadero(destino.punto);
            }
        }

        for (GrupoRecorrido grupo : grupos) {
            if (!grupo.recorrido.segmentos().isEmpty())
                recorridos.add(grupo.recorrido);
        }
    }

    private GrupoRecorrido grupoPara(
            Proyeccion destino,
            List<Segmento> camino,
            ArrayList<GrupoRecorrido> grupos,
            double umbralSimilitud
    ) {
        Set<Segmento> segmentosCamino = new HashSet<>(camino);
        GrupoRecorrido mejorGrupo = null;
        double mejorSimilitud = umbralSimilitud;

        for (GrupoRecorrido grupo : grupos) {
            Set<Segmento> segmentosGrupo = new HashSet<>(grupo.recorrido.segmentos());
            int compartidos = 0;
            for (Segmento segmento : segmentosCamino) {
                if (segmentosGrupo.contains(segmento))
                    compartidos++;
            }

            int total = segmentosCamino.size() + segmentosGrupo.size() - compartidos;
            double similitud = total == 0 ? 0 : (double) compartidos / total;
            if (similitud > mejorSimilitud) {
                mejorSimilitud = similitud;
                mejorGrupo = grupo;
            }
        }

        if (mejorGrupo != null)
            return mejorGrupo;

        String nombre = "Recorrido %d".formatted(grupos.size() + 1);
        String destinoTexto = destino.punto.toPrintableString(Printable.Format.HUMAN_READABLE);
        Recorrido recorrido = new Recorrido(nombre, destinoTexto);

        GrupoRecorrido grupo = new GrupoRecorrido(recorrido);
        grupos.add(grupo);
        return grupo;
    }

    private Proyeccion puntoMasCercano(Punto punto, List<Segmento> segmentos) {
        Proyeccion mejor = null;
        for (Segmento segmento : segmentos) {
            double mejorT = 0;
            double mejorDistancia = Double.POSITIVE_INFINITY;
            int muestras = 100;

            for (int i = 0; i <= muestras; i++) {
                double t = (double) i / muestras;
                double distancia = distanciaCuadrada(punto, posicion(segmento, t));
                if (distancia < mejorDistancia) {
                    mejorDistancia = distancia;
                    mejorT = t;
                }
            }

            double bajo = Math.max(0, mejorT - 1.0 / muestras);
            double alto = Math.min(1, mejorT + 1.0 / muestras);
            for (int i = 0; i < 40; i++) {
                double t1 = bajo + (alto - bajo) / 3;
                double t2 = alto - (alto - bajo) / 3;
                if (distanciaCuadrada(punto, posicion(segmento, t1))
                        < distanciaCuadrada(punto, posicion(segmento, t2))) {
                    alto = t2;
                } else {
                    bajo = t1;
                }
            }

            double t = (bajo + alto) / 2;
            Punto proyeccion = posicion(segmento, t);
            double distancia = punto.distancia(proyeccion);
            if (mejor == null || distancia < mejor.distancia)
                mejor = new Proyeccion(segmento, proyeccion, t, distancia);
        }

        return mejor;
    }

    private Punto posicion(Segmento segmento, double t) {
        double u = 1 - t;
        double x = u * u * segmento.inicio().ubicacion().x()
                + 2 * u * t * segmento.bezier().x()
                + t * t * segmento.fin().ubicacion().x();
        double y = u * u * segmento.inicio().ubicacion().y()
                + 2 * u * t * segmento.bezier().y()
                + t * t * segmento.fin().ubicacion().y();
        return new Punto(x, y);
    }

    private double distanciaCuadrada(Punto a, Punto b) {
        double x = a.x() - b.x();
        double y = a.y() - b.y();
        return x * x + y * y;
    }

    private List<Segmento> caminoMasCorto(
            Proyeccion inicio,
            Proyeccion destino,
            List<Segmento> segmentos,
            Map<Interseccion, ArrayList<Segmento>> adyacencias
    ) {
        if (inicio.segmento == destino.segmento
                && (destino.t >= inicio.t || bidireccional(inicio.segmento))) {
            return List.of(inicio.segmento);
        }

        Map<Interseccion, Double> distancias = new HashMap<>();
        Map<Interseccion, Anterior> anteriores = new HashMap<>();
        PriorityQueue<NodoDistancia> pendientes = new PriorityQueue<>(
                Comparator.comparingDouble(NodoDistancia::distancia)
        );

        agregarInicio(inicio, inicio.segmento.inicio(), inicio.t, true, distancias, pendientes);
        agregarInicio(inicio, inicio.segmento.fin(), 1 - inicio.t, false, distancias, pendientes);

        while (!pendientes.isEmpty()) {
            NodoDistancia actual = pendientes.poll();
            if (actual.distancia > distancias.getOrDefault(actual.interseccion, Double.POSITIVE_INFINITY))
                continue;

            for (Segmento segmento : adyacencias.getOrDefault(actual.interseccion, new ArrayList<>())) {
                Interseccion siguiente = otraExtremidad(segmento, actual.interseccion);
                if (siguiente == null || !sePuedeRecorrer(segmento, actual.interseccion, siguiente))
                    continue;

                double alternativa = actual.distancia + longitud(segmento, 0, 1);
                if (alternativa < distancias.getOrDefault(siguiente, Double.POSITIVE_INFINITY)) {
                    distancias.put(siguiente, alternativa);
                    anteriores.put(siguiente, new Anterior(actual.interseccion, segmento));
                    pendientes.add(new NodoDistancia(siguiente, alternativa));
                }
            }
        }

        Interseccion mejorExtremo = null;
        double mejorDistancia = Double.POSITIVE_INFINITY;
        for (Interseccion extremo : List.of(destino.segmento.inicio(), destino.segmento.fin())) {
            double distancia = distancias.getOrDefault(extremo, Double.POSITIVE_INFINITY);
            boolean haciaDestino = extremo == destino.segmento.inicio()
                    ? destino.t == 0 || sePuedeRecorrer(destino.segmento, extremo, destino.segmento.fin())
                    : destino.t == 1 || sePuedeRecorrer(destino.segmento, extremo, destino.segmento.inicio());
            if (haciaDestino) {
                distancia += extremo == destino.segmento.inicio()
                        ? longitud(destino.segmento, 0, destino.t)
                        : longitud(destino.segmento, destino.t, 1);
            }

            if (haciaDestino && distancia < mejorDistancia) {
                mejorExtremo = extremo;
                mejorDistancia = distancia;
            }
        }

        if (mejorExtremo == null || !Double.isFinite(mejorDistancia))
            return null;

        ArrayList<Segmento> camino = new ArrayList<>();
        Interseccion actual = mejorExtremo;
        while (anteriores.containsKey(actual)) {
            Anterior anterior = anteriores.get(actual);
            camino.add(anterior.segmento);
            actual = anterior.interseccion;
        }
        Collections.reverse(camino);
        if (!camino.contains(inicio.segmento))
            camino.add(0, inicio.segmento);
        if (!camino.contains(destino.segmento))
            camino.add(destino.segmento);
        return camino;
    }

    private void agregarInicio(
            Proyeccion inicio,
            Interseccion extremo,
            double fraccion,
            boolean haciaInicio,
            Map<Interseccion, Double> distancias,
            PriorityQueue<NodoDistancia> pendientes
    ) {
        boolean permitido = haciaInicio
                ? inicio.t == 0 || bidireccional(inicio.segmento)
                : sePuedeRecorrer(inicio.segmento, inicio.segmento.inicio(), inicio.segmento.fin());
        if (!permitido)
            return;

        double distancia = haciaInicio
                ? longitud(inicio.segmento, 0, inicio.t)
                : longitud(inicio.segmento, inicio.t, 1);
        if (distancia < distancias.getOrDefault(extremo, Double.POSITIVE_INFINITY)) {
            distancias.put(extremo, distancia);
            pendientes.add(new NodoDistancia(extremo, distancia));
        }
    }

    private Interseccion otraExtremidad(Segmento segmento, Interseccion interseccion) {
        if (segmento.inicio() == interseccion)
            return segmento.fin();
        if (segmento.fin() == interseccion)
            return segmento.inicio();
        return null;
    }

    private boolean sePuedeRecorrer(Segmento segmento, Interseccion desde, Interseccion hasta) {
        if (segmento.inicio() == desde && segmento.fin() == hasta)
            return true;
        return bidireccional(segmento) && segmento.fin() == desde && segmento.inicio() == hasta;
    }

    private boolean bidireccional(Segmento segmento) {
        return !(segmento instanceof Pasaje pasaje) || pasaje.bidireccional();
    }

    private double longitud(Segmento segmento, double inicio, double fin) {
        int muestras = 20;
        double longitud = 0;
        Punto previo = posicion(segmento, inicio);
        for (int i = 1; i <= muestras; i++) {
            double t = inicio + (fin - inicio) * i / muestras;
            Punto actual = posicion(segmento, t);
            longitud += previo.distancia(actual);
            previo = actual;
        }
        return longitud;
    }

    private record Proyeccion(Segmento segmento, Punto punto, double t, double distancia) {}

    private record GrupoRecorrido(Recorrido recorrido) {}

    private record NodoDistancia(Interseccion interseccion, double distancia) {}

    private record Anterior(Interseccion interseccion, Segmento segmento) {}
}
