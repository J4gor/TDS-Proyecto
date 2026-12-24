package es.umu.gastos.consola;

import java.util.Scanner;

import es.umu.gastos.Configuracion;
import es.umu.gastos.controlador.ControladorGastos;

public class Consola {

    private static final ControladorGastos controlador =
            Configuracion.getInstancia().getControladorGastos();

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        String opcion;

        do {
            System.out.println("\n--- GESTIÓN DE GASTOS ---");
            System.out.println("1. Crear categoría");
            System.out.println("2. Listar categorías");
            System.out.println("0. Salir");
            System.out.print("Seleccione una opción: ");

            opcion = scanner.nextLine();

            switch (opcion) {
                case "1":
                    crearCategoria(scanner);
                    break;

                case "2":
                    listarCategorias();
                    break;

                case "0":
                    System.out.println("Saliendo...");
                    break;

                default:
                    System.out.println("Opción incorrecta");
            }

        } while (!opcion.equals("0"));

        scanner.close();
    }

    private static void crearCategoria(Scanner scanner) {

        System.out.print("Nombre de la categoría: ");
        String nombre = scanner.nextLine();

        try {
            controlador.crearCategoria(nombre);
            System.out.println("Categoría creada correctamente");

        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void listarCategorias() {

        System.out.println("\n--- CATEGORÍAS ---");

        controlador.listarCategorias()
                .forEach(System.out::println);
    }
}