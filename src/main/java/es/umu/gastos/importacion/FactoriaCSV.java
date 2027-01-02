package es.umu.gastos.importacion;

public class FactoriaCSV extends FactoriaImportadores {

    @Override
    protected Importador crearImportador() {
        return new AdaptadorCSV();
    }
}