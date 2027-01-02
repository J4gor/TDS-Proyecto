package es.umu.gastos.importacion;

import java.time.LocalDateTime;

public record Movimiento(LocalDateTime fecha, String cuenta, String medio, String categoria, String nota, String pagador, long centimos) {

}