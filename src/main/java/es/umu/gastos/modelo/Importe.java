package es.umu.gastos.modelo;

public class Importe {

    public static long centimos(String texto) {

        String valor = texto.strip().replace(',', '.');

        if (!valor.matches("[0-9]{1,12}(\\.[0-9]{1,2})?")) {
            throw new IllegalArgumentException("Importe incorrecto");
        }

        String[] partes = valor.split("\\.");

        long total = Long.parseLong(partes[0]) * 100;

        if (partes.length == 2) {
            total += Integer.parseInt((partes[1] + "0").substring(0, 2));
        }

        if (total == 0) {
            throw new IllegalArgumentException("El importe debe ser positivo");
        }

        return total;
    }

    public static String euros(long valor) {
        return String.format("%.2f", valor / 100.0);
    }
    
}