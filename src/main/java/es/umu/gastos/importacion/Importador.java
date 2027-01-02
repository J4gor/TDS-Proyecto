package es.umu.gastos.importacion;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public interface Importador {

    List<Movimiento> leer(Path archivo) throws IOException;
}