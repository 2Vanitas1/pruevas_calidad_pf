import main.main;
import modules.Inventory;
import modules.Reports;
import modules.Sales;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SistemaMypeTest {

    private Inventory inv;
    private Sales sales;
    private Reports rep;

    @Before
    public void setUp() {
        inv = new Inventory();
        sales = new Sales(inv);
        rep = new Reports(inv, sales);
    }

    private String run(String input, Runnable action) {
        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream(input.getBytes()));
            System.setOut(new PrintStream(buf, true));
            action.run();
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }
        return buf.toString();
    }

    private void add(String name, String qty) {
        run("1\n" + name + "\n" + qty + "\n3\n", inv::manageInventory);
    }

    private String view() {
        return run("2\n3\n", inv::manageInventory);
    }

    private String sell(String name, String qty) {
        return run(name + "\n" + qty + "\n", sales::registerSale);
    }

    private String report() {
        return run("", rep::generateReport);
    }

    private int countProducts(String out) {
        return (int) Arrays.stream(out.split("\\R")).filter(l -> l.matches(".+: \\d+")).count();
    }

    private String bulkInput(int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            sb.append("1\np").append(i).append("\n1\n");
        }
        sb.append("3\n");
        return sb.toString();
    }

    @Test
    public void CF01_agregarProducto() {
        add("arroz", "10");
        assertTrue(view().contains("arroz: 10"));
    }

    @Test
    public void CF02_agregarExistenteAcumula() {
        add("arroz", "10");
        add("arroz", "5");
        assertTrue(view().contains("arroz: 15"));
    }

    @Test
    public void CF03_rechazarCantidadNegativa() {
        add("azucar", "-1");
        assertFalse(view().contains("azucar"));
    }

    @Test
    public void CF04_rechazarCantidadCero() {
        add("sal", "0");
        assertFalse(view().contains("sal: 0"));
    }

    @Test
    public void CF05_cantidadNoNumerica() {
        String out = run("1\nfideos\nabc\n3\n", inv::manageInventory);
        assertTrue(out.toLowerCase().contains("error"));
    }

    @Test
    public void CF06_rechazarNombreEnBlanco() {
        add(" ", "5");
        assertEquals(0, countProducts(view()));
    }

    @Test
    public void CF07_mayusculasMismoProducto() {
        add("Arroz", "10");
        add("ARROZ", "5");
        assertEquals(1, countProducts(view()));
    }

    @Test
    public void CV01_ventaValida() {
        add("arroz", "10");
        String out = sell("arroz", "3");
        assertTrue(out.contains("Venta registrada correctamente"));
        assertTrue(view().contains("arroz: 7"));
    }

    @Test
    public void CV02_stockInsuficiente() {
        add("arroz", "10");
        String out = sell("arroz", "20");
        assertTrue(out.toLowerCase().contains("insuficiente"));
        assertTrue(view().contains("arroz: 10"));
    }

    @Test
    public void CV03_productoInexistente() {
        String out = sell("fantasma", "5");
        assertTrue(out.toLowerCase().contains("no existe"));
    }

    @Test
    public void CV04_ventaNegativa() {
        add("arroz", "10");
        sell("arroz", "-5");
        assertTrue(view().contains("arroz: 10"));
    }

    @Test
    public void CV05_ventaNoNumerica() {
        add("arroz", "10");
        String out = sell("arroz", "abc");
        assertTrue(out.toLowerCase().contains("error"));
        assertTrue(view().contains("arroz: 10"));
    }

    @Test
    public void CV06_venderTodoElStock() {
        add("arroz", "10");
        sell("arroz", "10");
        assertTrue(view().contains("arroz: 0"));
    }

    @Test
    public void CR01_reporteListaProductos() {
        add("arroz", "10");
        add("azucar", "4");
        String out = report();
        assertTrue(out.contains("arroz: 10"));
        assertTrue(out.contains("azucar: 4"));
    }

    @Test
    public void CR02_reporteIncluyeVentas() {
        add("arroz", "10");
        sell("arroz", "3");
        assertTrue(report().contains("Unidades vendidas: 3"));
    }

    @Test
    public void CR03_reporteInventarioVacio() {
        assertTrue(report().toLowerCase().contains("vac"));
    }

    @Test
    public void CR04_reporteRefleja() {
        add("arroz", "10");
        sell("arroz", "3");
        assertTrue(report().contains("arroz: 7"));
    }

    @Test
    public void CNF01_tiempoAltasYVentas() {
        long start = System.nanoTime();
        for (int i = 0; i < 2000; i++) {
            add("p" + i, "1");
        }
        for (int i = 0; i < 2000; i++) {
            sell("p" + i, "1");
        }
        double avgMs = (System.nanoTime() - start) / 4000.0 / 1_000_000.0;
        System.out.println("CNF01 promedio por operacion: " + avgMs + " ms");
        assertTrue("Promedio: " + avgMs + " ms", avgMs < 50);
    }

    @Test
    public void CNF02_tiempoReporte10000() {
        run(bulkInput(10000), inv::manageInventory);
        long start = System.nanoTime();
        report();
        long ms = (System.nanoTime() - start) / 1_000_000;
        System.out.println("CNF02 reporte con 10000 productos: " + ms + " ms");
        assertTrue("Reporte: " + ms + " ms", ms < 500);
    }

    @Test
    public void CNF03_memoria100000() {
        Runtime rt = Runtime.getRuntime();
        System.gc();
        long before = rt.totalMemory() - rt.freeMemory();
        run(bulkInput(100000), inv::manageInventory);
        System.gc();
        long after = rt.totalMemory() - rt.freeMemory();
        long mb = (after - before) / (1024 * 1024);
        System.out.println("CNF03 memoria adicional con 100000 productos: " + mb + " MB");
        assertTrue("Memoria adicional: " + mb + " MB", mb < 100);
    }

    @Test
    public void CNF04_mensajesComprensibles() {
        add("arroz", "10");
        String o1 = run("1\nfideos\nabc\n3\n", inv::manageInventory);
        String o2 = sell("arroz", "abc");
        String o3 = sell("fantasma", "5");
        for (String o : new String[]{o1, o2, o3}) {
            String l = o.toLowerCase();
            assertTrue(l.contains("error") || l.contains("no existe"));
            assertFalse(l.contains("exception"));
        }
    }

    @Test
    public void CNF05_opcionInvalidaMenu() {
        String out = run("9\n4\n", () -> main.main(new String[0]));
        assertTrue(out.contains("Opción inválida. Intente nuevamente."));
        assertTrue(out.contains("Saliendo del sistema..."));
    }
}