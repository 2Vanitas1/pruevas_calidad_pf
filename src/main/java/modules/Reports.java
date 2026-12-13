package modules;

public class Reports {
    private Inventory inventory;
    private Sales sales;

    public Reports(Inventory inventory, Sales sales) {
        this.inventory = inventory;
        this.sales = sales;
    }

    public void generateReport() {
        System.out.println("\n--- Generación de Reportes ---");
        // Error: Reporte incompleto, solo muestra los productos.
        System.out.println("Inventario Actual:");
        if (inventory.isEmpty()) {
            System.out.println("El inventario está vacío.");
        } else {
            inventory.printInventory();
        }

        System.out.println("\nResumen de inventario:");
        System.out.println("Productos distintos: " + inventory.countProducts());
        System.out.println("Unidades en stock: " + inventory.totalUnits());

        System.out.println("\nResumen de ventas:");
        System.out.println("Ventas realizadas: " + sales.getSalesCount());
        System.out.println("Unidades vendidas: " + sales.getUnitsSold());

        String top = sales.getTopProduct();
        if (top == null) {
            System.out.println("Producto más vendido: ninguno (aún no hay ventas)");
        } else {
            System.out.println("Producto más vendido: " + top + " (" + sales.getUnitsOf(top) + " unidades)");
        }
    }
}