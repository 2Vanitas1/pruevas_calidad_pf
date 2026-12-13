package modules;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

public class Sales {
    private Inventory inventory;
    private int salesCount;
    private int unitsSold;
    private Map<String, Integer> unitsByProduct;

    public Sales(Inventory inventory) {
        this.inventory = inventory;
        this.unitsByProduct = new LinkedHashMap<>();
    }

    public int getSalesCount() {
        return salesCount;
    }

    public int getUnitsSold() {
        return unitsSold;
    }

    public int getUnitsOf(String name) {
        return unitsByProduct.getOrDefault(name, 0);
    }

    public String getTopProduct() {
        String top = null;
        int max = 0;
        for (Map.Entry<String, Integer> entry : unitsByProduct.entrySet()) {
            if (entry.getValue() > max) {
                max = entry.getValue();
                top = entry.getKey();
            }
        }
        return top;
    }

    public void registerSale() {
        Scanner scanner = new Scanner(System.in);

        System.out.println("\n--- Registro de Venta ---");
        System.out.print("Ingrese el nombre del producto: ");
        String productName = Inventory.normalize(scanner.nextLine());

        // Error: No se valida si el producto existe en el inventario.
        if (productName.isEmpty() || !inventory.hasProduct(productName)) {
            System.out.println("Error: el producto '" + productName + "' no existe en el inventario.");
            return;
        }
        System.out.print("Ingrese la cantidad vendida: ");
        int quantity;
        try {
            quantity = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Error: la cantidad debe ser un número entero (ejemplo: 3).");
            return;
        }
        if (quantity <= 0) {
            System.out.println("Error: la cantidad vendida debe ser mayor que cero.");
            return;
        }

        int currentStock = inventory.getStock(productName);
        if (currentStock < quantity) {
            System.out.println("Error: Stock insuficiente.");
            return;
        }
        inventory.updateStock(productName, currentStock - quantity);
        salesCount++;
        unitsSold += quantity;
        unitsByProduct.merge(productName, quantity, Integer::sum);
        System.out.println("Venta registrada correctamente.");
    }
}