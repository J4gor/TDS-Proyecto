package es.umu.gastos.importacion;

import java.io.IOException;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import es.umu.gastos.modelo.Importe;

public class AdaptadorCSV implements Importador {

    private final LectorCSV lector = new LectorCSV();

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("M/d/uuuu H:mm");

    @Override
    public List<Movimiento> leer(Path archivo) throws IOException {

        List<List<String>> filas = lector.filas(archivo);

        List<String> cabecera = List.of("Date", "Account", "Category", "Subcategory", "Note", "Payer", "Amount", "Currency");

        if (filas.size() < 2 || !cabecera.equals(filas.get(0))) {
            throw new IllegalArgumentException("Formato de CSV incorrecto");
        }

        List<Movimiento> movimientos = new ArrayList<>();

        for (int i = 1; i < filas.size(); i++) {

            List<String> fila = filas.get(i);

            try {

                if (fila.size() != 8 || !fila.get(7).equals("EUR")) {
                    throw new IllegalArgumentException("Formato o moneda incorrectos");
                }

                if (fila.get(1).isBlank() || fila.get(3).isBlank() || fila.get(5).isBlank()) {
                    throw new IllegalArgumentException("Faltan datos obligatorios");
                }

                LocalDateTime fecha = LocalDateTime.parse(fila.get(0), FECHA);

                String cuenta = fila.get(1);
                String medio = fila.get(2);
                String categoria = fila.get(3);
                String nota = fila.get(4);
                String pagador = fila.get(5);

                long importe = Importe.centimos(fila.get(6));

                Movimiento movimiento = new Movimiento(fecha, cuenta, medio, categoria, nota, pagador, importe);

                movimientos.add(movimiento);

            } catch (RuntimeException e) { throw new IllegalArgumentException("Error en la fila " + (i + 1) + ": " + e.getMessage(), e);}
        }

        return movimientos;
    }
}