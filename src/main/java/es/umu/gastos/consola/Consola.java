package es.umu.gastos.consola;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Scanner;

import es.umu.gastos.Configuracion;
import es.umu.gastos.controlador.ControladorGastos;
import es.umu.gastos.modelo.Categoria;

public class Consola {

    private static final ControladorGastos controlador = Configuracion.getInstancia().getControladorGastos();

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        String opcion;

        do {
            mostrarMenu();
            opcion = scanner.nextLine();

            try {
                ejecutarOpcion(opcion, scanner);

            } catch (NumberFormatException e) {
                System.out.println("Valor numérico incorrecto");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }

        } while (!opcion.equals("0"));

        scanner.close();
    }

    private static void mostrarMenu() {

        System.out.println("\n--- GESTIÓN DE GASTOS ---");
        System.out.println("1. Crear categoría");
        System.out.println("2. Listar categorías");
        System.out.println("3. Registrar gasto");
        System.out.println("4. Listar gastos");
        System.out.println("5. Modificar gasto");
        System.out.println("6. Eliminar gasto");
        System.out.println("0. Salir");
        System.out.print("Seleccione una opción: ");
    }

    private static void ejecutarOpcion(String opcion, Scanner scanner) {

        switch (opcion) {
            case "1" -> crearCategoria(scanner);
            case "2" -> listarCategorias();
            case "3" -> registrarGasto(scanner);
            case "4" -> listarGastos();
            case "5" -> modificarGasto(scanner);
            case "6" -> eliminarGasto(scanner);
            case "0" -> System.out.println("Saliendo...");
            default -> System.out.println("Opción incorrecta");
        }
    }

    private static void crearCategoria(Scanner scanner) {

        System.out.print("Nombre de la categoría: ");
        String nombre = scanner.nextLine();

        controlador.crearCategoria(nombre);

        System.out.println("Categoría creada correctamente");
    }

    private static void listarCategorias() {

        System.out.println("\n--- CATEGORÍAS ---");

        for (Categoria categoria : controlador.listarCategorias()) {
            System.out.println(categoria.getId() + " - " + categoria.getNombre());
        }
    }

    private static Categoria seleccionarCategoria(Scanner scanner) {

        listarCategorias();

        System.out.print("Identificador de la categoría: ");
        int id = Integer.parseInt(scanner.nextLine());

        for (Categoria categoria : controlador.listarCategorias()) {
            if (categoria.getId() == id) {
                return categoria;
            }
        }

        throw new IllegalArgumentException("La categoría no existe");
    }

    private static long leerImporte(Scanner scanner) {

        System.out.print("Importe en euros: ");
        String texto = scanner.nextLine().replace(',', '.');

        if (!texto.matches("[0-9]{1,12}(\\.[0-9]{1,2})?")) {
            throw new IllegalArgumentException("Importe incorrecto");
        }

        double importe = Double.parseDouble(texto);

        return Math.round(importe * 100);
    }

    private static LocalDateTime leerFecha(Scanner scanner) {

        System.out.print("Fecha (AAAA-MM-DD): ");
        String fecha = scanner.nextLine();

        try {
            return LocalDate.parse(fecha).atStartOfDay();

        } catch (Exception e) {
            throw new IllegalArgumentException("Fecha incorrecta");
        }
    }

    private static void registrarGasto(Scanner scanner) {

        long importe = leerImporte(scanner);
        LocalDateTime fecha = leerFecha(scanner);
        Categoria categoria = seleccionarCategoria(scanner);

        controlador.registrarGasto(importe, fecha, categoria);

        System.out.println("Gasto registrado correctamente");
    }

    private static void listarGastos() {

        System.out.println("\n--- GASTOS ---");

        controlador.listarGastos().forEach(System.out::println);
    }

    private static void modificarGasto(Scanner scanner) {

        listarGastos();

        System.out.print("Identificador del gasto a modificar: ");
        int id = Integer.parseInt(scanner.nextLine());

        long importe = leerImporte(scanner);
        LocalDateTime fecha = leerFecha(scanner);
        Categoria categoria = seleccionarCategoria(scanner);

        controlador.modificarGasto(id, importe, fecha, categoria);

        System.out.println("Gasto modificado correctamente");
    }

    private static void eliminarGasto(Scanner scanner) {

        listarGastos();

        System.out.print("Identificador del gasto a eliminar: ");
        int id = Integer.parseInt(scanner.nextLine());

        controlador.eliminarGasto(id);

        System.out.println("Gasto eliminado correctamente");
    }
}