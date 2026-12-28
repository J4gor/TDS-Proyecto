package es.umu.gastos.modelo;

import java.time.LocalDateTime;

public class Notificacion {

    private final int id;
    private final int alertaId;
    private final LocalDateTime periodoInicio;
    private final long importeGastoCentimos;
    private final LocalDateTime fechaGeneracion;
    private final String mensaje;

    public Notificacion(int alertaId, LocalDateTime periodoInicio, long importeGastoCentimos, LocalDateTime fechaGeneracion, String mensaje) {
        this(0, alertaId, periodoInicio, importeGastoCentimos, fechaGeneracion, mensaje);
    }

    public Notificacion(int id, int alertaId, LocalDateTime periodoInicio, long importeGastoCentimos, LocalDateTime fechaGeneracion, String mensaje) {
        if (alertaId <= 0) {
            throw new IllegalArgumentException("El identificador de la alerta debe ser positivo.");
        }
        if (periodoInicio == null || fechaGeneracion == null) {
            throw new IllegalArgumentException("Las fechas son obligatorias.");
        }
        if (importeGastoCentimos < 0) {
            throw new IllegalArgumentException("El importe acumulado no puede ser negativo.");
        }
        if (mensaje == null || mensaje.isBlank()) {
            throw new IllegalArgumentException("El mensaje es obligatorio.");
        }
        this.id = id;
        this.alertaId = alertaId;
        this.periodoInicio = periodoInicio;
        this.importeGastoCentimos = importeGastoCentimos;
        this.fechaGeneracion = fechaGeneracion;
        this.mensaje = mensaje;
    }

    public int getId() {
        return id;
    }

    public int getAlertaId() {
        return alertaId;
    }

    public LocalDateTime getPeriodoInicio() {
        return periodoInicio;
    }

    public long getImporteGastoCentimos() {
        return importeGastoCentimos;
    }

    public LocalDateTime getFechaGeneracion() {
        return fechaGeneracion;
    }

    public String getMensaje() {
        return mensaje;
    }
}
