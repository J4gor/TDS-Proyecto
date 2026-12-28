package es.umu.gastos.modelo;

import java.time.LocalDateTime;
import java.util.List;

import es.umu.gastos.controlador.estrategia.EstrategiaAlerta;

public class Alerta {

    private final int id;
    private long limiteCentimos;
    private Categoria categoria;
    private EstrategiaAlerta estrategia;

    public Alerta(long limiteCentimos, Categoria categoria, EstrategiaAlerta estrategia) {
        this(0, limiteCentimos, categoria, estrategia);
    }

    public Alerta(int id, long limiteCentimos, Categoria categoria, EstrategiaAlerta estrategia) {
        if (limiteCentimos <= 0) {
            throw new IllegalArgumentException("El límite debe ser positivo.");
        }
        if (estrategia == null) {
            throw new IllegalArgumentException("La estrategia de alerta es obligatoria.");
        }
        this.id = id;
        this.limiteCentimos = limiteCentimos;
        this.categoria = categoria;
        this.estrategia = estrategia;
    }

    public int getId() {
        return id;
    }

    public long getLimiteCentimos() {
        return limiteCentimos;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public EstrategiaAlerta getEstrategia() {
        return estrategia;
    }

    public String getTipoEstrategia() {
        return estrategia.getTipo();
    }

    public long calcularGasto(List<Gasto> gastos, LocalDateTime fechaReferencia) {
        return estrategia.calcularGasto(gastos, categoria, fechaReferencia);
    }

    public boolean haSuperadoLimite(List<Gasto> gastos, LocalDateTime fechaReferencia) {
        return calcularGasto(gastos, fechaReferencia) > limiteCentimos;
    }

    public void modificar(long limiteCentimos, Categoria categoria, EstrategiaAlerta estrategia) {
        if (limiteCentimos <= 0) {
            throw new IllegalArgumentException("El límite debe ser positivo.");
        }
        if (estrategia == null) {
            throw new IllegalArgumentException("La estrategia de alerta es obligatoria.");
        }
        this.limiteCentimos = limiteCentimos;
        this.categoria = categoria;
        this.estrategia = estrategia;
    }
}
