package es.umu.gastos.importacion;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LectorCSV {

    public List<List<String>> filas(Path archivo) throws IOException {

        List<List<String>> filas = new ArrayList<>();

        List<String> lineas = Files.readAllLines(archivo);

        for (String linea : lineas) {

            if (!linea.isBlank()) {

                String[] campos = linea.split(",", -1);

                filas.add(Arrays.asList(campos));
            }
        }

        return filas;
    }
}