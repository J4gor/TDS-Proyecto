package es.umu.gastos.importacion;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

public abstract class FactoriaImportadores {

    protected abstract Importador crearImportador();

    public List<Movimiento> leer(Path archivo) throws IOException {

        Importador importador = crearImportador();
        return importador.leer(archivo);
    }

    public static FactoriaImportadores para(Path archivo) {

        String nombre = archivo.getFileName().toString().toLowerCase(Locale.ROOT);

        if (nombre.endsWith(".csv")) {
            return new FactoriaCSV();
        }

        throw new IllegalArgumentException("Formato de fichero no admitido");
    }
}