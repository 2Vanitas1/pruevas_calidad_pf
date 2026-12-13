package modules;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

public class Inventory {
    private Map<String, Integer> products;

    public Inventory() {
        // Error: No se inicializan correctamente los productos.
        products = new LinkedHashMap<>();
    }
    public static String normalize(String name) {
        return name == null ? "" : name.trim().toLowerCase();
    }

    public boolean hasProduct(String name) {
        return products.containsKey(name);
    }

    public boolean isEmpty() {
        return products.isEmpty();
    }

    public int countProducts() {
        return products.size();
    }

    public int totalUnits() {
        int total = 0;
        for (int units : products.values()) {
            total += units;
        }
        return total;
    }

    public int getStock(String name) {
        return products.get(name);
    }

    public void updateStock(String name, int quantity) {
        products.put(name, quantity);
    }

    public void printInventory() {
        for (Map.Entry<String, Integer> entry : products.entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue());
        }
    }
    public void manageInventory() {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n--- Gestión de Inventario ---");
            System.out.println("1. Agregar Producto");
            System.out.println("2. Ver Inventario");
            System.out.println("3. Regresar");
            System.out.print("Seleccione una opción: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    System.out.print("Ingrese el nombre del producto: ");
                    String productName = normalize(scanner.nextLine());
                    if (productName.isEmpty()) {
                        System.out.println("Error: el nombre del producto no puede estar vacío.");
                        return;
                    }
                    System.out.print("Ingrese la cantidad: ");
                    int quantity;
                    try {
                        quantity = Integer.parseInt(scanner.nextLine().trim());
                    } catch (NumberFormatException e) {
                        System.out.println("Error: la cantidad debe ser un número entero (ejemplo: 10).");
                        return;
                    }
                    if (quantity <= 0) {
                        System.out.println("Error: la cantidad debe ser mayor que cero.");
                        return;
                    }
                    products.merge(productName, quantity, Integer::sum);
                    System.out.println("Producto agregado correctamente.");
                    break;
                case "2":
                    System.out.println("\n--- Inventario ---");
                    for (Map.Entry<String, Integer> entry : products.entrySet()) {
                        System.out.println(entry.getKey() + ": " + entry.getValue());
                    }
                    break;
                case "3":
                    return;
                default:
                    System.out.println("Opción inválida. Intente nuevamente.");
            }

        }
    }
}