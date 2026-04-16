package servicios;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import modelos.RegistroTemperatura;

public class TemperaturaServicio {

    public static List<RegistroTemperatura> getDatos(String rutaArchivo) {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        try {
            return Files.lines(Paths.get(rutaArchivo))
                    .skip(1)
                    .map(linea -> linea.split(","))
                    .map(textos -> new RegistroTemperatura(
                            textos[0],
                            LocalDate.parse(textos[1], formato),
                            Double.parseDouble(textos[2])
                    ))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    public static List<RegistroTemperatura> filtrar(List<RegistroTemperatura> datos,
                                                LocalDate desde,
                                                LocalDate hasta) {
    return datos.stream()
            .filter(d -> 
                (d.getFecha().isEqual(desde) || d.getFecha().isAfter(desde)) &&
                (d.getFecha().isEqual(hasta) || d.getFecha().isBefore(hasta))
            )
            .collect(Collectors.toList());
}
    

    public static Map<String, Double> promedioPorCiudad(List<RegistroTemperatura> datos) {
        return datos.stream()
                .collect(Collectors.groupingBy(
                        RegistroTemperatura::getCiudad,
                        Collectors.averagingDouble(RegistroTemperatura::getTemperatura)
                ));
    }

    public static Optional<RegistroTemperatura> maxTemp(List<RegistroTemperatura> datos, LocalDate fecha) {
        return datos.stream()
                .filter(d -> d.getFecha().equals(fecha))
                .max(Comparator.comparingDouble(RegistroTemperatura::getTemperatura));
    }

    public static Optional<RegistroTemperatura> minTemp(List<RegistroTemperatura> datos, LocalDate fecha) {
        return datos.stream()
                .filter(d -> d.getFecha().equals(fecha))
                .min(Comparator.comparingDouble(RegistroTemperatura::getTemperatura));
    }
}